package kurou.kodriver.core.iracingwindowsdata.parser

import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class IracingWindowsLayoutParserTest {
    private val variables =
        listOf(
            TestVariable("Speed", IracingWindowsVariableType.FLOAT, offset = 0),
            TestVariable("Lap", IracingWindowsVariableType.INT, offset = 4),
            TestVariable("SessionFlags", IracingWindowsVariableType.BIT_FIELD, offset = 8),
            TestVariable("IsOnTrack", IracingWindowsVariableType.BOOL, offset = 12),
            TestVariable("SessionTime", IracingWindowsVariableType.DOUBLE, offset = 16),
            TestVariable("CarIdxLap", IracingWindowsVariableType.INT, offset = 24, count = 3),
        )

    @Test
    fun `ヘッダーの状態とtickRateと接続ビットを読み取る`() {
        val connected = IracingWindowsLayoutParser().parse(iracingMemory(variables, status = 0b101, tickRate = 60))
        val disconnected = IracingWindowsLayoutParser().parse(iracingMemory(variables, status = 0b110))

        assertEquals(0b101, connected?.header?.status)
        assertEquals(60, connected?.header?.tickRate)
        assertEquals(true, connected?.header?.isConnected)
        assertEquals(false, disconnected?.header?.isConnected)
    }

    @Test
    fun `tickCountが最大のバッファを最新として選ぶ`() {
        // 番号が一周した場合（最大が先頭や途中にある場合）と、numBufより後ろの枠を無視する場合を含む。
        listOf(
            listOf(1, 2, 3, 4) to 3,
            listOf(8, 6, 7, 5) to 0,
            listOf(5, 9, 7, 8) to 1,
            listOf(7, 7, 6, 5) to 0,
            listOf(1, 5, 3) to 1,
        ).forEach { (tickCounts, expectedIndex) ->
            val memory = iracingMemory(variables, tickCounts = tickCounts)
            val frame = assertNotNull(IracingWindowsLayoutParser().parse(memory), "tickCounts: $tickCounts")

            assertEquals(expectedIndex, frame.header.latestIndex, "tickCounts: $tickCounts")
            assertEquals(tickCounts[expectedIndex], frame.header.latestVarBuf.tickCount, "tickCounts: $tickCounts")
            assertEquals(memory.bufferStart(expectedIndex), frame.header.latestVarBuf.offset, "tickCounts: $tickCounts")
        }
    }

    @Test
    fun `最新バッファから型ごとの値を名前で読み取る`() {
        val memory = iracingMemory(variables, tickCounts = listOf(10, 30, 20, 5))
        // 最新ではないバッファには別の値を入れ、取り違えていないことを確かめる。
        listOf(0, 2, 3).forEach { memory.putFloat(memory.bufferStart(it), -1f) }
        val latest = memory.bufferStart(1)
        memory.putFloat(latest, 55.5f)
        memory.putInt(latest + 4, 7)
        memory.putInt(latest + 8, 0x0001_0004)
        memory.put(latest + 12, 1)
        memory.putDouble(latest + 16, 1234.5)
        listOf(11, 22, 33).forEachIndexed { i, lap -> memory.putInt(latest + 24 + i * 4, lap) }

        val frame = assertNotNull(IracingWindowsLayoutParser().parse(memory))

        assertEquals(55.5f, frame.getFloat("Speed"))
        assertEquals(7, frame.getInt("Lap"))
        assertEquals(0x0001_0004, frame.getBitField("SessionFlags"))
        assertEquals(true, frame.getBoolean("IsOnTrack"))
        assertEquals(1234.5, frame.getDouble("SessionTime"))
        assertEquals(listOf(11, 22, 33), (0..2).map { frame.getInt("CarIdxLap", it) })
        memory.put(latest + 12, 0)
        assertEquals(false, frame.getBoolean("IsOnTrack"))
    }

    @Test
    fun `存在しない変数と型が違う変数と範囲外のindexはnullになる`() {
        val frame = assertNotNull(IracingWindowsLayoutParser().parse(iracingMemory(variables)))

        assertNull(frame.getFloat("Unknown"))
        assertNull(frame.getInt("Speed"))
        assertNull(frame.getFloat("Lap"))
        assertNull(frame.getBitField("Lap"))
        assertNull(frame.getDouble("Speed"))
        assertNull(frame.getBoolean("Lap"))
        assertNull(frame.getInt("Lap", 1))
        assertNull(frame.getInt("CarIdxLap", 3))
        assertNull(frame.getInt("CarIdxLap", -1))
        assertNotNull(frame.getInt("CarIdxLap", 2))
    }

    @Test
    fun `バッファの外にはみ出す変数や負のオフセットの変数はnullになる`() {
        val frame =
            assertNotNull(
                IracingWindowsLayoutParser().parse(
                    iracingMemory(
                        listOf(
                            TestVariable("Last", IracingWindowsVariableType.INT, offset = TEST_BUF_LEN - 4),
                            TestVariable("Over", IracingWindowsVariableType.INT, offset = TEST_BUF_LEN - 3),
                            TestVariable("Array", IracingWindowsVariableType.INT, offset = TEST_BUF_LEN - 8, count = 3),
                            TestVariable("Negative", IracingWindowsVariableType.INT, offset = -4),
                        ),
                    ),
                ),
            )

        assertNotNull(frame.getInt("Last"))
        assertNull(frame.getInt("Over"))
        assertNotNull(frame.getInt("Array", 1))
        assertNull(frame.getInt("Array", 2))
        assertNull(frame.getInt("Negative"))
    }

    @Test
    fun `型が未知の変数と名前のない変数は引けず同じ名前は先のものを使う`() {
        val frame =
            assertNotNull(
                IracingWindowsLayoutParser().parse(
                    iracingMemory(
                        listOf(
                            TestVariable("Unknown", IracingWindowsVariableType.INT, offset = 0, rawType = 99),
                            TestVariable("", IracingWindowsVariableType.INT, offset = 4),
                            TestVariable("Dup", IracingWindowsVariableType.INT, offset = 8),
                            TestVariable("Dup", IracingWindowsVariableType.FLOAT, offset = 12),
                        ),
                    ),
                ),
            )

        assertNull(frame.getInt("Unknown"))
        assertNull(frame.getInt(""))
        assertNotNull(frame.getInt("Dup"))
        assertNull(frame.getFloat("Dup"))
    }

    @Test
    fun `32バイトちょうどの名前も読み取る`() {
        val name = "N".repeat(VAR_HEADER_NAME_LENGTH)
        val frame =
            assertNotNull(
                IracingWindowsLayoutParser().parse(
                    iracingMemory(listOf(TestVariable(name, IracingWindowsVariableType.INT, offset = 0))),
                ),
            )

        assertNotNull(frame.getInt(name))
    }

    @Test
    fun `読み取り中にtickCountが変わったら結果を捨てる`() {
        val memory = iracingMemory(variables, tickCounts = listOf(1, 2, 3, 4))
        val frame = assertNotNull(IracingWindowsLayoutParser().parse(memory))
        val tickCountOffset = HEADER_OFFSET_VAR_BUF + 3 * VAR_BUF_STRIDE + VAR_BUF_OFFSET_TICK_COUNT

        assertEquals(0, frame.read { getInt("Lap") })
        assertNull(frame.read<Int> { null })
        assertNull(
            frame.read {
                memory.putInt(tickCountOffset, 5)
                getInt("Lap")
            },
        )
    }

    @Test
    fun `ヘッダーや変数ヘッダーが範囲外の共有メモリはnullになる`() {
        val parser = IracingWindowsLayoutParser()
        val valid = iracingMemory(variables)
        val capacity = valid.capacity()
        val cases =
            mapOf<String, (ByteBuffer) -> Unit>(
                "numBufが0" to { it.putInt(HEADER_OFFSET_NUM_BUF, 0) },
                "numBufが5" to { it.putInt(HEADER_OFFSET_NUM_BUF, 5) },
                "numVarsが負" to { it.putInt(HEADER_OFFSET_NUM_VARS, -1) },
                "varHeaderOffsetが負" to { it.putInt(HEADER_OFFSET_VAR_HEADER_OFFSET, -1) },
                "bufLenが負" to { it.putInt(HEADER_OFFSET_BUF_LEN, -1) },
                "変数ヘッダーが領域の外" to { it.putInt(HEADER_OFFSET_NUM_VARS, 1_000) },
                "変数ヘッダーの終端がIntを超える" to { it.putInt(HEADER_OFFSET_VAR_HEADER_OFFSET, Int.MAX_VALUE) },
                "最新バッファのoffsetが負" to { it.putInt(HEADER_OFFSET_VAR_BUF + 3 * VAR_BUF_STRIDE + 4, -1) },
                "最新バッファが領域の外" to { it.putInt(HEADER_OFFSET_BUF_LEN, capacity) },
            )

        cases.forEach { (label, mutate) ->
            val memory = iracingMemory(variables).also(mutate)
            assertNull(parser.parse(memory), label)
        }
        assertNull(parser.parse(ByteBuffer.allocate(HEADER_SIZE_BYTES - 1)))
        assertNotNull(parser.parse(valid))
    }

    @Test
    fun `limitより後ろに及ぶ共有メモリは例外にせずnullになる`() {
        val parser = IracingWindowsLayoutParser()
        val memory = iracingMemory(variables)
        val tableEnd = TEST_VAR_HEADER_OFFSET + variables.size * VAR_HEADER_SIZE_BYTES
        val latestEnd = memory.bufferStart(3) + TEST_BUF_LEN

        // 全体が limit に収まる場合は読める。
        assertNotNull(parser.parse(memory.duplicate().limit(latestEnd)))
        mapOf(
            "ヘッダーが limit の外" to HEADER_SIZE_BYTES - 1,
            "変数ヘッダーが limit の外" to tableEnd - 1,
            "最新バッファが limit の外" to latestEnd - 1,
        ).forEach { (label, limit) ->
            assertNull(parser.parse(memory.duplicate().limit(limit)), label)
        }
    }

    @Test
    fun `バイトオーダーがビッグエンディアンの場合もリトルエンディアンで読み取る`() {
        val memory = iracingMemory(variables, byteOrder = ByteOrder.LITTLE_ENDIAN)
        memory.putFloat(memory.bufferStart(3), 12.5f)
        val bigEndianView = memory.duplicate().order(ByteOrder.BIG_ENDIAN)

        val frame = assertNotNull(IracingWindowsLayoutParser().parse(bigEndianView))

        assertEquals(12.5f, frame.getFloat("Speed"))
        assertTrue(frame.header.isConnected)
    }

    @Test
    fun `変数表はnumVarsとvarHeaderOffsetが変わったときだけ作り直す`() {
        val parser = IracingWindowsLayoutParser()
        val memory = iracingMemory(variables)
        assertNotNull(parser.parse(memory)?.getFloat("Speed"))

        // 同じ numVars・varHeaderOffset のまま名前を書き換えても、作り直さないので以前の表のまま引く。
        memory.putVariableHeader(
            TEST_VAR_HEADER_OFFSET,
            0,
            TestVariable("Renamed", IracingWindowsVariableType.FLOAT, offset = 0),
        )
        val stale = assertNotNull(parser.parse(memory))
        assertNotNull(stale.getFloat("Speed"))
        assertNull(stale.getFloat("Renamed"))

        // numVars が変わると作り直す。
        val grown = iracingMemory(variables + TestVariable("Extra", IracingWindowsVariableType.INT, offset = 40))
        val rebuilt = assertNotNull(parser.parse(grown))
        assertNotNull(rebuilt.getInt("Extra"))

        // varHeaderOffset が変わると、同じ numVars でも作り直す。
        val moved =
            iracingMemory(
                variables + TestVariable("Extra", IracingWindowsVariableType.INT, offset = 40),
                varHeaderOffset = TEST_VAR_HEADER_OFFSET * 2,
            ).also {
                it.putVariableHeader(
                    TEST_VAR_HEADER_OFFSET * 2,
                    0,
                    TestVariable("Renamed", IracingWindowsVariableType.FLOAT, offset = 0),
                )
            }
        val movedFrame = assertNotNull(parser.parse(moved))
        assertNotNull(movedFrame.getFloat("Renamed"))
        assertNull(movedFrame.getFloat("Speed"))
    }
}
