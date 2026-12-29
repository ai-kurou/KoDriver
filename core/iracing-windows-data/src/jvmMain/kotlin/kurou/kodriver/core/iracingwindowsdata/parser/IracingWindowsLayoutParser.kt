package kurou.kodriver.core.iracingwindowsdata.parser

import java.nio.ByteBuffer
import java.nio.ByteOrder

/** 変数ヘッダー1つ分。値は最新バッファの先頭から [offset] バイト目に、[count] 個並ぶ。 */
internal data class IracingWindowsVariable(
    val type: IracingWindowsVariableType,
    val offset: Int,
    val count: Int,
)

/**
 * iRacing の共有メモリ（可変レイアウト）のヘッダーと変数ヘッダーを読み取る。
 *
 * 変数名からオフセットへの表は、変数ヘッダー領域の内容が前回から変わったときだけ作り直す。
 * 状態を持つので、1つの共有メモリにつき1つのインスタンスを使い、複数スレッドから同時に呼ばない。
 */
internal class IracingWindowsLayoutParser {
    private var cachedVarHeaders: ByteBuffer? = null
    private var cachedVariables: Map<String, IracingWindowsVariable> = emptyMap()

    /** ヘッダーや変数ヘッダーが範囲外などで読めない場合は null を返す。 */
    fun parse(source: ByteBuffer): IracingWindowsFrame? {
        val buffer = source.duplicate().order(ByteOrder.LITTLE_ENDIAN)
        val header = readHeader(buffer) ?: return null
        val varHeaders = buffer.varHeaders(header)
        // 数と開始位置が同じまま並びが変わることもあるため、内容を比べる。
        if (varHeaders != cachedVarHeaders) {
            cachedVariables = readVariables(buffer, header)
            // 共有メモリは書き換わるため、比較用には複製を持つ。
            cachedVarHeaders = ByteBuffer.allocate(varHeaders.remaining()).put(varHeaders.duplicate()).apply { flip() }
        }
        return IracingWindowsFrame(buffer, header, cachedVariables)
    }

    private fun readHeader(buffer: ByteBuffer): IracingWindowsHeader? {
        if (buffer.limit() < HEADER_SIZE_BYTES) return null
        val numBuf = buffer.getInt(HEADER_OFFSET_NUM_BUF)
        val numVars = buffer.getInt(HEADER_OFFSET_NUM_VARS)
        val varHeaderOffset = buffer.getInt(HEADER_OFFSET_VAR_HEADER_OFFSET)
        val bufLen = buffer.getInt(HEADER_OFFSET_BUF_LEN)
        if (numBuf !in 1..MAX_VAR_BUFS || numVars < 0 || varHeaderOffset < 0 || bufLen < 0) return null
        val varHeadersEnd = varHeaderOffset.toLong() + numVars.toLong() * VAR_HEADER_SIZE_BYTES
        if (varHeadersEnd > buffer.limit()) return null
        val header =
            IracingWindowsHeader(
                status = buffer.getInt(HEADER_OFFSET_STATUS),
                numVars = numVars,
                varHeaderOffset = varHeaderOffset,
                bufLen = bufLen,
                varBufs =
                    List(numBuf) { i ->
                        val base = HEADER_OFFSET_VAR_BUF + i * VAR_BUF_STRIDE
                        IracingWindowsVarBuf(
                            tickCount = buffer.getInt(base + VAR_BUF_OFFSET_TICK_COUNT),
                            offset = buffer.getInt(base + VAR_BUF_OFFSET_BUF_OFFSET),
                        )
                    },
            )
        val latest = header.latestVarBuf
        val latestEnd = latest.offset.toLong() + bufLen
        return header.takeIf { latest.offset >= 0 && latestEnd <= buffer.limit() }
    }

    private fun ByteBuffer.varHeaders(header: IracingWindowsHeader): ByteBuffer =
        duplicate()
            .limit(header.varHeaderOffset + header.numVars * VAR_HEADER_SIZE_BYTES)
            .position(header.varHeaderOffset)

    private fun readVariables(
        buffer: ByteBuffer,
        header: IracingWindowsHeader,
    ): Map<String, IracingWindowsVariable> {
        val variables = mutableMapOf<String, IracingWindowsVariable>()
        repeat(header.numVars) { i ->
            val base = header.varHeaderOffset + i * VAR_HEADER_SIZE_BYTES
            val type = IracingWindowsVariableType.fromRawValue(buffer.getInt(base + VAR_HEADER_OFFSET_TYPE))
            val name = buffer.readName(base + VAR_HEADER_OFFSET_NAME)
            // 型が分からない変数や名前のない変数は引けないので表に入れない。同じ名前が並ぶ場合は先のものを使う。
            if (type != null && name.isNotEmpty() && name !in variables) {
                variables[name] =
                    IracingWindowsVariable(
                        type = type,
                        offset = buffer.getInt(base + VAR_HEADER_OFFSET_OFFSET),
                        count = buffer.getInt(base + VAR_HEADER_OFFSET_COUNT),
                    )
            }
        }
        return variables
    }

    // 終端の 0 までを ASCII として読む。終端がなければ領域の最後まで読む。
    private fun ByteBuffer.readName(start: Int): String {
        val bytes = ByteArray(VAR_HEADER_NAME_LENGTH) { get(start + it) }
        val length = bytes.indexOf(0).takeIf { it >= 0 } ?: VAR_HEADER_NAME_LENGTH
        return String(bytes, 0, length, Charsets.US_ASCII)
    }
}
