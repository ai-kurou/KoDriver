package kurou.kodriver.domain.iracingwindows.model

/**
 * iRacing の読み上げ文言を設定できるフラッグ。
 * [YELLOW] は黄旗の点灯・振動の両方、[CAUTION] はコーションの点灯・振動の両方に使う。
 */
public enum class IracingWindowsFlagReadoutTextKey {
    CHECKERED,
    WHITE,
    GREEN,
    YELLOW,
    RED,
    BLUE,
    DEBRIS,
    CAUTION,
    BLACK,
    DISQUALIFY,
    REPAIR,
}
