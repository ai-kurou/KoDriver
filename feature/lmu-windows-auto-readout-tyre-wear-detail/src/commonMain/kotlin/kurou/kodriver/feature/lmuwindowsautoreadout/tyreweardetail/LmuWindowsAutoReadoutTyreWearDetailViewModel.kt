package kurou.kodriver.feature.lmuwindowsautoreadout.tyreweardetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.SaveAutoReadoutEnabledStateUseCase
import kurou.kodriver.domain.engine.LmuWindowsTyreWearWarning
import kurou.kodriver.domain.launchCapturingErrors
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_TYRE_WEAR_THRESHOLD_PERCENTAGE_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.formatLmuWindowsTyreWearWarningReadoutText
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsTyreWearReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsTyreWearThresholdPercentageUseCase
import kurou.kodriver.domain.lmuwindows.usecase.SaveLmuWindowsTyreWearReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.SaveLmuWindowsTyreWearThresholdPercentageUseCase
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.preview.ReadoutSpeechEventPreviewHelper
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import kurou.kodriver.domain.usecase.PlaySpeechEventUseCase
import kurou.kodriver.domain.usecase.StopSpeechUseCase

/** 試聴で `{wheel}` に置き換える輪。 */
private val PREVIEW_WHEEL = WheelIndex.FRONT_LEFT

internal data class TyreWearUseCases(
    val observeThresholdPercentage: ObserveLmuWindowsTyreWearThresholdPercentageUseCase,
    val saveThresholdPercentage: SaveLmuWindowsTyreWearThresholdPercentageUseCase,
    val observeAutoReadoutEnabledStates: ObserveAutoReadoutEnabledStatesUseCase,
    val saveAutoReadoutEnabledState: SaveAutoReadoutEnabledStateUseCase,
    val observeText: ObserveLmuWindowsTyreWearReadoutTextUseCase,
    val saveText: SaveLmuWindowsTyreWearReadoutTextUseCase,
)

internal data class TyreWearReadoutUseCases(
    val playSpeechEvent: PlaySpeechEventUseCase,
    val stopSpeech: StopSpeechUseCase,
    val checkTextToSpeechAvailable: CheckTextToSpeechAvailableUseCase,
    val observeSoundVolume: ObserveSoundVolumeUseCase,
)

internal class LmuWindowsAutoReadoutTyreWearDetailViewModel(
    private val tyreWearUseCases: TyreWearUseCases,
    readout: TyreWearReadoutUseCases,
) : ViewModel() {
    private val previewHelper =
        ReadoutSpeechEventPreviewHelper(
            viewModelScope,
            readout.checkTextToSpeechAvailable,
            readout.observeSoundVolume,
            readout.playSpeechEvent,
            readout.stopSpeech,
        )

    /** 詳細ペインを離れると試聴を止める。 */
    fun onPreviewStopped() = previewHelper.stop()

    val uiState: StateFlow<LmuWindowsAutoReadoutTyreWearDetailUiState> =
        LmuWindowsAutoReadoutTyreWearDetailFlow(
            thresholdPercentages = tyreWearUseCases.observeThresholdPercentage(),
            enabledStates = tyreWearUseCases.observeAutoReadoutEnabledStates(Simulator.LmuWindows.id),
            readoutTexts = tyreWearUseCases.observeText(),
            isTextToSpeechAvailable = previewHelper.textToSpeechAvailable,
        ).uiState.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            LmuWindowsAutoReadoutTyreWearDetailUiState(),
        )

    fun onReadoutTextChanged(text: String) {
        viewModelScope.launchCapturingErrors { tyreWearUseCases.saveText(text) }
    }

    /** 現在の閾値と代表の輪名に置換し、空白文言・TTS利用不可・音量ゼロでは再生しない。 */
    fun onReadoutTextPreviewClicked(text: String) {
        val percentage = uiState.value.thresholdPercentage
        val formattedText = formatLmuWindowsTyreWearWarningReadoutText(text, PREVIEW_WHEEL, percentage)
        viewModelScope.launchCapturingErrors {
            previewHelper.preview(
                formattedText,
                LmuWindowsTyreWearWarning(
                    percentage = percentage,
                    wheel = PREVIEW_WHEEL,
                    resolvedText = formattedText,
                ),
            )
        }
    }

    fun onThresholdChanged(percentage: Int) {
        viewModelScope.launchCapturingErrors { tyreWearUseCases.saveThresholdPercentage(percentage) }
    }

    fun onThresholdReset() {
        viewModelScope.launchCapturingErrors {
            tyreWearUseCases.saveThresholdPercentage(
                LMU_WINDOWS_TYRE_WEAR_THRESHOLD_PERCENTAGE_DEFAULT,
            )
        }
    }

    fun onEnabledChanged(enabled: Boolean) {
        viewModelScope.launchCapturingErrors {
            tyreWearUseCases.saveAutoReadoutEnabledState(
                Simulator.LmuWindows.id,
                LmuWindowsReadoutItemKey.TyreWear.WarningReadout,
                enabled,
            )
        }
    }
}
