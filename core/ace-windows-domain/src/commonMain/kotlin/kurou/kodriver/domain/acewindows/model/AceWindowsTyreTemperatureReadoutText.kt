package kurou.kodriver.domain.acewindows.model

import kurou.kodriver.domain.model.SinglePlaceholderTemplate
import kurou.kodriver.domain.model.WheelIndex

/** ACE のタイヤ温度警告文言の摂氏温度プレースホルダーを置換する。 */
internal fun formatAceWindowsTyreTemperatureReadoutText(
    template: String,
    celsius: Int,
): String =
    SinglePlaceholderTemplate(ACE_WINDOWS_TYRE_TEMPERATURE_CELSIUS_PLACEHOLDER).format(template, celsius.toString())

/** 文言内の `{...}` のうち、`{celsius}` 以外のトークンを出現順・重複なしで返す。 */
internal fun findUnknownAceWindowsTyreTemperatureReadoutPlaceholders(template: String): List<String> =
    SinglePlaceholderTemplate(ACE_WINDOWS_TYRE_TEMPERATURE_CELSIUS_PLACEHOLDER).findUnknown(template)

/** ACE のタイヤ過熱警告文言の `{wheel}`（輪名）と `{celsius}`（摂氏温度）を置換する。 */
public fun formatAceWindowsTyreOverheatReadoutText(
    template: String,
    wheel: WheelIndex,
    celsius: Int,
): String =
    formatAceWindowsTyreTemperatureReadoutText(template, celsius)
        .replace(ACE_WINDOWS_TYRE_TEMPERATURE_WHEEL_PLACEHOLDER, wheel.aceWindowsReadoutName())

/** 過熱警告文言内の `{...}` のうち、`{celsius}`・`{wheel}` 以外のトークンを出現順・重複なしで返す。 */
public fun findUnknownAceWindowsTyreOverheatReadoutPlaceholders(template: String): List<String> =
    findUnknownAceWindowsTyreTemperatureReadoutPlaceholders(template)
        .filter { it != ACE_WINDOWS_TYRE_TEMPERATURE_WHEEL_PLACEHOLDER }

/** 過熱警告の `{wheel}` に読み上げる輪名。 */
internal fun WheelIndex.aceWindowsReadoutName(): String =
    when (this) {
        WheelIndex.FRONT_LEFT -> "フロントレフト"
        WheelIndex.FRONT_RIGHT -> "フロントライト"
        WheelIndex.REAR_LEFT -> "リアレフト"
        WheelIndex.REAR_RIGHT -> "リアライト"
    }
