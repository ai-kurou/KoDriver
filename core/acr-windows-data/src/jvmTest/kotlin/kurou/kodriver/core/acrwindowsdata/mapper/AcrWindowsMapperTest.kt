package kurou.kodriver.core.acrwindowsdata.mapper

import kurou.kodriver.core.acrwindowsdata.acrBuffer
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStatusData
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStatusType
import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
import kurou.kodriver.domain.model.CelsiusReading
import kurou.kodriver.domain.model.PressureKpa
import kurou.kodriver.domain.model.WheelIndex
import kotlin.test.Test
import kotlin.test.assertEquals

class AcrWindowsMapperTest {
    @Test
    fun `走行中は各値を読み取りギアは -1 がリバースになり温度は摂氏で空気圧は kPa になる`() {
        listOf(0 to -1, 1 to 0, 4 to 3).forEach { (rawGear, expectedGear) ->
            val buffer = acrBuffer()
            buffer.putInt(16, rawGear)
            buffer.putInt(20, 6_500)
            buffer.putFloat(28, 123.5f)
            // FL, FR, RL, RR の順に 4 バイトずつ並ぶ。
            listOf(30f, 31f, 32f, 33f).forEachIndexed { i, psi -> buffer.putFloat(88 + i * 4, psi) }
            listOf(373.15f, 473.15f, 573.15f, 673.15f).forEachIndexed {
                i,
                kelvin,
                ->
                buffer.putFloat(348 + i * 4, kelvin)
            }

            assertEquals(
                AcrWindowsVehicleData(
                    isActive = true,
                    speedKmh = 123.5f,
                    engineRpm = 6_500,
                    gear = expectedGear,
                    brakeTemperatures =
                        WheelIndex.entries
                            .zip(listOf(373.15f, 473.15f, 573.15f, 673.15f).map { CelsiusReading(it - 273.15f) })
                            .toMap(),
                    tyrePressures =
                        WheelIndex.entries.zip(listOf(30, 31, 32, 33).map { PressureKpa(it * 6.894757) }).toMap(),
                ),
                AcrWindowsMapper.mapVehicle(buffer),
            )
        }
    }

    @Test
    fun `空気圧が 0 の場合は走行中ではないとして値をすべて 0 にする`() {
        val buffer = acrBuffer()
        buffer.putInt(0, 10)

        assertEquals(
            AcrWindowsVehicleData(
                isActive = false,
                speedKmh = 0f,
                engineRpm = 0,
                gear = 0,
                brakeTemperatures = emptyMap(),
                tyrePressures = emptyMap(),
            ),
            AcrWindowsMapper.mapVehicle(buffer),
        )
    }

    @Test
    fun `Graphics の status を読み取る`() {
        val buffer = acrBuffer()
        buffer.putInt(4, 2)

        assertEquals(AcrWindowsStatusData(AcrWindowsStatusType.LIVE), AcrWindowsMapper.mapStatus(buffer))
    }

    @Test
    fun `Graphics の走行距離と Static のステージ長を読み取る`() {
        val buffer = acrBuffer()
        buffer.putFloat(156, 1_234.5f)
        buffer.putFloat(520, 5_400f)

        assertEquals(1_234.5f, AcrWindowsMapper.mapDistanceTraveled(buffer))
        assertEquals(5_400f, AcrWindowsMapper.mapStageLength(buffer))
    }
}
