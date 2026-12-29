package kurou.kodriver.domain.acrwindows.model

import kurou.kodriver.domain.model.SinglePlaceholderTemplate
import kurou.kodriver.domain.model.WheelIndex

/** ACR のタイヤ空気圧警告文言の kPa 値プレースホルダーを置換する。 */
internal fun formatAcrWindowsTyrePressureReadoutText(
    template: String,
    kpa: Int,
): String = SinglePlaceholderTemplate(ACR_WINDOWS_TYRE_PRESSURE_KPA_PLACEHOLDER).format(template, kpa.toString())

/** 文言内の `{...}` のうち、`{kpa}` 以外のトークンを出現順・重複なしで返す。 */
internal fun findUnknownAcrWindowsTyrePressureReadoutPlaceholders(template: String): List<String> =
    SinglePlaceholderTemplate(ACR_WINDOWS_TYRE_PRESSURE_KPA_PLACEHOLDER).findUnknown(template)

/** ACR のタイヤ空気圧警告文言の `{wheel}`（輪名）と `{kpa}`（kPa 値）を置換する。 */
public fun formatAcrWindowsTyrePressureWarningReadoutText(
    template: String,
    wheel: WheelIndex,
    kpa: Int,
): String =
    formatAcrWindowsTyrePressureReadoutText(template, kpa)
        .replace(ACR_WINDOWS_TYRE_PRESSURE_WHEEL_PLACEHOLDER, wheel.acrWindowsReadoutName())

/** 警告文言内の `{...}` のうち、`{kpa}`・`{wheel}` 以外のトークンを出現順・重複なしで返す。 */
public fun findUnknownAcrWindowsTyrePressureWarningReadoutPlaceholders(template: String): List<String> =
    findUnknownAcrWindowsTyrePressureReadoutPlaceholders(template)
        .filter { it != ACR_WINDOWS_TYRE_PRESSURE_WHEEL_PLACEHOLDER }
