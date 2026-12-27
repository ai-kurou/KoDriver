package kurou.kodriver.domain.acewindows.usecase

import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_MANUAL_READOUT_REMAINING_FUEL_LAPS_MAX
import kurou.kodriver.domain.acewindows.model.AceWindowsFuelData
import kurou.kodriver.domain.acewindows.model.AceWindowsRemainingFuelLapsData
import kurou.kodriver.domain.engine.AceWindowsRemainingFuelLapsWarning
import kurou.kodriver.domain.engine.AceWindowsRemainingFuelWarning
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.readoutEnabled
import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * ACE の燃料残量・燃料で走れる周回数から、今回読み上げるべき音声イベントを決定する UseCase。
 *
 * 燃料残り周回数（[AceWindowsReadoutItemKey.RemainingFuelLaps.Root]）は、GT7 のように燃料消費を自前で追跡せず、
 * ACE が算出した [AceWindowsRemainingFuelLapsData.remainingLaps] の整数部を使う（[determineRemainingFuelLaps]）。
 * 閾値以下になった時点と、以降1周減るごとに読み上げる。給油で周回数が増えた場合は基準を更新し、
 * 整数境界付近の揺れで同じ周回数を繰り返し読み上げないよう、基準の次の整数から0.5周以上の増加のみ給油とみなす。
 */
public class DetermineAceWindowsFuelReadoutUseCase {
    /** 未受信・鮮度切れ・範囲外や非有限の燃料値は手動読み上げのデータなしとして扱う。 */
    public fun currentRemainingFuelPercent(data: AceWindowsFuelData?): Int? {
        val percent = data?.remainingPercent?.value ?: return null
        if (!percent.isFinite() || percent < 0.0 || percent > 100.0) return null
        return percent.roundToInt()
    }

    /** 未受信・鮮度切れ・非有限・負値・1,000周超の値はデータなしとし、0周と1周未満の正数は整数部（0）へ切り捨てる。 */
    public fun currentRemainingFuelLaps(data: AceWindowsRemainingFuelLapsData?): Int? {
        val remaining = data?.remainingLaps ?: return null
        if (
            !remaining.isFinite() ||
            remaining < 0f ||
            remaining > ACE_WINDOWS_MANUAL_READOUT_REMAINING_FUEL_LAPS_MAX
        ) {
            return null
        }
        return floor(remaining).toInt()
    }

    public fun determineRemainingFuelLaps(
        state: AceWindowsNarratorState,
        data: AceWindowsRemainingFuelLapsData,
        settings: AceWindowsNarratorReadoutSettings,
    ): AceWindowsNarratorReadoutDecision {
        val remaining = data.remainingLaps
        // 消費実績がない間は 0（または非有限値）のため、燃料切れと区別できず判定しない。
        if (!remaining.isFinite() || remaining <= 0f) return AceWindowsNarratorReadoutDecision(state, emptyList())
        val laps = floor(remaining).toInt()
        val last = state.lastRemainingFuelLaps
        val refueled = last != null && remaining >= last + 1 + REFUEL_HYSTERESIS_LAPS
        if (laps > settings.remainingFuelLapsThreshold) {
            // 閾値をまたぐ揺れで読み直さないよう、給油とみなせる増加があるまで基準を残す。
            val nextState = if (refueled) state.copy(lastRemainingFuelLaps = null) else state
            return AceWindowsNarratorReadoutDecision(nextState, emptyList())
        }
        if (last != null && laps >= last) {
            val nextState = if (refueled) state.copy(lastRemainingFuelLaps = laps) else state
            return AceWindowsNarratorReadoutDecision(nextState, emptyList())
        }
        // 無効中も基準を進め、再有効化だけで同じ残り周回数を読み直さない。
        val nextState = state.copy(lastRemainingFuelLaps = laps)
        if (!settings.enabledStates.readoutEnabled(AceWindowsReadoutItemKey.RemainingFuelLaps.Root) ||
            !settings.enabledStates.readoutEnabled(AceWindowsReadoutItemKey.RemainingFuelLaps.DetailEnabled)
        ) {
            return AceWindowsNarratorReadoutDecision(nextState, emptyList())
        }
        return AceWindowsNarratorReadoutDecision(
            state = nextState,
            events = listOf(AceWindowsRemainingFuelLapsWarning(laps)),
        )
    }

    public fun determineRemainingFuel(
        state: AceWindowsNarratorState,
        data: AceWindowsFuelData,
        settings: AceWindowsNarratorReadoutSettings,
    ): AceWindowsNarratorReadoutDecision {
        val isLow =
            data.remainingPercent.value > 0.0 &&
                data.remainingPercent.value <= settings.remainingFuelThresholdPercentage
        val shouldAnnounce =
            !state.remainingFuelWarned && isLow &&
                settings.enabledStates.readoutEnabled(AceWindowsReadoutItemKey.RemainingFuel.Root) &&
                settings.enabledStates.readoutEnabled(AceWindowsReadoutItemKey.RemainingFuel.DetailEnabled)
        return AceWindowsNarratorReadoutDecision(
            state = state.copy(remainingFuelWarned = isLow),
            events =
                if (shouldAnnounce) {
                    val rounded = data.remainingPercent.value.roundToInt()
                    val percent = rounded.coerceIn(0, 100)
                    listOf(AceWindowsRemainingFuelWarning(percent))
                } else {
                    emptyList()
                },
        )
    }
}

/** 給油による燃料残り周回数の増加とみなす、前回基準の次の整数からの余裕（周）。 */
private const val REFUEL_HYSTERESIS_LAPS = 0.5f
