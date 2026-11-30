package kurou.kodriver.domain.manualreadout.util

/**
 * 手動読み上げのホットキーは Windows デスクトップのみ対応。
 *
 * 例外として、デスクトップ版は開発用の疑似ホットキーが有効な場合（jvmMain の `isFakeHotkeyEnabled()`）にも `true` を返す。
 */
public expect fun isManualReadoutHotkeySupported(): Boolean

internal fun isWindowsOsName(osName: String): Boolean = osName.lowercase().startsWith("windows")
