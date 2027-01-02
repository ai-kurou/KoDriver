package kurou.kodriver.core.iracingwindowsdata.parser

import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsHeaderReaderTest {
    private val variables = listOf(TestVariable("Speed", IracingWindowsVariableType.FLOAT, offset = 0))

    @Test
    fun `latestTickCountは最大のtickCountを返しnumBufより後ろの枠は無視する`() {
        listOf(
            listOf(1, 2, 3, 4) to 4,
            listOf(8, 6, 7, 5) to 8,
            listOf(1, 5, 3) to 5,
        ).forEach { (tickCounts, expected) ->
            assertEquals(
                expected,
                IracingWindowsHeaderReader.latestTickCount(iracingMemory(variables, tickCounts = tickCounts)),
                "tickCounts: $tickCounts",
            )
        }
    }

    @Test
    fun `latestTickCountはヘッダーが足りない場合とnumBufが範囲外の場合に0を返す`() {
        val outOfRange = iracingMemory(variables).also { it.putInt(HEADER_OFFSET_NUM_BUF, 0) }
        val tooMany = iracingMemory(variables).also { it.putInt(HEADER_OFFSET_NUM_BUF, MAX_VAR_BUFS + 1) }

        assertEquals(0, IracingWindowsHeaderReader.latestTickCount(ByteBuffer.allocate(HEADER_SIZE_BYTES - 1)))
        assertEquals(0, IracingWindowsHeaderReader.latestTickCount(outOfRange))
        assertEquals(0, IracingWindowsHeaderReader.latestTickCount(tooMany))
    }

    @Test
    fun `isLatestBufferCompleteは最新バッファのtickCountとtickCountBeginがコピー前後で揃う場合だけtrueを返す`() {
        // コピー時点と直後の (tickCountBegin, tickCount)。最新は4番目のバッファ（tickCount = 4）。
        listOf(
            Triple(4 to 4, 4 to 4, true),
            Triple(0 to 4, 0 to 4, true),
            // コピー時点で書き込み中。
            Triple(7 to 4, 7 to 4, false),
            // コピー中に書き込みが始まった。
            Triple(4 to 4, 7 to 4, false),
            // コピー中に書き込みが終わった。
            Triple(4 to 4, 7 to 7, false),
            Triple(0 to 4, 0 to 7, false),
        ).forEach { (before, after, expected) ->
            val (copy, native) =
                listOf(before, after).map { (begin, tickCount) ->
                    iracingMemory(variables).also {
                        val base = HEADER_OFFSET_VAR_BUF + 3 * VAR_BUF_STRIDE
                        it.putInt(base + VAR_BUF_OFFSET_TICK_COUNT_BEGIN, begin)
                        it.putInt(base + VAR_BUF_OFFSET_TICK_COUNT, tickCount)
                    }
                }

            assertEquals(
                expected,
                IracingWindowsHeaderReader.isLatestBufferComplete(copy, native),
                "before: $before, after: $after",
            )
        }
    }

    @Test
    fun `isLatestBufferCompleteはヘッダーが読めない場合にtrueを返す`() {
        val memory = iracingMemory(variables)
        val short = ByteBuffer.allocate(HEADER_SIZE_BYTES - 1)
        val outOfRange = iracingMemory(variables).also { it.putInt(HEADER_OFFSET_NUM_BUF, 0) }

        assertEquals(true, IracingWindowsHeaderReader.isLatestBufferComplete(short, memory))
        assertEquals(true, IracingWindowsHeaderReader.isLatestBufferComplete(memory, short))
        assertEquals(true, IracingWindowsHeaderReader.isLatestBufferComplete(outOfRange, memory))
    }

    @Test
    fun `isStatusConnectedは接続ビットが立っている場合だけtrueを返す`() {
        assertEquals(true, IracingWindowsHeaderReader.isStatusConnected(iracingMemory(variables, status = 0b101)))
        assertEquals(false, IracingWindowsHeaderReader.isStatusConnected(iracingMemory(variables, status = 0b110)))
        assertEquals(false, IracingWindowsHeaderReader.isStatusConnected(ByteBuffer.allocate(HEADER_SIZE_BYTES - 1)))
    }

    @Test
    fun `バイトオーダーにかかわらずリトルエンディアンで読みpositionを変えない`() {
        val memory = iracingMemory(variables, tickCounts = listOf(1, 9, 3, 4))
        val bigEndian = memory.duplicate().order(ByteOrder.BIG_ENDIAN).position(10)

        assertEquals(9, IracingWindowsHeaderReader.latestTickCount(bigEndian))
        assertEquals(true, IracingWindowsHeaderReader.isStatusConnected(bigEndian))
        assertEquals(10, bigEndian.position())
    }
}
