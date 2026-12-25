package kurou.kodriver.core.speechrecognitiondata.microphone

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.ProducerScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kurou.kodriver.domain.microphone.model.AudioInputDevice
import kurou.kodriver.domain.microphone.model.MICROPHONE_CHANNEL_COUNT
import kurou.kodriver.domain.microphone.model.MICROPHONE_SAMPLE_RATE_HZ
import kurou.kodriver.domain.microphone.model.MICROPHONE_SAMPLE_SIZE_BITS
import kurou.kodriver.domain.microphone.model.MicrophoneAudioEvent
import kurou.kodriver.domain.microphone.repository.MicrophoneRepository

private const val MILLIS_PER_SECOND = 1_000
private const val CHUNK_MILLIS = 100

/** 読み取りは成功するのに全サンプルが0のままこの時間続いたら、ミュートやOS側のアクセス拒否等とみなし、NoSignal を知らせる。 */
private const val SILENCE_LIMIT_MILLIS = 5_000

/** 0バイトの読み込みがこの回数続いたら、デバイスが使えなくなったとみなす（待機なしの空回りを防ぐ）。 */
private const val MAX_EMPTY_READS = 100
private const val BYTES_PER_SECOND =
    MICROPHONE_SAMPLE_RATE_HZ * MICROPHONE_CHANNEL_COUNT * MICROPHONE_SAMPLE_SIZE_BITS / Byte.SIZE_BITS
private const val CHUNK_BYTES = BYTES_PER_SECOND * CHUNK_MILLIS / MILLIS_PER_SECOND
private const val SILENCE_LIMIT_BYTES = BYTES_PER_SECOND * SILENCE_LIMIT_MILLIS / MILLIS_PER_SECOND

/**
 * [AudioInputSource] から読み込んだPCMを100ミリ秒ごとの断片にして流す [MicrophoneRepository]。
 *
 * 完全な無音（全バイトが0）が5秒続いたら [MicrophoneAudioEvent.NoSignal] を流し、取得を続ける。
 * 音声が届いたら [MicrophoneAudioEvent.SignalRestored] を流す。
 * Windows のプライバシー設定でマイクがブロックされていると、デバイスは開けるが全ゼロの音声が届くため、
 * 権限の代わりにこれで検出する。
 */
internal class JvmMicrophoneRepository(
    private val source: AudioInputSource = JavaSoundAudioInputSource(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : MicrophoneRepository {
    override fun observeAudio(device: AudioInputDevice?): Flow<MicrophoneAudioEvent> =
        channelFlow {
            val capture = source.open(device?.name)
            if (capture == null) {
                send(MicrophoneAudioEvent.Failed)
            } else {
                // 読み込みはキャンセルできずブロックするため、取得は別のコルーチンで行い、
                // 終了時（キャンセルを含む）に awaitClose から閉じて読み込みを解除する
                launch {
                    sendChunks(capture)
                    close()
                }
                awaitClose { capture.close() }
            }
        }.flowOn(ioDispatcher)

    private suspend fun ProducerScope<MicrophoneAudioEvent>.sendChunks(capture: AudioCapture) {
        val buffer = ByteArray(CHUNK_BYTES)
        val silence = SilenceDetector()
        var emptyReads = 0
        while (isActive) {
            val read = capture.read(buffer)
            emptyReads = if (read == 0) emptyReads + 1 else 0
            if (read < 0 || emptyReads >= MAX_EMPTY_READS) {
                send(MicrophoneAudioEvent.Failed)
                return
            }
            if (read == 0) continue
            val pcm = buffer.copyOf(read)
            silence.update(pcm)?.let { send(it) }
            send(MicrophoneAudioEvent.Chunk(pcm))
        }
    }
}

/** 断片を順に受け取り、無音が続いた・音声が届くようになった、の切り替わりを知らせる。 */
private class SilenceDetector {
    private var silentBytes = 0
    private var signalLost = false

    fun update(pcm: ByteArray): MicrophoneAudioEvent? {
        // 無音が長く続いても桁あふれしないよう、判定に必要な大きさで止める
        silentBytes =
            if (pcm.all { it == 0.toByte() }) (silentBytes + pcm.size).coerceAtMost(SILENCE_LIMIT_BYTES) else 0
        val silent = silentBytes >= SILENCE_LIMIT_BYTES
        if (silent == signalLost) return null
        signalLost = silent
        return if (silent) MicrophoneAudioEvent.NoSignal else MicrophoneAudioEvent.SignalRestored
    }
}
