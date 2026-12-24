package kurou.kodriver.domain.iracingwindows.model

import kotlinx.serialization.Serializable

/** 左右の並走状況。同じ側に2台いる場合も1台と同じ扱いにする。 */
@Serializable
public enum class IracingWindowsVehicleApproachZone {
    NONE,
    LEFT,
    RIGHT,
    BOTH,
}

/** 片側に車がいる状態の開始時刻と、継続の読み上げを消費したかどうか。 */
@Serializable
public data class IracingWindowsApproachSideState(
    val startedAtMs: Long,
    val sustainedAnnounced: Boolean = false,
)

/**
 * 車両接近の判定に引き継ぐ状態。
 * [announcedZone] は直近に確定した状況、[candidateZone] は [candidateSinceMs] から続いている確定前の状況。
 * [lastObservedAtMs] は直近の通知の時刻。
 */
@Serializable
public data class IracingWindowsVehicleApproachState(
    val announcedZone: IracingWindowsVehicleApproachZone = IracingWindowsVehicleApproachZone.NONE,
    val candidateZone: IracingWindowsVehicleApproachZone = IracingWindowsVehicleApproachZone.NONE,
    val candidateSinceMs: Long = 0L,
    val left: IracingWindowsApproachSideState? = null,
    val right: IracingWindowsApproachSideState? = null,
    val lastObservedAtMs: Long = 0L,
)
