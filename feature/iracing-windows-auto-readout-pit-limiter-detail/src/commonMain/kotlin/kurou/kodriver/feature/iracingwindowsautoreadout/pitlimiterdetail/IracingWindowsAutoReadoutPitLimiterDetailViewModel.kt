package kurou.kodriver.feature.iracingwindowsautoreadout.pitlimiterdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.SaveAutoReadoutEnabledStateUseCase
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_PIT_LIMITER_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsPitLimiterReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsPitLimiterReadoutTextUseCase
import kurou.kodriver.domain.launchCapturingErrors
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.preview.ReadoutTextPreviewHelper
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import kurou.kodriver.domain.usecase.PlayStartSoundForKeyUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase

/** 詳細ペインの有効/無効（`PitLimiter.DetailEnabled`）の観測・保存 UseCase。 */
internal data class PitLimiterEnabledUseCases(
    val observeEnabledStates: ObserveAutoReadoutEnabledStatesUseCase,
    val saveEnabledState: SaveAutoReadoutEnabledStateUseCase,
)

/**
 * iRacing ピットリミッターアナウンス詳細設定の ViewModel。
 *
 * 読み上げ文言と詳細ペインの有効/無効（`PitLimiter.DetailEnabled`）を DataStore に永続化する。
 * 一覧画面の共通スイッチ（`Root`）・開始音・キューとは独立で、読み上げには両方の有効が必要。
 */
internal class IracingWindowsAutoReadoutPitLimiterDetailViewModel(
    observeReadoutText: ObserveIracingWindowsPitLimiterReadoutTextUseCase,
    private val saveReadoutText: SaveIracingWindowsPitLimiterReadoutTextUseCase,
    speakText: SpeakTextUseCase,
    playStartSoundForKey: PlayStartSoundForKeyUseCase,
    checkTextToSpeechAvailable: CheckTextToSpeechAvailableUseCase,
    observeSoundVolume: ObserveSoundVolumeUseCase,
    private val enabledUseCases: PitLimiterEnabledUseCases,
) : ViewModel() {
    private val preview =
        ReadoutTextPreviewHelper(
            viewModelScope,
            checkTextToSpeechAvailable,
            observeSoundVolume,
            playStartSoundForKey,
            speakText,
        )

    val uiState: StateFlow<IracingWindowsAutoReadoutPitLimiterDetailUiState> =
        IracingWindowsAutoReadoutPitLimiterDetailFlow(
            enabledStates = enabledUseCases.observeEnabledStates(Simulator.IracingWindows.id),
            readoutText = observeReadoutText(),
            isTextToSpeechAvailable = preview.textToSpeechAvailable,
        ).uiState.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            IracingWindowsAutoReadoutPitLimiterDetailUiState(),
        )

    /** ペインを離れるときに試聴を止める。 */
    fun onPreviewStopped() = preview.stop()

    fun onEnabledChanged(enabled: Boolean) {
        viewModelScope.launchCapturingErrors {
            enabledUseCases.saveEnabledState(
                Simulator.IracingWindows.id,
                IracingWindowsReadoutItemKey.PitLimiter.DetailEnabled,
                enabled,
            )
        }
    }

    fun onReadoutTextChanged(text: String) {
        viewModelScope.launchCapturingErrors { saveReadoutText(text) }
    }

    fun onReadoutTextReset() {
        viewModelScope.launchCapturingErrors { saveReadoutText(IRACING_WINDOWS_PIT_LIMITER_READOUT_TEXT_DEFAULT) }
    }

    fun onPreviewClicked(text: String) {
        preview.onPreviewClicked(text, IracingWindowsReadoutItemKey.PitLimiter.Root)
    }
}
