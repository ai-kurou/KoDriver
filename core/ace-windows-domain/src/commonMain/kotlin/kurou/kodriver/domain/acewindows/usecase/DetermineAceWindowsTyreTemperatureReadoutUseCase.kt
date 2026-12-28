package kurou.kodriver.domain.acewindows.usecase

import kurou.kodriver.domain.acewindows.model.AceWindowsTyreCarcassTemperatureData
import kurou.kodriver.domain.acewindows.model.AceWindowsWheelTemperature
import kurou.kodriver.domain.engine.AceWindowsTyreOverheat
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.finiteCelsius
import kurou.kodriver.domain.model.readoutEnabled
import kurou.kodriver.domain.usecase.determineHysteresisState
import kotlin.math.roundToInt

private const val TYRE_OVERHEAT_HYSTERESIS_CELSIUS = 5f

/** ACE のタイヤカーカス温度から、今回読み上げるべき音声イベントを決定する UseCase。 */
public class DetermineAceWindowsTyreTemperatureReadoutUseCase {
    /** 最も高温の輪を返す。未受信・鮮度切れ・全輪が非有限または0以下の場合はデータなしとして扱う。 */
    public fun currentMaxTyreTemperature(data: AceWindowsTyreCarcassTemperatureData?): AceWindowsWheelTemperature? =
        data
            ?.wheels
            ?.entries
            ?.filter { it.value.value.isFinite() && it.value.value > 0f }
            ?.maxByOrNull { it.value.value }
            ?.let { AceWindowsWheelTemperature(it.key, it.value.value.roundToInt()) }

    public fun determineTyreTemperatureOverheat(
        state: AceWindowsNarratorState,
        data: AceWindowsTyreCarcassTemperatureData,
        settings: AceWindowsNarratorReadoutSettings,
    ): AceWindowsNarratorReadoutDecision {
        val hotThreshold = settings.tyreTemperatureHighThresholdCelsius.value.toFloat()
        val celsius = data.wheels.values.finiteCelsius()
        val nextOverheating =
            determineHysteresisState(
                valuesCelsius = celsius,
                highThresholdCelsius = hotThreshold,
                hysteresisCelsius = TYRE_OVERHEAT_HYSTERESIS_CELSIUS,
                currentState = state.tyreOverheating,
            )
        val hottest =
            data.wheels.entries
                .filter { it.value.value.isFinite() }
                .maxByOrNull { it.value.value }
        val shouldAnnounce =
            !state.tyreOverheating && nextOverheating &&
                settings.enabledStates.readoutEnabled(AceWindowsReadoutItemKey.TyreTemperature.Root) &&
                settings.enabledStates.readoutEnabled(AceWindowsReadoutItemKey.TyreTemperature.OverheatWarning)
        return AceWindowsNarratorReadoutDecision(
            state = state.copy(tyreOverheating = nextOverheating),
            events =
                listOfNotNull(
                    hottest
                        ?.takeIf { shouldAnnounce }
                        ?.let { AceWindowsTyreOverheat(it.value.value.roundToInt(), it.key) },
                ),
        )
    }
}
