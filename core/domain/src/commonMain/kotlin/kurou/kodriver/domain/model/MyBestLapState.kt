package kurou.kodriver.domain.model

/** 自己ベストラップの判定が、次の判定へ持ち越す状態。 */
public data class MyBestLapState(
    /** 直前に受信した自己ベストラップ（ms）。未受信は null、未計測は 0 以下。 */
    val previousBestLapTimeMs: Long? = null,
    /** 観測した中で最速の自己ベストラップ（ms）。読み上げていない値も含む。未記録は null。 */
    val personalBestMs: Long? = null,
    /** 直前に受信した周回数。 */
    val previousLapCount: Int? = null,
)

/** 自己ベストラップの判定結果。 */
public data class MyBestLapDecision(
    val state: MyBestLapState,
    /** 自己ベストラップが更新されたか。 */
    val improved: Boolean,
)
