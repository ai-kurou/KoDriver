package kurou.kodriver.core.speechrecognitiondata.speech

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kurou.kodriver.domain.captureError
import kurou.kodriver.domain.microphone.repository.MicrophoneCutQuietSoundPreferencesRepository
import kurou.kodriver.domain.microphone.repository.RecordAudioPermissionRepository
import kurou.kodriver.domain.speechrecognition.model.SpeechRecognitionEvent
import kurou.kodriver.domain.speechrecognition.model.SpeechRecognitionFailureReason
import kurou.kodriver.domain.speechrecognition.model.SpeechRecognitionMode
import kurou.kodriver.domain.speechrecognition.repository.SpeechRecognitionRepository

/** 1回に読み取る音声の長さ（16kHz・モノラル・16bit PCM で100ミリ秒分のバイト数）。 */
internal const val VOSK_READ_CHUNK_BYTES = 3_200

/**
 * マイクを [PcmRecorder] で開きっぱなしにして [SpeechTranscriber]（Vosk）で認識する、Android の [SpeechRecognitionRepository]。
 *
 * 聞き取りは [setMode] のモード（ウェイクワード待ち・コマンド待ち・読み上げ中の停止）に従う。
 * OSの `SpeechRecognizer` は認識を始めるたびに開始音を鳴らすが、こちらは認識サービスを介さないため鳴らない。
 * 認識モデルは全ビルドに同梱するが、読み込めなかったときは利用不可になる。
 * マイクを開けない・読み取れない一時的な失敗（他アプリとの競合や入力の瞬断など）は、1秒から倍々に最大30秒まで待って再開し、
 * 5秒分の音声を読み取れたら連続失敗を数え直す。10回続けて失敗したら `Failed(MicrophoneUnavailable)` を流して完了する。
 */
internal class AndroidVoskSpeechRecognitionRepository(
    private val transcriberFactory: SpeechTranscriberFactory,
    private val recorderFactory: () -> PcmRecorder,
    private val permissionRepository: RecordAudioPermissionRepository,
    private val microphoneCutQuietSound: MicrophoneCutQuietSoundPreferencesRepository,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : SpeechRecognitionRepository {
    private val mode = MutableStateFlow(SpeechRecognitionMode.WakeWord)

    override fun isAvailable(): Boolean = transcriberFactory.isAvailable()

    override fun setMode(mode: SpeechRecognitionMode) {
        this.mode.value = mode
    }

    override fun observeRecognition(): Flow<SpeechRecognitionEvent> =
        flow {
            if (!permissionRepository.isGranted()) {
                emit(SpeechRecognitionEvent.Failed(SpeechRecognitionFailureReason.PermissionDenied))
                return@flow
            }
            val transcriber = transcriberFactory.createOrNull()
            if (transcriber == null) {
                emit(SpeechRecognitionEvent.Failed(SpeechRecognitionFailureReason.Unavailable))
            } else {
                transcriber.use {
                    microphoneCutQuietSound.withVolumeGate { threshold, cutInCommand ->
                        recognizeWithRetry(it, TranscriberModeSync(it, mode), threshold, cutInCommand)
                    }
                }
            }
        }.failRecognitionOnError()
            .flowOn(ioDispatcher)

    private suspend fun FlowCollector<SpeechRecognitionEvent>.recognizeWithRetry(
        transcriber: SpeechTranscriber,
        modeSync: TranscriberModeSync,
        volumeGateThreshold: StateFlow<Float>,
        cutQuietSoundInCommand: StateFlow<Boolean>,
    ) {
        var failures = 0
        while (true) {
            recognize(transcriber, modeSync, volumeGateThreshold, cutQuietSoundInCommand, onHealthy = { failures = 0 })
            failures++
            if (failures >= VOSK_MAX_CONSECUTIVE_MICROPHONE_FAILURES) {
                emit(SpeechRecognitionEvent.Failed(SpeechRecognitionFailureReason.MicrophoneUnavailable))
                return
            }
            delay(retryDelayMillis(failures))
        }
    }

    /** マイクを開いて認識し、マイクを開けない・読み取れなくなったら記録して戻る（収集がやむまで戻らない場合もある）。 */
    private suspend fun FlowCollector<SpeechRecognitionEvent>.recognize(
        transcriber: SpeechTranscriber,
        modeSync: TranscriberModeSync,
        volumeGateThreshold: StateFlow<Float>,
        cutQuietSoundInCommand: StateFlow<Boolean>,
        onHealthy: () -> Unit,
    ) {
        val recorder = recorderFactory()
        try {
            try {
                recorder.start()
            } catch (e: CancellationException) {
                throw e
            } catch (ignored: Exception) {
                captureError(IllegalStateException("音声認識を続けられません。マイクの取得に失敗しました"))
                return
            }
            emit(SpeechRecognitionEvent.Listening)
            // 読み取りで待っている間に収集がやむと、読み取りが戻るまで止まれない。キャンセルされたら録音を止めて戻させる
            coroutineScope {
                val watcher =
                    launch(start = CoroutineStart.UNDISPATCHED) {
                        try {
                            awaitCancellation()
                        } finally {
                            recorder.interrupt()
                        }
                    }
                try {
                    val pipeline =
                        RecognitionPipeline(transcriber, modeSync, volumeGateThreshold, cutQuietSoundInCommand)
                    readChunks(recorder, pipeline, onHealthy)
                } finally {
                    watcher.cancel()
                }
            }
        } finally {
            recorder.close()
        }
    }

    private suspend fun FlowCollector<SpeechRecognitionEvent>.readChunks(
        recorder: PcmRecorder,
        pipeline: RecognitionPipeline,
        onHealthy: () -> Unit,
    ) {
        val buffer = ByteArray(VOSK_READ_CHUNK_BYTES)
        var readCount = 0
        while (true) {
            currentCoroutineContext().ensureActive()
            val size = recorder.read(buffer)
            if (size <= 0) {
                // 収集をやめて interrupt() で戻された読み取りは、マイクの障害として記録しない
                currentCoroutineContext().ensureActive()
                captureError(IllegalStateException("音声認識を続けられません。マイクから音声を読み取れません"))
                return
            }
            if (++readCount == VOSK_HEALTHY_READ_COUNT) onHealthy()
            with(pipeline) { process(buffer.copyOf(size)) }
        }
    }
}
