package kurou.kodriver.feature.otherlist

/**
 * このアプリのバージョン名。ビルド時に生成した定数を返す。
 */
public fun currentAppVersion(): String = GENERATED_APP_VERSION

/**
 * currentAppVersionLabel のプラットフォーム別実装を要求する expect 宣言。
 */
internal expect fun currentAppVersionLabel(): String
