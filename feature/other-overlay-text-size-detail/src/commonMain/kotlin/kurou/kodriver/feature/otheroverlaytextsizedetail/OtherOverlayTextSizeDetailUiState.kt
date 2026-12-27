package kurou.kodriver.feature.otheroverlaytextsizedetail

import kurou.kodriver.domain.overlay.model.OverlayTextSize

internal data class OtherOverlayTextSizeDetailUiState(
    val pendingOverlayTextSize: OverlayTextSize = OverlayTextSize.MEDIUM,
)
