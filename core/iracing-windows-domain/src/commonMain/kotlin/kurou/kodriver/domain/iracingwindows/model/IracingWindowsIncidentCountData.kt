package kurou.kodriver.domain.iracingwindows.model

/** iRacing のインシデントポイント（画面で「x」と表示される数）。 */
public data class IracingWindowsIncidentCountData(
    /** 自分のインシデント数。 */
    val myIncidentCount: Int,
    /** チームの現ドライバーのインシデント数。 */
    val driverIncidentCount: Int,
    /** チームのインシデント数。 */
    val teamIncidentCount: Int,
)
