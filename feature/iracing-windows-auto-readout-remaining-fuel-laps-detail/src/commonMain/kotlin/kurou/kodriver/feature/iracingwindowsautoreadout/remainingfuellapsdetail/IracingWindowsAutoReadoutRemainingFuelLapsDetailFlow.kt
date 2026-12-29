package kurou.kodriver.feature.iracingwindowsautoreadout.remainingfuellapsdetail

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.readoutEnabled

/** UI 状態の合成だけを担う cold Flow。共有・初期値は ViewModel が管理する。 */
internal class IracingWindowsAutoReadoutRemainingFuelLapsDetailFlow(
    remainingFuelLaps: Flow<Int>,
    enabledStates: Flow<Map<ReadoutItemKey, Boolean>>,
    readoutText: Flow<String>,
    emptyReadoutText: Flow<String>,
    isTextToSpeechAvailable: Flow<Boolean>,
) {
    val uiState: Flow<IracingWindowsAutoReadoutRemainingFuelLapsDetailUiState> =
        combine(
            remainingFuelLaps,
            enabledStates,
            readoutText,
            emptyReadoutText,
            isTextToSpeechAvailable,
        ) { laps, states, text, emptyText, available ->
            IracingWindowsAutoReadoutRemainingFuelLapsDetailUiState(
                remainingFuelLaps = laps,
                enabled = states.readoutEnabled(IracingWindowsReadoutItemKey.RemainingFuelLaps.DetailEnabled),
                readoutText = text,
                emptyReadoutText = emptyText,
                isTextToSpeechAvailable = available,
            )
        }
}
