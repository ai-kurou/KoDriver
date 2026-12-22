package kurou.kodriver.core.iracingwindowsdata.parser

import java.nio.ByteBuffer

/**
 * 共有メモリ1回分の読み取り結果。ヘッダーと、`tickCount` が最大のバッファから名前で値を引く。
 *
 * 変数が見つからない、型が違う、配列の範囲外、バッファの外にはみ出す場合は null を返す
 * （iRacing のバージョンで変数が増減するため）。
 */
internal class IracingWindowsFrame(
    private val buffer: ByteBuffer,
    val header: IracingWindowsHeader,
    private val variables: Map<String, IracingWindowsVariable>,
) {
    /**
     * [block] で値を読む前後で最新バッファの `tickCount` が変わっていたら、書き換えの途中で読んだ可能性があるため
     * 結果を捨てて null を返す。
     */
    fun <T : Any> read(block: IracingWindowsFrame.() -> T?): T? {
        val before = currentTickCount()
        val result = block()
        return result.takeIf { currentTickCount() == before }
    }

    fun getInt(
        name: String,
        index: Int = 0,
    ): Int? = value(name, IracingWindowsVariableType.INT, index) { position -> getInt(position) }

    fun getBitField(
        name: String,
        index: Int = 0,
    ): Int? = value(name, IracingWindowsVariableType.BIT_FIELD, index) { position -> getInt(position) }

    fun getFloat(
        name: String,
        index: Int = 0,
    ): Float? = value(name, IracingWindowsVariableType.FLOAT, index) { position -> getFloat(position) }

    fun getDouble(
        name: String,
        index: Int = 0,
    ): Double? = value(name, IracingWindowsVariableType.DOUBLE, index) { position -> getDouble(position) }

    fun getBoolean(
        name: String,
        index: Int = 0,
    ): Boolean? = value(name, IracingWindowsVariableType.BOOL, index) { position -> get(position) != 0.toByte() }

    private fun currentTickCount(): Int =
        buffer.getInt(HEADER_OFFSET_VAR_BUF + header.latestIndex * VAR_BUF_STRIDE + VAR_BUF_OFFSET_TICK_COUNT)

    private inline fun <T> value(
        name: String,
        type: IracingWindowsVariableType,
        index: Int,
        reader: ByteBuffer.(Int) -> T,
    ): T? {
        val variable = variables[name]?.takeIf { it.type == type && index in 0 until it.count } ?: return null
        val offsetInBuffer = variable.offset.toLong() + index.toLong() * type.byteSize
        if (variable.offset < 0 || offsetInBuffer + type.byteSize > header.bufLen) return null
        return buffer.reader(header.latestVarBuf.offset + offsetInBuffer.toInt())
    }
}
