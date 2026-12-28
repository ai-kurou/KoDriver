package kurou.kodriver.domain.iracingwindows.model

import kurou.kodriver.domain.model.SinglePlaceholderTemplate

/** 燃料残り周回数の読み上げ文言の周回数プレースホルダーを置換する。 */
public fun formatIracingWindowsRemainingFuelLapsReadoutText(
    template: String,
    laps: Int,
): String = SinglePlaceholderTemplate(IRACING_WINDOWS_REMAINING_FUEL_LAPS_PLACEHOLDER).format(template, laps.toString())
