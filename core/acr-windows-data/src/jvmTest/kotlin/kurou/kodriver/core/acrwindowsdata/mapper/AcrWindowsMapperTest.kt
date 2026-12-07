package kurou.kodriver.core.acrwindowsdata.mapper

import kurou.kodriver.core.acrwindowsdata.acrBuffer
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStatusData
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStatusType
import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
import kotlin.test.Test
import kotlin.test.assertEquals

class AcrWindowsMapperTest {
    @Test
    fun `走行中は速度と回転数とギアを読み取りギアは -1 がリバースになる`() {
        listOf(0 to -1, 1 to 0, 4 to 3).forEach { (rawGear, expectedGear) ->
            val buffer = acrBuffer()
            buffer.putInt(16, rawGear)
            buffer.putInt(20, 6_500)
            buffer.putFloat(28, 123.5f)
            buffer.putFloat(88, 30f)

            assertEquals(
                AcrWindowsVehicleData(isActive = true, speedKmh = 123.5f, engineRpm = 6_500, gear = expectedGear),
                AcrWindowsMapper.mapVehicle(buffer),
            )
        }
    }

    @Test
    fun `空気圧が 0 の場合は走行中ではないとして値をすべて 0 にする`() {
        val buffer = acrBuffer()
        buffer.putInt(0, 10)

        assertEquals(
            AcrWindowsVehicleData(isActive = false, speedKmh = 0f, engineRpm = 0, gear = 0),
            AcrWindowsMapper.mapVehicle(buffer),
        )
    }

    @Test
    fun `Graphics の status を読み取る`() {
        val buffer = acrBuffer()
        buffer.putInt(4, 2)

        assertEquals(AcrWindowsStatusData(AcrWindowsStatusType.LIVE), AcrWindowsMapper.mapStatus(buffer))
    }
}
