package kurou.kodriver.core.iracingwindowsdata.preferences

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_VEHICLE_APPROACH_SKIP_FIRST_LAP_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_VEHICLE_APPROACH_SUSTAINED_DURATION_SECONDS_DEFAULT

@OptIn(ExperimentalSerializationApi::class)
@Serializable
internal data class IracingWindowsVehicleApproachPreferences(
    @ProtoNumber(1) val enabledStates: Map<String, Boolean> = emptyMap(),
    @ProtoNumber(2) val sustainedDurationSeconds: Int =
        IRACING_WINDOWS_VEHICLE_APPROACH_SUSTAINED_DURATION_SECONDS_DEFAULT,
    @ProtoNumber(3) val skipFirstLap: Boolean = IRACING_WINDOWS_VEHICLE_APPROACH_SKIP_FIRST_LAP_DEFAULT,
)
