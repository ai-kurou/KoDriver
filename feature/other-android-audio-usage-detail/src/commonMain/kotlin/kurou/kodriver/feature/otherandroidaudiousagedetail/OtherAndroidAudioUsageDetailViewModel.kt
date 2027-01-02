package kurou.kodriver.feature.otherandroidaudiousagedetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kurou.kodriver.domain.launchCapturingErrors
import kurou.kodriver.domain.model.AndroidAudioUsage
import kurou.kodriver.domain.preview.PreviewJobController
import kurou.kodriver.domain.usecase.ObserveAndroidAudioUsageUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import kurou.kodriver.domain.usecase.SaveAndroidAudioUsageUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase

internal class OtherAndroidAudioUsageDetailViewModel(
    observeAndroidAudioUsage: ObserveAndroidAudioUsageUseCase,
    private val saveAndroidAudioUsage: SaveAndroidAudioUsageUseCase,
    private val speakText: SpeakTextUseCase,
    private val observeSoundVolume: ObserveSoundVolumeUseCase,
) : ViewModel() {
    private val previewController = PreviewJobController<AndroidAudioUsage?>(viewModelScope, idle = null)

    val uiState: StateFlow<OtherAndroidAudioUsageDetailUiState> =
        OtherAndroidAudioUsageDetailFlow(
            usage = observeAndroidAudioUsage(),
            previewingUsage = previewController.state,
        ).uiState.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            OtherAndroidAudioUsageDetailUiState(),
        )

    fun onUsageSelected(usage: AndroidAudioUsage) {
        viewModelScope.launchCapturingErrors { saveAndroidAudioUsage(usage) }
    }

    fun onPreviewClicked(
        usage: AndroidAudioUsage,
        text: String,
    ) {
        previewController.toggle(active = usage) { activate ->
            val volume = observeSoundVolume().first()
            if (volume <= 0) return@toggle
            activate()
            speakText(text, volume = volume, audioUsage = usage)
        }
    }

    fun onPreviewStopped() {
        previewController.stop()
    }
}
