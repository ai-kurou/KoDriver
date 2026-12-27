package kurou.kodriver.domain.gt7ps5.usecase

import kurou.kodriver.domain.engine.Gt7Ps5ManualReadoutText
import kurou.kodriver.domain.engine.Gt7Ps5MyBestLap
import kurou.kodriver.domain.engine.Gt7Ps5RemainingFuelLapsWarning
import kurou.kodriver.domain.engine.Gt7Ps5RemainingFuelWarning
import kurou.kodriver.domain.engine.Gt7Ps5TyreOverheat
import kurou.kodriver.domain.engine.ReadoutTextEvent
import kurou.kodriver.domain.gt7ps5.model.Gt7Ps5FuelUnit
import kurou.kodriver.domain.gt7ps5.model.Gt7Ps5TelemetryData
import kurou.kodriver.domain.gt7ps5.model.Gt7Ps5WheelTemperature
import kurou.kodriver.domain.model.Celsius
import kurou.kodriver.domain.model.Gt7Ps5ManualReadoutItem
import kurou.kodriver.domain.model.Gt7Ps5ReadoutItemKey
import kurou.kodriver.domain.model.MANUAL_READOUT_SET_ITEM_MAX
import kurou.kodriver.domain.model.MyBestLapState
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.model.finiteCelsius
import kurou.kodriver.domain.model.joinManualReadoutTexts
import kurou.kodriver.domain.model.readoutEnabled
import kurou.kodriver.domain.usecase.determineHysteresisState
import kurou.kodriver.domain.usecase.determineMyBestLapState
import kotlin.math.roundToInt

/**
 * GT7 向け読み上げ判定の継続状態。
 *
 * 自己ベスト、燃料警告、燃料残り周回数の重複読み上げを避けるため、
 * 前回までの判定結果と燃料消費の追跡状態を保持する。
 * 自己ベストの状態は周回数の減少による新セッション検出時にリセットする。
 */
public data class Gt7Ps5NarratorState(
    val personalBestMs: Int = Int.MAX_VALUE,
    val previousBestLapTimeMs: Int? = null,
    val previousLapCount: Int? = null,
    val lastAnnouncedRemainingLaps: Int = -1,
    val lastFuelEvaluationLap: Int = -1,
    val remainingFuelWarned: Boolean = false,
    val fuelTrackingState: Gt7Ps5FuelTrackingState = Gt7Ps5FuelTrackingState(),
    val tyreOverheating: Boolean = false,
)

/**
 * GT7 の燃料消費量推定に使う追跡状態。
 *
 * 閾値を超える燃料残量の増加は給油として扱い、レース開始時燃料・現在ラップ・経過時間から
 * 残り周回数警告のタイミングを推定する。
 */
public data class Gt7Ps5FuelTrackingState(
    val raceStartFuel: Gt7Ps5FuelUnit? = null,
    val raceStartLap: Int? = null,
    val currentLap: Int = -1,
    val currentLapStartedAtMs: Long = 0L,
    val currentGasLevel: Gt7Ps5FuelUnit = Gt7Ps5FuelUnit(0f),
    val refuelBaselineGasLevel: Gt7Ps5FuelUnit = Gt7Ps5FuelUnit(0f),
    val bestLapTimeMs: Int = -1,
    val totalRefueled: Gt7Ps5FuelUnit = Gt7Ps5FuelUnit(0f),
    val hasRefueled: Boolean = false,
    val isNewSession: Boolean = false,
    val observedAtMs: Long = 0L,
)

/** GT7 向け読み上げ判定で参照するユーザー設定。 */
public data class Gt7Ps5NarratorReadoutSettings(
    val enabledStates: Map<ReadoutItemKey, Boolean>,
    val remainingFuelLapsThreshold: Int,
    val remainingFuelThresholdPercentage: Int,
    val tyreTemperatureHighThresholdCelsius: Celsius,
)

