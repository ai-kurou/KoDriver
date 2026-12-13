package kurou.kodriver.domain.acrwindows.model

import kurou.kodriver.domain.model.Celsius

/** ACR (Assetto Corsa Rally) のブレーキ過熱警告の高温閾値（摂氏）のデフォルト値。 */
public val ACR_WINDOWS_BRAKE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_DEFAULT: Celsius = Celsius(600)

/** ACR (Assetto Corsa Rally) のブレーキ過熱警告の高温閾値スライダーの下限（摂氏）。 */
public val ACR_WINDOWS_BRAKE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_MIN: Celsius = Celsius(300)

/** ACR (Assetto Corsa Rally) のブレーキ過熱警告の高温閾値スライダーの上限（摂氏）。 */
public val ACR_WINDOWS_BRAKE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_MAX: Celsius = Celsius(1000)

/** ACR (Assetto Corsa Rally) のブレーキ温度警告文言の摂氏温度プレースホルダー。 */
public const val ACR_WINDOWS_BRAKE_TEMPERATURE_CELSIUS_PLACEHOLDER: String = "{celsius}"

/** ACR (Assetto Corsa Rally) のブレーキ過熱警告文言の輪名プレースホルダー。 */
public const val ACR_WINDOWS_BRAKE_TEMPERATURE_WHEEL_PLACEHOLDER: String = "{wheel}"

/** ACR (Assetto Corsa Rally) のブレーキ過熱警告の読み上げ文言のデフォルト値。 */
public const val ACR_WINDOWS_BRAKE_TEMPERATURE_OVERHEAT_READOUT_TEXT_DEFAULT: String = "ブレーキ過熱 {wheel} {celsius}度"

/** ACR の手動読み上げで使うブレーキ温度の既定文言。{wheel} は最も高温の輪、{celsius} はその温度に置き換わる。 */
internal const val ACR_WINDOWS_MANUAL_READOUT_BRAKE_TEMPERATURE_TEXT_DEFAULT = "{wheel}のブレーキ温度は{celsius}℃"
