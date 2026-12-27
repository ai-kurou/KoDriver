package kurou.kodriver.feature.iracingwindowsautoreadout.remainingfueldetail

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.readoutEnabled

/** UI 状態の合成だけを担う cold Flow。共有・初期値は ViewModel が管理する。 */
internal class IracingWindowsAutoReadoutRemainingFuelDetailFlow(
    thresholdPercentage: Flow<Int>,
    enabledStates: Flow<Map<ReadoutItemKey, Boolean>>,
    readoutText: Flow<String>,
    isTextToSpeechAvailable: Flow<Boolean>,
) {
    val uiState: Flow<IracingWindowsAutoReadoutRemainingFuelDetailUiState> =
        combine(
            thresholdPercentage,
            enabledStates,
            readoutText,
            isTextToSpeechAvailable,
        ) { thresholdPercentage, enabledStates, text, available ->
            IracingWindowsAutoReadoutRemainingFuelDetailUiState(
                thresholdPercentage = thresholdPercentage,
                readoutText = text,
                isTextToSpeechAvailable = available,
                enabled = enabledStates.readoutEnabled(IracingWindowsReadoutItemKey.RemainingFuel.DetailEnabled),
            )
        }
}
