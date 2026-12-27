package kurou.kodriver.feature.iracingwindowsautoreadout.enginewarningdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsEngineWarningEnabledStatesUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsEngineWarningReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsEngineWarningEnabledStateUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsEngineWarningReadoutTextUseCase
import kurou.kodriver.domain.launchCapturingErrors
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.preview.ReadoutTextPreviewHelper
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import kurou.kodriver.domain.usecase.PlayStartSoundForKeyUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase

internal data class EngineWarningSettingsUseCases(
    val observeEnabledStates: ObserveIracingWindowsEngineWarningEnabledStatesUseCase,
    val saveEnabledState: SaveIracingWindowsEngineWarningEnabledStateUseCase,
    val observeReadoutText: ObserveIracingWindowsEngineWarningReadoutTextUseCase,
    val saveReadoutText: SaveIracingWindowsEngineWarningReadoutTextUseCase,
)

internal class IracingWindowsAutoReadoutEngineWarningDetailViewModel(
    private val settingsUseCases: EngineWarningSettingsUseCases,
    speakText: SpeakTextUseCase,
    playStartSoundForKey: PlayStartSoundForKeyUseCase,
    checkTextToSpeechAvailable: CheckTextToSpeechAvailableUseCase,
    observeSoundVolume: ObserveSoundVolumeUseCase,
) : ViewModel() {
    private val preview =
        ReadoutTextPreviewHelper(
            viewModelScope,
            checkTextToSpeechAvailable,
            observeSoundVolume,
            playStartSoundForKey,
            speakText,
        )

    val uiState: StateFlow<IracingWindowsAutoReadoutEngineWarningDetailUiState> =
        IracingWindowsAutoReadoutEngineWarningDetailFlow(
            enabledStates = settingsUseCases.observeEnabledStates(),
            warningTextFlows =
                EngineWarningReadoutItem.entries.associateWith { settingsUseCases.observeReadoutText(it.type) },
            isTextToSpeechAvailable = preview.textToSpeechAvailable,
        ).uiState.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            IracingWindowsAutoReadoutEngineWarningDetailUiState(),
        )

    /** ペインを離れるときに試聴を止める。 */
    fun onPreviewStopped() = preview.stop()

    fun onWarningEnabledChanged(
        item: EngineWarningReadoutItem,
        enabled: Boolean,
    ) {
        viewModelScope.launchCapturingErrors { settingsUseCases.saveEnabledState(item.key, enabled) }
    }

    fun onWarningTextChanged(
        item: EngineWarningReadoutItem,
        text: String,
    ) {
        viewModelScope.launchCapturingErrors { settingsUseCases.saveReadoutText(item.type, text) }
    }

    fun onWarningTextReset(item: EngineWarningReadoutItem) {
        onWarningTextChanged(item, item.defaultText)
    }

    /** 開始音の有効設定はトップレベル項目 [IracingWindowsReadoutItemKey.EngineWarning.Root] に保存されるため、試聴もそのキーを渡す。 */
    fun onWarningTextPreviewClicked(text: String) {
        preview.onPreviewClicked(text, IracingWindowsReadoutItemKey.EngineWarning.Root)
    }
}
