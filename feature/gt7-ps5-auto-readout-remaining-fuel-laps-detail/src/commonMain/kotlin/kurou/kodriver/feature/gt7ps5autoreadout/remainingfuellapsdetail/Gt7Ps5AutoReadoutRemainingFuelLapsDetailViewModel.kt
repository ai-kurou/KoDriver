package kurou.kodriver.feature.gt7ps5autoreadout.remainingfuellapsdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.SaveAutoReadoutEnabledStateUseCase
import kurou.kodriver.domain.gt7ps5.model.GT7_PS5_REMAINING_FUEL_LAPS_THRESHOLD_DEFAULT
import kurou.kodriver.domain.gt7ps5.model.formatGt7Ps5RemainingFuelLapsReadoutText
import kurou.kodriver.domain.gt7ps5.usecase.ObserveGt7Ps5RemainingFuelLapsEmptyReadoutTextUseCase
import kurou.kodriver.domain.gt7ps5.usecase.ObserveGt7Ps5RemainingFuelLapsReadoutTextUseCase
import kurou.kodriver.domain.gt7ps5.usecase.ObserveGt7Ps5RemainingFuelLapsThresholdUseCase
import kurou.kodriver.domain.gt7ps5.usecase.SaveGt7Ps5RemainingFuelLapsEmptyReadoutTextUseCase
import kurou.kodriver.domain.gt7ps5.usecase.SaveGt7Ps5RemainingFuelLapsReadoutTextUseCase
import kurou.kodriver.domain.gt7ps5.usecase.SaveGt7Ps5RemainingFuelLapsThresholdUseCase
import kurou.kodriver.domain.launchCapturingErrors
import kurou.kodriver.domain.model.Gt7Ps5ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.preview.ReadoutTextPreviewHelper
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import kurou.kodriver.domain.usecase.PlayStartSoundForKeyUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase

internal data class RemainingFuelLapsUseCases(
    val observeRemainingFuelLapsThreshold: ObserveGt7Ps5RemainingFuelLapsThresholdUseCase,
    val saveRemainingFuelLapsThreshold: SaveGt7Ps5RemainingFuelLapsThresholdUseCase,
    val observeAutoReadoutEnabledStates: ObserveAutoReadoutEnabledStatesUseCase,
    val saveAutoReadoutEnabledState: SaveAutoReadoutEnabledStateUseCase,
)

internal data class RemainingFuelLapsReadoutUseCases(
    val observeText: ObserveGt7Ps5RemainingFuelLapsReadoutTextUseCase,
    val saveText: SaveGt7Ps5RemainingFuelLapsReadoutTextUseCase,
    val observeEmptyText: ObserveGt7Ps5RemainingFuelLapsEmptyReadoutTextUseCase,
    val saveEmptyText: SaveGt7Ps5RemainingFuelLapsEmptyReadoutTextUseCase,
    val speakText: SpeakTextUseCase,
    val playStartSoundForKey: PlayStartSoundForKeyUseCase,
    val checkTextToSpeechAvailable: CheckTextToSpeechAvailableUseCase,
    val observeSoundVolume: ObserveSoundVolumeUseCase,
)

internal class Gt7Ps5AutoReadoutRemainingFuelLapsDetailViewModel(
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

    val uiState: StateFlow<Gt7Ps5AutoReadoutRemainingFuelLapsDetailUiState> =
        Gt7Ps5AutoReadoutRemainingFuelLapsDetailFlow(
            remainingFuelLapsUseCases.observeRemainingFuelLapsThreshold(),
            remainingFuelLapsUseCases.observeAutoReadoutEnabledStates(Simulator.Gt7Ps5.id),
            readout.observeText(),
            readout.observeEmptyText(),
            preview.textToSpeechAvailable,
        ).uiState.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            Gt7Ps5AutoReadoutRemainingFuelLapsDetailUiState(),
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
        val formattedText = formatGt7Ps5RemainingFuelLapsReadoutText(text, remainingFuelLaps)
        previewText(formattedText)
    }

    fun onEmptyReadoutTextChanged(text: String) {
        viewModelScope.launchCapturingErrors { readout.saveEmptyText(text) }
    }

    fun onEmptyReadoutTextPreviewClicked(text: String) {
        previewText(text)
    }

    private fun previewText(text: String) {
        preview.onPreviewClicked(text, Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root)
    }

    fun onRemainingFuelLapsChanged(laps: Int) {
        viewModelScope.launchCapturingErrors { remainingFuelLapsUseCases.saveRemainingFuelLapsThreshold(laps) }
    }

    fun onResetRemainingFuelLaps() {
        viewModelScope.launchCapturingErrors {
            remainingFuelLapsUseCases.saveRemainingFuelLapsThreshold(
                GT7_PS5_REMAINING_FUEL_LAPS_THRESHOLD_DEFAULT,
            )
        }
    }

    fun onEnabledChanged(enabled: Boolean) {
        viewModelScope.launchCapturingErrors {
            remainingFuelLapsUseCases.saveAutoReadoutEnabledState(
                Simulator.Gt7Ps5.id,
                Gt7Ps5ReadoutItemKey.RemainingFuelLaps.DetailEnabled,
                enabled,
            )
        }
    }
}
