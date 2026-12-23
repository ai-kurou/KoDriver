package kurou.kodriver.core.iracingwindowsdata.parser

import java.nio.ByteBuffer
import java.nio.ByteOrder

internal data class TestVariable(
    val name: String,
    val type: IracingWindowsVariableType,
    val offset: Int,
    val count: Int = 1,
    val rawType: Int = type.rawValue,
)

internal const val TEST_VAR_HEADER_OFFSET = 128
internal const val TEST_BUF_LEN = 64

/**
 * テスト用に iRacing の共有メモリを組み立てる。
 * 変数ヘッダーは [TEST_VAR_HEADER_OFFSET] から並び、各 `varBuf` のデータはその後ろに [TEST_BUF_LEN] バイトずつ置く。
 */
internal fun iracingMemory(
    variables: List<TestVariable>,
    tickCounts: List<Int> = listOf(1, 2, 3, 4),
    status: Int = STATUS_CONNECTED,
    tickRate: Int = 60,
    byteOrder: ByteOrder = ByteOrder.LITTLE_ENDIAN,
    varHeaderOffset: Int = TEST_VAR_HEADER_OFFSET,
): ByteBuffer {
    val buffersStart = varHeaderOffset + variables.size * VAR_HEADER_SIZE_BYTES
    val buffer = ByteBuffer.allocate(buffersStart + tickCounts.size * TEST_BUF_LEN).order(byteOrder)
    buffer.putInt(0, 2)
    buffer.putInt(HEADER_OFFSET_STATUS, status)
    buffer.putInt(HEADER_OFFSET_TICK_RATE, tickRate)
    buffer.putInt(HEADER_OFFSET_NUM_VARS, variables.size)
    buffer.putInt(HEADER_OFFSET_VAR_HEADER_OFFSET, varHeaderOffset)
    buffer.putInt(HEADER_OFFSET_NUM_BUF, tickCounts.size)
    buffer.putInt(HEADER_OFFSET_BUF_LEN, TEST_BUF_LEN)
    tickCounts.forEachIndexed { i, tickCount ->
        val base = HEADER_OFFSET_VAR_BUF + i * VAR_BUF_STRIDE
        buffer.putInt(base + VAR_BUF_OFFSET_TICK_COUNT, tickCount)
        buffer.putInt(base + VAR_BUF_OFFSET_BUF_OFFSET, buffersStart + i * TEST_BUF_LEN)
    }
    variables.forEachIndexed { i, variable -> buffer.putVariableHeader(varHeaderOffset, i, variable) }
    return buffer
}

internal fun ByteBuffer.putVariableHeader(
    varHeaderOffset: Int,
    index: Int,
    variable: TestVariable,
) {
    val base = varHeaderOffset + index * VAR_HEADER_SIZE_BYTES
    putInt(base + VAR_HEADER_OFFSET_TYPE, variable.rawType)
    putInt(base + VAR_HEADER_OFFSET_OFFSET, variable.offset)
    putInt(base + VAR_HEADER_OFFSET_COUNT, variable.count)
    val name = variable.name.toByteArray(Charsets.US_ASCII)
    name.forEachIndexed { i, byte -> put(base + VAR_HEADER_OFFSET_NAME + i, byte) }
    // 32 バイトちょうどの名前には終端の 0 が入らない。
    (name.size until VAR_HEADER_NAME_LENGTH).forEach { put(base + VAR_HEADER_OFFSET_NAME + it, 0) }
}

/** [bufferIndex] 番目の `varBuf` のデータ領域の位置を返す。 */
internal fun ByteBuffer.bufferStart(bufferIndex: Int): Int =
    getInt(HEADER_OFFSET_VAR_BUF + bufferIndex * VAR_BUF_STRIDE + VAR_BUF_OFFSET_BUF_OFFSET)
