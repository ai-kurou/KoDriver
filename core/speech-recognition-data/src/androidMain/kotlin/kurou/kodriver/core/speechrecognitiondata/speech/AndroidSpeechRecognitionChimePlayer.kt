package kurou.kodriver.core.speechrecognitiondata.speech

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kurou.kodriver.domain.speechrecognition.engine.SpeechRecognitionChimePlayer
import kurou.kodriver.domain.speechrecognition.model.SpeechRecognitionChime

/**
 * Android版の確認音プレイヤー。確認音の波形（[SpeechRecognitionChime.pcm]）を静的な [AudioTrack] に載せて鳴らし、鳴り終わるまで待つ。
 *
 * 用途は読み上げと同じもの（[usageProvider]）にする。システム効果音の用途は、おやすみモードやサイレントモードで
 * 消音され、読み上げは聞こえるのに確認音だけ鳴らなくなるため使わない。取得できなければメディアにする。
 *
 * [AudioTrack] の生成は [createTrack] で差し替えられる（実機の出力が無いテスト環境で検証するため）。
 */
internal class AndroidSpeechRecognitionChimePlayer(
    private val usageProvider: suspend () -> Int = { AudioAttributes.USAGE_MEDIA },
    private val createTrack: (ShortArray, Int) -> AudioTrack = ::buildStaticChimeTrack,
) : SpeechRecognitionChimePlayer {
    override suspend fun play(chime: SpeechRecognitionChime) {
        val usage = resolveUsageOrDefault()
        var created: AudioTrack? = null
        try {
            // 波形の生成とAudioTrackの確保はメインスレッドを塞がないようIOで行う。
            // 生成中に取り消されると withContext は結果を捨てるため、作ったトラックはブロック内で控えて finally で解放する
            withContext(Dispatchers.IO) { created = createTrack(chime.pcm(), usage) }
            val track = checkNotNull(created)
            track.play()
            // 静的トラックは再生完了を通知しないため、再生時間だけ待ってから解放する
            delay(chime.durationMs().toLong())
        } finally {
            created?.release()
        }
    }

    /** 用途の取得に失敗しても確認音は鳴らす。キャンセルは握りつぶさず再送出する。 */
    private suspend fun resolveUsageOrDefault(): Int =
        try {
            usageProvider()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            AudioAttributes.USAGE_MEDIA
        }
}

/** [usage] の用途で、再生前に全サンプルを書き込んだ静的トラックを作る。 */
private fun buildStaticChimeTrack(
    pcm: ShortArray,
    usage: Int,
): AudioTrack {
    val track =
        AudioTrack
            .Builder()
            .setAudioAttributes(
                AudioAttributes
                    .Builder()
                    .setUsage(usage)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            ).setAudioFormat(
                AudioFormat
                    .Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(WAKE_WORD_CHIME_SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build(),
            ).setBufferSizeInBytes(pcm.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
    track.write(pcm, 0, pcm.size)
    return track
}
