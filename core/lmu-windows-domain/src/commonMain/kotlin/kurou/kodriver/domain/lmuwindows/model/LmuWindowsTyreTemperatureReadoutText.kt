package kurou.kodriver.domain.lmuwindows.model

import kurou.kodriver.domain.model.SinglePlaceholderTemplate
import kurou.kodriver.domain.model.WheelIndex

/** タイヤ温度警告文言の摂氏温度プレースホルダーを置換する。 */
internal fun formatLmuWindowsTyreTemperatureReadoutText(
    template: String,
    celsius: Int,
): String =
    SinglePlaceholderTemplate(LMU_WINDOWS_TYRE_TEMPERATURE_CELSIUS_PLACEHOLDER).format(template, celsius.toString())

/** 文言内の `{...}` のうち、`{celsius}` 以外のトークンを出現順・重複なしで返す。 */
internal fun findUnknownLmuWindowsTyreTemperatureReadoutPlaceholders(template: String): List<String> =
    SinglePlaceholderTemplate(LMU_WINDOWS_TYRE_TEMPERATURE_CELSIUS_PLACEHOLDER).findUnknown(template)

/** タイヤ過熱警告・手動読み上げ文言の `{wheel}`（輪名）と `{celsius}`（摂氏温度）を置換する。 */
public fun formatLmuWindowsTyreOverheatReadoutText(
    template: String,
    wheel: WheelIndex,
    celsius: Int,
): String =
    formatLmuWindowsTyreTemperatureReadoutText(template, celsius)
        .replace(LMU_WINDOWS_TYRE_TEMPERATURE_WHEEL_PLACEHOLDER, wheel.lmuWindowsReadoutName())

/** タイヤ低温警告文言の `{wheel}`（最も低温の輪名）と `{celsius}`（その輪の摂氏温度）を置換する。 */
public fun formatLmuWindowsTyreColdReadoutText(
    template: String,
    wheel: WheelIndex,
    celsius: Int,
): String = formatLmuWindowsTyreOverheatReadoutText(template, wheel, celsius)

/** 低温警告文言内の `{...}` のうち、`{celsius}`・`{wheel}` 以外のトークンを出現順・重複なしで返す。 */
public fun findUnknownLmuWindowsTyreColdReadoutPlaceholders(template: String): List<String> =
    findUnknownLmuWindowsTyreOverheatReadoutPlaceholders(template)

/** 過熱警告文言内の `{...}` のうち、`{celsius}`・`{wheel}` 以外のトークンを出現順・重複なしで返す。 */
public fun findUnknownLmuWindowsTyreOverheatReadoutPlaceholders(template: String): List<String> =
    findUnknownLmuWindowsTyreTemperatureReadoutPlaceholders(template)
        .filter { it != LMU_WINDOWS_TYRE_TEMPERATURE_WHEEL_PLACEHOLDER }
