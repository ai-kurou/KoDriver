package kurou.kodriver.domain.lmuwindows.model

import kurou.kodriver.domain.model.SinglePlaceholderTemplate
import kurou.kodriver.domain.model.WheelIndex

/** タイヤ残存率警告文言の閾値プレースホルダーを置換する。 */
internal fun formatLmuWindowsTyreWearReadoutText(
    template: String,
    percentage: Int,
): String = SinglePlaceholderTemplate(LMU_WINDOWS_TYRE_WEAR_PERCENT_PLACEHOLDER).format(template, percentage.toString())

/** 文言内の `{...}` のうち、`{percent}` 以外のトークンを出現順・重複なしで返す。 */
internal fun findUnknownLmuWindowsTyreWearReadoutPlaceholders(template: String): List<String> =
    SinglePlaceholderTemplate(LMU_WINDOWS_TYRE_WEAR_PERCENT_PLACEHOLDER).findUnknown(template)

/** タイヤ摩耗警告文言の `{wheel}`（輪名）と `{percent}`（残存率）を置換する。 */
public fun formatLmuWindowsTyreWearWarningReadoutText(
    template: String,
    wheel: WheelIndex,
    percentage: Int,
): String =
    formatLmuWindowsTyreWearReadoutText(template, percentage)
        .replace(LMU_WINDOWS_TYRE_WEAR_WHEEL_PLACEHOLDER, wheel.lmuWindowsReadoutName())

/** 警告文言内の `{...}` のうち、`{percent}`・`{wheel}` 以外のトークンを出現順・重複なしで返す。 */
public fun findUnknownLmuWindowsTyreWearWarningReadoutPlaceholders(template: String): List<String> =
    findUnknownLmuWindowsTyreWearReadoutPlaceholders(template)
        .filter { it != LMU_WINDOWS_TYRE_WEAR_WHEEL_PLACEHOLDER }
