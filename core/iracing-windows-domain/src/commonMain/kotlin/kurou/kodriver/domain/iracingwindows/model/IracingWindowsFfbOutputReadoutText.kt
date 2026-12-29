package kurou.kodriver.domain.iracingwindows.model

import kurou.kodriver.domain.model.SinglePlaceholderTemplate

internal fun formatIracingWindowsFfbOutputReadoutText(
    template: String,
    percent: Int,
): String =
    SinglePlaceholderTemplate(IRACING_WINDOWS_FFB_OUTPUT_PERCENT_PLACEHOLDER).format(template, percent.toString())

internal fun findUnknownIracingWindowsFfbOutputReadoutPlaceholders(template: String): List<String> =
    SinglePlaceholderTemplate(IRACING_WINDOWS_FFB_OUTPUT_PERCENT_PLACEHOLDER).findUnknown(template)
