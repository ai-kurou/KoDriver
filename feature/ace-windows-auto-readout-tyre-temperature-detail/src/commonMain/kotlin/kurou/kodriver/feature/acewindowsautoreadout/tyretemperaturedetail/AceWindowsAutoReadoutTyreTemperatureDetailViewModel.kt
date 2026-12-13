package kurou.kodriver.feature.acewindowsautoreadout.tyretemperaturedetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_TYRE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_DEFAULT
import kurou.kodriver.domain.acewindows.model.formatAceWindowsTyreOverheatReadoutText
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsTyreTemperatureEnabledStatesUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsTyreTemperatureHighThresholdUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsTyreTemperatureOverheatReadoutTextUseCase
import kurou.kodriver.domain.acewindows.usecase.SaveAceWindowsTyreTemperatureEnabledStateUseCase
import kurou.kodriver.domain.acewindows.usecase.SaveAceWindowsTyreTemperatureHighThresholdUseCase
import kurou.kodriver.domain.acewindows.usecase.SaveAceWindowsTyreTemperatureOverheatReadoutTextUseCase
import kurou.kodriver.domain.launchCapturingErrors
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.Celsius
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.preview.ReadoutTextPreviewHelper
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import kurou.kodriver.domain.usecase.PlayStartSoundForKeyUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase

/** 試聴で `{wheel}` に置き換える輪。 */
private val PREVIEW_WHEEL = WheelIndex.FRONT_LEFT

internal data class TyreTemperatureUseCases(
    val observeEnabledStates: ObserveAceWindowsTyreTemperatureEnabledStatesUseCase,
    val observeHighThreshold: ObserveAceWindowsTyreTemperatureHighThresholdUseCase,
    val saveEnabledState: SaveAceWindowsTyreTemperatureEnabledStateUseCase,
    val saveHighThreshold: SaveAceWindowsTyreTemperatureHighThresholdUseCase,
)

internal data class TyreTemperatureReadoutUseCases(
    val observeText: ObserveAceWindowsTyreTemperatureOverheatReadoutTextUseCase,
    val saveText: SaveAceWindowsTyreTemperatureOverheatReadoutTextUseCase,
    val speakText: SpeakTextUseCase,
    val playStartSoundForKey: PlayStartSoundForKeyUseCase,
    val checkTextToSpeechAvailable: CheckTextToSpeechAvailableUseCase,
    val observeSoundVolume: ObserveSoundVolumeUseCase,
)

/**
 * ACE タイヤ温度アナウンス詳細設定の ViewModel。
 *
 * 高温閾値・過熱警告の有効/無効・読み上げ文言を DataStore に永続化する。
 */
internal class AceWindowsAutoReadoutTyreTemperatureDetailViewModel(
    private val tyreTemperatureUseCases: TyreTemperatureUseCases,
    private val readout: TyreTemperatureReadoutUseCases,
) : ViewModel() {
    private val preview =
        ReadoutTextPreviewHelper(
            viewModelScope,
            readout.checkTextToSpeechAvailable,
            readout.observeSoundVolume,
            readout.playStartSoundForKey,
            readout.speakText,
        )

    val uiState: StateFlow<AceWindowsAutoReadoutTyreTemperatureDetailUiState> =
        AceWindowsAutoReadoutTyreTemperatureDetailFlow(
            enabledStates = tyreTemperatureUseCases.observeEnabledStates(),
            highThresholdCelsius = tyreTemperatureUseCases.observeHighThreshold(),
            overheatReadoutText = readout.observeText(),
            isTextToSpeechAvailable = preview.textToSpeechAvailable,
        ).uiState.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            AceWindowsAutoReadoutTyreTemperatureDetailUiState(),
        )

    /** ペインを離れるときに試聴を止める。 */
    fun onPreviewStopped() = preview.stop()

    fun onOverheatWarningEnabledChanged(enabled: Boolean) {
        viewModelScope.launchCapturingErrors {
            tyreTemperatureUseCases.saveEnabledState(AceWindowsReadoutItemKey.TyreTemperature.OverheatWarning, enabled)
        }
    }

    fun onHighThresholdChanged(celsius: Int) {
        viewModelScope.launchCapturingErrors { tyreTemperatureUseCases.saveHighThreshold(Celsius(celsius)) }
    }

    fun onHighThresholdReset() {
        onHighThresholdChanged(ACE_WINDOWS_TYRE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_DEFAULT.value)
    }

    fun onOverheatReadoutTextChanged(text: String) {
        viewModelScope.launchCapturingErrors { readout.saveText(text) }
    }

    /** 保存反映待ちの旧値を避けるため、画面に表示中の高温閾値を呼び出し側から受け取る。 */
    fun onOverheatReadoutTextPreviewClicked(
        text: String,
        celsius: Int,
    ) {
        val resolvedText = formatAceWindowsTyreOverheatReadoutText(text, PREVIEW_WHEEL, celsius)
        preview.onPreviewClicked(resolvedText, AceWindowsReadoutItemKey.TyreTemperature.Root)
    }
}
