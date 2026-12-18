package kurou.kodriver.feature.otherlist

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kurou.kodriver.domain.model.AppInstallFailure
import kurou.kodriver.domain.model.AppUpdateDownloadFailure
import kurou.kodriver.domain.model.AppUpdateDownloadState
import kurou.kodriver.domain.usecase.CheckAppUpdateAvailableUseCase
import kurou.kodriver.domain.usecase.DownloadAppUpdateUseCase
import kurou.kodriver.domain.usecase.InstallAppUpdateUseCase

/**
 * アプリ更新の確認と、アプリ内更新（ダウンロード・検証・インストーラー起動）の状態を管理する。
 * 実行のライフサイクルは呼び出し元に従う。アプリ内更新の UseCase が null のプラットフォームでは更新を実行しない。
 */
internal class OtherListAppUpdateFlow(
    private val checkAppUpdateAvailable: CheckAppUpdateAvailableUseCase,
    private val currentVersion: String,
    private val downloadAppUpdate: DownloadAppUpdateUseCase? = null,
    private val installAppUpdate: InstallAppUpdateUseCase? = null,
) {
    public val uiState: StateFlow<OtherListAppUpdateUiState>
        field =
        MutableStateFlow(
            OtherListAppUpdateUiState(inAppUpdateSupported = downloadAppUpdate != null && installAppUpdate != null),
        )
    private var updateCheckStarted = false

    public suspend fun checkUpdate() {
        if (currentVersion.isBlank() || updateCheckStarted) return
        updateCheckStarted = true
        val hasUpdate = checkAppUpdateAvailable(currentVersion)
        uiState.update { it.copy(hasAppUpdate = hasUpdate) }
    }

    /** 最新のインストーラーをダウンロード・検証し、インストーラーを起動する。実行中の再タップは無視する。 */
    public suspend fun startUpdate() {
        val download = downloadAppUpdate ?: return
        val install = installAppUpdate ?: return
        if (!tryStart()) return
        try {
            runUpdate(download, install)
        } catch (e: CancellationException) {
            // 中断された場合は再試行できるよう待機状態へ戻す
            setInstall(OtherListAppUpdateInstallState.Idle)
            throw e
        } catch (e: Exception) {
            // 状態が実行中のまま残ると再試行できないため、失敗へ戻して呼び出し元へ再送出する
            val reason =
                if (uiState.value.install is OtherListAppUpdateInstallState.Preparing) {
                    OtherListAppUpdateFailure.InstallFailed
                } else {
                    OtherListAppUpdateFailure.DownloadFailed
                }
            setInstall(OtherListAppUpdateInstallState.Failed(reason))
            throw e
        }
    }

    private suspend fun runUpdate(
        download: DownloadAppUpdateUseCase,
        install: InstallAppUpdateUseCase,
    ) {
        // 未許可のままダウンロードすると、許可後の再試行でもう一度ダウンロードすることになるため、先に許可を求める
        if (!install.isPermitted()) {
            install.requestPermission()
            setInstall(OtherListAppUpdateInstallState.Failed(OtherListAppUpdateFailure.InstallPermissionRequired))
            return
        }
        var filePath: String? = null
        download().collect { state ->
            when (state) {
                is AppUpdateDownloadState.Progress -> {
                    setInstall(OtherListAppUpdateInstallState.Downloading(state.downloadedBytes, state.totalBytes))
                }

                is AppUpdateDownloadState.Completed -> {
                    filePath = state.filePath
                }

                is AppUpdateDownloadState.Failed -> {
                    setInstall(OtherListAppUpdateInstallState.Failed(state.reason.toUiFailure()))
                }
            }
        }
        if (uiState.value.install is OtherListAppUpdateInstallState.Failed) return
        val path = filePath
        if (path == null) {
            setInstall(OtherListAppUpdateInstallState.Failed(OtherListAppUpdateFailure.DownloadFailed))
            return
        }
        setInstall(OtherListAppUpdateInstallState.Preparing)
        if (!install(path)) {
            setInstall(OtherListAppUpdateInstallState.Failed(OtherListAppUpdateFailure.InstallFailed))
            return
        }
        // 起動後に OS がインストールを拒否した場合、「準備しています」のまま止まらないよう失敗を表示する
        install.awaitFailure()?.let { setInstall(OtherListAppUpdateInstallState.Failed(it.toUiFailure())) }
    }

    /** 更新があり、実行中でない場合だけ開始状態に進める。二重タップによる多重実行を防ぐ。 */
    private fun tryStart(): Boolean {
        var started = false
        uiState.update {
            started = it.hasAppUpdate && it.inAppUpdateSupported && it.install.canStart()
            if (started) it.copy(install = OtherListAppUpdateInstallState.Downloading(0, 0)) else it
        }
        return started
    }

    private fun setInstall(install: OtherListAppUpdateInstallState) {
        uiState.update { it.copy(install = install) }
    }
}

private fun OtherListAppUpdateInstallState.canStart(): Boolean =
    this is OtherListAppUpdateInstallState.Idle || this is OtherListAppUpdateInstallState.Failed

private fun AppUpdateDownloadFailure.toUiFailure(): OtherListAppUpdateFailure =
    when (this) {
        AppUpdateDownloadFailure.InstallerNotPublished -> OtherListAppUpdateFailure.InstallerNotPublished
        AppUpdateDownloadFailure.DownloadFailed -> OtherListAppUpdateFailure.DownloadFailed
        AppUpdateDownloadFailure.HashMismatch -> OtherListAppUpdateFailure.HashMismatch
    }

private fun AppInstallFailure.toUiFailure(): OtherListAppUpdateFailure =
    when (this) {
        AppInstallFailure.SignatureMismatch -> OtherListAppUpdateFailure.InstallSignatureMismatch
        AppInstallFailure.Other -> OtherListAppUpdateFailure.InstallFailed
    }
