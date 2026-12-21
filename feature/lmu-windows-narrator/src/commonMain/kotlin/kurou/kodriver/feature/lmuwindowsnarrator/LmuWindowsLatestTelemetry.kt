package kurou.kodriver.feature.lmuwindowsnarrator

import kurou.kodriver.domain.lmuwindows.model.LmuWindowsBrakeTemperatureData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsBrakeWearRemainingData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsClassCarGapData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFfbClippingData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsRemainingFuelData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreCarcassTemperatureData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreWearData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVirtualEnergyData

/**
 * 手動読み上げ用に保持する、各テレメトリの最新値と受信時刻。
 * replay なしの共有 Flow を再購読せず、共有前に値と受信時刻を一緒に更新する。
 */
internal class LmuWindowsLatestTelemetry {
    var virtualEnergy = LmuWindowsReceivedValue<LmuWindowsVirtualEnergyData>(null, 0L)
    var fuel = LmuWindowsReceivedValue<LmuWindowsRemainingFuelData>(null, 0L)
    var classCarGap = LmuWindowsReceivedValue<LmuWindowsClassCarGapData>(null, 0L)
    var tyreWear = LmuWindowsReceivedValue<LmuWindowsTyreWearData>(null, 0L)
    var brakeWear = LmuWindowsReceivedValue<LmuWindowsBrakeWearRemainingData>(null, 0L)
    var brakeTemperature = LmuWindowsReceivedValue<LmuWindowsBrakeTemperatureData>(null, 0L)
    var tyreTemperature = LmuWindowsReceivedValue<LmuWindowsTyreCarcassTemperatureData>(null, 0L)
    var bestLapTimeMs = LmuWindowsReceivedValue<Long>(null, 0L)
    var ffbClipping = LmuWindowsReceivedValue<LmuWindowsFfbClippingData>(null, 0L)

    /** ピットタイミングを最後に評価した時刻。[reset] では破棄しない。 */
    var pitTimingUpdatedAtMs: Long = 0L

    /** 値と受信時刻を未受信の状態へ戻す。 */
    fun reset() {
        virtualEnergy = LmuWindowsReceivedValue(null, 0L)
        fuel = LmuWindowsReceivedValue(null, 0L)
        classCarGap = LmuWindowsReceivedValue(null, 0L)
        tyreWear = LmuWindowsReceivedValue(null, 0L)
        brakeWear = LmuWindowsReceivedValue(null, 0L)
        brakeTemperature = LmuWindowsReceivedValue(null, 0L)
        tyreTemperature = LmuWindowsReceivedValue(null, 0L)
        bestLapTimeMs = LmuWindowsReceivedValue(null, 0L)
        ffbClipping = LmuWindowsReceivedValue(null, 0L)
    }

    fun snapshot(): LmuWindowsManualReadoutSnapshot =
        LmuWindowsManualReadoutSnapshot(
            virtualEnergy = virtualEnergy,
            fuel = fuel,
            classCarGap = classCarGap,
            tyreWear = tyreWear,
            brakeWear = brakeWear,
            brakeTemperature = brakeTemperature,
            tyreTemperature = tyreTemperature,
            bestLapTimeMs = bestLapTimeMs,
            ffbClipping = ffbClipping,
            pitTimingUpdatedAtMs = pitTimingUpdatedAtMs,
        )
}
