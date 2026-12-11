package kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_REMAINING_DISTANCE_METERS_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_STAGE_PROGRESS_DIVISIONS_DEFAULT
import kurou.kodriver.domain.acrwindows.model.formatAcrWindowsRemainingDistanceReadoutText
import kurou.kodriver.domain.acrwindows.model.formatAcrWindowsStageProgressReadoutText
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsRemainingDistanceReadoutTextUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsRemainingDistanceThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsStageProgressDivisionsUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsStageProgressReadoutTextUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsRemainingDistanceReadoutTextUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsRemainingDistanceThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsStageProgressDivisionsUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsStageProgressReadoutTextUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.SaveAutoReadoutEnabledStateUseCase
import kurou.kodriver.domain.launchCapturingErrors
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.model.readoutEnabled
import kurou.kodriver.domain.preview.ReadoutTextPreviewHelper
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import kurou.kodriver.domain.usecase.PlayStartSoundForKeyUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase

internal data class RemainingDistanceUseCases(
    val observeThreshold: ObserveAcrWindowsRemainingDistanceThresholdUseCase,
    val saveThreshold: SaveAcrWindowsRemainingDistanceThresholdUseCase,
    val observeDistanceText: ObserveAcrWindowsRemainingDistanceReadoutTextUseCase,
    val saveDistanceText: SaveAcrWindowsRemainingDistanceReadoutTextUseCase,
    val observeProgressDivisions: ObserveAcrWindowsStageProgressDivisionsUseCase,
    val saveProgressDivisions: SaveAcrWindowsStageProgressDivisionsUseCase,
    val observeProgressText: ObserveAcrWindowsStageProgressReadoutTextUseCase,
    val saveProgressText: SaveAcrWindowsStageProgressReadoutTextUseCase,
    val observeAutoReadoutEnabledStates: ObserveAutoReadoutEnabledStatesUseCase,
    val saveAutoReadoutEnabledState: SaveAutoReadoutEnabledStateUseCase,
)

internal data class RemainingDistancePreviewUseCases(
    val speakText: SpeakTextUseCase,
    val playStartSoundForKey: PlayStartSoundForKeyUseCase,
    val checkTextToSpeechAvailable: CheckTextToSpeechAvailableUseCase,
    val observeSoundVolume: ObserveSoundVolumeUseCase,
)

/**
 * ACR 残り距離アナウンス詳細設定の ViewModel。
 *
 * 詳細ペインの有効/無効と読み上げ距離（メートル）、コースの区切り読み上げの有効/無効と等分数、各読み上げ文言を DataStore に永続化する。
 */
internal class AcrWindowsAutoReadoutRemainingDistanceDetailViewModel(
    private val useCases: RemainingDistanceUseCases,
    previewUseCases: RemainingDistancePreviewUseCases,
) : ViewModel() {
    private val preview =
        ReadoutTextPreviewHelper(
            viewModelScope,
            previewUseCases.checkTextToSpeechAvailable,
            previewUseCases.observeSoundVolume,
            previewUseCases.playStartSoundForKey,
            previewUseCases.speakText,
        )

    val uiState: StateFlow<AcrWindowsAutoReadoutRemainingDistanceDetailUiState> =
        combine(
            combine(
                useCases.observeAutoReadoutEnabledStates(Simulator.AcrWindows.id),
                useCases.observeThreshold(),
                useCases.observeDistanceText(),
            ) { states, threshold, text -> Triple(states, threshold, text) },
            combine(
                useCases.observeProgressDivisions(),
                useCases.observeProgressText(),
                preview.textToSpeechAvailable,
            ) { divisions, text, available -> Triple(divisions, text, available) },
        ) { (states, threshold, distanceText), (divisions, progressText, available) ->
            AcrWindowsAutoReadoutRemainingDistanceDetailUiState(
                enabled = states.readoutEnabled(AcrWindowsReadoutItemKey.RemainingDistance.DetailEnabled),
                thresholdMeters = threshold,
                distanceReadoutText = distanceText,
                progressEnabled =
                    states.readoutEnabled(
                        AcrWindowsReadoutItemKey.RemainingDistance.ProgressDetailEnabled,
                    ),
                progressDivisions = divisions,
                progressReadoutText = progressText,
                isTextToSpeechAvailable = available,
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

    fun onDistanceReadoutTextChanged(text: String) {
        viewModelScope.launchCapturingErrors { useCases.saveDistanceText(text) }
    }

    fun onProgressReadoutTextChanged(text: String) {
        viewModelScope.launchCapturingErrors { useCases.saveProgressText(text) }
    }

    /** ペインを離れるときに試聴を止める。 */
    fun onPreviewStopped() = preview.stop()

    /** 保存反映待ちの旧値を避けるため、画面に表示中の距離を呼び出し側から受け取る。 */
    fun onDistancePreviewClicked(
        text: String,
        meters: Int,
    ) {
        preview.onPreviewClicked(
            formatAcrWindowsRemainingDistanceReadoutText(text, meters),
            AcrWindowsReadoutItemKey.RemainingDistance.Root,
        )
    }

    /** 保存反映待ちの旧値を避けるため、画面に表示中の等分数を呼び出し側から受け取る。最初の区切り（1/等分数）で試聴する。 */
    fun onProgressPreviewClicked(
        text: String,
        divisions: Int,
    ) {
        preview.onPreviewClicked(
            formatAcrWindowsStageProgressReadoutText(text, 1, divisions),
            AcrWindowsReadoutItemKey.RemainingDistance.Root,
        )
    }
}
