package kurou.kodriver.domain.acrwindows.usecase

import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
import kurou.kodriver.domain.engine.AcrWindowsTyrePressureHigh
import kurou.kodriver.domain.engine.AcrWindowsTyrePressureLow
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.readoutEnabled
import kurou.kodriver.domain.usecase.determineHysteresisState
import kotlin.math.roundToInt

private const val TYRE_PRESSURE_HYSTERESIS_KPA = 5f

/** ACR のタイヤ空気圧から、今回読み上げるべき音声イベントを決定する UseCase。 */
public class DetermineAcrWindowsTyrePressureReadoutUseCase {
    /**
     * いずれかの輪が閾値に達したときに1回だけ読み上げ、全輪が閾値から 5 kPa 以上戻るまで読み上げ直さない。
     * メニュー・ポーズ中などは空気圧が空になるため、直前の状態を維持する。
     */
    public fun determineTyrePressure(
        state: AcrWindowsNarratorState,
        data: AcrWindowsVehicleData,
        settings: AcrWindowsNarratorReadoutSettings,
    ): AcrWindowsNarratorReadoutDecision {
        val pressures =
            data.tyrePressures.values
                .map { it.value.toFloat() }
                .filter { it.isFinite() }
        val lowThreshold = settings.tyrePressureLowThreshold.value.toFloat()
        val highThreshold = settings.tyrePressureHighThreshold.value.toFloat()
        // 下回る判定は、符号を反転して上回る判定と同じヒステリシスを使う。
        val nextLow =
            determineHysteresisState(
                pressures.map { -it },
                -lowThreshold,
                TYRE_PRESSURE_HYSTERESIS_KPA,
                state.tyrePressureLow,
            )
        val nextHigh =
            determineHysteresisState(
                pressures,
                highThreshold,
                TYRE_PRESSURE_HYSTERESIS_KPA,
                state.tyrePressureHigh,
            )
        val rootEnabled = settings.enabledStates.readoutEnabled(AcrWindowsReadoutItemKey.TyrePressure.Root)
        val events =
            listOfNotNull(
                AcrWindowsTyrePressureLow(lowThreshold.roundToInt()).takeIf {
                    rootEnabled && !state.tyrePressureLow && nextLow &&
                        settings.enabledStates.readoutEnabled(AcrWindowsReadoutItemKey.TyrePressure.LowWarning)
                },
                AcrWindowsTyrePressureHigh(highThreshold.roundToInt()).takeIf {
                    rootEnabled && !state.tyrePressureHigh && nextHigh &&
                        settings.enabledStates.readoutEnabled(AcrWindowsReadoutItemKey.TyrePressure.HighWarning)
                },
            )
        return AcrWindowsNarratorReadoutDecision(
            state = state.copy(tyrePressureLow = nextLow, tyrePressureHigh = nextHigh),
            events = events,
        )
    }
}
