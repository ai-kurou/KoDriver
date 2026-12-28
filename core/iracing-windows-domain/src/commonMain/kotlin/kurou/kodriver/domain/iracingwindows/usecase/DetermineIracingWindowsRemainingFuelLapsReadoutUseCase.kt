package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.engine.IracingWindowsRemainingFuelLapsSpeechEvent
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagType
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFuelLapTracking
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsRemainingFuelLapsState
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsStatusData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsTelemetryData
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.readoutEnabled

/** これ未満の残量増加はジッタとみなし、給油として扱わない。 */
private const val REFUEL_DETECTION_MIN_LITERS = 0.1f

/** 観測の間隔がこれを超えた周は、消費量の基準にしない。 */
private const val MAX_OBSERVATION_GAP_MS = 5_000L

/** 周の経過時間が「ベストラップ − この時間」を過ぎたら判定する。 */
private const val READOUT_BEFORE_BEST_LAP_MS = 30_000L

private const val MILLIS_PER_SECOND = 1_000f

public data class IracingWindowsRemainingFuelLapsReadoutDecision(
    val state: IracingWindowsRemainingFuelLapsState,
    val events: List<IracingWindowsRemainingFuelLapsSpeechEvent>,
)

/**
 * iRacing の燃料消費から残り周回数を計算し、今回読み上げるべき音声イベントを決定する UseCase。
 *
 * 直近の有効な1周の消費量で現在の残量を割る。給油・コーション・ピットロード・コース外を含む周、
 * 途中から観測した周、観測が途切れた周は消費量の基準にしない。
 * 1周に1回だけ判定し、閾値以下で前回と違う周回数のときに読み上げる。周回番号が戻ったら計測をやり直す。
 * 残量が0以下・非有限の値は、変数がない場合などのデータなしとして状態を変えない。
 */
public class DetermineIracingWindowsRemainingFuelLapsReadoutUseCase {
    public fun determineRemainingFuelLaps(
        state: IracingWindowsRemainingFuelLapsState,
        telemetry: IracingWindowsTelemetryData,
        status: IracingWindowsStatusData?,
        thresholdLaps: Int,
        enabledStates: Map<ReadoutItemKey, Boolean>,
        observedAtMs: Long,
    ): IracingWindowsRemainingFuelLapsReadoutDecision {
        val fuel = telemetry.fuelLevelLiters
        if (!fuel.isFinite() || fuel <= 0f) return IracingWindowsRemainingFuelLapsReadoutDecision(state, emptyList())
        val tracked = track(state, telemetry, isUnrepresentative(status), observedAtMs)
        return evaluate(tracked, telemetry, thresholdLaps, enabledStates)
    }

    // 状態を受信するまでは、コーション中かを判断できないので基準にしない。
    private fun isUnrepresentative(status: IracingWindowsStatusData?): Boolean =
        status == null ||
            status.onPitRoad ||
            !status.isOnTrack ||
            status.sessionFlags and
            (IracingWindowsFlagType.CAUTION.bit or IracingWindowsFlagType.CAUTION_WAVING.bit) != 0

    private fun track(
        state: IracingWindowsRemainingFuelLapsState,
        telemetry: IracingWindowsTelemetryData,
        unrepresentative: Boolean,
        observedAtMs: Long,
    ): IracingWindowsRemainingFuelLapsState {
        val previous = state.lap
        if (previous == null || telemetry.lap < previous.number) {
            return IracingWindowsRemainingFuelLapsState(
                lap = startLap(telemetry, observedAtMs, startedAtBoundary = false, !unrepresentative),
            )
        }
        val fuel = telemetry.fuelLevelLiters
        val refueled = fuel - previous.refuelBaselineLiters >= REFUEL_DETECTION_MIN_LITERS
        val baseline = if (refueled || fuel < previous.refuelBaselineLiters) fuel else previous.refuelBaselineLiters
        val hasGap = observedAtMs - previous.observedAtMs > MAX_OBSERVATION_GAP_MS
        val announcedLaps = if (refueled) null else state.announcedLaps
        if (telemetry.lap == previous.number) {
            val isRepresentative = !refueled && !hasGap && !unrepresentative
            val updated = continueLap(previous, fuel, baseline, isRepresentative, observedAtMs)
            return state.copy(lap = updated, announcedLaps = announcedLaps)
        }
        val isNextLap = telemetry.lap == previous.number + 1
        val consumption = validConsumption(previous, isNextLap && !hasGap && !refueled)
        val startedAtBoundary = isNextLap && !hasGap
        val next = startLap(telemetry, observedAtMs, startedAtBoundary, !refueled && !unrepresentative)
        return state.copy(
            lap = next.copy(refuelBaselineLiters = baseline),
            consumptionLiters = consumption ?: state.consumptionLiters,
            announcedLaps = announcedLaps,
        )
    }

