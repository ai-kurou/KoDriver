package kurou.kodriver.feature.iracingwindowsautoreadout.remainingfuellapsdetail

import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_REMAINING_FUEL_LAPS_EMPTY_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_REMAINING_FUEL_LAPS_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_REMAINING_FUEL_LAPS_THRESHOLD_DEFAULT

internal data class IracingWindowsAutoReadoutRemainingFuelLapsDetailUiState(
    val remainingFuelLaps: Int = IRACING_WINDOWS_REMAINING_FUEL_LAPS_THRESHOLD_DEFAULT,
    val readoutText: String = IRACING_WINDOWS_REMAINING_FUEL_LAPS_READOUT_TEXT_DEFAULT,
    val emptyReadoutText: String = IRACING_WINDOWS_REMAINING_FUEL_LAPS_EMPTY_READOUT_TEXT_DEFAULT,
    val isTextToSpeechAvailable: Boolean = false,
    val enabled: Boolean = true,
)
