package kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.readoutEnabled

/** UI 状態の合成だけを担う cold Flow。共有・初期値は ViewModel が管理する。 */
internal class IracingWindowsAutoReadoutIncidentPointDetailFlow(
    enabledStates: Flow<Map<ReadoutItemKey, Boolean>>,
    readoutText: Flow<String>,
    isTextToSpeechAvailable: Flow<Boolean>,
) {
    val uiState: Flow<IracingWindowsAutoReadoutIncidentPointDetailUiState> =
        combine(enabledStates, readoutText, isTextToSpeechAvailable) { states, text, available ->
            IracingWindowsAutoReadoutIncidentPointDetailUiState(
                enabled = states.readoutEnabled(IracingWindowsReadoutItemKey.IncidentPoint.DetailEnabled),
                readoutText = text,
                isTextToSpeechAvailable = available,
            )
        }
}
