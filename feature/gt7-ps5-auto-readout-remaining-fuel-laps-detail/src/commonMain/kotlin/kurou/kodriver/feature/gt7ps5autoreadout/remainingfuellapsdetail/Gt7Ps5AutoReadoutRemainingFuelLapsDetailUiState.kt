package kurou.kodriver.feature.gt7ps5autoreadout.remainingfuellapsdetail

import kurou.kodriver.domain.gt7ps5.model.GT7_PS5_REMAINING_FUEL_LAPS_EMPTY_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.gt7ps5.model.GT7_PS5_REMAINING_FUEL_LAPS_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.gt7ps5.model.GT7_PS5_REMAINING_FUEL_LAPS_THRESHOLD_DEFAULT

internal data class Gt7Ps5AutoReadoutRemainingFuelLapsDetailUiState(
    val remainingFuelLaps: Int = GT7_PS5_REMAINING_FUEL_LAPS_THRESHOLD_DEFAULT,
    val readoutText: String = GT7_PS5_REMAINING_FUEL_LAPS_READOUT_TEXT_DEFAULT,
    val emptyReadoutText: String = GT7_PS5_REMAINING_FUEL_LAPS_EMPTY_READOUT_TEXT_DEFAULT,
    val isTextToSpeechAvailable: Boolean = false,
    val enabled: Boolean = true,
)
