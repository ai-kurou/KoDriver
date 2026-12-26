package kurou.kodriver.domain.iracingwindows.model

/**
 * 燃料残量警告のデフォルト閾値（残量 %）。
 *
 * DataStore のデフォルト値と詳細設定画面のリセット値が同じ値を参照できるよう、この一箇所にのみ定義する。
 */
public const val IRACING_WINDOWS_REMAINING_FUEL_THRESHOLD_PERCENTAGE_DEFAULT: Int = 30

/** iRacing の燃料残量警告の閾値（%）の設定可能な下限。 */
public const val IRACING_WINDOWS_REMAINING_FUEL_THRESHOLD_PERCENTAGE_MIN: Int = 5

/** iRacing の燃料残量警告の閾値（%）の設定可能な上限。 */
public const val IRACING_WINDOWS_REMAINING_FUEL_THRESHOLD_PERCENTAGE_MAX: Int = 90

/** iRacing の燃料残量警告のデフォルト読み上げ文言。 */
public const val IRACING_WINDOWS_REMAINING_FUEL_READOUT_TEXT_DEFAULT: String = "燃料は残り{percent}%"

/** iRacing の燃料残量警告文言で残量パーセントを表すプレースホルダー。 */
public const val IRACING_WINDOWS_REMAINING_FUEL_PERCENT_PLACEHOLDER: String = "{percent}"

/** iRacing の燃料残量の手動読み上げのデフォルト文言。 */
internal const val IRACING_WINDOWS_MANUAL_READOUT_REMAINING_FUEL_TEXT_DEFAULT = "燃料は残り{percent}%"