/** GT7 向け読み上げ判定の結果。次回へ渡す状態と、今回再生すべきイベントを含む。 */
public data class Gt7Ps5NarratorReadoutDecision(
    val state: Gt7Ps5NarratorState,
    val events: List<ReadoutTextEvent>,
)

/**
 * GT7 のテレメトリから、自己ベスト・燃料残量・燃料残り周回数・タイヤ温度の読み上げを決定する UseCase。
 */
public class DetermineGt7Ps5NarratorReadoutUseCase {
    /** セットの対応項目を保存順に連結し、自動読み上げの警告済み状態を維持する。 */
    public fun determineManualReadout(
        state: Gt7Ps5NarratorState,
        items: List<Gt7Ps5ManualReadoutItem>,
    ): Gt7Ps5NarratorReadoutDecision {
        val supportedEvents =
            items.mapNotNull { Gt7Ps5ManualReadoutEvents.currentValue(it) }.take(MANUAL_READOUT_SET_ITEM_MAX)
        val text = joinManualReadoutTexts(supportedEvents.map { event -> event.resolvedText ?: event.narratedText })
        // セット全体を1イベントにまとめ、項目の構成にかかわらず開始音・ログのキーは燃料残量に統一する。
        return Gt7Ps5NarratorReadoutDecision(
            state = state,
            events = listOf(Gt7Ps5ManualReadoutText(Gt7Ps5ReadoutItemKey.RemainingFuel.Root, text)),
        )
    }

    /** 自己ベストラップ（ms）。未受信・鮮度切れ・0以下（未確定）の場合はデータなし。 */
    public fun currentBestLapTimeMs(telemetry: Gt7Ps5TelemetryData?): Int? = telemetry?.bestLapTimeMs?.takeIf { it > 0 }

    /** 有限かつ0以外で最も高温の輪とその温度（四捨五入）。未受信・鮮度切れ・全輪が非有限値または0（取得不能）の場合はデータなし。 */
    public fun currentMaxTyreTemperature(telemetry: Gt7Ps5TelemetryData?): Gt7Ps5WheelTemperature? {
        val temperature = telemetry?.tyreTemperature ?: return null
        return listOf(
            WheelIndex.FRONT_LEFT to temperature.frontLeftCelsius,
            WheelIndex.FRONT_RIGHT to temperature.frontRightCelsius,
            WheelIndex.REAR_LEFT to temperature.rearLeftCelsius,
            WheelIndex.REAR_RIGHT to temperature.rearRightCelsius,
        ).filter { it.second.value.isFinite() && it.second.value != 0f }
            .maxByOrNull { it.second.value }
            ?.let { Gt7Ps5WheelTemperature(it.first, it.second.value.roundToInt()) }
    }

    /** 自動読み上げの設定やタイミングに依存せず、追跡中の平均消費から現在の残り周回数を返す。 */
    public fun currentRemainingFuelLaps(state: Gt7Ps5NarratorState): Int? {
        val fuelState = state.fuelTrackingState
        val startFuel = fuelState.raceStartFuel ?: return null
        val startLap = fuelState.raceStartLap ?: return null
        val lapsCompleted = fuelState.currentLap - startLap
        if (lapsCompleted <= 0) return null
        val trackedFuel = listOf(startFuel, fuelState.totalRefueled, fuelState.currentGasLevel)
        if (trackedFuel.any { !it.value.isFinite() || it.value < 0f }) return null
        val consumedFuel = startFuel + fuelState.totalRefueled - fuelState.currentGasLevel
        if (consumedFuel <= Gt7Ps5FuelUnit(0f)) return null
        return remainingFuelLaps(fuelState, consumedFuel, lapsCompleted)
    }

    private fun remainingFuelLaps(
        fuelState: Gt7Ps5FuelTrackingState,
        consumedFuel: Gt7Ps5FuelUnit,
        lapsCompleted: Int,
    ): Int {
        // 消費量には走行中のラップ分も含まれるため、完走周回数に固定の0.9周を加えて平均を求める。
        // 自動警告と手動読み上げで同じ推定式を使い、残り周回数は整数に切り捨てる。
        val avgConsumption = consumedFuel / (lapsCompleted + CURRENT_LAP_CONSUMPTION_WEIGHT)
        return (fuelState.currentGasLevel / avgConsumption).toInt()
    }

