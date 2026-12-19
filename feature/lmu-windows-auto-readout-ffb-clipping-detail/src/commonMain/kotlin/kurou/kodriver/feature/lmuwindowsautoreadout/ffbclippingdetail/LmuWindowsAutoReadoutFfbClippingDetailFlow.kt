package kurou.kodriver.feature.lmuwindowsautoreadout.ffbclippingdetail

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.readoutEnabled

/** UI 状態の合成だけを担う cold Flow。共有・初期値は ViewModel が管理する。 */
internal class LmuWindowsAutoReadoutFfbClippingDetailFlow(
    enabledStates: Flow<Map<ReadoutItemKey, Boolean>>,
    readoutText: Flow<String>,
    isTextToSpeechAvailable: Flow<Boolean>,
) {
    val uiState: Flow<LmuWindowsAutoReadoutFfbClippingDetailUiState> =
        combine(enabledStates, readoutText, isTextToSpeechAvailable) { states, readoutText, isTextToSpeechAvailable ->
            LmuWindowsAutoReadoutFfbClippingDetailUiState(
                readoutText = readoutText,
                isTextToSpeechAvailable = isTextToSpeechAvailable,
                enabled = states.readoutEnabled(LmuWindowsReadoutItemKey.FfbClipping.DetailEnabled),
            )
        }
}
