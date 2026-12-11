package kurou.kodriver.domain.acrwindows.model

import kotlin.math.roundToInt

private const val METERS_PER_KILOMETER = 1000

/** ステージの残り距離がこの値以下になったときに1回読み上げる既定の距離（メートル）。 */
public const val ACR_WINDOWS_REMAINING_DISTANCE_METERS_DEFAULT: Int = 1000

/** 残り距離の読み上げ距離として設定できる最小値（メートル）。 */
public const val ACR_WINDOWS_REMAINING_DISTANCE_METERS_MIN: Int = 500

/** 残り距離の読み上げ距離として設定できる最大値（メートル）。 */
public const val ACR_WINDOWS_REMAINING_DISTANCE_METERS_MAX: Int = 5000

/** 残り距離の読み上げ距離を調整するときの刻み幅（メートル）。 */
public const val ACR_WINDOWS_REMAINING_DISTANCE_METERS_STEP: Int = 100

/** 自動読み上げ「残り距離」の読み上げ文言のデフォルト値。{distance} は読み上げる距離に置き換わる。 */
public const val ACR_WINDOWS_REMAINING_DISTANCE_READOUT_TEXT_DEFAULT: String = "残り{distance}です"

/** 自動読み上げ「残り距離」の文言の {distance} を、読み上げ距離（メートル）の表現に置換する。 */
public fun formatAcrWindowsRemainingDistanceReadoutText(
    template: String,
    meters: Int,
): String = formatAcrWindowsManualRemainingDistanceText(template, meters.toFloat())

/** ACR (Assetto Corsa Rally) の手動読み上げ「残り距離」の距離プレースホルダー。 */
public const val ACR_WINDOWS_REMAINING_DISTANCE_PLACEHOLDER: String = "{distance}"

/** ACR (Assetto Corsa Rally) の手動読み上げ「残り距離」の読み上げ文言のデフォルト値。{distance} はステージの残り距離に置き換わる。 */
internal const val ACR_WINDOWS_MANUAL_READOUT_REMAINING_DISTANCE_TEXT_DEFAULT: String = "残り距離は{distance}です"

private const val ROUNDING_STEP_METERS_BELOW_KILOMETER = 10
private const val ROUNDING_STEP_METERS_FROM_KILOMETER = 100
private const val TENTHS_PER_KILOMETER = 10

/**
 * 手動読み上げ用に、残り距離（メートル）を読み上げやすい表現にする。
 * 1キロ未満は10メートル単位、1キロ以上は0.1キロ単位に四捨五入し、切り上がって1キロになるときはキロ単位で読む。
 * 例: 850 は「850メートル」、2300 は「2.3キロ」、2000 は「2キロ」、995 は「1キロ」。
 */
public fun spokenAcrWindowsRemainingDistance(meters: Float): String {
    // 小数部を保ったまま、必要な刻みで1回だけ四捨五入する（整数メートルに丸めてから再度丸めない）。
    val step =
        if (meters >=
            METERS_PER_KILOMETER
        ) {
            ROUNDING_STEP_METERS_FROM_KILOMETER
        } else {
            ROUNDING_STEP_METERS_BELOW_KILOMETER
        }
    val rounded = (meters / step).roundToInt() * step
    if (rounded < METERS_PER_KILOMETER) return "${rounded}メートル"
    val tenths = rounded / ROUNDING_STEP_METERS_FROM_KILOMETER
    val kilometers = tenths / TENTHS_PER_KILOMETER
    val fraction = tenths % TENTHS_PER_KILOMETER
    return if (fraction == 0) "${kilometers}キロ" else "$kilometers.${fraction}キロ"
}
