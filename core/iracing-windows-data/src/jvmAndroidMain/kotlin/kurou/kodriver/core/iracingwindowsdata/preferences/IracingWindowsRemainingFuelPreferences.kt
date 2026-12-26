package kurou.kodriver.core.iracingwindowsdata.preferences

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_REMAINING_FUEL_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_REMAINING_FUEL_THRESHOLD_PERCENTAGE_DEFAULT

@OptIn(ExperimentalSerializationApi::class)
@Serializable
internal data class IracingWindowsRemainingFuelPreferences(
    @ProtoNumber(1) val thresholdPercentage: Int = IRACING_WINDOWS_REMAINING_FUEL_THRESHOLD_PERCENTAGE_DEFAULT,
    @ProtoNumber(2) val readoutText: String = IRACING_WINDOWS_REMAINING_FUEL_READOUT_TEXT_DEFAULT,
)
