package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.engine.IracingWindowsVehicleApproachSpeechEvent
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsApproachSideState
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsCarLeftRight
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsSessionState
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsVehicleApproachData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsVehicleApproachReadoutTextKey
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsVehicleApproachState
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsVehicleApproachZone
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.readoutEnabled

private const val APPROACH_DEBOUNCE_MS = 50L
private const val MAX_SAMPLE_GAP_MS = 1_000L
private const val MILLIS_PER_SECOND = 1_000L

// iRacing の `Lap` は開始した周回数のため、レースの1周目は1。
private const val FIRST_LAP = 1

/** 判定結果。次回へ渡す状態と、今回再生するイベントを含む。 */
public data class IracingWindowsVehicleApproachDecision(
    val state: IracingWindowsVehicleApproachState,
    val events: List<IracingWindowsVehicleApproachSpeechEvent> = emptyList(),
)

/** iRacing の `CarLeftRight` の変化と継続時間から、読み上げる車両接近イベントを決定する UseCase。 */
public class DetermineIracingWindowsVehicleApproachReadoutUseCase {
    /**
     * 接近は状況が50ms以上続いてから読み上げる。左右の両側から片側に減った場合は読み上げない。
     * 継続は側ごとに数え、接近と同じく片側だけの状況が50ms以上続いてから読み上げる。両側にいる間は読み上げず消費もしない。
     * 前回の通知から1秒を超えて空いた場合は、切断などで状況が分からないため [state] を破棄する。
     * コース外（[IracingWindowsVehicleApproachData.isOnTrack] が false）や周囲に車がない場合は状態を破棄する。
     * 無効な項目のイベントは返さないが、状態は有効な場合と同じように進める。
     * [skipFirstLap] が true の場合、フォーメーション中と1周目（[currentLap] が1以下）のイベントも同じ扱いで返さない。
     * [currentLap] が分からない（null）場合は、周回を理由にした抑止はしない。
     */
    public fun determineVehicleApproach(
        state: IracingWindowsVehicleApproachState,
        vehicleApproach: IracingWindowsVehicleApproachData,
        enabledStates: Map<ReadoutItemKey, Boolean>,
        sustainedDurationSeconds: Int,
        observedAtMs: Long,
        skipFirstLap: Boolean,
        currentLap: Int?,
    ): IracingWindowsVehicleApproachDecision {
        val zone = vehicleApproach.zone()
        if (zone == IracingWindowsVehicleApproachZone.NONE) {
            return IracingWindowsVehicleApproachDecision(IracingWindowsVehicleApproachState())
        }
        val previous =
            if (observedAtMs - state.lastObservedAtMs > MAX_SAMPLE_GAP_MS) {
                IracingWindowsVehicleApproachState()
            } else {
                state
            }
        val since = if (zone == previous.candidateZone) previous.candidateSinceMs else observedAtMs
        val confirmed = observedAtMs - since >= APPROACH_DEBOUNCE_MS
        val approach = if (confirmed) approachSituation(previous.announcedZone, zone) else null
        var left =
            previous.left.takeIfPresent(zone != IracingWindowsVehicleApproachZone.RIGHT, observedAtMs)
        var right =
            previous.right.takeIfPresent(zone != IracingWindowsVehicleApproachZone.LEFT, observedAtMs)
        val thresholdMs = sustainedDurationSeconds * MILLIS_PER_SECOND
        var sustained: IracingWindowsVehicleApproachReadoutTextKey? = null
        if (confirmed && zone == IracingWindowsVehicleApproachZone.LEFT && left.reaches(thresholdMs, observedAtMs)) {
            left = left?.copy(sustainedAnnounced = true)
            sustained = IracingWindowsVehicleApproachReadoutTextKey.SUSTAINED_LEFT
        }
        if (confirmed && zone == IracingWindowsVehicleApproachZone.RIGHT && right.reaches(thresholdMs, observedAtMs)) {
            right = right?.copy(sustainedAnnounced = true)
            sustained = IracingWindowsVehicleApproachReadoutTextKey.SUSTAINED_RIGHT
        }
        return IracingWindowsVehicleApproachDecision(
            state =
                IracingWindowsVehicleApproachState(
                    announcedZone = if (confirmed) zone else previous.announcedZone,
                    candidateZone = zone,
                    candidateSinceMs = since,
                    left = left,
                    right = right,
                    lastObservedAtMs = observedAtMs,
                ),
            events =
                enabledEvents(
                    approach,
                    sustained,
                    enabledStates,
                    skipped = vehicleApproach.isFirstLapSkipped(skipFirstLap, currentLap),
                ),
        )
    }

