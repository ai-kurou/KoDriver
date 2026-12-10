package kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_REMAINING_DISTANCE_METERS_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_STAGE_PROGRESS_DIVISIONS_DEFAULT
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsRemainingDistanceThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsStageProgressDivisionsUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsRemainingDistanceThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsStageProgressDivisionsUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.SaveAutoReadoutEnabledStateUseCase
import kurou.kodriver.domain.launchCapturingErrors
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.model.readoutEnabled

internal data class RemainingDistanceUseCases(
    val observeThreshold: ObserveAcrWindowsRemainingDistanceThresholdUseCase,
    val saveThreshold: SaveAcrWindowsRemainingDistanceThresholdUseCase,
    val observeProgressDivisions: ObserveAcrWindowsStageProgressDivisionsUseCase,
    val saveProgressDivisions: SaveAcrWindowsStageProgressDivisionsUseCase,
    val observeAutoReadoutEnabledStates: ObserveAutoReadoutEnabledStatesUseCase,
    val saveAutoReadoutEnabledState: SaveAutoReadoutEnabledStateUseCase,
)

/**
 * ACR 残り距離アナウンス詳細設定の ViewModel。
 *
 * 詳細ペインの有効/無効と読み上げ距離（メートル）、コースの区切り読み上げの有効/無効と等分数を DataStore に永続化する。
 */
internal class AcrWindowsAutoReadoutRemainingDistanceDetailViewModel(
    private val useCases: RemainingDistanceUseCases,
) : ViewModel() {
    val uiState: StateFlow<AcrWindowsAutoReadoutRemainingDistanceDetailUiState> =
        combine(
            useCases.observeAutoReadoutEnabledStates(Simulator.AcrWindows.id),
            useCases.observeThreshold(),
            useCases.observeProgressDivisions(),
        ) { states, threshold, divisions ->
            AcrWindowsAutoReadoutRemainingDistanceDetailUiState(
                enabled = states.readoutEnabled(AcrWindowsReadoutItemKey.RemainingDistance.DetailEnabled),
                thresholdMeters = threshold,
                progressEnabled =
                    states.readoutEnabled(
                        AcrWindowsReadoutItemKey.RemainingDistance.ProgressDetailEnabled,
                    ),
                progressDivisions = divisions,
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            AcrWindowsAutoReadoutRemainingDistanceDetailUiState(),
        )

    fun onEnabledChanged(enabled: Boolean) {
        saveEnabledState(AcrWindowsReadoutItemKey.RemainingDistance.DetailEnabled, enabled)
    }

    fun onProgressEnabledChanged(enabled: Boolean) {
        saveEnabledState(AcrWindowsReadoutItemKey.RemainingDistance.ProgressDetailEnabled, enabled)
    }

    private fun saveEnabledState(
        key: ReadoutItemKey,
        enabled: Boolean,
    ) {
        viewModelScope.launchCapturingErrors {
            useCases.saveAutoReadoutEnabledState(Simulator.AcrWindows.id, key, enabled)
        }
    }

    fun onProgressDivisionsChanged(divisions: Int) {
        viewModelScope.launchCapturingErrors { useCases.saveProgressDivisions(divisions) }
    }

    fun onProgressDivisionsReset() {
        onProgressDivisionsChanged(ACR_WINDOWS_STAGE_PROGRESS_DIVISIONS_DEFAULT)
    }

    fun onThresholdChanged(meters: Int) {
        viewModelScope.launchCapturingErrors { useCases.saveThreshold(meters) }
    }

    fun onThresholdReset() {
        onThresholdChanged(ACR_WINDOWS_REMAINING_DISTANCE_METERS_DEFAULT)
    }
}
