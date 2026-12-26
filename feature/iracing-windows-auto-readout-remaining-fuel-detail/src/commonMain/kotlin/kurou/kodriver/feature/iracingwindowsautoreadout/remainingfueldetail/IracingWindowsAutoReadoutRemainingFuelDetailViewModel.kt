package kurou.kodriver.feature.iracingwindowsautoreadout.remainingfueldetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.SaveAutoReadoutEnabledStateUseCase
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_REMAINING_FUEL_THRESHOLD_PERCENTAGE_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.formatIracingWindowsRemainingFuelReadoutText
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsRemainingFuelReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsRemainingFuelThresholdPercentageUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsRemainingFuelReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsRemainingFuelThresholdPercentageUseCase
import kurou.kodriver.domain.launchCapturingErrors
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.preview.ReadoutTextPreviewHelper
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import kurou.kodriver.domain.usecase.PlayStartSoundForKeyUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase

internal data class RemainingFuelUseCases(
    val observeThresholdPercentage: ObserveIracingWindowsRemainingFuelThresholdPercentageUseCase,
    val saveThresholdPercentage: SaveIracingWindowsRemainingFuelThresholdPercentageUseCase,
    val observeAutoReadoutEnabledStates: ObserveAutoReadoutEnabledStatesUseCase,
    val saveAutoReadoutEnabledState: SaveAutoReadoutEnabledStateUseCase,
)

internal data class RemainingFuelReadoutUseCases(
    val observeText: ObserveIracingWindowsRemainingFuelReadoutTextUseCase,
    val saveText: SaveIracingWindowsRemainingFuelReadoutTextUseCase,
    val speakText: SpeakTextUseCase,
    val playStartSoundForKey: PlayStartSoundForKeyUseCase,
    val checkTextToSpeechAvailable: CheckTextToSpeechAvailableUseCase,
    val observeSoundVolume: ObserveSoundVolumeUseCase,
)

internal class IracingWindowsAutoReadoutRemainingFuelDetailViewModel(
    private val remainingFuelUseCases: RemainingFuelUseCases,
    private val readout: RemainingFuelReadoutUseCases,
) : ViewModel() {
    private val preview =
        ReadoutTextPreviewHelper(
            viewModelScope,
            readout.checkTextToSpeechAvailable,
            readout.observeSoundVolume,
            readout.playStartSoundForKey,
            readout.speakText,
        )

    val uiState: StateFlow<IracingWindowsAutoReadoutRemainingFuelDetailUiState> =
        IracingWindowsAutoReadoutRemainingFuelDetailFlow(
            thresholdPercentage = remainingFuelUseCases.observeThresholdPercentage(),
            enabledStates = remainingFuelUseCases.observeAutoReadoutEnabledStates(Simulator.IracingWindows.id),
            readoutText = readout.observeText(),
            isTextToSpeechAvailable = preview.textToSpeechAvailable,
        ).uiState.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            IracingWindowsAutoReadoutRemainingFuelDetailUiState(),
        )

    /** ペインを離れるときに試聴を止める。 */
    fun onPreviewStopped() = preview.stop()

    fun onReadoutTextChanged(text: String) {
        viewModelScope.launchCapturingErrors { readout.saveText(text) }
    }

    /** 保存反映待ちの旧値を避けるため、画面に表示中の残量閾値を呼び出し側から受け取る。 */
    fun onReadoutTextPreviewClicked(
        text: String,
        percent: Int,
    ) {
        val resolvedText = formatIracingWindowsRemainingFuelReadoutText(text, percent)
        preview.onPreviewClicked(resolvedText, IracingWindowsReadoutItemKey.RemainingFuel.Root)
    }

    fun onThresholdChanged(percentage: Int) {
        viewModelScope.launchCapturingErrors { remainingFuelUseCases.saveThresholdPercentage(percentage) }
    }

    fun onThresholdReset() {
        onThresholdChanged(IRACING_WINDOWS_REMAINING_FUEL_THRESHOLD_PERCENTAGE_DEFAULT)
    }

    fun onEnabledChanged(enabled: Boolean) {
        viewModelScope.launchCapturingErrors {
            remainingFuelUseCases.saveAutoReadoutEnabledState(
                Simulator.IracingWindows.id,
                IracingWindowsReadoutItemKey.RemainingFuel.DetailEnabled,
                enabled,
            )
        }
    }
}
