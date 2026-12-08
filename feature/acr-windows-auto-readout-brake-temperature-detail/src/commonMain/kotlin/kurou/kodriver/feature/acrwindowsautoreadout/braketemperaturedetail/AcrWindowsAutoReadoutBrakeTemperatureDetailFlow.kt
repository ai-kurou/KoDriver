package kurou.kodriver.feature.acrwindowsautoreadout.braketemperaturedetail

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.Celsius
import kurou.kodriver.domain.model.ReadoutItemKey

/** UI 状態の合成だけを担う cold Flow。共有・初期値は ViewModel が管理する。 */
internal class AcrWindowsAutoReadoutBrakeTemperatureDetailFlow(
    enabledStates: Flow<Map<ReadoutItemKey, Boolean>>,
    highThresholdCelsius: Flow<Celsius>,
    overheatReadoutText: Flow<String>,
    isTextToSpeechAvailable: Flow<Boolean>,
) {
    val uiState: Flow<AcrWindowsAutoReadoutBrakeTemperatureDetailUiState> =
        combine(
            enabledStates,
            highThresholdCelsius,
            overheatReadoutText,
            isTextToSpeechAvailable,
        ) { states, highThresholdCelsius, text, available ->
            AcrWindowsAutoReadoutBrakeTemperatureDetailUiState(
                overheatWarningEnabled = states.getValue(AcrWindowsReadoutItemKey.BrakeTemperature.OverheatWarning),
                highThresholdCelsius = highThresholdCelsius.value,
                overheatReadoutText = text,
                isTextToSpeechAvailable = available,
            )
        }
}
