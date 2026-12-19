package kurou.kodriver.feature.lmuwindowsnarrator

import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFfbClippingData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVirtualEnergyData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVirtualEnergyRatio
import kotlin.test.Test
import kotlin.test.assertEquals

class LmuWindowsLatestTelemetryTest {
    private val telemetry = LmuWindowsLatestTelemetry()
    private val virtualEnergy = LmuWindowsVirtualEnergyData(LmuWindowsVirtualEnergyRatio(0.5))

    @Test
    fun `未受信のスナップショットは全て値なしで受信時刻0`() {
        assertEquals(
            LmuWindowsManualReadoutSnapshot(
                virtualEnergy = LmuWindowsReceivedValue(null, 0L),
                fuel = LmuWindowsReceivedValue(null, 0L),
                classCarGap = LmuWindowsReceivedValue(null, 0L),
                tyreWear = LmuWindowsReceivedValue(null, 0L),
                brakeWear = LmuWindowsReceivedValue(null, 0L),
                brakeTemperature = LmuWindowsReceivedValue(null, 0L),
                tyreTemperature = LmuWindowsReceivedValue(null, 0L),
                bestLapTimeMs = LmuWindowsReceivedValue(null, 0L),
                ffbClipping = LmuWindowsReceivedValue(null, 0L),
                pitTimingUpdatedAtMs = 0L,
            ),
            telemetry.snapshot(),
        )
    }

    @Test
    fun `snapshotは保持した値と受信時刻をそのまま返し、resetは値を破棄してピットタイミング時刻は残す`() {
        telemetry.virtualEnergy = LmuWindowsReceivedValue(virtualEnergy, 100L)
        telemetry.bestLapTimeMs = LmuWindowsReceivedValue(90_000L, 200L)
        telemetry.ffbClipping = LmuWindowsReceivedValue(LmuWindowsFfbClippingData(0.5f), 250L)
        telemetry.pitTimingUpdatedAtMs = 300L

        val snapshot = telemetry.snapshot()
        assertEquals(LmuWindowsReceivedValue(virtualEnergy, 100L), snapshot.virtualEnergy)
        assertEquals(LmuWindowsReceivedValue(90_000L, 200L), snapshot.bestLapTimeMs)
        assertEquals(LmuWindowsReceivedValue(LmuWindowsFfbClippingData(0.5f), 250L), snapshot.ffbClipping)
        assertEquals(300L, snapshot.pitTimingUpdatedAtMs)

        telemetry.reset()

        val reset = telemetry.snapshot()
        assertEquals(LmuWindowsReceivedValue<LmuWindowsVirtualEnergyData>(null, 0L), reset.virtualEnergy)
        assertEquals(LmuWindowsReceivedValue<Long>(null, 0L), reset.bestLapTimeMs)
        assertEquals(LmuWindowsReceivedValue<LmuWindowsFfbClippingData>(null, 0L), reset.ffbClipping)
        assertEquals(300L, reset.pitTimingUpdatedAtMs)
    }
}
