package kurou.kodriver.domain.iracingwindows.model

/** 燃料残り周回数の判定が、次の判定へ持ち越す状態。 */
public data class IracingWindowsRemainingFuelLapsState(
    /** 走行中の周の計測。最初の観測までは null。 */
    val lap: IracingWindowsFuelLapTracking? = null,
    /** 直近の有効な周の消費量（L）。 */
    val consumptionLiters: Float? = null,
    /** 残り周回数を判定済みの周回番号。1周に1回だけ判定する。 */
    val evaluatedLap: Int? = null,
    /** 最後に読み上げた残り周回数。給油すると null に戻す。 */
    val announcedLaps: Int? = null,
)

/** 1周分の燃料消費の計測。 */
public data class IracingWindowsFuelLapTracking(
    val number: Int,
    val startFuelLiters: Float,
    val startedAtMs: Long,
    /** 周の先頭から計測できているか。途中から観測した周は消費量に使わない。 */
    val startedAtBoundary: Boolean,
    /** 給油・コーション・ピットロードなどがなく、消費量の基準にできる周か。 */
    val isRepresentative: Boolean,
    val fuelLiters: Float,
    /** 給油の検出に使う基準の残量。微小な増加では据え置き、分割された給油を累積で検出する。 */
    val refuelBaselineLiters: Float,
    val observedAtMs: Long,
)
