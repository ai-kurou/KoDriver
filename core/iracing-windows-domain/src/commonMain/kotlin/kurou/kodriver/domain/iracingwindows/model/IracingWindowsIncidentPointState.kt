package kurou.kodriver.domain.iracingwindows.model

/** インシデントポイント加算の判定が、次の判定へ持ち越す状態。 */
public data class IracingWindowsIncidentPointState(
    /** 直前に受信したインシデント数。対象を切り替えても比較できるよう全対象を持つ。未受信は null。 */
    val previousCount: IracingWindowsIncidentCountData? = null,
)
