package kurou.kodriver.domain.acewindows.model

import kurou.kodriver.domain.model.SinglePlaceholderTemplate
import kurou.kodriver.domain.model.WheelIndex

/** ACE のブレーキ温度警告文言の摂氏温度プレースホルダーを置換する。 */
internal fun formatAceWindowsBrakeTemperatureReadoutText(
    template: String,
    celsius: Int,
): String =
    SinglePlaceholderTemplate(ACE_WINDOWS_BRAKE_TEMPERATURE_CELSIUS_PLACEHOLDER).format(template, celsius.toString())

/** 文言内の `{...}` のうち、`{celsius}` 以外のトークンを出現順・重複なしで返す。 */
internal fun findUnknownAceWindowsBrakeTemperatureReadoutPlaceholders(template: String): List<String> =
    SinglePlaceholderTemplate(ACE_WINDOWS_BRAKE_TEMPERATURE_CELSIUS_PLACEHOLDER).findUnknown(template)

/** ACE のブレーキ過熱警告文言の `{wheel}`（輪名）と `{celsius}`（摂氏温度）を置換する。 */
public fun formatAceWindowsBrakeOverheatReadoutText(
    template: String,
    wheel: WheelIndex,
    celsius: Int,
): String =
    formatAceWindowsBrakeTemperatureReadoutText(template, celsius)
        .replace(ACE_WINDOWS_BRAKE_TEMPERATURE_WHEEL_PLACEHOLDER, wheel.aceWindowsReadoutName())

/** 過熱警告文言内の `{...}` のうち、`{celsius}`・`{wheel}` 以外のトークンを出現順・重複なしで返す。 */
public fun findUnknownAceWindowsBrakeOverheatReadoutPlaceholders(template: String): List<String> =
    findUnknownAceWindowsBrakeTemperatureReadoutPlaceholders(template)
        .filter { it != ACE_WINDOWS_BRAKE_TEMPERATURE_WHEEL_PLACEHOLDER }
