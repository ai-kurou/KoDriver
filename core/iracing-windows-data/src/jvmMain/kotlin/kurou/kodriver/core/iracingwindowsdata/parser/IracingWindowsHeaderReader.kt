package kurou.kodriver.core.iracingwindowsdata.parser

import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * 共有メモリの全体を読まずに、ヘッダーだけから値を取り出す。ポーリングの変化判定と接続判定で使う。
 * バイトオーダーは渡された [ByteBuffer] の設定にかかわらずリトルエンディアンとして読み、position は変えない。
 * ヘッダーが足りない・`numBuf` が範囲外など読めない場合は、`tickCount` は 0、接続ビットは false を返す。
 */
internal object IracingWindowsHeaderReader {
    fun latestTickCount(buffer: ByteBuffer): Int {
        val header = buffer.readableHeader() ?: return 0
        val numBuf = header.getInt(HEADER_OFFSET_NUM_BUF)
        if (numBuf !in 1..MAX_VAR_BUFS) return 0
        return (0 until numBuf).fold(Int.MIN_VALUE) { latest, i ->
            maxOf(latest, header.getInt(HEADER_OFFSET_VAR_BUF + i * VAR_BUF_STRIDE + VAR_BUF_OFFSET_TICK_COUNT))
        }
    }

    /**
     * [copy] の最新バッファが、書き込みと重ならずにコピーできた場合に true を返す。[native] はコピー直後の共有メモリ。
     * 書き込みは `tickCountBegin`、値、`tickCount` の順に進むため、コピー前後で両方が同じ値なら重なっていない。
     * `tickCountBegin` が 0 の古い形式では `tickCount` だけを比べる。
     * ヘッダーが読めない場合は、パーサ側で除くため true を返す。
     */
    fun isLatestBufferComplete(
        copy: ByteBuffer,
        native: ByteBuffer,
    ): Boolean {
        val before = copy.readableHeader() ?: return true
        val after = native.readableHeader() ?: return true
        val numBuf = before.getInt(HEADER_OFFSET_NUM_BUF)
        if (numBuf !in 1..MAX_VAR_BUFS) return true
        val latest =
            (0 until numBuf)
                .map { HEADER_OFFSET_VAR_BUF + it * VAR_BUF_STRIDE }
                .maxBy { before.getInt(it + VAR_BUF_OFFSET_TICK_COUNT) }
        val tickCount = before.getInt(latest + VAR_BUF_OFFSET_TICK_COUNT)
        val tickCountBegin = before.getInt(latest + VAR_BUF_OFFSET_TICK_COUNT_BEGIN)
        return (tickCountBegin == 0 || tickCountBegin == tickCount) &&
            after.getInt(latest + VAR_BUF_OFFSET_TICK_COUNT) == tickCount &&
            after.getInt(latest + VAR_BUF_OFFSET_TICK_COUNT_BEGIN) == tickCountBegin
    }

    fun isStatusConnected(buffer: ByteBuffer): Boolean {
        val header = buffer.readableHeader() ?: return false
        return header.getInt(HEADER_OFFSET_STATUS) and STATUS_CONNECTED != 0
    }

    private fun ByteBuffer.readableHeader(): ByteBuffer? =
        if (limit() < HEADER_SIZE_BYTES) null else duplicate().order(ByteOrder.LITTLE_ENDIAN)
}
