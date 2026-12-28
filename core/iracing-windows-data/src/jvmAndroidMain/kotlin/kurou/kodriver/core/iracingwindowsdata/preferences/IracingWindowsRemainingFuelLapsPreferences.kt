package kurou.kodriver.core.iracingwindowsdata.preferences

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_REMAINING_FUEL_LAPS_EMPTY_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_REMAINING_FUEL_LAPS_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_REMAINING_FUEL_LAPS_THRESHOLD_DEFAULT

@OptIn(ExperimentalSerializationApi::class)
@Serializable
internal data class IracingWindowsRemainingFuelLapsPreferences(
    @ProtoNumber(1) val thresholdLaps: Int = IRACING_WINDOWS_REMAINING_FUEL_LAPS_THRESHOLD_DEFAULT,
    @ProtoNumber(2) val readoutText: String = IRACING_WINDOWS_REMAINING_FUEL_LAPS_READOUT_TEXT_DEFAULT,
    @ProtoNumber(3) val emptyReadoutText: String = IRACING_WINDOWS_REMAINING_FUEL_LAPS_EMPTY_READOUT_TEXT_DEFAULT,
)
