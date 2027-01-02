package kurou.kodriver.feature.othervoicedetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kurou.kodriver.domain.model.TextToSpeechVoice
import kurou.kodriver.domain.preview.PreviewJobController
import kurou.kodriver.domain.runCapturingErrors
import kurou.kodriver.domain.runCapturingErrorsOrNull
import kurou.kodriver.domain.usecase.GetAvailableVoicesUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import kurou.kodriver.domain.usecase.ObserveVoiceUseCase
import kurou.kodriver.domain.usecase.SaveVoiceUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase

internal class OtherVoiceDetailViewModel(
    private val getAvailableVoices: GetAvailableVoicesUseCase,
    observeVoice: ObserveVoiceUseCase,
    private val saveVoice: SaveVoiceUseCase,
    private val speakText: SpeakTextUseCase,
    private val observeSoundVolume: ObserveSoundVolumeUseCase,
) : ViewModel() {
    private val previewController = PreviewJobController<String?>(viewModelScope, idle = null)
    private val refreshTrigger = MutableStateFlow(0)

    val uiState: StateFlow<OtherVoiceDetailUiState> =
        OtherVoiceDetailFlow(
            refreshTrigger = refreshTrigger,
            loadVoices = ::loadVoices,
            savedVoiceId = observeVoice(),
            previewingVoiceId = previewController.state,
        ).uiState.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), OtherVoiceDetailUiState())

    /** 取得に失敗しても取得完了（空の一覧）として扱い、「再読み込み」から再試行できるようにする。 */
    private suspend fun loadVoices(): List<TextToSpeechVoice> =
        runCapturingErrorsOrNull { getAvailableVoices() } ?: emptyList()

    fun onVoiceSelected(id: String) {
        viewModelScope.launch {
            runCapturingErrors { saveVoice(id) }
        }
    }

    fun onPreviewClicked(
        voiceId: String,
        text: String,
    ) {
        previewController.toggle(active = voiceId) { activate ->
            val volume = observeSoundVolume().first()
            if (volume <= 0) return@toggle
            activate()
            speakText(text, volume = volume, voiceId = voiceId)
        }
    }

    /** 再生中または開始待ちの試聴を止める。 */
    fun onPreviewStopped() {
        previewController.stop()
    }

    fun onRetryClicked() {
        refreshTrigger.update { it + 1 }
    }
}
