package kurou.kodriver.domain.iracingwindows.model

/** 燃料残量警告の判定が、次の判定へ持ち越す状態。 */
public data class IracingWindowsRemainingFuelState(
    /** 直前の燃料残量が閾値以下だったか。閾値を上回るまで再警告しない。 */
    val warned: Boolean = false,
)
