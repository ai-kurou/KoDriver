package kurou.kodriver.feature.iracingwindowsautoreadout.mybestlapdetail

import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_MY_BEST_LAP_READOUT_TEXT_DEFAULT

internal data class IracingWindowsAutoReadoutMyBestLapDetailUiState(
    val readoutText: String = IRACING_WINDOWS_MY_BEST_LAP_READOUT_TEXT_DEFAULT,
    val isTextToSpeechAvailable: Boolean = false,
    val enabled: Boolean = true,
)
