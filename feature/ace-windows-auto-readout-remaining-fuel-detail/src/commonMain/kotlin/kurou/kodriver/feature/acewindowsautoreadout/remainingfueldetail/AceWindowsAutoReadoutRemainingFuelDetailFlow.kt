package kurou.kodriver.feature.acewindowsautoreadout.remainingfueldetail

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.readoutEnabled

/** UI 状態の合成だけを担う cold Flow。共有・初期値は ViewModel が管理する。 */
internal class AceWindowsAutoReadoutRemainingFuelDetailFlow(
    thresholdPercent: Flow<Int>,
    enabledStates: Flow<Map<ReadoutItemKey, Boolean>>,
    readoutText: Flow<String>,
    isTextToSpeechAvailable: Flow<Boolean>,
) {
    val uiState: Flow<AceWindowsAutoReadoutRemainingFuelDetailUiState> =
        combine(
            thresholdPercent,
            enabledStates,
            readoutText,
            isTextToSpeechAvailable,
        ) { thresholdPercent, enabledStates, text, available ->
            AceWindowsAutoReadoutRemainingFuelDetailUiState(
                thresholdPercent = thresholdPercent,
                readoutText = text,
                isTextToSpeechAvailable = available,
                enabled = enabledStates.readoutEnabled(AceWindowsReadoutItemKey.RemainingFuel.DetailEnabled),
            )
        }
}
