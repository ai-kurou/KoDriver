package kurou.kodriver.domain.acewindows.usecase

import kurou.kodriver.domain.acewindows.model.AceWindowsBrakeTemperatureData
import kurou.kodriver.domain.engine.AceWindowsBrakeOverheat
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.finiteCelsius
import kurou.kodriver.domain.model.readoutEnabled
import kurou.kodriver.domain.usecase.determineHysteresisState
import kotlin.math.roundToInt

private const val BRAKE_OVERHEAT_HYSTERESIS_CELSIUS = 100f

/** ACE のブレーキ温度から、今回読み上げるべき音声イベントを決定する UseCase。 */
public class DetermineAceWindowsBrakeReadoutUseCase {
    /** 未受信・鮮度切れ・全輪が非有限または0以下の場合はデータなしとして扱う。 */
    public fun currentMaxBrakeTemperatureCelsius(data: AceWindowsBrakeTemperatureData?): Int? {
        val wheels = data?.wheels ?: return null
        return wheels.values
            .map { it.value }
            .filter { it.isFinite() && it > 0f }
            .maxOrNull()
            ?.roundToInt()
    }

    public fun determineBrakeTemperatureOverheat(
        state: AceWindowsNarratorState,
        data: AceWindowsBrakeTemperatureData,
        settings: AceWindowsNarratorReadoutSettings,
    ): AceWindowsNarratorReadoutDecision {
        val nextOverheating =
            determineHysteresisState(
                valuesCelsius = data.wheels.values.finiteCelsius(),
                highThresholdCelsius = settings.brakeTemperatureHighThresholdCelsius.value.toFloat(),
                hysteresisCelsius = BRAKE_OVERHEAT_HYSTERESIS_CELSIUS,
                currentState = state.brakeOverheating,
            )
        val hottest =
            data.wheels.entries
                .filter { it.value.value.isFinite() }
                .maxByOrNull { it.value.value }
        val shouldAnnounce =
            !state.brakeOverheating && nextOverheating &&
                settings.enabledStates.readoutEnabled(AceWindowsReadoutItemKey.BrakeTemperature.Root) &&
                settings.enabledStates.readoutEnabled(AceWindowsReadoutItemKey.BrakeTemperature.OverheatWarning)
        return AceWindowsNarratorReadoutDecision(
            state = state.copy(brakeOverheating = nextOverheating),
            events =
                listOfNotNull(
                    hottest
                        ?.takeIf { shouldAnnounce }
                        ?.let { AceWindowsBrakeOverheat(it.value.value.roundToInt(), it.key) },
                ),
        )
    }
}
