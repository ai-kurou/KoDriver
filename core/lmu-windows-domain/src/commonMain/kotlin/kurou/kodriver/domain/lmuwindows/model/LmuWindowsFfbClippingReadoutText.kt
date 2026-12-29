package kurou.kodriver.domain.lmuwindows.model

import kurou.kodriver.domain.model.SinglePlaceholderTemplate

internal fun formatLmuWindowsFfbOutputReadoutText(
    template: String,
    percent: Int,
): String = SinglePlaceholderTemplate(LMU_WINDOWS_FFB_OUTPUT_PERCENT_PLACEHOLDER).format(template, percent.toString())

internal fun findUnknownLmuWindowsFfbOutputReadoutPlaceholders(template: String): List<String> =
    SinglePlaceholderTemplate(LMU_WINDOWS_FFB_OUTPUT_PERCENT_PLACEHOLDER).findUnknown(template)
