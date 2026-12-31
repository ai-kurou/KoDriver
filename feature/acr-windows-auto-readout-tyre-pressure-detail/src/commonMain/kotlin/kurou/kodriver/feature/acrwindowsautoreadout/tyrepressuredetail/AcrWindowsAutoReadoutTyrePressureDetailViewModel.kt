package kurou.kodriver.feature.acrwindowsautoreadout.tyrepressuredetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_TYRE_PRESSURE_HIGH_THRESHOLD_KPA_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_TYRE_PRESSURE_LOW_THRESHOLD_KPA_DEFAULT
import kurou.kodriver.domain.acrwindows.model.formatAcrWindowsTyrePressureWarningReadoutText
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsTyrePressureEnabledStatesUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsTyrePressureHighReadoutTextUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsTyrePressureHighThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsTyrePressureLowReadoutTextUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsTyrePressureLowThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsTyrePressureEnabledStateUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsTyrePressureHighReadoutTextUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsTyrePressureHighThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsTyrePressureLowReadoutTextUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsTyrePressureLowThresholdUseCase
import kurou.kodriver.domain.launchCapturingErrors
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.PressureKpa
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.model.pressureKpaFromPsi
import kurou.kodriver.domain.model.psi
import kurou.kodriver.domain.preview.ReadoutTextPreviewHelper
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import kurou.kodriver.domain.usecase.PlayStartSoundForKeyUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase
import kotlin.math.roundToInt

/** 試聴で `{wheel}` に置き換える輪。 */
private val PREVIEW_WHEEL = WheelIndex.FRONT_LEFT

private fun Float.roundToTenth(): Float = (this * 10).roundToInt() / 10f

internal data class TyrePressureEnabledStateUseCases(
    val observe: ObserveAcrWindowsTyrePressureEnabledStatesUseCase,
    val save: SaveAcrWindowsTyrePressureEnabledStateUseCase,
)

internal data class TyrePressureThresholdUseCases(
    val observeLow: ObserveAcrWindowsTyrePressureLowThresholdUseCase,
    val saveLow: SaveAcrWindowsTyrePressureLowThresholdUseCase,
    val observeHigh: ObserveAcrWindowsTyrePressureHighThresholdUseCase,
    val saveHigh: SaveAcrWindowsTyrePressureHighThresholdUseCase,
)

internal data class TyrePressureTextUseCases(
    val observeLow: ObserveAcrWindowsTyrePressureLowReadoutTextUseCase,
    val saveLow: SaveAcrWindowsTyrePressureLowReadoutTextUseCase,
    val observeHigh: ObserveAcrWindowsTyrePressureHighReadoutTextUseCase,
    val saveHigh: SaveAcrWindowsTyrePressureHighReadoutTextUseCase,
)

internal data class TyrePressurePreviewUseCases(
    val speakText: SpeakTextUseCase,
    val playStartSoundForKey: PlayStartSoundForKeyUseCase,
    val checkTextToSpeechAvailable: CheckTextToSpeechAvailableUseCase,
    val observeSoundVolume: ObserveSoundVolumeUseCase,
)

/**
 * ACR タイヤ空気圧アナウンス詳細設定の ViewModel。
 *
 * 低下警告・上昇警告の有効/無効・閾値・読み上げ文言を DataStore に永続化する。
 */
internal class AcrWindowsAutoReadoutTyrePressureDetailViewModel(
    private val enabledStateUseCases: TyrePressureEnabledStateUseCases,
    private val thresholdUseCases: TyrePressureThresholdUseCases,
    private val textUseCases: TyrePressureTextUseCases,
    previewUseCases: TyrePressurePreviewUseCases,
) : ViewModel() {
    private val preview =
        ReadoutTextPreviewHelper(
            viewModelScope,
            previewUseCases.checkTextToSpeechAvailable,
            previewUseCases.observeSoundVolume,
            previewUseCases.playStartSoundForKey,
            previewUseCases.speakText,
        )

    val uiState: StateFlow<AcrWindowsAutoReadoutTyrePressureDetailUiState> =
        combine(
            warningFlow(
                AcrWindowsReadoutItemKey.TyrePressure.LowWarning,
                thresholdUseCases.observeLow(),
                textUseCases.observeLow(),
            ),
            warningFlow(
                AcrWindowsReadoutItemKey.TyrePressure.HighWarning,
                thresholdUseCases.observeHigh(),
                textUseCases.observeHigh(),
            ),
            preview.textToSpeechAvailable,
        ) { low, high, available -> AcrWindowsAutoReadoutTyrePressureDetailUiState(low, high, available) }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                AcrWindowsAutoReadoutTyrePressureDetailUiState(),
            )

    private fun warningFlow(
        key: ReadoutItemKey,
        threshold: Flow<PressureKpa>,
        text: Flow<String>,
    ): Flow<TyrePressureWarningUiState> =
        combine(enabledStateUseCases.observe(), threshold, text) { states, pressure, readoutText ->
            TyrePressureWarningUiState(states.getValue(key), pressure.psi.toFloat().roundToTenth(), readoutText)
        }

    /** ペインを離れるときに試聴を止める。 */
    fun onPreviewStopped() = preview.stop()

    fun onLowWarningEnabledChanged(enabled: Boolean) {
        saveEnabledState(AcrWindowsReadoutItemKey.TyrePressure.LowWarning, enabled)
    }

    fun onHighWarningEnabledChanged(enabled: Boolean) {
        saveEnabledState(AcrWindowsReadoutItemKey.TyrePressure.HighWarning, enabled)
    }

    private fun saveEnabledState(
        key: ReadoutItemKey,
        enabled: Boolean,
    ) {
        viewModelScope.launchCapturingErrors { enabledStateUseCases.save(key, enabled) }
    }

    fun onLowThresholdChanged(psi: Float) {
        saveThreshold(psi, thresholdUseCases.saveLow::invoke)
    }

    fun onHighThresholdChanged(psi: Float) {
        saveThreshold(psi, thresholdUseCases.saveHigh::invoke)
    }

    fun onLowThresholdReset() {
        onLowThresholdChanged(ACR_WINDOWS_TYRE_PRESSURE_LOW_THRESHOLD_KPA_DEFAULT.psi.toFloat())
    }

    fun onHighThresholdReset() {
        onHighThresholdChanged(ACR_WINDOWS_TYRE_PRESSURE_HIGH_THRESHOLD_KPA_DEFAULT.psi.toFloat())
    }

    /** スライダーの浮動小数の誤差を除くため、小数第一位に丸めて保存する。 */
    private fun saveThreshold(
        psi: Float,
        save: suspend (PressureKpa) -> Unit,
    ) {
        val rounded = (psi * 10).roundToInt() / 10.0
        viewModelScope.launchCapturingErrors { save(pressureKpaFromPsi(rounded)) }
    }

    fun onLowReadoutTextChanged(text: String) {
        viewModelScope.launchCapturingErrors { textUseCases.saveLow(text) }
    }

    fun onHighReadoutTextChanged(text: String) {
        viewModelScope.launchCapturingErrors { textUseCases.saveHigh(text) }
    }

    /** 保存反映待ちの旧値を避けるため、画面に表示中の閾値を呼び出し側から受け取る。 */
    fun onPreviewClicked(
        text: String,
        psi: Float,
    ) {
        preview.onPreviewClicked(
            formatAcrWindowsTyrePressureWarningReadoutText(text, PREVIEW_WHEEL, pressureKpaFromPsi(psi.toDouble())),
            AcrWindowsReadoutItemKey.TyrePressure.Root,
        )
    }
}
