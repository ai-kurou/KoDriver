package kurou.kodriver.feature.acrwindowsautoreadout.braketemperaturedetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_BRAKE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_DEFAULT
import kurou.kodriver.domain.acrwindows.model.formatAcrWindowsBrakeOverheatReadoutText
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsBrakeTemperatureEnabledStatesUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsBrakeTemperatureHighThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsBrakeTemperatureOverheatReadoutTextUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsBrakeTemperatureEnabledStateUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsBrakeTemperatureHighThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsBrakeTemperatureOverheatReadoutTextUseCase
import kurou.kodriver.domain.launchCapturingErrors
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.Celsius
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.preview.ReadoutTextPreviewHelper
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import kurou.kodriver.domain.usecase.PlayStartSoundForKeyUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase

/** 試聴で `{wheel}` に置き換える輪。 */
private val PREVIEW_WHEEL = WheelIndex.FRONT_LEFT

internal data class BrakeTemperatureUseCases(
    val observeEnabledStates: ObserveAcrWindowsBrakeTemperatureEnabledStatesUseCase,
    val observeHighThreshold: ObserveAcrWindowsBrakeTemperatureHighThresholdUseCase,
    val saveEnabledState: SaveAcrWindowsBrakeTemperatureEnabledStateUseCase,
    val saveHighThreshold: SaveAcrWindowsBrakeTemperatureHighThresholdUseCase,
)

internal data class BrakeTemperatureReadoutUseCases(
    val observeText: ObserveAcrWindowsBrakeTemperatureOverheatReadoutTextUseCase,
    val saveText: SaveAcrWindowsBrakeTemperatureOverheatReadoutTextUseCase,
    val speakText: SpeakTextUseCase,
    val playStartSoundForKey: PlayStartSoundForKeyUseCase,
    val checkTextToSpeechAvailable: CheckTextToSpeechAvailableUseCase,
    val observeSoundVolume: ObserveSoundVolumeUseCase,
)

/**
 * ACR ブレーキ温度アナウンス詳細設定の ViewModel。
 *
 * 過熱閾値・過熱警告の有効/無効・読み上げ文言を DataStore に永続化する。
 */
internal class AcrWindowsAutoReadoutBrakeTemperatureDetailViewModel(
    private val brakeTemperatureUseCases: BrakeTemperatureUseCases,
    private val readout: BrakeTemperatureReadoutUseCases,
) : ViewModel() {
    private val preview =
        ReadoutTextPreviewHelper(
            viewModelScope,
            readout.checkTextToSpeechAvailable,
            readout.observeSoundVolume,
            readout.playStartSoundForKey,
            readout.speakText,
        )

    val uiState: StateFlow<AcrWindowsAutoReadoutBrakeTemperatureDetailUiState> =
        AcrWindowsAutoReadoutBrakeTemperatureDetailFlow(
            enabledStates = brakeTemperatureUseCases.observeEnabledStates(),
            highThresholdCelsius = brakeTemperatureUseCases.observeHighThreshold(),
            overheatReadoutText = readout.observeText(),
            isTextToSpeechAvailable = preview.textToSpeechAvailable,
        ).uiState.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            AcrWindowsAutoReadoutBrakeTemperatureDetailUiState(),
        )

    /** ペインを離れるときに試聴を止める。 */
    fun onPreviewStopped() = preview.stop()

    fun onOverheatWarningEnabledChanged(enabled: Boolean) {
        viewModelScope.launchCapturingErrors {
            brakeTemperatureUseCases.saveEnabledState(
                AcrWindowsReadoutItemKey.BrakeTemperature.OverheatWarning,
                enabled,
            )
        }
    }

    fun onHighThresholdChanged(celsius: Int) {
        viewModelScope.launchCapturingErrors { brakeTemperatureUseCases.saveHighThreshold(Celsius(celsius)) }
    }

    fun onHighThresholdReset() {
        onHighThresholdChanged(ACR_WINDOWS_BRAKE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_DEFAULT.value)
    }

    fun onOverheatReadoutTextChanged(text: String) {
        viewModelScope.launchCapturingErrors { readout.saveText(text) }
    }

    /** 保存反映待ちの旧値を避けるため、画面に表示中の過熱閾値を呼び出し側から受け取る。 */
    fun onOverheatReadoutTextPreviewClicked(
        text: String,
        celsius: Int,
    ) {
        val resolvedText = formatAcrWindowsBrakeOverheatReadoutText(text, PREVIEW_WHEEL, celsius)
        preview.onPreviewClicked(resolvedText, AcrWindowsReadoutItemKey.BrakeTemperature.Root)
    }
}
