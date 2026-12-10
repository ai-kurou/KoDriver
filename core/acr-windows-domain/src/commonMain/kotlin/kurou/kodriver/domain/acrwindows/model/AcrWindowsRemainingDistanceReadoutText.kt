package kurou.kodriver.domain.acrwindows.model

import kurou.kodriver.domain.model.SinglePlaceholderTemplate

/** ACR の手動読み上げ「残り距離」の文言の距離プレースホルダーを、読み上げ用の距離表現に置換する。 */
public fun formatAcrWindowsManualRemainingDistanceText(
    template: String,
    meters: Float,
): String =
    SinglePlaceholderTemplate(ACR_WINDOWS_REMAINING_DISTANCE_PLACEHOLDER)
        .format(template, spokenAcrWindowsRemainingDistance(meters))

/** 文言内の `{...}` のうち、`{distance}` 以外のトークンを出現順・重複なしで返す。 */
public fun findUnknownAcrWindowsRemainingDistanceReadoutPlaceholders(template: String): List<String> =
    SinglePlaceholderTemplate(ACR_WINDOWS_REMAINING_DISTANCE_PLACEHOLDER).findUnknown(template)
