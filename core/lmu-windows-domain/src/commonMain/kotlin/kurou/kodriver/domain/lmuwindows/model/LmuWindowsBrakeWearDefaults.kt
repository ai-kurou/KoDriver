package kurou.kodriver.domain.lmuwindows.model

/**
 * ブレーキ残量警告の閾値スライダーの可動範囲（%）。全車両クラス共通。
 * デフォルト値自体はクラスごとに持てるため [lmuWindowsVehicleClassBrakeWearLowThresholdPercentDefault] を参照。
 */
public const val LMU_WINDOWS_BRAKE_WEAR_LOW_THRESHOLD_PERCENT_MIN: Int = 5
public const val LMU_WINDOWS_BRAKE_WEAR_LOW_THRESHOLD_PERCENT_MAX: Int = 50

/** 輪名・残量プレースホルダーを含むブレーキ残量警告の既定文言。DataStore の初期値とリセット値に使用する。 */
public const val LMU_WINDOWS_BRAKE_WEAR_READOUT_TEXT_DEFAULT: String = "ブレーキ摩耗 {wheel} 残り{percent}%"

/** 残量（%）に置換するプレースホルダー。警告・手動読み上げとも最も摩耗した輪の実測残量（四捨五入）。 */
public const val LMU_WINDOWS_BRAKE_WEAR_PERCENT_PLACEHOLDER: String = "{percent}"

/** 最も摩耗したブレーキの輪名（フロントレフト等）に置換するプレースホルダー。警告・手動読み上げで使う。 */
public const val LMU_WINDOWS_BRAKE_WEAR_WHEEL_PLACEHOLDER: String = "{wheel}"

/** 手動読み上げの現在のブレーキ残量の既定文言。 */
internal const val LMU_WINDOWS_MANUAL_READOUT_BRAKE_WEAR_TEXT_DEFAULT = "{wheel}のブレーキは残り{percent}%"
