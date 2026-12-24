package kurou.kodriver.domain.iracingwindows.model

/** 自己ベストラップ更新の判定が、次の判定へ持ち越す状態。 */
public data class IracingWindowsMyBestLapState(
    /** 直前に受信した自己ベストラップ（ms）。未受信は null、未計測は 0 以下。 */
    val previousBestLapTimeMs: Int? = null,
    /** 観測した中で最速の自己ベストラップ（ms）。読み上げていない値も含む。 */
    val personalBestMs: Int = Int.MAX_VALUE,
    /** 直前に受信した周回番号。 */
    val previousLap: Int? = null,
)
