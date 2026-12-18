package kurou.kodriver.feature.otherlist

/** アプリ内更新（ダウンロード・検証・インストーラー起動）の進行状態。 */
public sealed interface OtherListAppUpdateInstallState {
    /** 未実行。 */
    public data object Idle : OtherListAppUpdateInstallState

    /** ダウンロード中（SHA-256 はダウンロードしながら計算し、完了時に照合する）。 */
    public data class Downloading(
        val downloadedBytes: Long,
        val totalBytes: Long,
    ) : OtherListAppUpdateInstallState {
        /** 進捗（0.0〜1.0）。総サイズが不明な間は 0。 */
        val fraction: Float
            get() = if (totalBytes > 0) (downloadedBytes.toFloat() / totalBytes).coerceIn(0f, 1f) else 0f
    }

    /** 検証済みで、インストーラーを起動する準備中。 */
    public data object Preparing : OtherListAppUpdateInstallState

    public data class Failed(
        val reason: OtherListAppUpdateFailure,
    ) : OtherListAppUpdateInstallState
}

public enum class OtherListAppUpdateFailure {
    /** リリースにインストーラーまたはハッシュが公開されていない。 */
    InstallerNotPublished,

    /** ダウンロードに失敗した。 */
    DownloadFailed,

    /** ダウンロードした内容が公開されたハッシュと一致しなかった。 */
    HashMismatch,

    /** インストーラーを起動できなかった。 */
    InstallFailed,

    /** インストーラーは起動したが、署名が異なるため OS が上書きインストールを拒否した。 */
    InstallSignatureMismatch,

    /** インストールの権限が未許可のため、ダウンロードせずに許可画面を開いた。許可してから再試行する。 */
    InstallPermissionRequired,
}
