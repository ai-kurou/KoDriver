package kurou.kodriver.domain.iracingwindows.model

import kurou.kodriver.domain.model.SinglePlaceholderTemplate

/** インシデントポイント文言の `{points}` を累計ポイントに置換する。 */
public fun formatIracingWindowsIncidentPointReadoutText(
    template: String,
    points: Int,
): String =
    SinglePlaceholderTemplate(IRACING_WINDOWS_INCIDENT_POINT_POINTS_PLACEHOLDER).format(template, points.toString())

/** 文言内の `{...}` のうち、`{points}` 以外のトークンを出現順・重複なしで返す。 */
public fun findUnknownIracingWindowsIncidentPointReadoutPlaceholders(template: String): List<String> =
    SinglePlaceholderTemplate(IRACING_WINDOWS_INCIDENT_POINT_POINTS_PLACEHOLDER).findUnknown(template)
