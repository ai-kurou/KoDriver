package kurou.kodriver.feature.acewindowsautoreadout.ffbclippingdetail

import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT

internal data class AceWindowsAutoReadoutFfbClippingDetailUiState(
    val readoutText: String = ACE_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT,
    val isTextToSpeechAvailable: Boolean = false,
    val enabled: Boolean = true,
)
