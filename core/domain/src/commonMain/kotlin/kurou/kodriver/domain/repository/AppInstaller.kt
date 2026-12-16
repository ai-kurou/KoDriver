package kurou.kodriver.domain.repository

public interface AppInstaller {
    /**
     * ダウンロードの前に、インストーラーを起動する権限があるかを返す。
     * 権限が不要な環境では常に true。権限が未許可のままダウンロードして無駄にしないために使う。
     */
    public suspend fun isInstallPermitted(): Boolean = true

    /** 未許可の権限をユーザーが許可できる画面を開く。権限が不要な環境では何もしない。 */
    public fun requestInstallPermission() {}

    /**
     * ダウンロード・検証済みのインストーラーを起動する。
     * 起動できた場合は true、この環境で起動できない場合は false を返す。
     */
    public suspend fun install(filePath: String): Boolean
}
