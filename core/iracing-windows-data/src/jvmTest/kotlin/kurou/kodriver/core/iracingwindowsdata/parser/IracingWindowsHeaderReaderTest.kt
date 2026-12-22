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
