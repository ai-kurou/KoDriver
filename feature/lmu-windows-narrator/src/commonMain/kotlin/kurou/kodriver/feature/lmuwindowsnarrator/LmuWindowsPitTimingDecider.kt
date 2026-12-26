package kurou.kodriver.feature.lmuwindowsnarrator

import kurou.kodriver.domain.engine.LmuWindowsPitTimingWarning
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.lmuwindows.usecase.DetermineLmuWindowsPitTimingReadoutUseCase
import kurou.kodriver.domain.lmuwindows.usecase.LmuWindowsNarratorReadoutDecision
import kurou.kodriver.domain.lmuwindows.usecase.LmuWindowsNarratorReadoutSettings
import kurou.kodriver.domain.lmuwindows.usecase.LmuWindowsNarratorState

/**
 * LMU のピットタイミング警告（バーチャルエネルギー・タイヤ摩耗・燃料）を判定し、読み上げる警告を1件に絞る。
 */
internal class LmuWindowsPitTimingDecider(
    private val pitTimingReadout: DetermineLmuWindowsPitTimingReadoutUseCase,
) {
    /**
     * 3項目を順に判定し、採用した警告とそれを履歴へ反映した最終状態を返す。
     * 値が届いていない項目（null）は判定せず、状態を引き継ぐ。
     */
    fun decide(
        state: LmuWindowsNarratorState,
        snapshot: LmuWindowsPitTimingSnapshot,
        settings: LmuWindowsNarratorReadoutSettings,
        observedAtMs: Long,
    ): LmuWindowsNarratorReadoutDecision {
        val (telemetry, virtualEnergy, tyreWear, fuel) = snapshot
        val virtualEnergyDecision =
            virtualEnergy?.let {
                pitTimingReadout.determinePitTimingVirtualEnergy(
                    state = state,
                    telemetry = telemetry,
                    virtualEnergy = virtualEnergy,
                    settings = settings,
                    observedAtMs = observedAtMs,
                )
            } ?: LmuWindowsNarratorReadoutDecision(state, emptyList())
        val tyreWearDecision =
            tyreWear?.let {
                pitTimingReadout.determinePitTimingTyreWear(
                    state = virtualEnergyDecision.state,
                    telemetry = telemetry,
                    tyreWear = tyreWear,
                    settings = settings,
                    observedAtMs = observedAtMs,
                )
            } ?: LmuWindowsNarratorReadoutDecision(virtualEnergyDecision.state, emptyList())
        val fuelDecision =
            fuel?.let {
                pitTimingReadout.determinePitTimingFuel(
                    state = tyreWearDecision.state,
                    telemetry = telemetry,
                    fuel = fuel,
                    settings = settings,
                    observedAtMs = observedAtMs,
                )
            } ?: LmuWindowsNarratorReadoutDecision(tyreWearDecision.state, emptyList())
        // ピットタイミング警告は同一ラップ内で予想残り周回数が最も低いものだけを読み上げる（別tickの後着もより緊急なら読み上げる）。
        val (lapGate, pitTimingEvents) =
            PitTimingLapGate.filter(
                state = state.pitTimingLapGate,
                currentLap = telemetry.timing.currentLap,
                events =
                    selectLowerPitTimingEvent(
                        virtualEnergyDecision.events,
                        tyreWearDecision.events,
                        fuelDecision.events,
                    ),
            )
        // 採用された警告だけ履歴へ反映する。優先度・音声再生の成否はこの周回ゲートとは別に扱う。
        val finalState =
            pitTimingEvents.fold(fuelDecision.state.copy(pitTimingLapGate = lapGate)) { current, event ->
                pitTimingReadout.recordPitTimingAnnounced(current, event)
            }
        return LmuWindowsNarratorReadoutDecision(finalState, pitTimingEvents)
    }
}

/**
 * バーチャルエネルギー・タイヤ摩耗・燃料のピットタイミング警告が同一tickで発火した場合、
 * 予想残り周回数が低い方（＝ピット作業がより緊急な方）のみを1回読み上げる。
 */
internal fun selectLowerPitTimingEvent(
    virtualEnergyEvents: List<SpeechEvent>,
    tyreWearEvents: List<SpeechEvent>,
    fuelEvents: List<SpeechEvent>,
): List<LmuWindowsPitTimingWarning> =
    listOfNotNull(
        (virtualEnergyEvents + tyreWearEvents + fuelEvents)
            .filterIsInstance<LmuWindowsPitTimingWarning>()
            .minByOrNull { it.laps },
    )
