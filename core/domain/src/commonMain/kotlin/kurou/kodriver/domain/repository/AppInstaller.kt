package kurou.kodriver.domain.repository

public interface AppInstaller {
    /**
     * ダウンロード・検証済みのインストーラーを起動する。
     * 起動できた場合は true、この環境で起動できない場合は false を返す。
     */
    public suspend fun install(filePath: String): Boolean
}
