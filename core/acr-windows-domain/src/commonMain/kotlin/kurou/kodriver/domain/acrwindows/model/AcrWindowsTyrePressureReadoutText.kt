package kurou.kodriver.domain.acrwindows.model

import kurou.kodriver.domain.model.PressureKpa
import kurou.kodriver.domain.model.SinglePlaceholderTemplate
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.model.formatPsi

private fun String.replaceLegacyPressurePlaceholder(): String =
    replace(ACR_WINDOWS_TYRE_PRESSURE_LEGACY_KPA_PLACEHOLDER, ACR_WINDOWS_TYRE_PRESSURE_PSI_PLACEHOLDER)

/** ACR のタイヤ空気圧警告文言の psi 値プレースホルダーを置換する。 */
internal fun formatAcrWindowsTyrePressureReadoutText(
    template: String,
    pressure: PressureKpa,
): String =
    SinglePlaceholderTemplate(ACR_WINDOWS_TYRE_PRESSURE_PSI_PLACEHOLDER)
        .format(template.replaceLegacyPressurePlaceholder(), pressure.formatPsi())

/** 文言内の `{...}` のうち、`{psi}`・`{kpa}` 以外のトークンを出現順・重複なしで返す。 */
internal fun findUnknownAcrWindowsTyrePressureReadoutPlaceholders(template: String): List<String> =
    SinglePlaceholderTemplate(ACR_WINDOWS_TYRE_PRESSURE_PSI_PLACEHOLDER)
        .findUnknown(template.replaceLegacyPressurePlaceholder())

/** ACR のタイヤ空気圧警告文言の `{wheel}`（輪名）と `{psi}`（psi 値、小数第一位まで）を置換する。 */
public fun formatAcrWindowsTyrePressureWarningReadoutText(
    template: String,
    wheel: WheelIndex,
    pressure: PressureKpa,
): String =
    formatAcrWindowsTyrePressureReadoutText(template, pressure)
        .replace(ACR_WINDOWS_TYRE_PRESSURE_WHEEL_PLACEHOLDER, wheel.acrWindowsReadoutName())

/** 警告文言内の `{...}` のうち、`{psi}`・`{kpa}`・`{wheel}` 以外のトークンを出現順・重複なしで返す。 */
public fun findUnknownAcrWindowsTyrePressureWarningReadoutPlaceholders(template: String): List<String> =
    findUnknownAcrWindowsTyrePressureReadoutPlaceholders(template)
        .filter { it != ACR_WINDOWS_TYRE_PRESSURE_WHEEL_PLACEHOLDER }
