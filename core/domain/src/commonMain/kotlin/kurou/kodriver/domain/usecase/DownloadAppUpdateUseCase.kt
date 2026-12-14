package kurou.kodriver.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kurou.kodriver.domain.model.AppUpdateDownloadFailure
import kurou.kodriver.domain.model.AppUpdateDownloadState
import kurou.kodriver.domain.repository.AppUpdateDownloader
import kurou.kodriver.domain.repository.AppUpdateRepository

/** 最新リリースのインストーラーをダウンロードし、公開されたハッシュで検証する。 */
public class DownloadAppUpdateUseCase(
    private val updateRepository: AppUpdateRepository,
    private val downloader: AppUpdateDownloader,
) {
    public operator fun invoke(): Flow<AppUpdateDownloadState> =
        flow {
            val release = updateRepository.getLatestRelease()
            if (release == null) {
                emit(AppUpdateDownloadState.Failed(AppUpdateDownloadFailure.DownloadFailed))
                return@flow
            }
            val installer = release.installer
            if (installer == null) {
                emit(AppUpdateDownloadState.Failed(AppUpdateDownloadFailure.InstallerNotPublished))
                return@flow
            }
            emitAll(downloader.download(installer))
        }
}
