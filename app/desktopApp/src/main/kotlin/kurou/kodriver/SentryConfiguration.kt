package kurou.kodriver

import io.sentry.SentryOptions

private const val SENTRY_DSN =
    "https://93dc09daf8552c39b0eea61b4f1319ee@o4511575800676352.ingest.us.sentry.io/4511575816667136"

/**
 * デスクトップ版の Sentry の設定。
 *
 * [appPath] は jpackage で作った配布版の実行ファイルのパス（`jpackage.app-path`）。開発環境で実行したときは `null` で、
 * エラーが配布版のものに混ざらないよう送信しない。
 * [disableSentry] は環境変数 `KODRIVER_DISABLE_SENTRY` の値。`true` なら配布版でも送信しない（CI の起動確認で使う）。
 * release は Android 版の自動設定（`パッケージ名@バージョン+ビルド番号`）と区別できる名前にする。
 */
internal fun configureSentry(
    options: SentryOptions,
    appPath: String?,
    appVersion: String,
    disableSentry: String?,
) {
    options.dsn = SENTRY_DSN
    options.environment = "desktop"
    options.release = "kurou.kodriver.desktop@$appVersion"
    options.isEnabled = appPath != null && disableSentry != "true"
}
