package kurou.kodriver.domain.manualreadout.util

/** 開発用の疑似ホットキーを有効にする環境変数。値が `true` の場合だけ有効にする。 */
private const val FAKE_HOTKEY_ENVIRONMENT_VARIABLE = "KODRIVER_FAKE_HOTKEY"

/** jpackage で作ったアプリ（配布版）が起動時に設定するシステムプロパティ。 */
private const val PACKAGED_APP_PATH_PROPERTY = "jpackage.app-path"

/**
 * Windows 以外でホットキーを動作確認するための、開発用の疑似ホットキーを使うかを返す。
 *
 * 配布版では環境変数を指定しても有効にしない。Windows では常に本物のホットキーを使う。
 */
public fun isFakeHotkeyEnabled(
    osName: String = System.getProperty("os.name"),
    environmentValue: String? = System.getenv(FAKE_HOTKEY_ENVIRONMENT_VARIABLE),
    packagedAppPath: String? = System.getProperty(PACKAGED_APP_PATH_PROPERTY),
): Boolean = !isWindowsOsName(osName) && environmentValue == "true" && packagedAppPath == null
