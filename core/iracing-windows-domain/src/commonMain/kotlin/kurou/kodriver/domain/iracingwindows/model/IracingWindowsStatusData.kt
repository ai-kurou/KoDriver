package kurou.kodriver.domain.iracingwindows.model

import kotlinx.serialization.Serializable

/**
 * iRacing の状態。共有メモリのヘッダーの `status`・最新バッファの `tickCount` と、
 * 変数 `SessionState`・`IsOnTrack`・`IsInGarage`・`OnPitRoad`・`SessionFlags` から作る。
 * 共有メモリに変数がない場合は、型ごとの初期値（false・0・[IracingWindowsSessionState.INVALID]）になる。
 */
@Serializable
public data class IracingWindowsStatusData(
    /** ヘッダーの `status` に接続ビット（`irsdk_stConnected`）が立っているか。 */
    val isConnected: Boolean,
    /** 最新バッファの `tickCount`。iRacing が動いている間は進む。 */
    val tickCount: Int,
    val sessionState: IracingWindowsSessionState,
    val isOnTrack: Boolean,
    val isInGarage: Boolean,
    val onPitRoad: Boolean,
    /** `SessionFlags`（`irsdk_Flags`）のビット値そのまま。 */
    val sessionFlags: Int,
)

/** 変数 `SessionState`（`irsdk_SessionState`）。 */
@Serializable
public enum class IracingWindowsSessionState(
    public val rawValue: Int,
) {
    INVALID(0),
    GET_IN_CAR(1),
    WARMUP(2),
    PARADE_LAPS(3),
    RACING(4),
    CHECKERED(5),
    COOL_DOWN(6),
    UNKNOWN(Int.MIN_VALUE),
    ;

    public companion object {
        /** 定義済みの値は対応する状態に、未定義の値は [UNKNOWN] にする。 */
        public fun fromRaw(value: Int): IracingWindowsSessionState =
            entries.firstOrNull { it.rawValue == value } ?: UNKNOWN
    }
}
