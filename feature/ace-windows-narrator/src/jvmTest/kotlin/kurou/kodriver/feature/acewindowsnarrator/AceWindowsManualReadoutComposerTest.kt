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
import kurou.kodriver.domain.model.CelsiusReading
import kurou.kodriver.domain.model.FuelPercent
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.ManualReadoutValue
import kurou.kodriver.domain.model.NARRATOR_CURRENT_VALUE_MAX_AGE_MS
import kurou.kodriver.domain.model.WheelIndex
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AceWindowsManualReadoutComposerTest {
    private val composer =
        AceWindowsManualReadoutComposer(
            DetermineAceWindowsFuelReadoutUseCase(),
            DetermineAceWindowsTyreTemperatureReadoutUseCase(),
            DetermineAceWindowsBrakeTemperatureReadoutUseCase(),
            DetermineAceWindowsMyBestLapReadoutUseCase(),
        )

    private val fuelKey = AceWindowsReadoutItemKey.RemainingFuel.Root.value
    private val fuelLapsKey = AceWindowsReadoutItemKey.RemainingFuelLaps.Root.value
    private val bestLapKey = AceWindowsReadoutItemKey.MyBestLap.Root.value
    private val tyreKey = AceWindowsReadoutItemKey.TyreTemperature.Root.value
    private val brakeKey = AceWindowsReadoutItemKey.BrakeTemperature.Root.value
    private val gapKey = AceWindowsReadoutItemKey.CarGap.Root.value
    private val allKeys = listOf(fuelKey, fuelLapsKey, bestLapKey, tyreKey, brakeKey, gapKey)

    private val gap = AceWindowsCarGapData(gapAheadSeconds = 1.5f, gapBehindSeconds = 2.5f)
    private val observedAtMs = 100_000L

    private fun snapshot(receivedAtMs: Long) =
        AceWindowsManualReadoutSnapshot(
            fuel = AceWindowsReceivedValue(AceWindowsFuelData(FuelPercent(42.4)), receivedAtMs),
            fuelLaps = AceWindowsReceivedValue(AceWindowsRemainingFuelLapsData(7.9f), receivedAtMs),
            tyreTemperature =
                AceWindowsReceivedValue(
                    AceWindowsTyreCarcassTemperatureData(mapOf(WheelIndex.FRONT_LEFT to CelsiusReading(80.4f))),
                    receivedAtMs,
                ),
            brakeTemperature =
                AceWindowsReceivedValue(
                    AceWindowsBrakeTemperatureData(mapOf(WheelIndex.FRONT_LEFT to CelsiusReading(300.2f))),
                    receivedAtMs,
                ),
            gap = AceWindowsReceivedValue(gap, receivedAtMs),
            bestLap = AceWindowsMyBestLapData(bestLapTimeMs = 83_456),
        )

    private val emptySnapshot =
        AceWindowsManualReadoutSnapshot(
            fuel = AceWindowsReceivedValue(),
            fuelLaps = AceWindowsReceivedValue(),
            tyreTemperature = AceWindowsReceivedValue(),
            brakeTemperature = AceWindowsReceivedValue(),
            gap = AceWindowsReceivedValue(),
            bestLap = null,
        )

    private fun item(
        key: String,
        value: ManualReadoutValue?,
        gap: AceWindowsCarGapData? = null,
        text: String = aceWindowsManualReadoutItemTextDefault(key),
    ) = AceWindowsManualReadoutItem(key, text, value, gap)

    @Test
    fun `鮮度内の値は項目ごとの値に割り当て、車間は gap だけを渡す`() {
        val items = composer.compose(ManualReadoutSet("set", allKeys), snapshot(observedAtMs), observedAtMs)

        assertEquals(
            listOf(
                item(fuelKey, ManualReadoutValue.Percent(42)),
                item(fuelLapsKey, ManualReadoutValue.RemainingLaps(7)),
                item(bestLapKey, ManualReadoutValue.LapTimeMs(83_456)),
                item(tyreKey, ManualReadoutValue.WheelCelsius(80, WheelIndex.FRONT_LEFT)),
                item(brakeKey, ManualReadoutValue.WheelCelsius(300, WheelIndex.FRONT_LEFT)),
                item(gapKey, null, gap),
            ),
            items,
        )
    }

    @Test
    fun `受信から鮮度の上限ちょうどは有効で、超えた値と未受信はデータ無しにし、自己ベストは鮮度判定しない`() {
        val boundary =
            composer.compose(
                ManualReadoutSet("set", allKeys),
                snapshot(observedAtMs - NARRATOR_CURRENT_VALUE_MAX_AGE_MS),
                observedAtMs,
            )
        assertEquals(snapshotItems(), boundary)

        val staleReceivedAtMs = observedAtMs - NARRATOR_CURRENT_VALUE_MAX_AGE_MS - 1
        val stale = composer.compose(ManualReadoutSet("set", allKeys), snapshot(staleReceivedAtMs), observedAtMs)
        val unreceived = composer.compose(ManualReadoutSet("set", allKeys), emptySnapshot, observedAtMs)

        assertEquals(
            allKeys.map { item(it, if (it == bestLapKey) ManualReadoutValue.LapTimeMs(83_456) else null) },
            stale,
        )
        assertEquals(allKeys.map { item(it, null) }, unreceived)
    }

    @Test
    fun `編集済みの文言を使い、対応外のキーは値も gap も持たない`() {
        val set = ManualReadoutSet("set", listOf(fuelKey, "unknown"), itemTexts = mapOf(fuelKey to "残り{percent}"))

        val items = composer.compose(set, snapshot(observedAtMs), observedAtMs)

        assertEquals(
            listOf(
                item(fuelKey, ManualReadoutValue.Percent(42), text = "残り{percent}"),
                AceWindowsManualReadoutItem("unknown", aceWindowsManualReadoutItemTextDefault("unknown"), null),
            ),
            items,
        )
        assertNull(items[1].gap)
    }

    private fun snapshotItems() =
        listOf(
            item(fuelKey, ManualReadoutValue.Percent(42)),
            item(fuelLapsKey, ManualReadoutValue.RemainingLaps(7)),
            item(bestLapKey, ManualReadoutValue.LapTimeMs(83_456)),
            item(tyreKey, ManualReadoutValue.WheelCelsius(80, WheelIndex.FRONT_LEFT)),
            item(brakeKey, ManualReadoutValue.WheelCelsius(300, WheelIndex.FRONT_LEFT)),
            item(gapKey, null, gap),
        )
}
