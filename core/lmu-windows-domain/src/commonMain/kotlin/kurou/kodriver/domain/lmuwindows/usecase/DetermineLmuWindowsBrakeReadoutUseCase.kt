package kurou.kodriver.domain.lmuwindows.usecase

import kurou.kodriver.domain.engine.LmuWindowsBrakeOverheat
import kurou.kodriver.domain.engine.LmuWindowsBrakeWearLow
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsBrakeTemperatureData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsBrakeWearRemainingData
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.finiteCelsius
import kurou.kodriver.domain.model.readoutEnabled
import kurou.kodriver.domain.usecase.determineHysteresisState
import kotlin.math.roundToInt

private const val BRAKE_TEMPERATURE_OVERHEAT_HYSTERESIS_CELSIUS = 100f

public class DetermineLmuWindowsBrakeReadoutUseCase {
    public fun determineBrakeTemperatureOverheat(
        state: LmuWindowsNarratorState,
        data: LmuWindowsBrakeTemperatureData,
        settings: LmuWindowsNarratorReadoutSettings,
    ): LmuWindowsNarratorReadoutDecision {
        val hotThreshold = settings.brakeTemperatureHighThresholdCelsius.value.toFloat()
        val nextOverheating =
            determineHysteresisState(
                valuesCelsius = data.wheels.values.finiteCelsius(),
                highThresholdCelsius = hotThreshold,
                hysteresisCelsius = BRAKE_TEMPERATURE_OVERHEAT_HYSTERESIS_CELSIUS,
                currentState = state.brakeOverheating,
            )
        val hottest =
            data.wheels.entries
                .filter { it.value.value.isFinite() }
                .maxByOrNull { it.value.value }
        val shouldAnnounce =
            hottest != null && !state.brakeOverheating && nextOverheating &&
                settings.enabledStates.readoutEnabled(LmuWindowsReadoutItemKey.BrakeTemperature.Root) &&
                settings.enabledStates.readoutEnabled(LmuWindowsReadoutItemKey.BrakeTemperature.WarningReadout)
        return LmuWindowsNarratorReadoutDecision(
            state = state.copy(brakeOverheating = nextOverheating),
            events =
                if (shouldAnnounce) {
                    listOf(
                        LmuWindowsBrakeOverheat(celsius = hottest.value.value.roundToInt(), wheel = hottest.key),
                    )
                } else {
                    emptyList()
                },
        )
    }

    public fun determineBrakeWearLow(
        state: LmuWindowsNarratorState,
        data: LmuWindowsBrakeWearRemainingData,
        settings: LmuWindowsNarratorReadoutSettings,
    ): LmuWindowsNarratorReadoutDecision {
        // 最も摩耗した輪が閾値以下のときだけ警告対象にする。
        val worn =
            data.wheels.entries
                .minByOrNull { it.value.remainingPercent }
                ?.takeIf { it.value.remainingPercent <= settings.brakeWearLowThresholdPercent }
        val anyLow = worn != null
        val shouldAnnounce =
            !state.brakeWearWarned && anyLow &&
                settings.enabledStates.readoutEnabled(LmuWindowsReadoutItemKey.BrakeWear.Root) &&
                settings.enabledStates.readoutEnabled(LmuWindowsReadoutItemKey.BrakeWear.WarningReadout)
        return LmuWindowsNarratorReadoutDecision(
            state = state.copy(brakeWearWarned = anyLow),
            events =
                listOfNotNull(
                    worn?.takeIf { shouldAnnounce }?.let {
                        LmuWindowsBrakeWearLow(percent = it.value.remainingPercent.roundToInt(), wheel = it.key)
                    },
                ),
        )
    }
}
