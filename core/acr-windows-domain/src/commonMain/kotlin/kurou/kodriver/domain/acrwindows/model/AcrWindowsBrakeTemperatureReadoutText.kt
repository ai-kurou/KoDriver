package kurou.kodriver.domain.acrwindows.model

import kurou.kodriver.domain.model.SinglePlaceholderTemplate
import kurou.kodriver.domain.model.WheelIndex

/** ACR のブレーキ温度警告文言の摂氏温度プレースホルダーを置換する。 */
internal fun formatAcrWindowsBrakeTemperatureReadoutText(
    template: String,
    celsius: Int,
): String =
    SinglePlaceholderTemplate(ACR_WINDOWS_BRAKE_TEMPERATURE_CELSIUS_PLACEHOLDER).format(template, celsius.toString())

/** 文言内の `{...}` のうち、`{celsius}` 以外のトークンを出現順・重複なしで返す。 */
internal fun findUnknownAcrWindowsBrakeTemperatureReadoutPlaceholders(template: String): List<String> =
    SinglePlaceholderTemplate(ACR_WINDOWS_BRAKE_TEMPERATURE_CELSIUS_PLACEHOLDER).findUnknown(template)

/** ACR のブレーキ過熱警告文言の `{wheel}`（輪名）と `{celsius}`（摂氏温度）を置換する。 */
public fun formatAcrWindowsBrakeOverheatReadoutText(
    template: String,
    wheel: WheelIndex,
    celsius: Int,
): String =
    formatAcrWindowsBrakeTemperatureReadoutText(template, celsius)
        .replace(ACR_WINDOWS_BRAKE_TEMPERATURE_WHEEL_PLACEHOLDER, wheel.acrWindowsReadoutName())

/** 過熱警告文言内の `{...}` のうち、`{celsius}`・`{wheel}` 以外のトークンを出現順・重複なしで返す。 */
public fun findUnknownAcrWindowsBrakeOverheatReadoutPlaceholders(template: String): List<String> =
    findUnknownAcrWindowsBrakeTemperatureReadoutPlaceholders(template)
        .filter { it != ACR_WINDOWS_BRAKE_TEMPERATURE_WHEEL_PLACEHOLDER }
