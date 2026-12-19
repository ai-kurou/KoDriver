package kurou.kodriver.domain.repository

import kurou.kodriver.domain.model.AppInstallFailure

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

    /**
     * [install] が true を返したあと、OS 側のインストールが失敗するまで待ち、その理由を返す。
     * 結果を非同期に通知しない環境（Desktop など）では、待たずに null を返す。成功時はアプリが置き換わるため戻らない。
     */
    public suspend fun awaitInstallFailure(): AppInstallFailure? = null
}