    // 一度でも基準にできない状況があった周は、その周の残りも基準にしない。
    private fun continueLap(
        lap: IracingWindowsFuelLapTracking,
        fuelLiters: Float,
        refuelBaselineLiters: Float,
        isRepresentativeNow: Boolean,
        observedAtMs: Long,
    ): IracingWindowsFuelLapTracking =
        lap.copy(
            isRepresentative = lap.isRepresentative && isRepresentativeNow,
            fuelLiters = fuelLiters,
            refuelBaselineLiters = refuelBaselineLiters,
            observedAtMs = observedAtMs,
        )

    private fun startLap(
        telemetry: IracingWindowsTelemetryData,
        observedAtMs: Long,
        startedAtBoundary: Boolean,
        isRepresentative: Boolean,
    ): IracingWindowsFuelLapTracking =
        IracingWindowsFuelLapTracking(
            number = telemetry.lap,
            startFuelLiters = telemetry.fuelLevelLiters,
            startedAtMs = observedAtMs,
            startedAtBoundary = startedAtBoundary,
            isRepresentative = isRepresentative,
            fuelLiters = telemetry.fuelLevelLiters,
            refuelBaselineLiters = telemetry.fuelLevelLiters,
            observedAtMs = observedAtMs,
        )

    // 境界直後の残量ではなく、前回の観測値までを前の周の消費とする。
    private fun validConsumption(
        lap: IracingWindowsFuelLapTracking,
        hasValidBoundary: Boolean,
    ): Float? =
        (lap.startFuelLiters - lap.fuelLiters).takeIf {
            hasValidBoundary && lap.startedAtBoundary && lap.isRepresentative && it > 0f
        }

    private fun evaluate(
        state: IracingWindowsRemainingFuelLapsState,
        telemetry: IracingWindowsTelemetryData,
        thresholdLaps: Int,
        enabledStates: Map<ReadoutItemKey, Boolean>,
    ): IracingWindowsRemainingFuelLapsReadoutDecision {
        val notYet = IracingWindowsRemainingFuelLapsReadoutDecision(state, emptyList())
        val lap = state.lap?.takeIf { it.number != state.evaluatedLap } ?: return notYet
        val consumption = state.consumptionLiters ?: return notYet
        val bestLapMs = telemetry.bestLapTimeSeconds * MILLIS_PER_SECOND
        if (!bestLapMs.isFinite() || bestLapMs <= 0f) return notYet
        if (lap.observedAtMs - lap.startedAtMs < bestLapMs.toLong() - READOUT_BEFORE_BEST_LAP_MS) return notYet
        val remaining = (lap.fuelLiters / consumption).toInt()
        val evaluated = state.copy(evaluatedLap = lap.number)
        val enabled =
            enabledStates.readoutEnabled(IracingWindowsReadoutItemKey.RemainingFuelLaps.Root) &&
                enabledStates.readoutEnabled(IracingWindowsReadoutItemKey.RemainingFuelLaps.DetailEnabled)
        if (remaining > thresholdLaps || remaining == state.announcedLaps || !enabled) {
            return IracingWindowsRemainingFuelLapsReadoutDecision(evaluated, emptyList())
        }
        return IracingWindowsRemainingFuelLapsReadoutDecision(
            evaluated.copy(announcedLaps = remaining),
            listOf(IracingWindowsRemainingFuelLapsSpeechEvent(remaining)),
        )
    }
}
