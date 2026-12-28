package kurou.kodriver.domain.iracingwindows.model

/** 燃料残り周回数警告のデフォルト閾値（周）。残り周回数がこの値以下になると読み上げる。 */
public const val IRACING_WINDOWS_REMAINING_FUEL_LAPS_THRESHOLD_DEFAULT: Int = 3

/** iRacing の燃料残り周回数警告のデフォルト読み上げ文言。 */
public const val IRACING_WINDOWS_REMAINING_FUEL_LAPS_READOUT_TEXT_DEFAULT: String = "燃料は残り約{laps}周"

/** 残り周回数が1周未満の場合のデフォルト読み上げ文言。 */
public const val IRACING_WINDOWS_REMAINING_FUEL_LAPS_EMPTY_READOUT_TEXT_DEFAULT: String = "燃料は残り1周未満"

/** iRacing の燃料残り周回数警告文言で周回数を表すプレースホルダー。 */
public const val IRACING_WINDOWS_REMAINING_FUEL_LAPS_PLACEHOLDER: String = "{laps}"
