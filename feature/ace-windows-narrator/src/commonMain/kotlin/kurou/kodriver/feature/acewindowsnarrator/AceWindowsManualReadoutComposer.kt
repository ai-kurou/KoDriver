package kurou.kodriver.feature.acewindowsnarrator

import kurou.kodriver.domain.acewindows.model.AceWindowsBrakeTemperatureData
import kurou.kodriver.domain.acewindows.model.AceWindowsCarGapData
import kurou.kodriver.domain.acewindows.model.AceWindowsFuelData
import kurou.kodriver.domain.acewindows.model.AceWindowsMyBestLapData
import kurou.kodriver.domain.acewindows.model.AceWindowsRemainingFuelLapsData
import kurou.kodriver.domain.acewindows.model.AceWindowsTyreCarcassTemperatureData
import kurou.kodriver.domain.acewindows.model.aceWindowsManualReadoutItemTextDefault
import kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsBrakeTemperatureReadoutUseCase
import kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsFuelReadoutUseCase
import kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsMyBestLapReadoutUseCase
import kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsTyreTemperatureReadoutUseCase
import kurou.kodriver.domain.model.AceWindowsManualReadoutItem
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.ManualReadoutValue
import kurou.kodriver.domain.model.NARRATOR_CURRENT_VALUE_MAX_AGE_MS

/** 受信した最新値と受信時刻。未受信は [value] が null。 */
internal data class AceWindowsReceivedValue<T : Any>(
    val value: T? = null,
    val receivedAtMs: Long = 0L,
) {
    /** 受信から [NARRATOR_CURRENT_VALUE_MAX_AGE_MS] 以内なら値を返し、超えていれば null。 */
    fun freshValue(observedAtMs: Long): T? =
        value?.takeIf { observedAtMs - receivedAtMs <= NARRATOR_CURRENT_VALUE_MAX_AGE_MS }
}

/**
 * 手動読み上げの組み立てに使う、ある時点の最新テレメトリ。
 *
 * 自己ベストは変化しない間サーバーから再送されない（Android）ため、他の項目と違い鮮度判定をしない。
 */
internal data class AceWindowsManualReadoutSnapshot(
    val fuel: AceWindowsReceivedValue<AceWindowsFuelData>,
    val fuelLaps: AceWindowsReceivedValue<AceWindowsRemainingFuelLapsData>,
    val tyreTemperature: AceWindowsReceivedValue<AceWindowsTyreCarcassTemperatureData>,
    val brakeTemperature: AceWindowsReceivedValue<AceWindowsBrakeTemperatureData>,
    val gap: AceWindowsReceivedValue<AceWindowsCarGapData>,
    val bestLap: AceWindowsMyBestLapData?,
)

/** 手動読み上げのセットとテレメトリのスナップショットから、読み上げ項目を組み立てる。 */
internal class AceWindowsManualReadoutComposer(
    private val fuelReadout: DetermineAceWindowsFuelReadoutUseCase,
    private val tyreReadout: DetermineAceWindowsTyreTemperatureReadoutUseCase,
    private val brakeReadout: DetermineAceWindowsBrakeTemperatureReadoutUseCase,
    private val myBestLapReadout: DetermineAceWindowsMyBestLapReadoutUseCase,
) {
    /** 鮮度切れ・未受信の値は null（データ無し）にして、セットの項目順に返す。対応外のキーの値は null。 */
    fun compose(
        set: ManualReadoutSet,
        snapshot: AceWindowsManualReadoutSnapshot,
        observedAtMs: Long,
    ): List<AceWindowsManualReadoutItem> {
        val percent = fuelReadout.currentRemainingFuelPercent(snapshot.fuel.freshValue(observedAtMs))
        val laps = fuelReadout.currentRemainingFuelLaps(snapshot.fuelLaps.freshValue(observedAtMs))
        val tyreTemperature =
            tyreReadout.currentMaxTyreTemperature(snapshot.tyreTemperature.freshValue(observedAtMs))
        val brakeTemperature =
            brakeReadout.currentMaxBrakeTemperature(snapshot.brakeTemperature.freshValue(observedAtMs))
        val gap = snapshot.gap.freshValue(observedAtMs)
        val bestLapTimeMs = myBestLapReadout.currentBestLapTimeMs(snapshot.bestLap)
        return set.itemKeys.map { key ->
            val value =
                when (key) {
                    AceWindowsReadoutItemKey.RemainingFuel.Root.value -> {
                        percent?.let { ManualReadoutValue.Percent(it) }
                    }

                    AceWindowsReadoutItemKey.RemainingFuelLaps.Root.value -> {
                        laps?.let { ManualReadoutValue.RemainingLaps(it) }
                    }

                    AceWindowsReadoutItemKey.MyBestLap.Root.value -> {
                        bestLapTimeMs?.let { ManualReadoutValue.LapTimeMs(it) }
                    }

                    AceWindowsReadoutItemKey.TyreTemperature.Root.value -> {
                        tyreTemperature?.let { ManualReadoutValue.WheelCelsius(it.celsius, it.wheel) }
                    }

                    AceWindowsReadoutItemKey.BrakeTemperature.Root.value -> {
                        brakeTemperature?.let { ManualReadoutValue.WheelCelsius(it.celsius, it.wheel) }
                    }

                    else -> {
                        null
                    }
                }
            AceWindowsManualReadoutItem(
                key,
                set.itemTexts[key] ?: aceWindowsManualReadoutItemTextDefault(key),
                value,
                gap = gap.takeIf { key == AceWindowsReadoutItemKey.CarGap.Root.value },
            )
        }
    }
}
