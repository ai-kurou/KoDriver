package kurou.kodriver.core.iracingwindowsdata.parser

/** `varBuf` 1つ分。`tickCount` はそのバッファが書かれた時点の通し番号、`offset` は共有メモリ先頭からの位置。 */
internal data class IracingWindowsVarBuf(
    val tickCount: Int,
    val offset: Int,
)

/** 共有メモリ先頭のヘッダーのうち、読み取りに使う値。 */
internal data class IracingWindowsHeader(
    val status: Int,
    val tickRate: Int,
    val numVars: Int,
    val varHeaderOffset: Int,
    val bufLen: Int,
    val varBufs: List<IracingWindowsVarBuf>,
) {
    val isConnected: Boolean get() = status and STATUS_CONNECTED != 0

    /** `tickCount` が最大の `varBuf` の番号。同じ値が並ぶ場合は若い番号を選ぶ。 */
    val latestIndex: Int = varBufs.indices.maxBy { varBufs[it].tickCount }

    val latestVarBuf: IracingWindowsVarBuf get() = varBufs[latestIndex]
}
