package kurou.kodriver.feature.lmuwindowsautoreadout.tyreweardetail

import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_TYRE_WEAR_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_TYRE_WEAR_THRESHOLD_PERCENT_DEFAULT

internal data class LmuWindowsAutoReadoutTyreWearDetailUiState(
    val thresholdPercent: Int = LMU_WINDOWS_TYRE_WEAR_THRESHOLD_PERCENT_DEFAULT,
    val readoutText: String = LMU_WINDOWS_TYRE_WEAR_READOUT_TEXT_DEFAULT,
    val isTextToSpeechAvailable: Boolean = false,
    val enabled: Boolean = true,
)
