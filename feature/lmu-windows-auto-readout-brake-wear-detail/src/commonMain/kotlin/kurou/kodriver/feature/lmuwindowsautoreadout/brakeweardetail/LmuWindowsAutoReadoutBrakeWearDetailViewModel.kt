package kurou.kodriver.feature.lmuwindowsautoreadout.brakeweardetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.SaveAutoReadoutEnabledStateUseCase
import kurou.kodriver.domain.engine.LmuWindowsBrakeWearLow
import kurou.kodriver.domain.launchCapturingErrors
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVehicleClassData
import kurou.kodriver.domain.lmuwindows.model.formatLmuWindowsBrakeWearWarningReadoutText
import kurou.kodriver.domain.lmuwindows.model.lmuWindowsVehicleClassBrakeWearLowThresholdPercentDefault
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsBrakeWearReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVehicleClassBrakeWearLowThresholdUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVehicleClassBrakeWearSelectionUseCase
import kurou.kodriver.domain.lmuwindows.usecase.SaveLmuWindowsBrakeWearReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.SaveLmuWindowsVehicleClassBrakeWearLowThresholdUseCase
import kurou.kodriver.domain.lmuwindows.usecase.SaveLmuWindowsVehicleClassBrakeWearSelectionUseCase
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

internal data class BrakeWearUseCases(
    val observeVehicleClassLowThreshold: ObserveLmuWindowsVehicleClassBrakeWearLowThresholdUseCase,
    val observeVehicleClassSelection: ObserveLmuWindowsVehicleClassBrakeWearSelectionUseCase,
    val saveVehicleClassLowThreshold: SaveLmuWindowsVehicleClassBrakeWearLowThresholdUseCase,
    val saveVehicleClassSelection: SaveLmuWindowsVehicleClassBrakeWearSelectionUseCase,
    val observeText: ObserveLmuWindowsBrakeWearReadoutTextUseCase,
    val saveText: SaveLmuWindowsBrakeWearReadoutTextUseCase,
)

internal data class BrakeWearReadoutUseCases(
    val playSpeechEvent: PlaySpeechEventUseCase,
    val stopSpeech: StopSpeechUseCase,
    val checkTextToSpeechAvailable: CheckTextToSpeechAvailableUseCase,
    val observeSoundVolume: ObserveSoundVolumeUseCase,
)

internal class LmuWindowsAutoReadoutBrakeWearDetailViewModel(
    private val brakeWearUseCases: BrakeWearUseCases,
    observeAutoReadoutEnabledStates: ObserveAutoReadoutEnabledStatesUseCase,
    private val saveAutoReadoutEnabledState: SaveAutoReadoutEnabledStateUseCase,
    readout: BrakeWearReadoutUseCases,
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

    private val settingsState =
        LmuWindowsAutoReadoutBrakeWearDetailFlow(
            vehicleClassLowThreshold = brakeWearUseCases.observeVehicleClassLowThreshold(),
            vehicleClassSelection = brakeWearUseCases.observeVehicleClassSelection(),
            enabledStates = observeAutoReadoutEnabledStates(Simulator.LmuWindows.id),
            readoutText = brakeWearUseCases.observeText(),
            isTextToSpeechAvailable = previewHelper.textToSpeechAvailable,
        ).uiState

    val uiState: StateFlow<LmuWindowsAutoReadoutBrakeWearDetailUiState> =
        settingsState.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            LmuWindowsAutoReadoutBrakeWearDetailUiState(),
        )

    fun onReadoutTextChanged(text: String) {
        viewModelScope.launchCapturingErrors { brakeWearUseCases.saveText(text) }
    }

    /** 現在の閾値と代表の輪名に置換し、空白文言・TTS利用不可・音量ゼロでは再生しない。 */
    fun onReadoutTextPreviewClicked(text: String) {
        val state = uiState.value
        val percent =
            state.vehicleClassLowThresholdPercent[state.selectedVehicleClass]
                ?: lmuWindowsVehicleClassBrakeWearLowThresholdPercentDefault(state.selectedVehicleClass)
        val formattedText = formatLmuWindowsBrakeWearWarningReadoutText(text, PREVIEW_WHEEL, percent)
        viewModelScope.launchCapturingErrors {
            previewHelper.preview(
                formattedText,
                LmuWindowsBrakeWearLow(
                    percent = percent,
                    wheel = PREVIEW_WHEEL,
                    resolvedText = formattedText,
                ),
            )
        }
    }

    fun onVehicleClassSelected(vehicleClass: LmuWindowsVehicleClassData) {
        viewModelScope.launchCapturingErrors { brakeWearUseCases.saveVehicleClassSelection(vehicleClass) }
    }

    fun onVehicleClassLowThresholdChanged(
        vehicleClass: LmuWindowsVehicleClassData,
        percent: Int,
    ) {
        viewModelScope.launchCapturingErrors {
            brakeWearUseCases.saveVehicleClassLowThreshold(vehicleClass, percent)
        }
    }

    fun onVehicleClassLowThresholdReset(vehicleClass: LmuWindowsVehicleClassData) {
        viewModelScope.launchCapturingErrors {
            brakeWearUseCases.saveVehicleClassLowThreshold(
                vehicleClass,
                lmuWindowsVehicleClassBrakeWearLowThresholdPercentDefault(vehicleClass),
            )
        }
    }

    fun onEnabledChanged(enabled: Boolean) {
        viewModelScope.launchCapturingErrors {
            saveAutoReadoutEnabledState(
                Simulator.LmuWindows.id,
                LmuWindowsReadoutItemKey.BrakeWear.WarningReadout,
                enabled,
            )
        }
    }
}
