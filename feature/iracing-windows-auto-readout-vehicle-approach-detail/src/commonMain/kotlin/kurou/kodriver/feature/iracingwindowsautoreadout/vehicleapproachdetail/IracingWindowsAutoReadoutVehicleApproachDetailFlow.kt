package kurou.kodriver.feature.iracingwindowsautoreadout.vehicleapproachdetail

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey

/** UI 状態の合成だけを担う cold Flow。共有・初期値は ViewModel が管理する。 */
internal class IracingWindowsAutoReadoutVehicleApproachDetailFlow(
    enabledStates: Flow<Map<ReadoutItemKey, Boolean>>,
    sustainedDurationSeconds: Flow<Int>,
    textFlows: Map<VehicleApproachReadoutItem, Flow<String>>,
    isTextToSpeechAvailable: Flow<Boolean>,
    skipFirstLap: Flow<Boolean>,
) {
    private val texts: Flow<Map<VehicleApproachReadoutItem, String>> =
        combine(textFlows.map { (item, flow) -> flow.map { item to it } }) { it.toMap() }

    val uiState: Flow<IracingWindowsAutoReadoutVehicleApproachDetailUiState> =
        combine(
            enabledStates,
            sustainedDurationSeconds,
            texts,
            isTextToSpeechAvailable,
            skipFirstLap,
        ) { enabled, duration, texts, available, skip ->
            IracingWindowsAutoReadoutVehicleApproachDetailUiState(
                startReadoutEnabled = enabled.getValue(IracingWindowsReadoutItemKey.VehicleApproach.StartReadout),
                sustainedReadoutEnabled = enabled.getValue(IracingWindowsReadoutItemKey.VehicleApproach.Sustained),
                sustainedDurationSeconds = duration,
                texts = texts,
                isTextToSpeechAvailable = available,
                skipFirstLap = skip,
            )
        }
}
