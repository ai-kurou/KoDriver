package kurou.kodriver.feature.iracingwindowsautoreadout.enginewarningdetail

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kurou.kodriver.domain.model.ReadoutItemKey

/** 警告文言と UI 状態を合成する cold Flow。共有・初期値は ViewModel が管理する。 */
internal class IracingWindowsAutoReadoutEngineWarningDetailFlow(
    enabledStates: Flow<Map<ReadoutItemKey, Boolean>>,
    warningTextFlows: Map<EngineWarningReadoutItem, Flow<String>>,
    isTextToSpeechAvailable: Flow<Boolean>,
) {
    private val warningTexts: Flow<Map<EngineWarningReadoutItem, String>> =
        combine(warningTextFlows.map { (item, texts) -> texts.map { item to it } }) { it.toMap() }

    val uiState: Flow<IracingWindowsAutoReadoutEngineWarningDetailUiState> =
        combine(enabledStates, warningTexts, isTextToSpeechAvailable) { enabled, texts, isAvailable ->
            IracingWindowsAutoReadoutEngineWarningDetailUiState(
                enabledStates = enabled,
                warningTexts = texts,
                isTextToSpeechAvailable = isAvailable,
            )
        }
}
