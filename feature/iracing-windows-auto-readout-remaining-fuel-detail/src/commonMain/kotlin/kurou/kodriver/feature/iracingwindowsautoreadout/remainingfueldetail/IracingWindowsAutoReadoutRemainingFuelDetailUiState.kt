package kurou.kodriver.feature.iracingwindowsautoreadout.remainingfueldetail

import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_REMAINING_FUEL_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_REMAINING_FUEL_THRESHOLD_PERCENT_DEFAULT

internal data class IracingWindowsAutoReadoutRemainingFuelDetailUiState(
    val thresholdPercent: Int = IRACING_WINDOWS_REMAINING_FUEL_THRESHOLD_PERCENT_DEFAULT,
    val readoutText: String = IRACING_WINDOWS_REMAINING_FUEL_READOUT_TEXT_DEFAULT,
    val isTextToSpeechAvailable: Boolean = false,
    val enabled: Boolean = true,
)
