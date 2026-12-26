package kurou.kodriver.core.speechrecognitiondata.speech

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kurou.kodriver.domain.captureError
import kurou.kodriver.domain.microphone.model.AudioInputDevice
import kurou.kodriver.domain.microphone.model.MicrophoneAudioEvent
import kurou.kodriver.domain.microphone.repository.AudioInputDeviceRepository
import kurou.kodriver.domain.microphone.repository.MicrophoneCutQuietSoundPreferencesRepository
import kurou.kodriver.domain.microphone.repository.MicrophoneRepository
import kurou.kodriver.domain.microphone.repository.SelectedAudioInputDevicePreferencesRepository
import kurou.kodriver.domain.speechrecognition.model.SpeechRecognitionEvent
import kurou.kodriver.domain.speechrecognition.model.SpeechRecognitionFailureReason
import kurou.kodriver.domain.speechrecognition.model.SpeechRecognitionMode
import kurou.kodriver.domain.speechrecognition.repository.SpeechRecognitionRepository
import kotlin.coroutines.cancellation.CancellationException

/**
 * 選択中のマイクの音声を [SpeechTranscriber] に渡して常時聞き取りを行う、デスクトップ版の [SpeechRecognitionRepository]。
 *
 * 聞き取りは [setMode] のモード（ウェイクワード待ち・コマンド待ち・読み上げ中の停止）に従う。
 * 認識モデルが配置されていない・読み込めないときは利用不可として扱う。
 */
internal class JvmSpeechRecognitionRepository(
    private val microphone: MicrophoneRepository,
    private val audioInputDevices: AudioInputDeviceRepository,
    private val selectedDevicePreferences: SelectedAudioInputDevicePreferencesRepository,
    private val microphoneCutQuietSound: MicrophoneCutQuietSoundPreferencesRepository,
    private val transcriberFactory: SpeechTranscriberFactory,
    private val computeDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : SpeechRecognitionRepository {
    private val mode = MutableStateFlow(SpeechRecognitionMode.WakeWord)

    override fun isAvailable(): Boolean = transcriberFactory.isAvailable()

    override fun setMode(mode: SpeechRecognitionMode) {
        this.mode.value = mode
    }

    override fun observeRecognition(): Flow<SpeechRecognitionEvent> =
        flow {
            val transcriber = transcriberFactory.createOrNull()
            if (transcriber == null) {
                emit(SpeechRecognitionEvent.Failed(SpeechRecognitionFailureReason.Unavailable))
            } else {
                transcriber.use {
                    microphoneCutQuietSound.withVolumeGate { threshold, cutInCommand ->
                        recognize(it, threshold, cutInCommand)
                    }
                }
            }
        }.failRecognitionOnError()
            .flowOn(computeDispatcher)

    /**
     * 画面の選択と同じデバイスを返す。保存済みの名前が一覧にある場合はそれを、一覧にない場合や未選択の場合は
     * 一覧の先頭を使う（画面は同じ規則で選択中のデバイスを表示する）。一覧が空なら null（既定のデバイス）。
     */
    private suspend fun resolveDevice(): AudioInputDevice? {
        val name = selectedDevicePreferences.selectedDeviceName().first()
        // 一覧を取得できなくても既定のデバイスで聞き取りを続ける
        val devices =
            try {
                audioInputDevices.getDevices()
            } catch (e: CancellationException) {
                throw e
            } catch (ignored: Exception) {
                // 例外にデバイス名が含まれ得るため、固定の文言だけを記録する
                captureError(IllegalStateException("入力デバイスの一覧を取得できません。既定のマイクを使います"))
                emptyList()
            }
        return devices.firstOrNull { it.name == name } ?: devices.firstOrNull()
    }

    /**
     * マイクを開けない・使えなくなった場合は、Android版と同じく待ち時間を延ばしながら開き直し、
     * 続けて失敗したときだけ終了する。一度音声を受け取ったあとは、別のマイクに切り替えず同じマイクを開き直す。
     */
    private suspend fun FlowCollector<SpeechRecognitionEvent>.recognize(
        transcriber: SpeechTranscriber,
        volumeGateThreshold: StateFlow<Float>,
        cutQuietSoundInCommand: StateFlow<Boolean>,
    ) {
        var device = resolveDevice()
        emit(SpeechRecognitionEvent.Listening)
        val modeSync = TranscriberModeSync(transcriber, mode)
        val reconnect = Reconnect()
        while (true) {
            val pipeline = RecognitionPipeline(transcriber, modeSync, volumeGateThreshold, cutQuietSoundInCommand)
            if (!listen(device, pipeline, reconnect)) return
            if (++reconnect.failures >= VOSK_MAX_CONSECUTIVE_MICROPHONE_FAILURES) {
                // デバイス名は個人情報を含み得るため記録しない
                captureError(IllegalStateException("音声認識を続けられません。マイクの取得に失敗しました"))
                emit(SpeechRecognitionEvent.Failed(SpeechRecognitionFailureReason.MicrophoneUnavailable))
                return
            }
            reconnect.disconnected = true
            emit(SpeechRecognitionEvent.Level(0f))
            emit(SpeechRecognitionEvent.NoSignal)
            delay(retryDelayMillis(reconnect.failures))
            // 音声を受け取ったあとは、OSの既定のマイク（null）を使っていた場合も選び直さない
            if (!reconnect.received) device = resolveDevice()
        }
    }

    /** [device] のマイクを開いて認識する。開けない・使えなくなった場合は true を返す。失敗は呼び出し側が扱うため流さない。 */
    private suspend fun FlowCollector<SpeechRecognitionEvent>.listen(
        device: AudioInputDevice?,
        pipeline: RecognitionPipeline,
        reconnect: Reconnect,
    ): Boolean {
        var chunks = 0
        var failed = false
        microphone.observeAudio(device).collect { event ->
            when (event) {
                is MicrophoneAudioEvent.Chunk -> {
                    reconnect.received = true
                    if (++chunks == VOSK_HEALTHY_READ_COUNT) reconnect.failures = 0
                    // 開き直しても無音のままなら、案内は消さない
                    if (reconnect.disconnected && event.pcm.any { it != 0.toByte() }) {
                        reconnect.disconnected = false
                        emit(SpeechRecognitionEvent.SignalRestored)
                    }
                    with(pipeline) { process(event.pcm) }
                }

                MicrophoneAudioEvent.NoSignal -> {
                    emit(SpeechRecognitionEvent.NoSignal)
                }

                MicrophoneAudioEvent.SignalRestored -> {
                    emit(SpeechRecognitionEvent.SignalRestored)
                }

                MicrophoneAudioEvent.Failed -> {
                    failed = true
                }
            }
        }
        return failed
    }

    /** 開き直しをまたいで持つ状態。 */
    private class Reconnect {
        var received = false
        var disconnected = false
        var failures = 0
    }
}
