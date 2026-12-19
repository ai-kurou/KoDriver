package kurou.kodriver.domain.model

public data class AppUpdate(
    val tagName: String,
    /** 実行中のプラットフォーム向けインストーラー（Windows は MSI、Android は APK）。リリースに該当ファイルまたはそのハッシュが公開されていない場合は null。 */
    val installer: AppInstallerAsset? = null,
)

/** リリースに添付されたインストーラーのダウンロード情報。 */
public data class AppInstallerAsset(
    val downloadUrl: String,
    /** 公開されている SHA-256（小文字の 16 進文字列）。 */
    val sha256: String,
    val sizeBytes: Long,
)