    /** 未受信・鮮度切れ・不正な燃料値は手動読み上げのデータなしとして扱う。 */
    public fun currentRemainingFuelPercent(telemetry: Gt7Ps5TelemetryData?): Int? {
        if (telemetry == null) return null
        if (!telemetry.gasLevel.value.isFinite() || !telemetry.gasCapacity.value.isFinite()) return null
        if (telemetry.gasLevel.value < 0f || telemetry.gasCapacity.value <= 0f) return null
        return remainingFuelPercent(telemetry)
    }

    public fun determineMyBestLap(
        state: Gt7Ps5NarratorState,
        telemetry: Gt7Ps5TelemetryData,
        settings: Gt7Ps5NarratorReadoutSettings,
    ): Gt7Ps5NarratorReadoutDecision {
        val current = telemetry.bestLapTimeMs
        val currentLap = telemetry.lapCount
        val decision =
            determineMyBestLapState(
                state =
                    MyBestLapState(
                        previousBestLapTimeMs = state.previousBestLapTimeMs?.toLong(),
                        personalBestMs = state.personalBestMs.takeIf { it != Int.MAX_VALUE }?.toLong(),
                        previousLapCount = state.previousLapCount,
                    ),
                // Int の上限値は未記録を表すため、更新の対象にしない。
                currentBestLapTimeMs = current.takeIf { it != Int.MAX_VALUE }?.toLong() ?: 0L,
                currentLapCount = currentLap,
            )
        val observedState =
            state.copy(
                personalBestMs = decision.state.personalBestMs?.toInt() ?: Int.MAX_VALUE,
                previousBestLapTimeMs = current,
                previousLapCount = currentLap,
            )
        // リザルト画面などで周回数が飛んだ場合は、自己ベストを読み上げず追跡値だけ更新する。
        if (state.previousLapCount != null && currentLap - state.previousLapCount >= MY_BEST_LAP_SKIP_LAP_COUNT_DELTA) {
            return Gt7Ps5NarratorReadoutDecision(observedState, emptyList())
        }
        if (!decision.improved) {
            return Gt7Ps5NarratorReadoutDecision(observedState, emptyList())
        }
        if (!settings.enabledStates.readoutEnabled(Gt7Ps5ReadoutItemKey.MyBestLap.Root) ||
            !settings.enabledStates.readoutEnabled(Gt7Ps5ReadoutItemKey.MyBestLap.DetailEnabled)
        ) {
            return Gt7Ps5NarratorReadoutDecision(observedState, emptyList())
        }

        val event = Gt7Ps5MyBestLap(current)
        return Gt7Ps5NarratorReadoutDecision(
            state = observedState,
            events = listOf(event),
        )
    }

    public fun determineRemainingFuelLaps(
        state: Gt7Ps5NarratorState,
        telemetry: Gt7Ps5TelemetryData,
        settings: Gt7Ps5NarratorReadoutSettings,
        observedAtMs: Long,
    ): Gt7Ps5NarratorReadoutDecision {
        // 手動読み上げもこの追跡状態から推定するため、自動読み上げが無効でも追跡を更新する。
        val fuelTrackingState = Gt7Ps5FuelTracker.track(state.fuelTrackingState, telemetry, observedAtMs)
        val stateAfterTracking =
            when {
                fuelTrackingState.isNewSession -> {
                    state.copy(
                        lastAnnouncedRemainingLaps = -1,
                        lastFuelEvaluationLap = -1,
                        fuelTrackingState = fuelTrackingState,
                    )
                }

                fuelTrackingState.hasRefueled -> {
                    state.copy(
                        lastAnnouncedRemainingLaps = -1,
                        fuelTrackingState = fuelTrackingState,
                    )
                }

                else -> {
                    state.copy(fuelTrackingState = fuelTrackingState)
                }
            }
        val evaluation = calculateRemainingFuelLaps(stateAfterTracking, settings)
        val stateAfterEvaluation = stateAfterTracking.copy(lastFuelEvaluationLap = evaluation.evaluatedLap)
        val remainingLaps =
            evaluation.remainingLaps ?: return Gt7Ps5NarratorReadoutDecision(
                stateAfterEvaluation,
                emptyList(),
            )
        return Gt7Ps5NarratorReadoutDecision(
            state = stateAfterEvaluation.copy(lastAnnouncedRemainingLaps = remainingLaps),
            events = listOf(Gt7Ps5RemainingFuelLapsWarning(remainingLaps)),
        )
    }

