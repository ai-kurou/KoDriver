package kurou.kodriver.domain.iracingwindows.model

/** 読み上げるインシデントポイントの対象。名前は設定の保存値のため変更しない。 */
public enum class IracingWindowsIncidentPointTarget {
    /** 自分のポイント。 */
    MY,

    /** チームの現ドライバーのポイント。 */
    CURRENT_DRIVER,

    /** チームのポイント。 */
    TEAM,
}

public val IRACING_WINDOWS_INCIDENT_POINT_TARGET_DEFAULT: IracingWindowsIncidentPointTarget =
    IracingWindowsIncidentPointTarget.TEAM

/** [target] で選んだ対象の累計ポイント。 */
public fun IracingWindowsIncidentCountData.pointsFor(target: IracingWindowsIncidentPointTarget): Int =
    when (target) {
        IracingWindowsIncidentPointTarget.MY -> myIncidentCount
        IracingWindowsIncidentPointTarget.CURRENT_DRIVER -> driverIncidentCount
        IracingWindowsIncidentPointTarget.TEAM -> teamIncidentCount
    }
