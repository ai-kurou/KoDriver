package kurou.kodriver.domain.lmuwindows.model

/**
 * ブレーキ過熱警告の閾値スライダーの可動範囲（摂氏）。全車両クラス共通。
 * デフォルト値自体はクラスごとに異なるため [lmuWindowsVehicleClassBrakeTemperatureHighThresholdCelsiusDefault] を参照。
 */
public const val LMU_WINDOWS_BRAKE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_MIN: Int = 600
public const val LMU_WINDOWS_BRAKE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_MAX: Int = 1000

/** 警告判定時の全輪の最高ブレーキ温度（整数の摂氏）に置換するプレースホルダー。過熱警告と手動読み上げで使う。 */
public const val LMU_WINDOWS_BRAKE_TEMPERATURE_CELSIUS_PLACEHOLDER: String = "{celsius}"

/** 最も高温のブレーキの輪名（フロントレフト等）に置換するプレースホルダー。過熱警告と手動読み上げで使う。 */
public const val LMU_WINDOWS_BRAKE_TEMPERATURE_WHEEL_PLACEHOLDER: String = "{wheel}"

/** 輪名・温度プレースホルダーを含むブレーキ過熱警告の既定文言。DataStore の初期値とリセット値に使用する。 */
public const val LMU_WINDOWS_BRAKE_TEMPERATURE_READOUT_TEXT_DEFAULT: String =
    "ブレーキ過熱 ${LMU_WINDOWS_BRAKE_TEMPERATURE_WHEEL_PLACEHOLDER} ${LMU_WINDOWS_BRAKE_TEMPERATURE_CELSIUS_PLACEHOLDER}度"

/** 手動読み上げの現在のブレーキ温度の既定文言。 */
internal const val LMU_WINDOWS_MANUAL_READOUT_BRAKE_TEMPERATURE_TEXT_DEFAULT = "{wheel}のブレーキ温度は{celsius}℃"
