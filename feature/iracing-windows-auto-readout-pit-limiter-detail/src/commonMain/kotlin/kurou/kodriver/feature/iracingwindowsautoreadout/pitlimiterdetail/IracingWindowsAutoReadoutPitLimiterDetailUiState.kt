package kurou.kodriver.feature.iracingwindowsautoreadout.pitlimiterdetail

import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_PIT_LIMITER_READOUT_TEXT_DEFAULT

internal data class IracingWindowsAutoReadoutPitLimiterDetailUiState(
    val readoutText: String = IRACING_WINDOWS_PIT_LIMITER_READOUT_TEXT_DEFAULT,
    val isTextToSpeechAvailable: Boolean = false,
    val enabled: Boolean = true,
)
