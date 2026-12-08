package kurou.kodriver.domain.acrwindows.model

import kurou.kodriver.domain.model.SinglePlaceholderTemplate

/** ACR のタイヤ空気圧警告文言の kPa 値プレースホルダーを置換する。 */
public fun formatAcrWindowsTyrePressureReadoutText(
    template: String,
    kpa: Int,
): String = SinglePlaceholderTemplate(ACR_WINDOWS_TYRE_PRESSURE_KPA_PLACEHOLDER).format(template, kpa.toString())

/** 文言内の `{...}` のうち、`{kpa}` 以外のトークンを出現順・重複なしで返す。 */
public fun findUnknownAcrWindowsTyrePressureReadoutPlaceholders(template: String): List<String> =
    SinglePlaceholderTemplate(ACR_WINDOWS_TYRE_PRESSURE_KPA_PLACEHOLDER).findUnknown(template)
