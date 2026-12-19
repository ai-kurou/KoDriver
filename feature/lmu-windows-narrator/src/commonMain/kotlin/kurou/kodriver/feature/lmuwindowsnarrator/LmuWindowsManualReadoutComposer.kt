package kurou.kodriver.feature.lmuwindowsnarrator

import kurou.kodriver.domain.lmuwindows.model.LmuWindowsBrakeTemperatureData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsBrakeWearRemainingData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsBrakeWearWheelRemaining
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsClassCarGapData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFfbClippingData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsRemainingFuelData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreCarcassTemperatureData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreWearData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreWearRatio
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVirtualEnergyData
import kurou.kodriver.domain.lmuwindows.model.lmuWindowsManualReadoutItemKeys
import kurou.kodriver.domain.lmuwindows.model.lmuWindowsManualReadoutItemTextDefault
import kurou.kodriver.domain.lmuwindows.usecase.DetermineLmuWindowsManualReadoutUseCase
import kurou.kodriver.domain.lmuwindows.usecase.LmuWindowsNarratorState
import kurou.kodriver.domain.model.CelsiusReading
import kurou.kodriver.domain.model.LmuWindowsManualReadoutItem
import kurou.kodriver.domain.model.LmuWindowsManualReadoutValue
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.NARRATOR_CURRENT_VALUE_MAX_AGE_MS
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.model.isLmuWindowsManualReadoutClassCarGapItem
import kurou.kodriver.domain.model.isLmuWindowsManualReadoutTemperatureItem
import kotlin.math.abs

/** 受信した最新値と受信時刻。未受信は [value] が null。 */
internal data class LmuWindowsReceivedValue<T : Any>(
    val value: T?,
    val receivedAtMs: Long,
) {
    /** 受信から [NARRATOR_CURRENT_VALUE_MAX_AGE_MS] 以内なら値を返し、超えていれば null。 */
    fun freshValue(observedAtMs: Long): T? =
        value?.takeIf { observedAtMs - receivedAtMs <= NARRATOR_CURRENT_VALUE_MAX_AGE_MS }
}

/** 手動読み上げの組み立てに使う、ある時点の最新テレメトリ。 */
internal data class LmuWindowsManualReadoutSnapshot(
    val virtualEnergy: LmuWindowsReceivedValue<LmuWindowsVirtualEnergyData>,
    val fuel: LmuWindowsReceivedValue<LmuWindowsRemainingFuelData>,
    val classCarGap: LmuWindowsReceivedValue<LmuWindowsClassCarGapData>,
    val tyreWear: LmuWindowsReceivedValue<LmuWindowsTyreWearData>,
    val brakeWear: LmuWindowsReceivedValue<LmuWindowsBrakeWearRemainingData>,
    val brakeTemperature: LmuWindowsReceivedValue<LmuWindowsBrakeTemperatureData>,
    val tyreTemperature: LmuWindowsReceivedValue<LmuWindowsTyreCarcassTemperatureData>,
    val bestLapTimeMs: LmuWindowsReceivedValue<Long>,
    val ffbClipping: LmuWindowsReceivedValue<LmuWindowsFfbClippingData>,
    val pitTimingUpdatedAtMs: Long,
)

