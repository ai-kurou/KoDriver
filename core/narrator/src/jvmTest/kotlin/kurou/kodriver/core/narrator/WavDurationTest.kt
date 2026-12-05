package kurou.kodriver.core.narrator

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@Suppress("TooManyFunctions")
class WavDurationTest {
    @Test
    fun `チャンク構成が正しい WAV から再生時間を算出する`() {
        mapOf(
            "fmt と data だけ" to
                (wav(chunks = listOf(fmtChunk(), dataChunk(BYTE_RATE))) to 1000L),
            "fmt と data の間に LIST チャンクがある" to
                (wav(chunks = listOf(fmtChunk(), chunk("LIST", ByteArray(16)), dataChunk(BYTE_RATE / 2))) to 500L),
            "奇数サイズのチャンクがありパディングを考慮する" to
                (
                    wav(
                        chunks =
                            listOf(
                                fmtChunk(),
                                chunk("LIST", ByteArray(15)) + byteArrayOf(0),
                                dataChunk(BYTE_RATE),
                            ),
                    ) to 1000L
                ),
            "本文が空の補助チャンクを挟む" to
                (
                    wav(
                        chunks =
                            listOf(
                                fmtChunk(),
                                rawChunk("JUNK", size = 0, body = ByteArray(0)),
                                dataChunk(BYTE_RATE),
                            ),
                    ) to 1000L
                ),
            "data のチャンクサイズが実バイト数を超える場合は実バイト数を使う" to
                (
                    wav(
                        chunks =
                            listOf(
                                fmtChunk(),
                                rawChunk("data", size = BYTE_RATE, body = ByteArray(BYTE_RATE / 2)),
                            ),
                    ) to 500L
                ),
        ).forEach { (name, case) -> assertEquals(case.second, wavDurationMs(case.first), name) }
    }

    @Test
    fun `再生時間を判定できない WAV では null を返す`() {
        mapOf(
            "fmt チャンクが data チャンクより後にある" to
                wav(chunks = listOf(dataChunk(BYTE_RATE), fmtChunk())),
            "負のチャンクサイズでも無限ループしない" to
                wav(chunks = listOf(rawChunk("LIST", size = -8, body = ByteArray(0)), dataChunk(BYTE_RATE))),
            "本文が空の data チャンク" to wav(chunks = listOf(fmtChunk(), dataChunk(0))),
            "チャンクサイズが巨大でもオーバーフローしない" to
                wav(
                    chunks =
                        listOf(
                            rawChunk("LIST", size = Int.MAX_VALUE, body = ByteArray(0)),
                            dataChunk(BYTE_RATE),
                        ),
                ),
            "RIFF ヘッダが無い" to
                wav(chunks = listOf(fmtChunk(), dataChunk(BYTE_RATE)), riffId = "RIFX"),
            "WAVE 以外のフォーマット" to
                wav(chunks = listOf(fmtChunk(), dataChunk(BYTE_RATE)), formatId = "AVI "),
            "ヘッダ長に満たない" to ByteArray(11),
            "空のバイト列" to ByteArray(0),
            "byteRate が 0" to wav(chunks = listOf(fmtChunk(byteRate = 0), dataChunk(BYTE_RATE))),
            "byteRate が負" to wav(chunks = listOf(fmtChunk(byteRate = -1), dataChunk(BYTE_RATE))),
            "data チャンクが無い" to wav(chunks = listOf(fmtChunk())),
            "fmt の宣言サイズが byteRate に届かない" to
                wav(chunks = listOf(rawChunk("fmt ", size = 8, body = ByteArray(8)), dataChunk(BYTE_RATE))),
            "fmt が宣言サイズ分のバイトを持たず途中で切れている" to
                wav(chunks = listOf(rawChunk("fmt ", size = 16, body = ByteArray(4)))),
        ).forEach { (name, bytes) -> assertNull(wavDurationMs(bytes), name) }
    }

    private companion object {
        /** 16000Hz・モノラル・16bit 相当。1 秒分が [BYTE_RATE] バイトになるので期待値が分かりやすい。 */
        const val BYTE_RATE = 32_000

        fun wav(
            chunks: List<ByteArray>,
            riffId: String = "RIFF",
            formatId: String = "WAVE",
        ): ByteArray {
            val body = chunks.reduce { acc, bytes -> acc + bytes }
            return riffId.encodeToByteArray() + int32LE(4 + body.size) + formatId.encodeToByteArray() + body
        }

        fun fmtChunk(byteRate: Int = BYTE_RATE): ByteArray {
            val body =
                int16LE(1) + // audioFormat: PCM
                    int16LE(1) + // numChannels
                    int32LE(16_000) + // sampleRate
                    int32LE(byteRate) +
                    int16LE(2) + // blockAlign
                    int16LE(16) // bitsPerSample
            return chunk("fmt ", body)
        }

        fun dataChunk(size: Int): ByteArray = chunk("data", ByteArray(size))

        fun chunk(
            id: String,
            body: ByteArray,
        ): ByteArray = rawChunk(id, body.size, body)

        /** チャンクサイズを本体の長さと独立に指定できる版。壊れたチャンクサイズを再現するために使う。 */
        fun rawChunk(
            id: String,
            size: Int,
            body: ByteArray,
        ): ByteArray = id.encodeToByteArray() + int32LE(size) + body

        fun int32LE(value: Int): ByteArray =
            byteArrayOf(
                value.toByte(),
                (value shr 8).toByte(),
                (value shr 16).toByte(),
                (value shr 24).toByte(),
            )

        fun int16LE(value: Int): ByteArray = byteArrayOf(value.toByte(), (value shr 8).toByte())
    }
}
