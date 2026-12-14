package kurou.kodriver.domain.model

/** アプリの最新リリース確認（GitHub API への HTTP 接続・読み取り）のタイムアウト（ミリ秒）。 */
public const val APP_RELEASE_CHECK_TIMEOUT_MS: Int = 10_000

/** アプリ更新のインストーラーのダウンロード（接続・読み取り）のタイムアウト（ミリ秒）。 */
public const val APP_UPDATE_DOWNLOAD_TIMEOUT_MS: Int = 30_000
