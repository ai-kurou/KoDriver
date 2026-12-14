package kurou.kodriver.domain.repository

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.model.AppInstallerAsset
import kurou.kodriver.domain.model.AppUpdateDownloadState

public interface AppUpdateDownloader {
    /**
     * インストーラーをダウンロードし、公開された SHA-256 と照合する。
     * 照合に成功した場合のみ [AppUpdateDownloadState.Completed] を流す。失敗・不一致・キャンセル時はファイルを残さない。
     */
    public fun download(installer: AppInstallerAsset): Flow<AppUpdateDownloadState>
}
