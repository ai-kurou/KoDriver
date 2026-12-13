package kurou.kodriver.domain.lmuwindows.usecase

import kurou.kodriver.domain.engine.LmuWindowsTyreCold
import kurou.kodriver.domain.engine.LmuWindowsTyreOverheat
import kurou.kodriver.domain.engine.LmuWindowsTyreWearWarning
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreWearData
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.finiteCelsius
import kurou.kodriver.domain.model.readoutEnabled
import kurou.kodriver.domain.usecase.determineHysteresisState
import kotlin.math.roundToInt

private const val TYRE_LOW_WARNING_THRESHOLD_CELSIUS = 60f
private const val TYRE_OVERHEAT_HYSTERESIS_CELSIUS = 5f
private const val LMU_WINDOWS_PERCENTAGE_SCALE = 100.0

public class DetermineLmuWindowsTyreReadoutUseCase {
    public fun determineTyreTemperatureOverheat(
        state: LmuWindowsNarratorState,
        input: TyreTemperatureReadoutInput,
        settings: LmuWindowsNarratorReadoutSettings,
    ): LmuWindowsNarratorReadoutDecision {
        val hotThreshold =
            settings.tyreTemperatureHighThresholdCelsius?.value?.toFloat()
                ?: return LmuWindowsNarratorReadoutDecision(state, emptyList())
        val data = input.tyreCarcassTemperature
        val finiteCelsius = data.wheels.values.finiteCelsius()
        val nextOverheating =
            determineHysteresisState(
                valuesCelsius = finiteCelsius,
                highThresholdCelsius = hotThreshold,
                hysteresisCelsius = TYRE_OVERHEAT_HYSTERESIS_CELSIUS,
                currentState = state.tyreOverheating,
            )
        val hottest =
            data.wheels.entries
                .filter { it.value.value.isFinite() }
                .maxByOrNull { it.value.value }
        val shouldAnnounce =
            hottest != null && !state.tyreOverheating && nextOverheating &&
                settings.enabledStates.readoutEnabled(LmuWindowsReadoutItemKey.TyreTemperature.Root) &&
                settings.enabledStates.readoutEnabled(LmuWindowsReadoutItemKey.TyreTemperature.OverheatWarning)
        return LmuWindowsNarratorReadoutDecision(
            state = state.copy(tyreOverheating = nextOverheating),
            events =
                if (shouldAnnounce) {
                    listOf(
                        LmuWindowsTyreOverheat(celsius = hottest.value.value.roundToInt(), wheel = hottest.key),
                    )
                } else {
                    emptyList()
                },
        )
    }

    public fun determineTyreTemperatureLow(
        state: LmuWindowsNarratorState,
        input: TyreTemperatureReadoutInput,
        settings: LmuWindowsNarratorReadoutSettings,
    ): LmuWindowsNarratorReadoutDecision {
        val data = input.tyreCarcassTemperature
        val raceFlags = input.raceFlags
        // 低温が続く間は繰り返さず、選択フェーズへ入った瞬間だけ警告する。初回受信は遷移とみなさない。
        val previousGamePhase = state.previousGamePhaseForTyreLowWarning
        val enteringTargetPhase =
            previousGamePhase != null &&
                raceFlags.gamePhase != previousGamePhase &&
                raceFlags.gamePhase in settings.tyreTemperatureLowWarningPhases
        // 閾値以下の輪のうち最も低温の輪を警告対象にする。
        val coldest =
            data.wheels.entries
                .filter { it.value.value.isFinite() }
                .minByOrNull { it.value.value }
                ?.takeIf { it.value.value <= TYRE_LOW_WARNING_THRESHOLD_CELSIUS }
        val shouldAnnounce =
            enteringTargetPhase && coldest != null &&
                settings.enabledStates.readoutEnabled(LmuWindowsReadoutItemKey.TyreTemperature.Root) &&
                settings.enabledStates.readoutEnabled(LmuWindowsReadoutItemKey.TyreTemperature.LowWarning)
        return LmuWindowsNarratorReadoutDecision(
            state = state.copy(previousGamePhaseForTyreLowWarning = raceFlags.gamePhase),
            events =
                if (shouldAnnounce) {
                    listOf(
                        LmuWindowsTyreCold(celsius = coldest.value.value.roundToInt(), wheel = coldest.key),
                    )
                } else {
                    emptyList()
                },
        )
    }

    public fun determineTyreWear(
        state: LmuWindowsNarratorState,
        data: LmuWindowsTyreWearData,
        settings: LmuWindowsNarratorReadoutSettings,
    ): LmuWindowsNarratorReadoutDecision {
        // 最も摩耗した輪が閾値以下のときだけ警告対象にする。
        val wornWheel =
            data.wheels.entries
                .minByOrNull { it.value.value }
                ?.takeIf { it.value.value * LMU_WINDOWS_PERCENTAGE_SCALE <= settings.tyreWearThresholdPercentage }
        val anyWorn = wornWheel != null
        val shouldAnnounce =
            !state.tyreWearWarned && anyWorn &&
                settings.enabledStates.readoutEnabled(LmuWindowsReadoutItemKey.TyreWear.Root) &&
                settings.enabledStates.readoutEnabled(LmuWindowsReadoutItemKey.TyreWear.WarningReadout)
        return LmuWindowsNarratorReadoutDecision(
            state = state.copy(tyreWearWarned = anyWorn),
            // 警告文言には最も摩耗した輪とその実測残存率（四捨五入）を渡す。
            events =
                listOfNotNull(
                    wornWheel?.takeIf { shouldAnnounce }?.let {
                        LmuWindowsTyreWearWarning(
                            percentage = (it.value.value * LMU_WINDOWS_PERCENTAGE_SCALE).roundToInt(),
                            wheel = it.key,
                        )
                    },
                ),
        )
    }
}
