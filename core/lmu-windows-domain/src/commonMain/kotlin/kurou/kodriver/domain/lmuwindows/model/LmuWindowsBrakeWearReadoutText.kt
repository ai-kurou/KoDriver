package kurou.kodriver.domain.lmuwindows.model

import kurou.kodriver.domain.model.SinglePlaceholderTemplate
import kurou.kodriver.domain.model.WheelIndex

/** ブレーキ残量文言の残量プレースホルダーを置換する。 */
internal fun formatLmuWindowsBrakeWearReadoutText(
    template: String,
    percent: Int,
): String = SinglePlaceholderTemplate(LMU_WINDOWS_BRAKE_WEAR_PERCENT_PLACEHOLDER).format(template, percent.toString())

/** 文言内の `{...}` のうち、`{percent}` 以外のトークンを出現順・重複なしで返す。 */
internal fun findUnknownLmuWindowsBrakeWearReadoutPlaceholders(template: String): List<String> =
    SinglePlaceholderTemplate(LMU_WINDOWS_BRAKE_WEAR_PERCENT_PLACEHOLDER).findUnknown(template)

/** ブレーキ残量警告文言の `{wheel}`（輪名）と `{percent}`（残量）を置換する。 */
public fun formatLmuWindowsBrakeWearWarningReadoutText(
    template: String,
    wheel: WheelIndex,
    percent: Int,
): String =
    formatLmuWindowsBrakeWearReadoutText(template, percent)
        .replace(LMU_WINDOWS_BRAKE_WEAR_WHEEL_PLACEHOLDER, wheel.lmuWindowsReadoutName())

/** 警告文言内の `{...}` のうち、`{percent}`・`{wheel}` 以外のトークンを出現順・重複なしで返す。 */
public fun findUnknownLmuWindowsBrakeWearWarningReadoutPlaceholders(template: String): List<String> =
    findUnknownLmuWindowsBrakeWearReadoutPlaceholders(template)
        .filter { it != LMU_WINDOWS_BRAKE_WEAR_WHEEL_PLACEHOLDER }