    public fun determineRemainingFuel(
        state: Gt7Ps5NarratorState,
        telemetry: Gt7Ps5TelemetryData,
        settings: Gt7Ps5NarratorReadoutSettings,
    ): Gt7Ps5NarratorReadoutDecision {
        val isLow = isLowRemainingFuel(telemetry, settings.remainingFuelThresholdPercentage)
        val shouldAnnounce =
            !state.remainingFuelWarned &&
                isLow &&
                settings.enabledStates.readoutEnabled(Gt7Ps5ReadoutItemKey.RemainingFuel.Root) &&
                settings.enabledStates.readoutEnabled(Gt7Ps5ReadoutItemKey.RemainingFuel.DetailEnabled)
        return Gt7Ps5NarratorReadoutDecision(
            state = state.copy(remainingFuelWarned = isLow),
            events =
                if (shouldAnnounce) {
                    listOf(Gt7Ps5RemainingFuelWarning(remainingFuelPercent(telemetry)))
                } else {
                    emptyList()
                },
        )
    }

    public fun determineTyreTemperature(
        state: Gt7Ps5NarratorState,
        telemetry: Gt7Ps5TelemetryData,
        settings: Gt7Ps5NarratorReadoutSettings,
    ): Gt7Ps5NarratorReadoutDecision {
        val wheels =
            listOf(
                WheelIndex.FRONT_LEFT to telemetry.tyreTemperature.frontLeftCelsius,
                WheelIndex.FRONT_RIGHT to telemetry.tyreTemperature.frontRightCelsius,
                WheelIndex.REAR_LEFT to telemetry.tyreTemperature.rearLeftCelsius,
                WheelIndex.REAR_RIGHT to telemetry.tyreTemperature.rearRightCelsius,
            )
        // 手動読み上げ側と揃えて非有限値を外す。
        val finiteCelsius = wheels.map { it.second }.finiteCelsius()
        val hotThreshold = settings.tyreTemperatureHighThresholdCelsius.value.toFloat()
        val nextOverheating =
            determineHysteresisState(
                valuesCelsius = finiteCelsius,
                highThresholdCelsius = hotThreshold,
                hysteresisCelsius = TYRE_OVERHEAT_HYSTERESIS_CELSIUS,
                currentState = state.tyreOverheating,
            )
        val shouldAnnounce =
            !state.tyreOverheating && nextOverheating &&
                settings.enabledStates.readoutEnabled(Gt7Ps5ReadoutItemKey.TyreTemperature.Root) &&
                settings.enabledStates.readoutEnabled(Gt7Ps5ReadoutItemKey.TyreTemperature.OverheatWarning)
        return Gt7Ps5NarratorReadoutDecision(
            state = state.copy(tyreOverheating = nextOverheating),
            events =
                if (shouldAnnounce) {
                    val hottest = wheels.filter { it.second.value.isFinite() }.maxBy { it.second.value }
                    listOf(Gt7Ps5TyreOverheat(hottest.second.value.roundToInt(), hottest.first))
                } else {
                    emptyList()
                },
        )
    }

