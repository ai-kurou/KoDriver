package kurou.kodriver.core.iracingwindowsdata.parser

/** iRacing が共有メモリに付ける名前。 */
internal const val IRACING_SHARED_MEMORY_NAME = "Local\\IRSDKMemMapFileName"

/**
 * 共有メモリのサイズの候補（pyirsdk などの実装が使う値）。
 * 公式 SDK（`irsdk_defines.h`）または実機での確認は未実施。
 */
internal const val IRACING_SHARED_MEMORY_SIZE_BYTES = 1164 * 1024

// ヘッダー（irsdk_header）のオフセット。すべてリトルエンディアンの Int。
internal const val HEADER_OFFSET_STATUS = 4
internal const val HEADER_OFFSET_NUM_VARS = 24
internal const val HEADER_OFFSET_VAR_HEADER_OFFSET = 28
internal const val HEADER_OFFSET_NUM_BUF = 32
internal const val HEADER_OFFSET_BUF_LEN = 36
internal const val HEADER_OFFSET_VAR_BUF = 48

/** `varBuf` 1つ（`tickCount` と `bufOffset`）のバイト数と、その中のオフセット。 */
internal const val VAR_BUF_STRIDE = 16
internal const val VAR_BUF_OFFSET_TICK_COUNT = 0
internal const val VAR_BUF_OFFSET_BUF_OFFSET = 4

// 書き込みの開始前に更新される tick 番号。SDK 1.20 より前の形式では 0。
internal const val VAR_BUF_OFFSET_TICK_COUNT_BEGIN = 8

/** `varBuf` の最大数。 */
internal const val MAX_VAR_BUFS = 4

internal const val HEADER_SIZE_BYTES = HEADER_OFFSET_VAR_BUF + VAR_BUF_STRIDE * MAX_VAR_BUFS

/** `status` の接続ビット（`irsdk_stConnected`）。 */
internal const val STATUS_CONNECTED = 1

// 変数ヘッダー（irsdk_varHeader）の大きさと、その中のオフセット。
internal const val VAR_HEADER_SIZE_BYTES = 144
internal const val VAR_HEADER_OFFSET_TYPE = 0
internal const val VAR_HEADER_OFFSET_OFFSET = 4
internal const val VAR_HEADER_OFFSET_COUNT = 8
internal const val VAR_HEADER_OFFSET_NAME = 16
internal const val VAR_HEADER_NAME_LENGTH = 32

/** 変数の型（`irsdk_VarType`）と1要素のバイト数。 */
internal enum class IracingWindowsVariableType(
    val rawValue: Int,
    val byteSize: Int,
) {
    CHAR(rawValue = 0, byteSize = 1),
    BOOL(rawValue = 1, byteSize = 1),
    INT(rawValue = 2, byteSize = 4),
    BIT_FIELD(rawValue = 3, byteSize = 4),
    FLOAT(rawValue = 4, byteSize = 4),
    DOUBLE(rawValue = 5, byteSize = 8),
    ;

    companion object {
        fun fromRawValue(rawValue: Int): IracingWindowsVariableType? = entries.firstOrNull { it.rawValue == rawValue }
    }
}
