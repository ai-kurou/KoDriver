package kurou.kodriver.feature.lmuwindowsautoreadout.ffbclippingdetail

import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT

internal data class LmuWindowsAutoReadoutFfbClippingDetailUiState(
    val readoutText: String = LMU_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT,
    val isTextToSpeechAvailable: Boolean = false,
    val enabled: Boolean = true,
)
