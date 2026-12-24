package kurou.kodriver.feature.iracingwindowsautoreadout.mybestlapdetail

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.readoutEnabled

/** UI 状態の合成だけを担う cold Flow。共有・初期値は ViewModel が管理する。 */
internal class IracingWindowsAutoReadoutMyBestLapDetailFlow(
    enabledStates: Flow<Map<ReadoutItemKey, Boolean>>,
    readoutText: Flow<String>,
    isTextToSpeechAvailable: Flow<Boolean>,
) {
    val uiState: Flow<IracingWindowsAutoReadoutMyBestLapDetailUiState> =
        combine(enabledStates, readoutText, isTextToSpeechAvailable) { states, text, available ->
            IracingWindowsAutoReadoutMyBestLapDetailUiState(
                enabled = states.readoutEnabled(IracingWindowsReadoutItemKey.MyBestLap.DetailEnabled),
                readoutText = text,
                isTextToSpeechAvailable = available,
            )
        }
}
