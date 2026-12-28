package kurou.kodriver.core.gt7ps5data.preferences

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber
import kurou.kodriver.domain.gt7ps5.model.GT7_PS5_REMAINING_FUEL_LAPS_EMPTY_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.gt7ps5.model.GT7_PS5_REMAINING_FUEL_LAPS_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.gt7ps5.model.GT7_PS5_REMAINING_FUEL_LAPS_THRESHOLD_DEFAULT

@OptIn(ExperimentalSerializationApi::class)
@Serializable
internal data class Gt7Ps5RemainingFuelLapsPreferences(
    @ProtoNumber(1) val remainingFuelLaps: Int = GT7_PS5_REMAINING_FUEL_LAPS_THRESHOLD_DEFAULT,
    @ProtoNumber(2) val readoutText: String = GT7_PS5_REMAINING_FUEL_LAPS_READOUT_TEXT_DEFAULT,
    @ProtoNumber(3) val emptyReadoutText: String = GT7_PS5_REMAINING_FUEL_LAPS_EMPTY_READOUT_TEXT_DEFAULT,
)
