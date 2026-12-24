package kurou.kodriver.domain.iracingwindows.model

/**
 * iRacing の読み上げ文言を設定できる車両接近の状況。
 * [LEFT]・[RIGHT] は同じ側に2台いる場合も使う。[SUSTAINED_LEFT] は左に車がいる状態が続いた場合の文言。
 */
public enum class IracingWindowsVehicleApproachReadoutTextKey {
    LEFT,
    RIGHT,
    LEFT_RIGHT,
    SUSTAINED_LEFT,
    SUSTAINED_RIGHT,
}
