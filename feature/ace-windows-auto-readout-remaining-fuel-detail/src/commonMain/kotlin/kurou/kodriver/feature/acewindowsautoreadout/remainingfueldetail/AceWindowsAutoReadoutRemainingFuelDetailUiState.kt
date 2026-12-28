package kurou.kodriver.feature.acewindowsautoreadout.remainingfueldetail

import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_REMAINING_FUEL_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_REMAINING_FUEL_THRESHOLD_PERCENT_DEFAULT

internal data class AceWindowsAutoReadoutRemainingFuelDetailUiState(
    val thresholdPercent: Int = ACE_WINDOWS_REMAINING_FUEL_THRESHOLD_PERCENT_DEFAULT,
    val readoutText: String = ACE_WINDOWS_REMAINING_FUEL_READOUT_TEXT_DEFAULT,
    val isTextToSpeechAvailable: Boolean = false,
    val enabled: Boolean = true,
)
