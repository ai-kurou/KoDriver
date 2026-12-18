package kurou.kodriver.feature.otherlist

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.model.AppInstallFailure
import kurou.kodriver.domain.model.AppInstallerAsset
import kurou.kodriver.domain.model.AppUpdate
import kurou.kodriver.domain.model.AppUpdateDownloadFailure
import kurou.kodriver.domain.model.AppUpdateDownloadState
import kurou.kodriver.domain.repository.AppInstaller
import kurou.kodriver.domain.repository.AppUpdateDownloader
import kurou.kodriver.domain.repository.AppUpdateRepository
import kurou.kodriver.domain.usecase.CheckAppUpdateAvailableUseCase
import kurou.kodriver.domain.usecase.DownloadAppUpdateUseCase
import kurou.kodriver.domain.usecase.InstallAppUpdateUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@OptIn(ExperimentalCoroutinesApi::class)
class OtherListAppUpdateFlowTest {
    private val repository: AppUpdateRepository = mockk()
    private val downloader: AppUpdateDownloader = mockk()
    private val installer: AppInstaller = mockk()

    @Test
    fun `新しいバージョンがある場合更新ありを通知する`() =
        runTest {
            coEvery { repository.getLatestRelease() } returns AppUpdate(tagName = "v9.9.9")
            val flow = createFlow()

            assertEquals(OtherListAppUpdateUiState(), flow.uiState.value)
            flow.checkUpdate()

            assertEquals(OtherListAppUpdateUiState(hasAppUpdate = true), flow.uiState.value)
            coVerify(exactly = 1) { repository.getLatestRelease() }
            confirmVerified(repository)
        }

    @Test
    fun `最新またはリリース情報なしの場合更新なしを通知して再確認しない`() =
        runTest {
            coEvery { repository.getLatestRelease() } returnsMany listOf(AppUpdate(tagName = "v1.0.0"), null)
            val flow = createFlow()

            flow.checkUpdate()
            flow.checkUpdate()
            assertEquals(OtherListAppUpdateUiState(), flow.uiState.value)

            val noReleaseFlow = createFlow()
            noReleaseFlow.checkUpdate()
            noReleaseFlow.checkUpdate()
            assertEquals(OtherListAppUpdateUiState(), noReleaseFlow.uiState.value)
            coVerify(exactly = 2) { repository.getLatestRelease() }
            confirmVerified(repository)
        }

    @Test
    fun `バージョンが空の場合更新確認を行わない`() =
        runTest {
            val flow = createFlow(currentVersion = " ")

            flow.checkUpdate()

            assertEquals(OtherListAppUpdateUiState(), flow.uiState.value)
            coVerify(exactly = 0) { repository.getLatestRelease() }
            confirmVerified(repository)
        }

    @Test
    fun `確認中および確認完了後の再呼び出しでは一度だけ確認する`() =
        runTest {
            val release = CompletableDeferred<AppUpdate?>()
            coEvery { repository.getLatestRelease() } coAnswers { release.await() }
            val flow = createFlow()

            val check = backgroundScope.launch { flow.checkUpdate() }
            runCurrent()
            flow.checkUpdate()
            release.complete(AppUpdate(tagName = "v9.9.9"))
            check.join()
            flow.checkUpdate()

            assertEquals(OtherListAppUpdateUiState(hasAppUpdate = true), flow.uiState.value)
            coVerify(exactly = 1) { repository.getLatestRelease() }
            confirmVerified(repository)
        }

    @Test
    fun `確認が失敗しても再確認せず例外を呼び出し元に返す`() =
        runTest {
            coEvery { repository.getLatestRelease() } throws IllegalStateException("取得失敗")
            val flow = createFlow()

            assertFailsWith<IllegalStateException> { flow.checkUpdate() }
            flow.checkUpdate()

            assertEquals(OtherListAppUpdateUiState(), flow.uiState.value)
            coVerify(exactly = 1) { repository.getLatestRelease() }
            confirmVerified(repository)
        }

