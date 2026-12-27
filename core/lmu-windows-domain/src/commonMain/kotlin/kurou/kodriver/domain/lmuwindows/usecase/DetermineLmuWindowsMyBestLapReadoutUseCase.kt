package kurou.kodriver.domain.lmuwindows.usecase

import kurou.kodriver.domain.engine.LmuWindowsMyBestLap
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTelemetryData
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.MyBestLapState
import kurou.kodriver.domain.model.readoutEnabled
import kurou.kodriver.domain.usecase.determineMyBestLapState

public class DetermineLmuWindowsMyBestLapReadoutUseCase {
    public fun determineMyBestLap(
        state: LmuWindowsNarratorState,
        telemetry: LmuWindowsTelemetryData,
        settings: LmuWindowsNarratorReadoutSettings,
    ): LmuWindowsNarratorReadoutDecision {
        val current = telemetry.timing.bestLapTimeMs
        val currentLap = telemetry.timing.currentLap
        val decision =
            determineMyBestLapState(
                state =
                    MyBestLapState(
                        previousBestLapTimeMs = state.previousBestLapTimeMs,
                        personalBestMs = state.personalBestMs.takeIf { it != Long.MAX_VALUE },
                        previousLapCount = state.previousLapCount,
                    ),
                currentBestLapTimeMs = current,
                currentLapCount = currentLap,
            )
        val observedState =
            state.copy(
                personalBestMs = decision.state.personalBestMs ?: Long.MAX_VALUE,
                previousBestLapTimeMs = current,
                previousLapCount = currentLap,
            )
        if (!decision.improved) {
            return LmuWindowsNarratorReadoutDecision(observedState, emptyList())
        }
        if (!settings.enabledStates.readoutEnabled(LmuWindowsReadoutItemKey.MyBestLap.Root) ||
            !settings.enabledStates.readoutEnabled(LmuWindowsReadoutItemKey.MyBestLap.DetailEnabled)
        ) {
            return LmuWindowsNarratorReadoutDecision(observedState, emptyList())
        }

        val event = LmuWindowsMyBestLap(lapTimeMs = current)
        return LmuWindowsNarratorReadoutDecision(
            state = observedState,
            events = listOf(event),
        )
    }
}
