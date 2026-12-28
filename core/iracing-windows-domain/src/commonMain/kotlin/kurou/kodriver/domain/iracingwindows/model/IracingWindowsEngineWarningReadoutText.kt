package kurou.kodriver.domain.iracingwindows.model

import kurou.kodriver.domain.model.SinglePlaceholderTemplate

/** 出ている警告の名前を、種類の定義順に「、」でつないで文言へ埋め込む。 */
internal fun formatIracingWindowsEngineWarningReadoutText(
    template: String,
    warnings: Set<IracingWindowsEngineWarningType>,
): String =
    SinglePlaceholderTemplate(IRACING_WINDOWS_ENGINE_WARNINGS_PLACEHOLDER)
        .format(template, warnings.sorted().joinToString("、") { it.defaultName() })

/** 文言内の `{...}` のうち、`{warnings}` 以外のトークンを出現順・重複なしで返す。 */
internal fun findUnknownIracingWindowsEngineWarningReadoutPlaceholders(template: String): List<String> =
    SinglePlaceholderTemplate(IRACING_WINDOWS_ENGINE_WARNINGS_PLACEHOLDER).findUnknown(template)

private fun IracingWindowsEngineWarningType.defaultName(): String =
    when (this) {
        IracingWindowsEngineWarningType.WATER_TEMPERATURE -> {
            IRACING_WINDOWS_WATER_TEMPERATURE_WARNING_READOUT_TEXT_DEFAULT
        }

        IracingWindowsEngineWarningType.FUEL_PRESSURE -> {
            IRACING_WINDOWS_FUEL_PRESSURE_WARNING_READOUT_TEXT_DEFAULT
        }

        IracingWindowsEngineWarningType.OIL_PRESSURE -> {
            IRACING_WINDOWS_OIL_PRESSURE_WARNING_READOUT_TEXT_DEFAULT
        }

        IracingWindowsEngineWarningType.OIL_TEMPERATURE -> {
            IRACING_WINDOWS_OIL_TEMPERATURE_WARNING_READOUT_TEXT_DEFAULT
        }
    }
