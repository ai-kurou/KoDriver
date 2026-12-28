package kurou.kodriver.feature.lmuwindowsautoreadout.remainingvirtualenergydetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.SaveAutoReadoutEnabledStateUseCase
import kurou.kodriver.domain.launchCapturingErrors
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_REMAINING_VIRTUAL_ENERGY_THRESHOLD_PERCENT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.formatLmuWindowsRemainingVirtualEnergyReadoutText
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsRemainingVirtualEnergyReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsRemainingVirtualEnergyThresholdPercentUseCase
import kurou.kodriver.domain.lmuwindows.usecase.SaveLmuWindowsRemainingVirtualEnergyReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.SaveLmuWindowsRemainingVirtualEnergyThresholdPercentUseCase
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.preview.ReadoutTextPreviewHelper
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import kurou.kodriver.domain.usecase.PlayStartSoundForKeyUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase

internal data class RemainingVirtualEnergyUseCases(
    val observeThresholdPercent: ObserveLmuWindowsRemainingVirtualEnergyThresholdPercentUseCase,
    val saveThresholdPercent: SaveLmuWindowsRemainingVirtualEnergyThresholdPercentUseCase,
    val observeAutoReadoutEnabledStates: ObserveAutoReadoutEnabledStatesUseCase,
    val saveAutoReadoutEnabledState: SaveAutoReadoutEnabledStateUseCase,
)

internal data class RemainingVirtualEnergyReadoutUseCases(
    val observeText: ObserveLmuWindowsRemainingVirtualEnergyReadoutTextUseCase,
    val saveText: SaveLmuWindowsRemainingVirtualEnergyReadoutTextUseCase,
    val speakText: SpeakTextUseCase,
    val playStartSoundForKey: PlayStartSoundForKeyUseCase,
    val checkTextToSpeechAvailable: CheckTextToSpeechAvailableUseCase,
    val observeSoundVolume: ObserveSoundVolumeUseCase,
)

internal class LmuWindowsAutoReadoutRemainingVirtualEnergyDetailViewModel(
    private val remainingVirtualEnergyUseCases: RemainingVirtualEnergyUseCases,
    private val readout: RemainingVirtualEnergyReadoutUseCases,
) : ViewModel() {
    private val preview =
        ReadoutTextPreviewHelper(
            viewModelScope,
            readout.checkTextToSpeechAvailable,
            readout.observeSoundVolume,
            readout.playStartSoundForKey,
            readout.speakText,
        )

    val uiState: StateFlow<LmuWindowsAutoReadoutRemainingVirtualEnergyDetailUiState> =
        LmuWindowsAutoReadoutRemainingVirtualEnergyDetailFlow(
            thresholdPercents = remainingVirtualEnergyUseCases.observeThresholdPercent(),
            enabledStates = remainingVirtualEnergyUseCases.observeAutoReadoutEnabledStates(Simulator.LmuWindows.id),
            readoutTexts = readout.observeText(),
            isTextToSpeechAvailable = preview.textToSpeechAvailable,
        ).uiState.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            LmuWindowsAutoReadoutRemainingVirtualEnergyDetailUiState(),
        )

    /** ペインを離れるときに試聴を止める。 */
    fun onPreviewStopped() = preview.stop()

    fun onReadoutTextChanged(text: String) {
        viewModelScope.launchCapturingErrors { readout.saveText(text) }
    }

    /** 現在の閾値に置換し、空白文言・TTS利用不可・音量ゼロでは再生しない。 */
    fun onReadoutTextPreviewClicked(text: String) {
        val formattedText = formatLmuWindowsRemainingVirtualEnergyReadoutText(text, uiState.value.thresholdPercent)
        preview.onPreviewClicked(formattedText, LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root)
    }

    fun onThresholdChanged(percent: Int) {
        viewModelScope.launchCapturingErrors { remainingVirtualEnergyUseCases.saveThresholdPercent(percent) }
    }

    fun onThresholdReset() {
        viewModelScope.launchCapturingErrors {
            remainingVirtualEnergyUseCases.saveThresholdPercent(
                LMU_WINDOWS_REMAINING_VIRTUAL_ENERGY_THRESHOLD_PERCENT_DEFAULT,
            )
        }
    }

    fun onEnabledChanged(enabled: Boolean) {
        viewModelScope.launchCapturingErrors {
            remainingVirtualEnergyUseCases.saveAutoReadoutEnabledState(
                Simulator.LmuWindows.id,
                LmuWindowsReadoutItemKey.RemainingVirtualEnergy.WarningReadout,
                enabled,
            )
        }
    }
}
