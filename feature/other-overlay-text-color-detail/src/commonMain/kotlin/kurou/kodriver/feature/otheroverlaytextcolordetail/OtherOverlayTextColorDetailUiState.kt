package kurou.kodriver.feature.otheroverlaytextcolordetail

import kurou.kodriver.domain.overlay.model.OVERLAY_TEXT_COLOR_DEFAULT

internal data class OtherOverlayTextColorDetailUiState(
    val pendingOverlayTextColor: Long = OVERLAY_TEXT_COLOR_DEFAULT,
)
