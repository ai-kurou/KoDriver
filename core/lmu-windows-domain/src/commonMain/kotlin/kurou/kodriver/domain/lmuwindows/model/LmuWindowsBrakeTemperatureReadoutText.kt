package kurou.kodriver.domain.lmuwindows.model

import kurou.kodriver.domain.model.SinglePlaceholderTemplate
import kurou.kodriver.domain.model.WheelIndex

/** ブレーキ温度文言の摂氏温度プレースホルダーを置換する。 */
internal fun formatLmuWindowsBrakeTemperatureReadoutText(
    template: String,
    celsius: Int,
): String =
    SinglePlaceholderTemplate(LMU_WINDOWS_BRAKE_TEMPERATURE_CELSIUS_PLACEHOLDER).format(template, celsius.toString())

/** 文言内の `{...}` のうち、`{celsius}` 以外のトークンを出現順・重複なしで返す。 */
internal fun findUnknownLmuWindowsBrakeTemperatureReadoutPlaceholders(template: String): List<String> =
    SinglePlaceholderTemplate(LMU_WINDOWS_BRAKE_TEMPERATURE_CELSIUS_PLACEHOLDER).findUnknown(template)

/** ブレーキ過熱警告・手動読み上げ文言の `{wheel}`（輪名）と `{celsius}`（摂氏温度）を置換する。 */
public fun formatLmuWindowsBrakeOverheatReadoutText(
    template: String,
    wheel: WheelIndex,
    celsius: Int,
): String =
    formatLmuWindowsBrakeTemperatureReadoutText(template, celsius)
        .replace(LMU_WINDOWS_BRAKE_TEMPERATURE_WHEEL_PLACEHOLDER, wheel.lmuWindowsReadoutName())

/** 過熱警告・手動読み上げ文言内の `{...}` のうち、`{celsius}`・`{wheel}` 以外のトークンを出現順・重複なしで返す。 */
public fun findUnknownLmuWindowsBrakeOverheatReadoutPlaceholders(template: String): List<String> =
    findUnknownLmuWindowsBrakeTemperatureReadoutPlaceholders(template)
        .filter { it != LMU_WINDOWS_BRAKE_TEMPERATURE_WHEEL_PLACEHOLDER }
