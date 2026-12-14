package kurou.kodriver.domain.usecase

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.model.AppInstallerAsset
import kurou.kodriver.domain.model.AppUpdate
import kurou.kodriver.domain.model.AppUpdateDownloadFailure
import kurou.kodriver.domain.model.AppUpdateDownloadState
import kurou.kodriver.domain.repository.AppUpdateDownloader
import kurou.kodriver.domain.repository.AppUpdateRepository
import kotlin.test.Test
import kotlin.test.assertEquals

class DownloadAppUpdateUseCaseTest {
    private val updateRepository: AppUpdateRepository = mockk()
    private val downloader: AppUpdateDownloader = mockk()
    private val useCase = DownloadAppUpdateUseCase(updateRepository, downloader)
    private val installer = AppInstallerAsset(downloadUrl = "https://example.com/a.msi", sha256 = "abc", sizeBytes = 10)

    @Test
    fun `インストーラーが公開されているときダウンローダーの状態をそのまま流す`() =
        runTest {
            val states =
                listOf(
                    AppUpdateDownloadState.Progress(5, 10),
                    AppUpdateDownloadState.Completed("/tmp/a.msi"),
                )
            coEvery { updateRepository.getLatestRelease() } returns AppUpdate("v2.0.0", installer)
            every { downloader.download(installer) } returns flowOf(*states.toTypedArray())

            assertEquals(states, useCase().toList())

            coVerify(exactly = 1) { updateRepository.getLatestRelease() }
            verify(exactly = 1) { downloader.download(installer) }
            confirmVerified(updateRepository, downloader)
        }

    @Test
    fun `最新リリースを取得できないときDownloadFailedを流しダウンロードしない`() =
        runTest {
            coEvery { updateRepository.getLatestRelease() } returns null

            assertEquals(
                listOf(AppUpdateDownloadState.Failed(AppUpdateDownloadFailure.DownloadFailed)),
                useCase().toList(),
            )

            coVerify(exactly = 1) { updateRepository.getLatestRelease() }
            confirmVerified(updateRepository, downloader)
        }

    @Test
    fun `インストーラーが公開されていないときInstallerNotPublishedを流しダウンロードしない`() =
        runTest {
            coEvery { updateRepository.getLatestRelease() } returns AppUpdate("v2.0.0", installer = null)

            assertEquals(
                listOf(AppUpdateDownloadState.Failed(AppUpdateDownloadFailure.InstallerNotPublished)),
                useCase().toList(),
            )

            coVerify(exactly = 1) { updateRepository.getLatestRelease() }
            confirmVerified(updateRepository, downloader)
        }
}