    private fun calculateRemainingFuelLaps(
        state: Gt7Ps5NarratorState,
        settings: Gt7Ps5NarratorReadoutSettings,
    ): RemainingFuelLapsEvaluation {
        // 評価時刻・推定材料が揃うまでは前回の評価済み周回を返し、同じ周回の後続パケットで再試行する。
        // 推定後は閾値外・重複・設定無効でも現在周回を評価済みにし、その周回では再評価しない。
        val fuelState = state.fuelTrackingState
        if (fuelState.currentLap == state.lastFuelEvaluationLap) {
            return RemainingFuelLapsEvaluation(
                evaluatedLap = state.lastFuelEvaluationLap,
                remainingLaps = null,
            )
        }
        val bestLapTimeMs = fuelState.bestLapTimeMs
        if (bestLapTimeMs <= 0) return RemainingFuelLapsEvaluation(state.lastFuelEvaluationLap, null)
        val readoutTimingMs = (bestLapTimeMs - REMAINING_FUEL_LAPS_READOUT_BEFORE_BEST_LAP_MS).coerceAtLeast(0)
        val currentLapElapsedMs = fuelState.observedAtMs - fuelState.currentLapStartedAtMs
        if (currentLapElapsedMs < readoutTimingMs) return RemainingFuelLapsEvaluation(state.lastFuelEvaluationLap, null)
        val startFuel = fuelState.raceStartFuel ?: return RemainingFuelLapsEvaluation(state.lastFuelEvaluationLap, null)
        val startLap = fuelState.raceStartLap ?: return RemainingFuelLapsEvaluation(state.lastFuelEvaluationLap, null)
        val lapsCompleted = fuelState.currentLap - startLap
        if (lapsCompleted <= 0) return RemainingFuelLapsEvaluation(state.lastFuelEvaluationLap, null)
        val consumedFuel = startFuel + fuelState.totalRefueled - fuelState.currentGasLevel
        if (consumedFuel <= Gt7Ps5FuelUnit(0f)) return RemainingFuelLapsEvaluation(fuelState.currentLap, null)
        val remainingLapsFloor = remainingFuelLaps(fuelState, consumedFuel, lapsCompleted)
        if (remainingLapsFloor < 0 || remainingLapsFloor > settings.remainingFuelLapsThreshold) {
            return RemainingFuelLapsEvaluation(fuelState.currentLap, null)
        }
        if (remainingLapsFloor == state.lastAnnouncedRemainingLaps) {
            return RemainingFuelLapsEvaluation(fuelState.currentLap, null)
        }
        if (!settings.enabledStates.readoutEnabled(Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root) ||
            !settings.enabledStates.readoutEnabled(Gt7Ps5ReadoutItemKey.RemainingFuelLaps.DetailEnabled)
        ) {
            return RemainingFuelLapsEvaluation(fuelState.currentLap, null)
        }
        return RemainingFuelLapsEvaluation(fuelState.currentLap, remainingLapsFloor)
    }

    private fun remainingFuelPercent(telemetry: Gt7Ps5TelemetryData): Int =
        (telemetry.gasLevel.value / telemetry.gasCapacity.value * 100f).roundToInt().coerceIn(0, 100)

    private fun isLowRemainingFuel(
        telemetry: Gt7Ps5TelemetryData,
        thresholdPercentage: Int,
    ): Boolean =
        telemetry.gasLevel.value.isFinite() &&
            telemetry.gasCapacity.value.isFinite() &&
            telemetry.gasLevel > Gt7Ps5FuelUnit(0f) &&
            telemetry.gasCapacity > Gt7Ps5FuelUnit(0f) &&
            telemetry.gasLevel.value * 100f <= thresholdPercentage * telemetry.gasCapacity.value

    private companion object {
        private const val MY_BEST_LAP_SKIP_LAP_COUNT_DELTA = 2
        private const val REMAINING_FUEL_LAPS_READOUT_BEFORE_BEST_LAP_MS = 30_000
        private const val CURRENT_LAP_CONSUMPTION_WEIGHT = 0.9f
        private const val TYRE_OVERHEAT_HYSTERESIS_CELSIUS = 5f
    }
}

private data class RemainingFuelLapsEvaluation(
    val evaluatedLap: Int,
    val remainingLaps: Int?,
)
