package kurou.kodriver.domain.acrwindows.usecase

import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.CelsiusReading
import kurou.kodriver.domain.model.WheelIndex
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DetermineAcrWindowsManualReadoutUseCaseTest {
    private val useCase = DetermineAcrWindowsManualReadoutUseCase()
    private val key = AcrWindowsReadoutItemKey.BrakeTemperature.Root.value

    @Test
    fun `4輪の最高ブレーキ温度を読み値がなければデータ無しにする`() {
        assertEquals(
            "ブレーキ温度は513℃",
            useCase.determineManualReadout(key, vehicle(300f, 512.6f, Float.NaN))?.text,
        )
        listOf(null, vehicle(), vehicle(Float.NaN)).forEach {
            assertEquals("ブレーキ温度はデータがありません", useCase.determineManualReadout(key, it)?.text)
        }
        assertNull(useCase.determineManualReadout("other", vehicle(300f)))
    }

    private fun vehicle(vararg celsius: Float) =
        AcrWindowsVehicleData(
            isActive = true,
            speedKmh = 0f,
            engineRpm = 0,
            gear = 0,
            brakeTemperatures = celsius.indices.associate { WheelIndex.entries[it] to CelsiusReading(celsius[it]) },
            tyrePressures = emptyMap(),
        )
}