    @Test
    fun `アプリ内更新が使えない環境では更新を実行しない`() =
        runTest {
            coEvery { repository.getLatestRelease() } returns AppUpdate(tagName = "v9.9.9")
            val flow = createFlow()
            flow.checkUpdate()

            flow.startUpdate()

            assertEquals(OtherListAppUpdateUiState(hasAppUpdate = true), flow.uiState.value)
            coVerify(exactly = 1) { repository.getLatestRelease() }
            confirmVerified(repository, downloader, installer)
        }

    @Test
    fun `更新がないときは更新を実行しない`() =
        runTest {
            val flow = createInAppFlow()

            flow.startUpdate()

            assertEquals(OtherListAppUpdateUiState(inAppUpdateSupported = true), flow.uiState.value)
            confirmVerified(repository, downloader, installer)
        }

    @Test
    fun `ダウンロードと検証に成功したらインストーラーを起動して準備中にする`() =
        runTest {
            coEvery { repository.getLatestRelease() } returns release()
            every { downloader.download(installerAsset) } returns
                flowOf(
                    AppUpdateDownloadState.Progress(50, 100),
                    AppUpdateDownloadState.Completed("C:/tmp/KoDriver-update.msi"),
                )
            coEvery { installer.install("C:/tmp/KoDriver-update.msi") } returns true
            coEvery { installer.awaitInstallFailure() } returns null
            coEvery { installer.isInstallPermitted() } returns true
            val flow = createInAppFlow()
            flow.checkUpdate()

            flow.startUpdate()

            assertEquals(OtherListAppUpdateInstallState.Preparing, flow.uiState.value.install)
            coVerify(exactly = 1) { installer.install("C:/tmp/KoDriver-update.msi") }
            coVerify(exactly = 1) { installer.awaitInstallFailure() }
            verify(exactly = 1) { downloader.download(installerAsset) }
            coVerify(exactly = 2) { repository.getLatestRelease() }
            coVerify(exactly = 1) { installer.isInstallPermitted() }
            confirmVerified(repository, downloader, installer)
        }

    @Test
    fun `ダウンロード中の進捗を状態に反映する`() =
        runTest {
            coEvery { repository.getLatestRelease() } returns release()
            val gate = CompletableDeferred<Unit>()
            every { downloader.download(installerAsset) } returns
                flow {
                    emit(AppUpdateDownloadState.Progress(25, 100))
                    gate.await()
                    emit(AppUpdateDownloadState.Failed(AppUpdateDownloadFailure.DownloadFailed))
                }
            coEvery { installer.isInstallPermitted() } returns true
            val flow = createInAppFlow()
            flow.checkUpdate()

            val job = backgroundScope.launch { flow.startUpdate() }
            runCurrent()

            val downloading = flow.uiState.value.install as OtherListAppUpdateInstallState.Downloading
            assertEquals(0.25f, downloading.fraction)
            assertEquals(0f, OtherListAppUpdateInstallState.Downloading(0, 0).fraction)
            // 実行中の再タップは無視する
            flow.startUpdate()
            gate.complete(Unit)
            job.join()
            verify(exactly = 1) { downloader.download(installerAsset) }
            coVerify(exactly = 2) { repository.getLatestRelease() }
            coVerify(exactly = 1) { installer.isInstallPermitted() }
            confirmVerified(repository, downloader, installer)
        }

