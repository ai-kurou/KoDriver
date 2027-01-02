package kurou.kodriver.feature.othervolumedetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kurou.kodriver.domain.engine.LmuWindowsMyBestLap
import kurou.kodriver.domain.launchCapturingErrors
import kurou.kodriver.domain.preview.PreviewJobController
import kurou.kodriver.domain.runCapturingErrors
import kurou.kodriver.domain.usecase.GetDeviceVolumeUseCase
import kurou.kodriver.domain.usecase.ObserveLowVolumeWarningEnabledUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import kurou.kodriver.domain.usecase.SaveLowVolumeWarningEnabledUseCase
import kurou.kodriver.domain.usecase.SaveSoundVolumeUseCase
import kurou.kodriver.domain.usecase.SetDeviceVolumeUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase

internal data class SoundVolumeUseCases(
    val observeSoundVolume: ObserveSoundVolumeUseCase,
    val saveSoundVolume: SaveSoundVolumeUseCase,
)

internal data class DeviceVolumeUseCases(
    val getDeviceVolume: GetDeviceVolumeUseCase,
    val setDeviceVolume: SetDeviceVolumeUseCase,
)

internal data class LowVolumeWarningEnabledUseCases(
    val observeLowVolumeWarningEnabled: ObserveLowVolumeWarningEnabledUseCase,
    val saveLowVolumeWarningEnabled: SaveLowVolumeWarningEnabledUseCase,
)

internal class OtherVolumeDetailViewModel(
    private val soundVolumeUseCases: SoundVolumeUseCases,
    private val deviceVolumeUseCases: DeviceVolumeUseCases,
    private val lowVolumeWarningEnabledUseCases: LowVolumeWarningEnabledUseCases,
    private val speakText: SpeakTextUseCase,
) : ViewModel() {
    private val previewController = PreviewJobController(viewModelScope, idle = false)
    private var saveJob: Job? = null

    private val deviceVolumeRefreshTrigger = MutableStateFlow(0)

    // 連続でスライダーを操作した場合でも書き込みが逆順に完了してOS音量が古い値のまま
    // 残らないよう、要求された音量はChannelに集約し単一のコルーチンで直列に処理する。
    // Channel.CONFLATEDは未処理の最新値のみを保持するため、処理中に複数回要求されても
    // 直前の書き込み完了後に最新の要求値のみが1回だけ書き込まれる。
    // 前回と同じ値の再要求も処理され、OS側で変更された音量を再設定できる。
    private val deviceVolumeRequest = Channel<Int>(Channel.CONFLATED)

    val uiState: StateFlow<OtherVolumeDetailUiState> =
        OtherVolumeDetailFlow(
            soundVolume = soundVolumeUseCases.observeSoundVolume(),
            deviceVolumeRefreshTrigger = deviceVolumeRefreshTrigger,
            getDeviceVolume = { deviceVolumeUseCases.getDeviceVolume() },
            isPreviewing = previewController.state,
            lowVolumeWarningEnabled = lowVolumeWarningEnabledUseCases.observeLowVolumeWarningEnabled(),
        ).uiState.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), OtherVolumeDetailUiState())

    @Suppress("UnusedPrivateProperty")
    private val deviceVolumeWriterJob =
        deviceVolumeRequest
            .receiveAsFlow()
            .onEach { volume ->
                // 書き込みが失敗しても収集を止めず、次の要求を処理し続ける。
                runCapturingErrors {
                    deviceVolumeUseCases.setDeviceVolume(volume)
                }
                deviceVolumeRefreshTrigger.update { it + 1 }
            }.launchIn(viewModelScope)

    fun onVolumeChanged(volume: Int) {
        saveJob = viewModelScope.launchCapturingErrors { soundVolumeUseCases.saveSoundVolume(volume) }
    }

    fun onLowVolumeWarningEnabledChanged(enabled: Boolean) {
        viewModelScope.launchCapturingErrors { lowVolumeWarningEnabledUseCases.saveLowVolumeWarningEnabled(enabled) }
    }

    /** ペインを離れたときに、再生中の試聴を止める。 */
    fun onPreviewStopped() {
        previewController.stop()
    }

    /** 試聴中は停止し、停止中は保存済みの音量・音声・速度で既定文言を読み上げる。 */
    fun onPreviewClicked() {
        // 保存・音量取得待ちも停止できるよう、要求した時点から試聴中として扱う。
        previewController.toggle(active = true, activateOnRequest = true) {
            // 直前のスライダー操作の保存が終わってから、最新の音量で試聴する。
            saveJob?.join()
            val volume = soundVolumeUseCases.observeSoundVolume().first()
            if (volume <= 0) return@toggle
            // 自己ベスト文言が空欄でも、従来の既定文言で音量を確認できるようにする。
            val sample = LmuWindowsMyBestLap(lapTimeMs = PREVIEW_LAP_TIME_MS)
            speakText(sample.narratedText, volume = volume)
        }
    }

    fun onDeviceVolumeChanged(volume: Int) {
        deviceVolumeRequest.trySend(volume)
    }

    private companion object {
        const val PREVIEW_LAP_TIME_MS = 83_456L
    }
}
