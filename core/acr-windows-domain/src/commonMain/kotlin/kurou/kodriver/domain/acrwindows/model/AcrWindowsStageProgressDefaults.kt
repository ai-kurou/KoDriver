package kurou.kodriver.domain.acrwindows.model

import kurou.kodriver.domain.model.SinglePlaceholderTemplate

/** コースを何等分した位置で読み上げるかの既定値（2等分は半分）。 */
public const val ACR_WINDOWS_STAGE_PROGRESS_DIVISIONS_DEFAULT: Int = 2

/** 読み上げる等分数として設定できる最小値。 */
public const val ACR_WINDOWS_STAGE_PROGRESS_DIVISIONS_MIN: Int = 2

/** 読み上げる等分数として設定できる最大値。 */
public const val ACR_WINDOWS_STAGE_PROGRESS_DIVISIONS_MAX: Int = 5

/** コースの区切りの読み上げ文言のデフォルト値。{progress} は「半分」「3分の1」などに置き換わる。 */
public const val ACR_WINDOWS_STAGE_PROGRESS_READOUT_TEXT_DEFAULT: String = "コースの{progress}です"

/** コースの区切りの読み上げ文言の進捗プレースホルダー。 */
public const val ACR_WINDOWS_STAGE_PROGRESS_PLACEHOLDER: String = "{progress}"

/**
 * コースの [numerator]/[denominator] を、約分したうえで読み上げ用の表現にする。半分だけは「半分」と読む。
 * 例: 1/2・2/4 は「半分」、1/3 は「3分の1」。
 */
private fun spokenAcrWindowsStageProgress(
    numerator: Int,
    denominator: Int,
): String {
    val divisor = greatestCommonDivisor(numerator, denominator)
    val reducedNumerator = numerator / divisor
    val reducedDenominator = denominator / divisor
    return if (reducedNumerator == 1 && reducedDenominator == 2) {
        "半分"
    } else {
        "${reducedDenominator}分の$reducedNumerator"
    }
}

/** コースの区切りの文言の {progress} を、[numerator]/[denominator] の読み上げ表現に置換する。 */
public fun formatAcrWindowsStageProgressReadoutText(
    template: String,
    numerator: Int,
    denominator: Int,
): String =
    SinglePlaceholderTemplate(ACR_WINDOWS_STAGE_PROGRESS_PLACEHOLDER)
        .format(template, spokenAcrWindowsStageProgress(numerator, denominator))

/** 文言内の `{...}` のうち、`{progress}` 以外のトークンを出現順・重複なしで返す。 */
public fun findUnknownAcrWindowsStageProgressReadoutPlaceholders(template: String): List<String> =
    SinglePlaceholderTemplate(ACR_WINDOWS_STAGE_PROGRESS_PLACEHOLDER).findUnknown(template)

private tailrec fun greatestCommonDivisor(
    a: Int,
    b: Int,
): Int = if (b == 0) a else greatestCommonDivisor(b, a % b)