    @Test
    fun `ダウンロードの失敗理由を表示用の失敗に変換しインストーラーを起動しない`() =
        runTest {
            coEvery { repository.getLatestRelease() } returns release()
            coEvery { installer.isInstallPermitted() } returns true
            val flow = createInAppFlow()
            flow.checkUpdate()

            mapOf(
                AppUpdateDownloadFailure.InstallerNotPublished to OtherListAppUpdateFailure.InstallerNotPublished,
                AppUpdateDownloadFailure.DownloadFailed to OtherListAppUpdateFailure.DownloadFailed,
                AppUpdateDownloadFailure.HashMismatch to OtherListAppUpdateFailure.HashMismatch,
            ).forEach { (reason, expected) ->
                every { downloader.download(installerAsset) } returns flowOf(AppUpdateDownloadState.Failed(reason))

                // 失敗後は再試行できる
                flow.startUpdate()

                assertEquals(OtherListAppUpdateInstallState.Failed(expected), flow.uiState.value.install, "$reason")
            }
            verify(exactly = 3) { downloader.download(installerAsset) }
            coVerify(exactly = 4) { repository.getLatestRelease() }
            coVerify(exactly = 3) { installer.isInstallPermitted() }
            confirmVerified(repository, downloader, installer)
        }

    @Test
    fun `完了も失敗も流れずに終了したらダウンロード失敗にする`() =
        runTest {
            coEvery { repository.getLatestRelease() } returns release()
            every { downloader.download(installerAsset) } returns emptyFlow()
            coEvery { installer.isInstallPermitted() } returns true
            val flow = createInAppFlow()
            flow.checkUpdate()

            flow.startUpdate()

            assertEquals(
                OtherListAppUpdateInstallState.Failed(OtherListAppUpdateFailure.DownloadFailed),
                flow.uiState.value.install,
            )
            verify(exactly = 1) { downloader.download(installerAsset) }
            coVerify(exactly = 2) { repository.getLatestRelease() }
            coVerify(exactly = 1) { installer.isInstallPermitted() }
            confirmVerified(repository, downloader, installer)
        }

    @Test
    fun `インストーラー起動後にOSが拒否したら理由に応じた失敗にして再試行できる`() =
        runTest {
            coEvery { repository.getLatestRelease() } returns release()
            every { downloader.download(installerAsset) } returns flowOf(AppUpdateDownloadState.Completed("a.apk"))
            coEvery { installer.install("a.apk") } returns true
            coEvery { installer.isInstallPermitted() } returns true
            coEvery { installer.awaitInstallFailure() } returnsMany
                listOf(AppInstallFailure.SignatureMismatch, AppInstallFailure.Other)
            val flow = createInAppFlow()
            flow.checkUpdate()

            flow.startUpdate()
            assertEquals(
                OtherListAppUpdateInstallState.Failed(OtherListAppUpdateFailure.InstallSignatureMismatch),
                flow.uiState.value.install,
            )
            flow.startUpdate()
            assertEquals(
                OtherListAppUpdateInstallState.Failed(OtherListAppUpdateFailure.InstallFailed),
                flow.uiState.value.install,
            )

            coVerify(exactly = 2) { installer.install("a.apk") }
            coVerify(exactly = 2) { installer.awaitInstallFailure() }
            verify(exactly = 2) { downloader.download(installerAsset) }
            coVerify(exactly = 3) { repository.getLatestRelease() }
            coVerify(exactly = 2) { installer.isInstallPermitted() }
            confirmVerified(repository, downloader, installer)
        }

    @Test
    fun `インストーラーを起動できなかったら失敗にする`() =
        runTest {
            coEvery { repository.getLatestRelease() } returns release()
            every { downloader.download(installerAsset) } returns flowOf(AppUpdateDownloadState.Completed("a.msi"))
            coEvery { installer.install("a.msi") } returns false
            coEvery { installer.isInstallPermitted() } returns true
            val flow = createInAppFlow()
            flow.checkUpdate()

            flow.startUpdate()

            assertEquals(
                OtherListAppUpdateInstallState.Failed(OtherListAppUpdateFailure.InstallFailed),
                flow.uiState.value.install,
            )
            coVerify(exactly = 1) { installer.install("a.msi") }
            verify(exactly = 1) { downloader.download(installerAsset) }
            coVerify(exactly = 2) { repository.getLatestRelease() }
            coVerify(exactly = 1) { installer.isInstallPermitted() }
            confirmVerified(repository, downloader, installer)
        }

