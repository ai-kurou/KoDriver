package kurou.kodriver.domain.lmuwindows.model

import kotlinx.serialization.Serializable

@Serializable
public data class LmuWindowsRaceFlagsData(
    // セッション全体の進行状態。例: ガレージ、グリッド、走行中、終了後。
    val gamePhase: SessionPhase,
    // セッション全体のイエローフラッグ状態。イエローフラッグなし/FCY準備中/ピットクローズ等を表す。
    val yellowFlagState: SessionYellowFlagState,
    // 各セクターのフラッグ状態。0番目=セクター1、1番目=セクター2、2番目=セクター3。
    val sectorFlags: List<SectorFlagState>,
    // プレイヤー車両個別に出ているフラッグ指示。追い越し指示やペナルティ指示など。
    val playerFlag: PrimaryFlag,
    // プレイヤー車両がイエローフラッグ制御下にあるかどうか。
    val playerUnderYellow: Boolean,
    // プレイヤー車両の完走状態。値を送らない旧バージョンのサーバーから受信した場合は NONE。
    val playerFinishStatus: FinishStatus = FinishStatus.NONE,
)

// LMU shared memory の VehicleScoringInfo.mFinishStatus に対応する値。
@Serializable
public enum class FinishStatus(
    public val rawValue: Int,
) {
    NONE(0),
    FINISHED(1),
    DNF(2),
    DQ(3),
    UNKNOWN(Int.MIN_VALUE),
    ;

    public companion object {
        public fun fromRaw(value: Int): FinishStatus = entries.firstOrNull { it.rawValue == value } ?: UNKNOWN
    }
}

// LMU shared memory の ScoringInfo.mGamePhase に対応する値。
// pyLMUSharedMemory lmu_enum.py の LMUGamePhase に基づく（値 0〜9）。
@Serializable
public enum class SessionPhase(
    public val rawValue: Int,
) {
    GARAGE(0),
    WARM_UP(1),
    GRID_WALK(2),
    FORMATION(3),
    COUNTDOWN(4),
    GREEN_FLAG(5),
    FULL_COURSE_YELLOW(6),
    RED_FLAG(7),
    SESSION_OVER(8),
    PAUSED_OR_HEARTBEAT(9),
    UNKNOWN(Int.MIN_VALUE),
    ;

    public companion object {
        public fun fromRaw(value: Int): SessionPhase = entries.firstOrNull { it.rawValue == value } ?: UNKNOWN
    }
}

// rFactor/rF2 系 shared memory の ScoringInfo.mYellowFlagState に対応する値。
@Serializable
public enum class SessionYellowFlagState(
    public val rawValue: Int,
) {
    INVALID(-1),
    NONE(0),
    PENDING(1),
    PIT_CLOSED(2),
    PIT_LEAD_LAP(3),
    PIT_OPEN(4),
    LAST_LAP(5),
    RESUME(6),
    RACE_HALT(7),
    UNKNOWN(Int.MIN_VALUE),
    ;

    public companion object {
        public fun fromRaw(value: Int): SessionYellowFlagState = entries.firstOrNull { it.rawValue == value } ?: UNKNOWN
    }
}

// shared memory の ScoringInfo.mSectorFlag[3] に対応する値。
// 通常は 0=クリア、1=イエローフラッグとして使われるため、その前提で enum 化している。
@Serializable
public enum class SectorFlagState(
    public val rawValue: Int,
) {
    CLEAR(0),
    YELLOW(1),
    UNKNOWN(Int.MIN_VALUE),
    ;

    public companion object {
        public fun fromRaw(value: Int): SectorFlagState = entries.firstOrNull { it.rawValue == value } ?: UNKNOWN
    }
}

// LMU shared memory の VehicleScoringInfo.mFlag に対応する値。
// pyLMUSharedMemory lmu_enum.py の LMUPrimaryFlag に基づく（Green=0, Blue=6 の2値のみ）。
@Serializable
public enum class PrimaryFlag(
    public val rawValue: Int,
) {
    GREEN(0),
    BLUE(6),
    UNKNOWN(Int.MIN_VALUE),
    ;

    public companion object {
        public fun fromRaw(value: Int): PrimaryFlag = entries.firstOrNull { it.rawValue == value } ?: UNKNOWN
    }
}
