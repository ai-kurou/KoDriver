package kurou.kodriver.feature.iracingwindowsautoreadout.ffbclippingdetail

import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT

internal data class IracingWindowsAutoReadoutFfbClippingDetailUiState(
    val readoutText: String = IRACING_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT,
    val isTextToSpeechAvailable: Boolean = false,
    val enabled: Boolean = true,
)
