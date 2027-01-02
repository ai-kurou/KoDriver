package kurou.kodriver.feature.othervoicespeeddetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kurou.kodriver.domain.launchCapturingErrors
import kurou.kodriver.domain.preview.PreviewJobController
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import kurou.kodriver.domain.usecase.ObserveVoiceSpeedUseCase
import kurou.kodriver.domain.usecase.SaveVoiceSpeedUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase
import kotlin.math.roundToInt

internal class OtherVoiceSpeedDetailViewModel(
    observeVoiceSpeed: ObserveVoiceSpeedUseCase,
    private val saveVoiceSpeed: SaveVoiceSpeedUseCase,
    private val speakText: SpeakTextUseCase,
    private val observeSoundVolume: ObserveSoundVolumeUseCase,
) : ViewModel() {
    private val previewController = PreviewJobController(viewModelScope, idle = false)
    private var saveJob: Job? = null

    val uiState: StateFlow<OtherVoiceSpeedDetailUiState> =
        OtherVoiceSpeedDetailFlow(
            speed = observeVoiceSpeed(),
            isPreviewing = previewController.state,
        ).uiState.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            OtherVoiceSpeedDetailUiState(),
        )

    fun onSpeedChanged(speed: Float) {
        saveJob = viewModelScope.launchCapturingErrors { saveVoiceSpeed((speed * 10).roundToInt() / 10f) }
    }

    /** ペインを離れたときに、再生中の試聴を止める。 */
    fun onPreviewStopped() {
        previewController.stop()
    }

    /** 試聴中に呼ぶと停止し、停止中に呼ぶと保存済みの速度とボイスで [text] を読み上げる。 */
    fun onPreviewClicked(text: String) {
        previewController.toggle(active = true) { activate ->
            // 保存済みの速度を読み直すため、直前のスライダー操作の保存が終わってから読み上げる。
            saveJob?.join()
            val volume = observeSoundVolume().first()
            if (volume <= 0) return@toggle
            activate()
            speakText(text, volume = volume)
        }
    }
}
