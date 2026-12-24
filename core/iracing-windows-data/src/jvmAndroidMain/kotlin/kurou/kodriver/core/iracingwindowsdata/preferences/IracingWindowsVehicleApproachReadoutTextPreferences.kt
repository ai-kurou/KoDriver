package kurou.kodriver.core.iracingwindowsdata.preferences

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_VEHICLE_APPROACH_LEFT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_VEHICLE_APPROACH_LEFT_RIGHT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_VEHICLE_APPROACH_RIGHT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_VEHICLE_APPROACH_SUSTAINED_LEFT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_VEHICLE_APPROACH_SUSTAINED_RIGHT_READOUT_TEXT_DEFAULT

/** ProtoNumber の既存番号は変更・再利用しない。 */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
internal data class IracingWindowsVehicleApproachReadoutTextPreferences(
    @ProtoNumber(1) val leftText: String =
        IRACING_WINDOWS_VEHICLE_APPROACH_LEFT_READOUT_TEXT_DEFAULT,
    @ProtoNumber(2) val rightText: String =
        IRACING_WINDOWS_VEHICLE_APPROACH_RIGHT_READOUT_TEXT_DEFAULT,
    @ProtoNumber(3) val leftRightText: String =
        IRACING_WINDOWS_VEHICLE_APPROACH_LEFT_RIGHT_READOUT_TEXT_DEFAULT,
    @ProtoNumber(4) val sustainedLeftText: String =
        IRACING_WINDOWS_VEHICLE_APPROACH_SUSTAINED_LEFT_READOUT_TEXT_DEFAULT,
    @ProtoNumber(5) val sustainedRightText: String =
        IRACING_WINDOWS_VEHICLE_APPROACH_SUSTAINED_RIGHT_READOUT_TEXT_DEFAULT,
)