    @Test
    fun `ダウンロードやインストーラー起動で例外が起きたら失敗にして再試行できる`() =
        runTest {
            coEvery { repository.getLatestRelease() } returns release()
            every { downloader.download(installerAsset) } returns
                flow { throw IllegalStateException("download") } andThen
                flowOf(AppUpdateDownloadState.Completed("a.msi")) andThen
                flow { throw CancellationException("cancel") }
            coEvery { installer.install("a.msi") } throws IllegalStateException("install")
            coEvery { installer.isInstallPermitted() } returns true
            val flow = createInAppFlow()
            flow.checkUpdate()

            assertFailsWith<IllegalStateException> { flow.startUpdate() }
            assertEquals(
                OtherListAppUpdateInstallState.Failed(OtherListAppUpdateFailure.DownloadFailed),
                flow.uiState.value.install,
            )
            assertFailsWith<IllegalStateException> { flow.startUpdate() }
            assertEquals(
                OtherListAppUpdateInstallState.Failed(OtherListAppUpdateFailure.InstallFailed),
                flow.uiState.value.install,
            )
            assertFailsWith<CancellationException> { flow.startUpdate() }
            assertEquals(OtherListAppUpdateInstallState.Idle, flow.uiState.value.install)
            coVerify(exactly = 1) { installer.install("a.msi") }
            verify(exactly = 3) { downloader.download(installerAsset) }
            coVerify(exactly = 4) { repository.getLatestRelease() }
            coVerify(exactly = 3) { installer.isInstallPermitted() }
            confirmVerified(repository, downloader, installer)
        }

    @Test
    fun `インストールが未許可ならダウンロードせず許可画面を開いて失敗にする`() =
        runTest {
            coEvery { repository.getLatestRelease() } returns release()
            coEvery { installer.isInstallPermitted() } returnsMany listOf(false, true)
            every { installer.requestInstallPermission() } returns Unit
            every { downloader.download(installerAsset) } returns flowOf(AppUpdateDownloadState.Completed("a.apk"))
            coEvery { installer.install("a.apk") } returns true
            coEvery { installer.awaitInstallFailure() } returns null
            val flow = createInAppFlow()
            flow.checkUpdate()

            flow.startUpdate()

            assertEquals(
                OtherListAppUpdateInstallState.Failed(OtherListAppUpdateFailure.InstallPermissionRequired),
                flow.uiState.value.install,
            )
            verify(exactly = 0) { downloader.download(installerAsset) }

            // 許可してからの再試行では、ダウンロードは1回だけ行う
            flow.startUpdate()

            assertEquals(OtherListAppUpdateInstallState.Preparing, flow.uiState.value.install)
            coVerify(exactly = 2) { installer.isInstallPermitted() }
            verify(exactly = 1) { installer.requestInstallPermission() }
            coVerify(exactly = 1) { installer.install("a.apk") }
            coVerify(exactly = 1) { installer.awaitInstallFailure() }
            verify(exactly = 1) { downloader.download(installerAsset) }
            coVerify(exactly = 2) { repository.getLatestRelease() }
            confirmVerified(repository, downloader, installer)
        }

    private val installerAsset =
        AppInstallerAsset(downloadUrl = "https://github.com/a.msi", sha256 = "0".repeat(64), sizeBytes = 100)

    private fun release() = AppUpdate(tagName = "v9.9.9", installer = installerAsset)

    private fun createFlow(currentVersion: String = "1.0.0") =
        OtherListAppUpdateFlow(CheckAppUpdateAvailableUseCase(repository), currentVersion)

    private fun createInAppFlow() =
        OtherListAppUpdateFlow(
            CheckAppUpdateAvailableUseCase(repository),
            "1.0.0",
            DownloadAppUpdateUseCase(repository, downloader),
            InstallAppUpdateUseCase(installer),
        )
}