/** 手動読み上げのセットとテレメトリのスナップショットから、読み上げ項目を組み立てる。 */
internal class LmuWindowsManualReadoutComposer(
    private val manualReadoutUseCase: DetermineLmuWindowsManualReadoutUseCase,
) {
    /** 対応していない項目は除き、鮮度切れ・未受信の値は null（データ無し）にして保存順に返す。 */
    fun compose(
        set: ManualReadoutSet,
        snapshot: LmuWindowsManualReadoutSnapshot,
        state: LmuWindowsNarratorState,
        observedAtMs: Long,
    ): List<LmuWindowsManualReadoutItem> {
        val energy = snapshot.virtualEnergy.freshValue(observedAtMs)
        val fuel = snapshot.fuel.freshValue(observedAtMs)
        val classCarGap = snapshot.classCarGap.freshValue(observedAtMs)
        val tyreWear = snapshot.tyreWear.freshValue(observedAtMs)
        val brakeWear = snapshot.brakeWear.freshValue(observedAtMs)
        val brakeTemperature = snapshot.brakeTemperature.freshValue(observedAtMs)
        val tyreTemperature = snapshot.tyreTemperature.freshValue(observedAtMs)
        val bestLapTimeMs = snapshot.bestLapTimeMs.freshValue(observedAtMs)?.takeIf { it > 0 }
        val ffbClipping = snapshot.ffbClipping.freshValue(observedAtMs)
        val pitTimingFresh = observedAtMs - snapshot.pitTimingUpdatedAtMs <= NARRATOR_CURRENT_VALUE_MAX_AGE_MS
        return set.itemKeys.filter { it in lmuWindowsManualReadoutItemKeys() }.map { key ->
            val ratio =
                ratio(
                    key = key,
                    fuel = fuel,
                    energy = energy,
                )
            val wheelValue = wheelValue(key, tyreWear, brakeWear, tyreTemperature, brakeTemperature)
            val remainingLaps =
                remainingLaps(
                    key = key,
                    state = state,
                    hasEnergy = energy != null,
                    hasTyreWear = tyreWear != null,
                    hasFuel = fuel != null,
                    pitTimingFresh = pitTimingFresh,
                )
            val value =
                ratio?.let { LmuWindowsManualReadoutValue.Ratio(it) }
                    ?: wheelValue
                    ?: bestLapTimeMs
                        ?.takeIf { key == LmuWindowsReadoutItemKey.MyBestLap.Root.value }
                        ?.let { LmuWindowsManualReadoutValue.LapTimeMs(it) }
                    ?: ffbClipping
                        ?.takeIf { key == LmuWindowsReadoutItemKey.FfbClipping.Root.value }
                        ?.let { LmuWindowsManualReadoutValue.FfbOutputRatio(abs(it.ffbTorque).toDouble()) }
                    ?: classCarGap
                        ?.takeIf { isLmuWindowsManualReadoutClassCarGapItem(key) }
                        ?.let { LmuWindowsManualReadoutValue.ClassCarGap(it) }
                    ?: remainingLaps?.let { LmuWindowsManualReadoutValue.RemainingLaps(it) }
            LmuWindowsManualReadoutItem(
                key,
                set.itemTexts[key] ?: lmuWindowsManualReadoutItemTextDefault(key),
                value,
            )
        }
    }

    private fun ratio(
        key: String,
        fuel: LmuWindowsRemainingFuelData?,
        energy: LmuWindowsVirtualEnergyData?,
    ): Double? =
        when {
            key == LmuWindowsReadoutItemKey.PitTiming.VirtualEnergy.value ||
                key == LmuWindowsReadoutItemKey.PitTiming.TyreWear.value ||
                key == LmuWindowsReadoutItemKey.TyreWear.Root.value ||
                key == LmuWindowsReadoutItemKey.BrakeWear.Root.value ||
                key == LmuWindowsReadoutItemKey.RemainingFuel.Laps.value ||
                key == LmuWindowsReadoutItemKey.MyBestLap.Root.value ||
                key == LmuWindowsReadoutItemKey.FfbClipping.Root.value ||
                isLmuWindowsManualReadoutClassCarGapItem(key) ||
                isLmuWindowsManualReadoutTemperatureItem(key) -> {
                null
            }

            key == LmuWindowsReadoutItemKey.RemainingFuel.Root.value -> {
                fuel?.exactPercent?.let { it / PERCENTAGE_SCALE }
            }

            else -> {
                energy?.remainingRatio?.value
            }
        }

    private fun remainingLaps(
        key: String,
        state: LmuWindowsNarratorState,
        hasEnergy: Boolean,
        hasTyreWear: Boolean,
        hasFuel: Boolean,
        pitTimingFresh: Boolean,
    ): Int? =
        when {
            key == LmuWindowsReadoutItemKey.RemainingFuel.Laps.value -> {
                if (hasFuel) manualReadoutUseCase.manualFuelRemainingLaps(state) else null
            }

            !pitTimingFresh -> {
                null
            }

            key == LmuWindowsReadoutItemKey.PitTiming.VirtualEnergy.value && hasEnergy -> {
                manualReadoutUseCase.manualPitTimingVirtualEnergyRemainingLaps(state)
            }

            key == LmuWindowsReadoutItemKey.PitTiming.TyreWear.value && hasTyreWear -> {
                manualReadoutUseCase.manualPitTimingTyreWearRemainingLaps(state)
            }

            else -> {
                null
            }
        }

    /** 輪ごとの項目（タイヤ摩耗・ブレーキ残量・タイヤ温度・ブレーキ温度）の、最も摩耗した輪または最も高温の輪を含む値。対象外・データ無しなら null。 */
    private fun wheelValue(
        key: String,
        tyreWear: LmuWindowsTyreWearData?,
        brakeWear: LmuWindowsBrakeWearRemainingData?,
        tyreTemperature: LmuWindowsTyreCarcassTemperatureData?,
        brakeTemperature: LmuWindowsBrakeTemperatureData?,
    ): LmuWindowsManualReadoutValue? =
        worstTyreWheel(key, tyreWear)?.let { LmuWindowsManualReadoutValue.WheelRatio(it.value.value, it.key) }
            ?: worstBrakeWheel(key, brakeWear)?.let {
                LmuWindowsManualReadoutValue.WheelRatio(it.value.remainingPercent / PERCENTAGE_SCALE, it.key)
            }
            ?: hottestTemperatureWheel(key, tyreTemperature, brakeTemperature)?.let {
                LmuWindowsManualReadoutValue.WheelCelsius(it.value.value, it.key)
            }

    /** タイヤ温度・ブレーキ温度項目の最も高温の輪。温度項目以外、またはデータ無しなら null。 */
    private fun hottestTemperatureWheel(
        key: String,
        tyreTemperature: LmuWindowsTyreCarcassTemperatureData?,
        brakeTemperature: LmuWindowsBrakeTemperatureData?,
    ): Map.Entry<WheelIndex, CelsiusReading>? =
        when (key) {
            LmuWindowsReadoutItemKey.TyreTemperature.Root.value -> {
                tyreTemperature?.let { hottestFiniteWheel(it.wheels) }
            }

            LmuWindowsReadoutItemKey.BrakeTemperature.Root.value -> {
                brakeTemperature?.let { hottestFiniteWheel(it.wheels) }
            }

            else -> {
                null
            }
        }

    /** タイヤ摩耗項目の最も摩耗した（残存率が最小の）輪。タイヤ摩耗以外、またはデータ無しなら null。 */
    private fun worstTyreWheel(
        key: String,
        tyreWear: LmuWindowsTyreWearData?,
    ): Map.Entry<WheelIndex, LmuWindowsTyreWearRatio>? =
        if (key == LmuWindowsReadoutItemKey.TyreWear.Root.value) {
            tyreWear?.wheels?.entries?.minByOrNull { it.value }
        } else {
            null
        }

    /** ブレーキ残量項目の最も摩耗した（残量が最小の）輪。ブレーキ残量以外、またはデータ無しなら null。 */
    private fun worstBrakeWheel(
        key: String,
        brakeWear: LmuWindowsBrakeWearRemainingData?,
    ): Map.Entry<WheelIndex, LmuWindowsBrakeWearWheelRemaining>? =
        if (key == LmuWindowsReadoutItemKey.BrakeWear.Root.value) {
            brakeWear?.wheels?.entries?.minByOrNull { it.value.remainingPercent }
        } else {
            null
        }

    /** 非有限値を除いて最も高温の輪を返す。有効な値が無ければ null（データ無し扱い）。 */
    private fun hottestFiniteWheel(wheels: Map<WheelIndex, CelsiusReading>): Map.Entry<WheelIndex, CelsiusReading>? =
        wheels.entries.filter { it.value.value.isFinite() }.maxByOrNull { it.value.value }
}

private const val PERCENTAGE_SCALE = 100.0
