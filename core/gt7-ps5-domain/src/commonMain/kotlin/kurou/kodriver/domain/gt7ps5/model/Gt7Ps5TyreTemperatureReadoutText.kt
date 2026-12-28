package kurou.kodriver.domain.gt7ps5.model

import kurou.kodriver.domain.model.SinglePlaceholderTemplate
import kurou.kodriver.domain.model.WheelIndex

/** タイヤ温度警告文言の摂氏温度プレースホルダーを置換する。 */
internal fun formatGt7Ps5TyreTemperatureReadoutText(
    template: String,
    celsius: Int,
): String = SinglePlaceholderTemplate(GT7_PS5_TYRE_TEMPERATURE_CELSIUS_PLACEHOLDER).format(template, celsius.toString())

/** 文言内の `{...}` のうち、`{celsius}` 以外のトークンを出現順・重複なしで返す。 */
internal fun findUnknownGt7Ps5TyreTemperatureReadoutPlaceholders(template: String): List<String> =
    SinglePlaceholderTemplate(GT7_PS5_TYRE_TEMPERATURE_CELSIUS_PLACEHOLDER).findUnknown(template)

/** GT7 のタイヤ過熱警告文言の `{wheel}`（輪名）と `{celsius}`（摂氏温度）を置換する。 */
public fun formatGt7Ps5TyreOverheatReadoutText(
    template: String,
    wheel: WheelIndex,
    celsius: Int,
): String =
    formatGt7Ps5TyreTemperatureReadoutText(template, celsius)
        .replace(GT7_PS5_TYRE_TEMPERATURE_WHEEL_PLACEHOLDER, wheel.gt7Ps5ReadoutName())

/** 過熱警告文言内の `{...}` のうち、`{celsius}`・`{wheel}` 以外のトークンを出現順・重複なしで返す。 */
public fun findUnknownGt7Ps5TyreOverheatReadoutPlaceholders(template: String): List<String> =
    findUnknownGt7Ps5TyreTemperatureReadoutPlaceholders(template)
        .filter { it != GT7_PS5_TYRE_TEMPERATURE_WHEEL_PLACEHOLDER }

/** 過熱警告の `{wheel}` に読み上げる輪名。 */
internal fun WheelIndex.gt7Ps5ReadoutName(): String =
    when (this) {
        WheelIndex.FRONT_LEFT -> "フロントレフト"
        WheelIndex.FRONT_RIGHT -> "フロントライト"
        WheelIndex.REAR_LEFT -> "リアレフト"
        WheelIndex.REAR_RIGHT -> "リアライト"
    }
