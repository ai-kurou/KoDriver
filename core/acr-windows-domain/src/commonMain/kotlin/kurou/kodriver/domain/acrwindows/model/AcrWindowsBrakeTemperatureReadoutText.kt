package kurou.kodriver.domain.acrwindows.model

import kurou.kodriver.domain.model.SinglePlaceholderTemplate

/** ACR のブレーキ温度警告文言の摂氏温度プレースホルダーを置換する。 */
public fun formatAcrWindowsBrakeTemperatureReadoutText(
    template: String,
    celsius: Int,
): String =
    SinglePlaceholderTemplate(ACR_WINDOWS_BRAKE_TEMPERATURE_CELSIUS_PLACRHOLDER).format(template, celsius.toString())

/** 文言内の `{...}` のうち、`{celsius}` 以外のトークンを出現順・重複なしで返す。 */
public fun findUnknownAcrWindowsBrakeTemperatureReadoutPlaceholders(template: String): List<String> =
    SinglePlaceholderTemplate(ACR_WINDOWS_BRAKE_TEMPERATURE_CELSIUS_PLACRHOLDER).findUnknown(template)
