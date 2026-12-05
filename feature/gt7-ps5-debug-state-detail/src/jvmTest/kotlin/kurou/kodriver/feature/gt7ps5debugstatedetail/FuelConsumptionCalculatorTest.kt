package kurou.kodriver.feature.gt7ps5debugstatedetail

import kurou.kodriver.domain.gt7ps5.model.Gt7Ps5FuelUnit
import kurou.kodriver.domain.gt7ps5.model.Gt7Ps5TelemetryData
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FuelConsumptionCalculatorTest {
    @Test
    fun `GT7 3周で30L消費し残り40Lなら1周あたり10Lで残り4周`() {
        val result =
            calculateGt7FuelConsumption(
                sampleGt7Telemetry(lapCount = 3, gasLevel = 40f, gasCapacity = 70f),
            )

        assertEquals(10.0, result?.consumptionPerLap)
        assertEquals(4, result?.remainingLaps)
        assertEquals(4.0, result?.preciseRemainingLaps)
    }

    @Test
    fun `GT7 燃料残量を割合で返す`() {
        assertEquals(
            25.0,
            calculateGt7FuelRemainingPercent(sampleGt7Telemetry(lapCount = 0, gasLevel = 17.5f, gasCapacity = 70f)),
        )
    }

    @Test
    fun `GT7 燃料容量が0以下の場合は残量割合を返さない`() {
        assertNull(
            calculateGt7FuelRemainingPercent(
                sampleGt7Telemetry(lapCount = 0, gasLevel = 17.5f, gasCapacity = 0f),
            ),
        )
    }

    @Test
    fun `GT7 telemetryがnullの場合は残量割合と消費量を返さない`() {
        assertNull(calculateGt7FuelRemainingPercent(null), "残量割合")
        assertNull(calculateGt7FuelConsumption(null), "消費量")
    }

    @Test
    fun `GT7 lapCountが0以下か消費量が0以下（燃料が減っていない）場合は消費量を返さない`() {
        val cases =
            listOf(
                "lapCountが0以下" to sampleGt7Telemetry(lapCount = 0, gasLevel = 40f, gasCapacity = 70f),
                "消費量が0以下" to sampleGt7Telemetry(lapCount = 3, gasLevel = 70f, gasCapacity = 70f),
            )

        cases.forEach { (name, telemetry) ->
            assertNull(calculateGt7FuelConsumption(telemetry), name)
        }
    }

    @Test
    fun `GT7 燃料値が非有限の場合は消費量と残量割合を返さない`() {
        listOf(
            Float.NaN to 70f,
            Float.POSITIVE_INFINITY to 70f,
            40f to Float.NaN,
            40f to Float.POSITIVE_INFINITY,
        ).forEach { (gasLevel, gasCapacity) ->
            val telemetry = sampleGt7Telemetry(lapCount = 3, gasLevel = gasLevel, gasCapacity = gasCapacity)
            assertNull(calculateGt7FuelConsumption(telemetry))
            assertNull(calculateGt7FuelRemainingPercent(telemetry))
        }
    }

    private fun sampleGt7Telemetry(
        lapCount: Int,
        gasLevel: Float,
        gasCapacity: Float,
    ) = Gt7Ps5TelemetryData(
        lapCount = lapCount,
        lapsInRace = 0,
        bestLapTimeMs = 0,
        gasLevel = Gt7Ps5FuelUnit(gasLevel),
        gasCapacity = Gt7Ps5FuelUnit(gasCapacity),
    )
}
