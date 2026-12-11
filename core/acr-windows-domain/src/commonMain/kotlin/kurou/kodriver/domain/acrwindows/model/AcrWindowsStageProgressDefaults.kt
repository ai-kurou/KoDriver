package kurou.kodriver.domain.acrwindows.model

/** コースを何等分した位置で読み上げるかの既定値（2等分は半分）。 */
public const val ACR_WINDOWS_STAGE_PROGRESS_DIVISIONS_DEFAULT: Int = 2

/** 読み上げる等分数として設定できる最小値。 */
public const val ACR_WINDOWS_STAGE_PROGRESS_DIVISIONS_MIN: Int = 2

/** 読み上げる等分数として設定できる最大値。 */
public const val ACR_WINDOWS_STAGE_PROGRESS_DIVISIONS_MAX: Int = 5

/**
 * コースの [numerator]/[denominator] を走行したことの読み上げ文言。約分したうえで、半分だけは「半分」と読む。
 * 例: 1/2・2/4 は「コースの半分です」、1/3 は「コースの3分の1です」。
 */
public fun formatAcrWindowsStageProgressReadoutText(
    numerator: Int,
    denominator: Int,
): String {
    val divisor = greatestCommonDivisor(numerator, denominator)
    val reducedNumerator = numerator / divisor
    val reducedDenominator = denominator / divisor
    return if (reducedNumerator == 1 && reducedDenominator == 2) {
        "コースの半分です"
    } else {
        "コースの${reducedDenominator}分の${reducedNumerator}です"
    }
}

private tailrec fun greatestCommonDivisor(
    a: Int,
    b: Int,
): Int = if (b == 0) a else greatestCommonDivisor(b, a % b)
