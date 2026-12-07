package kurou.kodriver.feature.acewindowsautoreadout.ffbclippingdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsFfbClippingReadoutTextUseCase
import kurou.kodriver.domain.acewindows.usecase.SaveAceWindowsFfbClippingReadoutTextUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.SaveAutoReadoutEnabledStateUseCase
import kurou.kodriver.domain.launchCapturingErrors
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.preview.ReadoutTextPreviewHelper
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import kurou.kodriver.domain.usecase.PlayStartSoundForKeyUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase

/** 詳細ペインの有効/無効（`FfbClipping.DetailEnabled`）の観測・保存 UseCase。 */
internal data class FfbClippingEnabledUseCases(
    val observeEnabledStates: ObserveAutoReadoutEnabledStatesUseCase,
    val saveEnabledState: SaveAutoReadoutEnabledStateUseCase,
)

/**
 * ACE FFB クリッピングアナウンス詳細設定の ViewModel。
 *
 * 読み上げ文言と詳細ペインの有効/無効（`FfbClipping.DetailEnabled`）を DataStore に永続化する。
 * 一覧画面の共通スイッチ（`Root`）・開始音・キューとは独立で、読み上げには両方の有効が必要。
 */
internal class AceWindowsAutoReadoutFfbClippingDetailViewModel(
    observeReadoutText: ObserveAceWindowsFfbClippingReadoutTextUseCase,
    private val saveReadoutText: SaveAceWindowsFfbClippingReadoutTextUseCase,
    speakText: SpeakTextUseCase,
    playStartSoundForKey: PlayStartSoundForKeyUseCase,
    checkTextToSpeechAvailable: CheckTextToSpeechAvailableUseCase,
    observeSoundVolume: ObserveSoundVolumeUseCase,
    private val enabledUseCases: FfbClippingEnabledUseCases,
) : ViewModel() {
    private val preview =
        ReadoutTextPreviewHelper(
            viewModelScope,
            checkTextToSpeechAvailable,
            observeSoundVolume,
            playStartSoundForKey,
            speakText,
        )

    val uiState: StateFlow<AceWindowsAutoReadoutFfbClippingDetailUiState> =
        AceWindowsAutoReadoutFfbClippingDetailFlow(
            enabledStates = enabledUseCases.observeEnabledStates(Simulator.AceWindows.id),
            readoutText = observeReadoutText(),
            isTextToSpeechAvailable = preview.textToSpeechAvailable,
        ).uiState.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            AceWindowsAutoReadoutFfbClippingDetailUiState(),
        )

    /** ペインを離れるときに試聴を止める。 */
    fun onPreviewStopped() = preview.stop()

    fun onEnabledChanged(enabled: Boolean) {
        viewModelScope.launchCapturingErrors {
            enabledUseCases.saveEnabledState(
                Simulator.AceWindows.id,
                AceWindowsReadoutItemKey.FfbClipping.DetailEnabled,
                enabled,
            )
        }
    }

    fun onReadoutTextChanged(text: String) {
        viewModelScope.launchCapturingErrors { saveReadoutText(text) }
    }

    fun onReadoutTextReset() {
        viewModelScope.launchCapturingErrors { saveReadoutText(ACE_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT) }
    }

    fun onPreviewClicked(text: String) {
        preview.onPreviewClicked(text, AceWindowsReadoutItemKey.FfbClipping.Root)
    }
}
