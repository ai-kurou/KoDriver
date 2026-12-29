package kurou.kodriver.feature.iracingwindowsautoreadout.ffbclippingdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.SaveAutoReadoutEnabledStateUseCase
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsFfbClippingReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsFfbClippingReadoutTextUseCase
import kurou.kodriver.domain.launchCapturingErrors
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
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
 * iRacing FFB クリッピングアナウンス詳細設定の ViewModel。
 *
 * 読み上げ文言と詳細ペインの有効/無効（`FfbClipping.DetailEnabled`）を DataStore に永続化する。
 * 一覧画面の共通スイッチ（`Root`）・開始音・キューとは独立で、読み上げには両方の有効が必要。
 */
internal class IracingWindowsAutoReadoutFfbClippingDetailViewModel(
    observeReadoutText: ObserveIracingWindowsFfbClippingReadoutTextUseCase,
    private val saveReadoutText: SaveIracingWindowsFfbClippingReadoutTextUseCase,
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

    val uiState: StateFlow<IracingWindowsAutoReadoutFfbClippingDetailUiState> =
        IracingWindowsAutoReadoutFfbClippingDetailFlow(
            enabledStates = enabledUseCases.observeEnabledStates(Simulator.IracingWindows.id),
            readoutText = observeReadoutText(),
            isTextToSpeechAvailable = preview.textToSpeechAvailable,
        ).uiState.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            IracingWindowsAutoReadoutFfbClippingDetailUiState(),
        )

    /** ペインを離れるときに試聴を止める。 */
    fun onPreviewStopped() = preview.stop()

    fun onEnabledChanged(enabled: Boolean) {
        viewModelScope.launchCapturingErrors {
            enabledUseCases.saveEnabledState(
                Simulator.IracingWindows.id,
                IracingWindowsReadoutItemKey.FfbClipping.DetailEnabled,
                enabled,
            )
        }
    }

    fun onReadoutTextChanged(text: String) {
        viewModelScope.launchCapturingErrors { saveReadoutText(text) }
    }

    fun onReadoutTextReset() {
        viewModelScope.launchCapturingErrors { saveReadoutText(IRACING_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT) }
    }

    fun onPreviewClicked(text: String) {
        preview.onPreviewClicked(text, IracingWindowsReadoutItemKey.FfbClipping.Root)
    }
}
