package kurou.kodriver.feature.otherlist

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kurou.kodriver.domain.overlay.usecase.ObserveOverlayBackgroundOpacityUseCase
import kurou.kodriver.domain.overlay.usecase.ObserveOverlayTextColorUseCase
import kurou.kodriver.domain.overlay.usecase.ObserveOverlayTextSizeUseCase
import kurou.kodriver.domain.overlay.usecase.ObserveOverlayVisibleUseCase
import kurou.kodriver.domain.overlay.usecase.SaveOverlayVisibleUseCase

/** オーバーレイ設定の観測・表示状態と表示ON/OFFの保存を管理する。実行のライフサイクルは呼び出し元に従う。 */
internal class OtherListOverlaySettingsFlow(
    private val observeOverlayVisible: ObserveOverlayVisibleUseCase,
    private val saveOverlayVisible: SaveOverlayVisibleUseCase,
    private val observeOverlayTextSize: ObserveOverlayTextSizeUseCase,
    private val observeOverlayTextColor: ObserveOverlayTextColorUseCase,
    private val observeOverlayBackgroundOpacity: ObserveOverlayBackgroundOpacityUseCase,
) {
    public val uiState: Flow<OtherListOverlaySettingsUiState> =
        combine(
            observeOverlayVisible(),
            observeOverlayTextSize(),
            observeOverlayTextColor(),
            observeOverlayBackgroundOpacity(),
        ) { overlayVisible, overlayTextSize, overlayTextColor, overlayBackgroundOpacity ->
            OtherListOverlaySettingsUiState(
                overlayVisible,
                overlayTextSize,
                overlayTextColor,
                overlayBackgroundOpacity,
            )
        }

    public suspend fun onOverlayVisibleChange(visible: Boolean): Unit = saveOverlayVisible(visible)
}
