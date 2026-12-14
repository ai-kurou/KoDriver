package kurou.kodriver.domain.model

/** アプリ更新（インストーラー）のダウンロードと検証の進行状態。 */
public sealed interface AppUpdateDownloadState {
    public data class Progress(
        val downloadedBytes: Long,
        val totalBytes: Long,
    ) : AppUpdateDownloadState

    /** ダウンロードとハッシュ検証が完了した。[filePath] は検証済みのインストーラーのパス。 */
    public data class Completed(
        val filePath: String,
    ) : AppUpdateDownloadState

    public data class Failed(
        val reason: AppUpdateDownloadFailure,
    ) : AppUpdateDownloadState
}

public enum class AppUpdateDownloadFailure {
    /** 最新リリースにインストーラーまたはそのハッシュが公開されていない。 */
    InstallerNotPublished,

    /** 最新リリースの取得、またはインストーラーのダウンロードに失敗した。 */
    DownloadFailed,

    /** ダウンロードしたインストーラーのハッシュが公開された値と一致しない。 */
    HashMismatch,
}
