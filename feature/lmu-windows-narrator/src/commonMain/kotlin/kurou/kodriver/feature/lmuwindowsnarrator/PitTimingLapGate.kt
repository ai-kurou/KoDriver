package kurou.kodriver.feature.lmuwindowsnarrator

import kurou.kodriver.domain.engine.LmuWindowsPitTimingWarning
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.lmuwindows.usecase.LmuWindowsPitTimingLapGateState

/**
 * ピットタイミング警告を同一ラップ内で「予想残り周回数が最も低いもの」だけ読み上げるためのゲート。
 *
 * バーチャルエネルギー・タイヤ摩耗・燃料の警告が別tickで先着しても、後着の警告の方が緊急（残り周回数が小さい）なら通し、
 * 同等以上なら二重読み上げを防ぐために捨てる。ラップが変われば改めて通し、周回数が減ったら（新しいセッション）記録を破棄する。
 * 周回数の減少は警告がない間にも起こるため、毎回の判定で呼ぶこと。
 */
internal object PitTimingLapGate {
    fun filter(
        state: LmuWindowsPitTimingLapGateState,
        currentLap: Int,
        events: List<SpeechEvent>,
    ): Pair<LmuWindowsPitTimingLapGateState, List<LmuWindowsPitTimingWarning>> {
        val record =
            if (currentLap < state.lastObservedLap) LmuWindowsPitTimingLapGateState() else state
        val observed = record.copy(lastObservedLap = currentLap)
        val event = events.filterIsInstance<LmuWindowsPitTimingWarning>().firstOrNull()
        if (event == null || (currentLap == observed.lastAnnouncedLap && event.laps >= observed.lastAnnouncedLaps)) {
            return observed to emptyList()
        }
        return observed.copy(lastAnnouncedLap = currentLap, lastAnnouncedLaps = event.laps) to listOf(event)
    }
}
