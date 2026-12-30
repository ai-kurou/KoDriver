package kurou.kodriver.domain.iracingwindows.model

import kotlinx.serialization.Serializable

/**
 * iRacing の状態。共有メモリのヘッダーの `status`・最新バッファの `tickCount` と、
 * 変数 `SessionState`・`IsOnTrack`・`IsInGarage`・`OnPitRoad`・`SessionFlags`・`CarLeftRight`・`EngineWarnings`・
 * `PlayerCarMyIncidentCount`・`PlayerCarDriverIncidentCount`・`PlayerCarTeamIncidentCount`・`Speed` から作る。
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
    /** `CarLeftRight`（左右の並走車）。旧版のサーバーは配信しないため、既定値を持つ。 */
    val carLeftRight: IracingWindowsCarLeftRight = IracingWindowsCarLeftRight.OFF,
    /** `EngineWarnings`（`irsdk_EngineWarnings`）のビット値そのまま。旧版のサーバーは配信しないため、既定値を持つ。 */
    val engineWarnings: Int = 0,
    /** `PlayerCarMyIncidentCount`（自分のインシデント数）。旧版のサーバーは配信しないため、既定値を持つ。 */
    val myIncidentCount: Int = 0,
    /** `PlayerCarDriverIncidentCount`（チームの現ドライバーのインシデント数）。旧版のサーバーは配信しないため、既定値を持つ。 */
    val driverIncidentCount: Int = 0,
    /** `PlayerCarTeamIncidentCount`（チームのインシデント数）。旧版のサーバーは配信しないため、既定値を持つ。 */
    val teamIncidentCount: Int = 0,
    /**
     * 変数 `Speed`（m/s）。ピットロードの状態と同じフレームの速度で判定するために持つ。
     * 旧版のサーバーは配信しないため、既定値を持つ。
     */
    val speedMetersPerSecond: Float = 0f,
)

/** 変数 `CarLeftRight`（`irsdk_CarLeftRight`）。 */
@Serializable
public enum class IracingWindowsCarLeftRight(
    public val rawValue: Int,
) {
    OFF(0),
    CLEAR(1),
    CAR_LEFT(2),
    CAR_RIGHT(3),
    CAR_LEFT_RIGHT(4),
    TWO_CARS_LEFT(5),
    TWO_CARS_RIGHT(6),
    UNKNOWN(Int.MIN_VALUE),
    ;

    public companion object {
        /** 定義済みの値は対応する状態に、未定義の値は [UNKNOWN] にする。 */
        public fun fromRaw(value: Int): IracingWindowsCarLeftRight =
            entries.firstOrNull { it.rawValue == value } ?: UNKNOWN
    }
}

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
