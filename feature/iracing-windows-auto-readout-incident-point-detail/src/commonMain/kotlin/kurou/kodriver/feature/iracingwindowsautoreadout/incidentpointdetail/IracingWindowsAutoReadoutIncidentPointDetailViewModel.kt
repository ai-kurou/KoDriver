package kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.SaveAutoReadoutEnabledStateUseCase
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsIncidentPointTarget
import kurou.kodriver.domain.iracingwindows.model.formatIracingWindowsIncidentPointReadoutText
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsIncidentPointReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsIncidentPointTargetUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsIncidentPointReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsIncidentPointTargetUseCase
import kurou.kodriver.domain.launchCapturingErrors
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.preview.ReadoutTextPreviewHelper
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import kurou.kodriver.domain.usecase.PlayStartSoundForKeyUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase

/**
 * iRacing インシデントポイントアナウンス詳細設定の ViewModel。
 *
 * インシデントポイント加算の有効/無効・読み上げる対象・文言はいずれも DataStore に永続化される。
 */
internal data class IncidentPointUseCases(
    val observeEnabledStates: ObserveAutoReadoutEnabledStatesUseCase,
    val saveEnabledState: SaveAutoReadoutEnabledStateUseCase,
    val observeTarget: ObserveIracingWindowsIncidentPointTargetUseCase,
    val saveTarget: SaveIracingWindowsIncidentPointTargetUseCase,
)

internal data class IncidentPointReadoutUseCases(
    val observeText: ObserveIracingWindowsIncidentPointReadoutTextUseCase,
    val saveText: SaveIracingWindowsIncidentPointReadoutTextUseCase,
    val speakText: SpeakTextUseCase,
    val playStartSoundForKey: PlayStartSoundForKeyUseCase,
    val checkTextToSpeechAvailable: CheckTextToSpeechAvailableUseCase,
    val observeSoundVolume: ObserveSoundVolumeUseCase,
)

internal class IracingWindowsAutoReadoutIncidentPointDetailViewModel(
    private val incidentPointUseCases: IncidentPointUseCases,
    private val readout: IncidentPointReadoutUseCases,
) : ViewModel() {
    private val preview =
        ReadoutTextPreviewHelper(
            viewModelScope,
            readout.checkTextToSpeechAvailable,
            readout.observeSoundVolume,
            readout.playStartSoundForKey,
            readout.speakText,
        )

    val uiState: StateFlow<IracingWindowsAutoReadoutIncidentPointDetailUiState> =
        IracingWindowsAutoReadoutIncidentPointDetailFlow(
            incidentPointUseCases.observeEnabledStates(Simulator.IracingWindows.id),
            readout.observeText(),
            preview.textToSpeechAvailable,
            incidentPointUseCases.observeTarget(),
        ).uiState.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            IracingWindowsAutoReadoutIncidentPointDetailUiState(),
        )

    /** ペインを離れるときに試聴を止める。 */
    fun onPreviewStopped() = preview.stop()

    fun onEnabledChanged(enabled: Boolean) {
        viewModelScope.launchCapturingErrors {
            incidentPointUseCases.saveEnabledState(
                Simulator.IracingWindows.id,
                IracingWindowsReadoutItemKey.IncidentPoint.DetailEnabled,
                enabled,
            )
        }
    }

    fun onTargetSelected(target: IracingWindowsIncidentPointTarget) {
        viewModelScope.launchCapturingErrors { incidentPointUseCases.saveTarget(target) }
    }

    fun onReadoutTextChanged(text: String) {
        viewModelScope.launchCapturingErrors { readout.saveText(text) }
    }

    /** サンプル値に置換し、空白文言・TTS利用不可・音量ゼロでは再生しない。 */
    fun onReadoutTextPreviewClicked(text: String) {
        val formattedText = formatIracingWindowsIncidentPointReadoutText(text, 4)
        previewText(formattedText)
    }

    private fun previewText(text: String) {
        preview.onPreviewClicked(text, IracingWindowsReadoutItemKey.IncidentPoint.Root)
    }
}
