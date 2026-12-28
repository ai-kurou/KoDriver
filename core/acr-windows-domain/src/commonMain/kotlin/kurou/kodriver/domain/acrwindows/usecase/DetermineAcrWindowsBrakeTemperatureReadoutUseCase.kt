package kurou.kodriver.domain.acrwindows.usecase

import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
import kurou.kodriver.domain.engine.AcrWindowsBrakeOverheat
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.finiteCelsius
import kurou.kodriver.domain.model.readoutEnabled
import kurou.kodriver.domain.usecase.determineHysteresisState
import kotlin.math.roundToInt

private const val BRAKE_TEMPERATURE_OVERHEAT_HYSTERESIS_CELSIUS = 100f

/** ACR のブレーキ温度から、今回読み上げるべき音声イベントを決定する UseCase。 */
public class DetermineAcrWindowsBrakeTemperatureReadoutUseCase {
    /**
     * メニュー・ポーズ中などはブレーキ温度が空になるため、直前の過熱状態を維持する
     * （再開しただけでは読み上げ直さない）。
     */
    public fun determineBrakeTemperatureOverheat(
        state: AcrWindowsNarratorState,
        data: AcrWindowsVehicleData,
        settings: AcrWindowsNarratorReadoutSettings,
    ): AcrWindowsNarratorReadoutDecision {
        val nextOverheating =
            determineHysteresisState(
                valuesCelsius = data.brakeTemperatures.values.finiteCelsius(),
                highThresholdCelsius = settings.brakeTemperatureHighThresholdCelsius.value.toFloat(),
                hysteresisCelsius = BRAKE_TEMPERATURE_OVERHEAT_HYSTERESIS_CELSIUS,
                currentState = state.brakeOverheating,
            )
        val hottest =
            data.brakeTemperatures.entries
                .filter { it.value.value.isFinite() }
                .maxByOrNull { it.value.value }
        val shouldAnnounce =
            !state.brakeOverheating && nextOverheating &&
                settings.enabledStates.readoutEnabled(AcrWindowsReadoutItemKey.BrakeTemperature.Root) &&
                settings.enabledStates.readoutEnabled(AcrWindowsReadoutItemKey.BrakeTemperature.OverheatWarning)
        return AcrWindowsNarratorReadoutDecision(
            state = state.copy(brakeOverheating = nextOverheating),
            events =
                listOfNotNull(
                    hottest
                        ?.takeIf { shouldAnnounce }
                        ?.let { AcrWindowsBrakeOverheat(it.value.value.roundToInt(), it.key) },
                ),
        )
    }
}
