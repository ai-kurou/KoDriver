package kurou.kodriver.feature.iracingwindowsautoreadout.remainingfuellapsdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.SaveAutoReadoutEnabledStateUseCase
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_REMAINING_FUEL_LAPS_THRESHOLD_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.formatIracingWindowsRemainingFuelLapsReadoutText
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsRemainingFuelLapsEmptyReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsRemainingFuelLapsReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsRemainingFuelLapsThresholdLapsUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsRemainingFuelLapsEmptyReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsRemainingFuelLapsReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsRemainingFuelLapsThresholdLapsUseCase
import kurou.kodriver.domain.launchCapturingErrors
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.preview.ReadoutTextPreviewHelper
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import kurou.kodriver.domain.usecase.PlayStartSoundForKeyUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase

internal data class RemainingFuelLapsUseCases(
    val observeThreshold: ObserveIracingWindowsRemainingFuelLapsThresholdLapsUseCase,
    val saveThreshold: SaveIracingWindowsRemainingFuelLapsThresholdLapsUseCase,
    val observeAutoReadoutEnabledStates: ObserveAutoReadoutEnabledStatesUseCase,
    val saveAutoReadoutEnabledState: SaveAutoReadoutEnabledStateUseCase,
)

internal data class RemainingFuelLapsReadoutUseCases(
    val observeText: ObserveIracingWindowsRemainingFuelLapsReadoutTextUseCase,
    val saveText: SaveIracingWindowsRemainingFuelLapsReadoutTextUseCase,
    val observeEmptyText: ObserveIracingWindowsRemainingFuelLapsEmptyReadoutTextUseCase,
    val saveEmptyText: SaveIracingWindowsRemainingFuelLapsEmptyReadoutTextUseCase,
    val speakText: SpeakTextUseCase,
    val playStartSoundForKey: PlayStartSoundForKeyUseCase,
    val checkTextToSpeechAvailable: CheckTextToSpeechAvailableUseCase,
    val observeSoundVolume: ObserveSoundVolumeUseCase,
)

internal class IracingWindowsAutoReadoutRemainingFuelLapsDetailViewModel(
    private val remainingFuelLapsUseCases: RemainingFuelLapsUseCases,
    private val readout: RemainingFuelLapsReadoutUseCases,
) : ViewModel() {
    private val preview =
        ReadoutTextPreviewHelper(
            viewModelScope,
            readout.checkTextToSpeechAvailable,
            readout.observeSoundVolume,
            readout.playStartSoundForKey,
            readout.speakText,
        )

    val uiState: StateFlow<IracingWindowsAutoReadoutRemainingFuelLapsDetailUiState> =
        IracingWindowsAutoReadoutRemainingFuelLapsDetailFlow(
            remainingFuelLapsUseCases.observeThreshold(),
            remainingFuelLapsUseCases.observeAutoReadoutEnabledStates(Simulator.IracingWindows.id),
            readout.observeText(),
            readout.observeEmptyText(),
            preview.textToSpeechAvailable,
        ).uiState.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            IracingWindowsAutoReadoutRemainingFuelLapsDetailUiState(),
        )

    /** ペインを離れるときに試聴を止める。 */
    fun onPreviewStopped() = preview.stop()

    fun onReadoutTextChanged(text: String) {
        viewModelScope.launchCapturingErrors { readout.saveText(text) }
    }

    /** 画面に表示中の閾値に置換し、空白文言・TTS利用不可・音量ゼロでは再生しない。 */
    fun onReadoutTextPreviewClicked(
        text: String,
        remainingFuelLaps: Int,
    ) {
        val formattedText = formatIracingWindowsRemainingFuelLapsReadoutText(text, remainingFuelLaps)
        previewText(formattedText)
    }

    fun onEmptyReadoutTextChanged(text: String) {
        viewModelScope.launchCapturingErrors { readout.saveEmptyText(text) }
    }

    fun onEmptyReadoutTextPreviewClicked(text: String) {
        previewText(text)
    }

    private fun previewText(text: String) {
        preview.onPreviewClicked(text, IracingWindowsReadoutItemKey.RemainingFuelLaps.Root)
    }

    fun onRemainingFuelLapsChanged(laps: Int) {
        viewModelScope.launchCapturingErrors { remainingFuelLapsUseCases.saveThreshold(laps) }
    }

    fun onResetRemainingFuelLaps() {
        onRemainingFuelLapsChanged(IRACING_WINDOWS_REMAINING_FUEL_LAPS_THRESHOLD_DEFAULT)
    }

    fun onEnabledChanged(enabled: Boolean) {
        viewModelScope.launchCapturingErrors {
            remainingFuelLapsUseCases.saveAutoReadoutEnabledState(
                Simulator.IracingWindows.id,
                IracingWindowsReadoutItemKey.RemainingFuelLaps.DetailEnabled,
                enabled,
            )
        }
    }
}