    private fun IracingWindowsVehicleApproachData.isFirstLapSkipped(
        skipFirstLap: Boolean,
        currentLap: Int?,
    ): Boolean =
        skipFirstLap &&
            (
                sessionState == IracingWindowsSessionState.PARADE_LAPS ||
                    (currentLap != null && currentLap <= FIRST_LAP)
            )

    private fun enabledEvents(
        approach: IracingWindowsVehicleApproachReadoutTextKey?,
        sustained: IracingWindowsVehicleApproachReadoutTextKey?,
        enabledStates: Map<ReadoutItemKey, Boolean>,
        skipped: Boolean,
    ): List<IracingWindowsVehicleApproachSpeechEvent> {
        if (skipped) return emptyList()
        return listOfNotNull(
            approach?.takeIf { enabledStates.enabled(IracingWindowsReadoutItemKey.VehicleApproach.StartReadout) },
            sustained?.takeIf { enabledStates.enabled(IracingWindowsReadoutItemKey.VehicleApproach.Sustained) },
        ).map { IracingWindowsVehicleApproachSpeechEvent(it) }
    }

    private fun IracingWindowsVehicleApproachData.zone(): IracingWindowsVehicleApproachZone {
        if (!isOnTrack) return IracingWindowsVehicleApproachZone.NONE
        return when (carLeftRight) {
            IracingWindowsCarLeftRight.CAR_LEFT,
            IracingWindowsCarLeftRight.TWO_CARS_LEFT,
            -> IracingWindowsVehicleApproachZone.LEFT

            IracingWindowsCarLeftRight.CAR_RIGHT,
            IracingWindowsCarLeftRight.TWO_CARS_RIGHT,
            -> IracingWindowsVehicleApproachZone.RIGHT

            IracingWindowsCarLeftRight.CAR_LEFT_RIGHT -> IracingWindowsVehicleApproachZone.BOTH

            IracingWindowsCarLeftRight.OFF,
            IracingWindowsCarLeftRight.CLEAR,
            IracingWindowsCarLeftRight.UNKNOWN,
            -> IracingWindowsVehicleApproachZone.NONE
        }
    }

    private fun approachSituation(
        previous: IracingWindowsVehicleApproachZone,
        current: IracingWindowsVehicleApproachZone,
    ): IracingWindowsVehicleApproachReadoutTextKey? =
        when {
            previous == current -> null
            current == IracingWindowsVehicleApproachZone.BOTH -> IracingWindowsVehicleApproachReadoutTextKey.LEFT_RIGHT
            previous == IracingWindowsVehicleApproachZone.BOTH -> null
            current == IracingWindowsVehicleApproachZone.LEFT -> IracingWindowsVehicleApproachReadoutTextKey.LEFT
            else -> IracingWindowsVehicleApproachReadoutTextKey.RIGHT
        }

    private fun IracingWindowsApproachSideState?.takeIfPresent(
        present: Boolean,
        observedAtMs: Long,
    ): IracingWindowsApproachSideState? =
        if (present) this ?: IracingWindowsApproachSideState(startedAtMs = observedAtMs) else null

    private fun IracingWindowsApproachSideState?.reaches(
        thresholdMs: Long,
        observedAtMs: Long,
    ): Boolean = this != null && !sustainedAnnounced && observedAtMs - startedAtMs >= thresholdMs

    private fun Map<ReadoutItemKey, Boolean>.enabled(key: ReadoutItemKey): Boolean =
        readoutEnabled(IracingWindowsReadoutItemKey.VehicleApproach.Root) && readoutEnabled(key)
}
