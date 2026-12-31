package kurou.kodriver.domain.iracingwindows.model

import kotlinx.serialization.Serializable

/** 車両接近の判定に使う値。 */
@Serializable
public data class IracingWindowsVehicleApproachData(
    val carLeftRight: IracingWindowsCarLeftRight,
    val isOnTrack: Boolean,
    val sessionState: IracingWindowsSessionState = IracingWindowsSessionState.UNKNOWN,
)
