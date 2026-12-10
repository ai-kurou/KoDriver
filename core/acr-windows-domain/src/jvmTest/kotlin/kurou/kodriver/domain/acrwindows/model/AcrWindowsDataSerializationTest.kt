package kurou.kodriver.domain.acrwindows.model

import kotlinx.serialization.json.Json
import kurou.kodriver.domain.model.CelsiusReading
import kurou.kodriver.domain.model.PressureKpa
import kurou.kodriver.domain.model.WheelIndex
import kotlin.test.Test
import kotlin.test.assertEquals

class AcrWindowsDataSerializationTest {
    @Test
    fun `配信するモデルはJSONへの変換と復元で値が変わらない`() {
        val vehicle =
            AcrWindowsVehicleData(
                isActive = true,
                speedKmh = 81.5f,
                engineRpm = 5000,
                gear = -1,
                brakeTemperatures = mapOf(WheelIndex.FRONT_LEFT to CelsiusReading(350.5f)),
                tyrePressures = mapOf(WheelIndex.REAR_RIGHT to PressureKpa(206.8)),
            )
        assertEquals(vehicle, Json.decodeFromString(Json.encodeToString(vehicle)))

        val stageProgress = AcrWindowsStageProgressData(distanceTraveledMeters = 1234.5f, stageLengthMeters = 5400f)
        assertEquals(stageProgress, Json.decodeFromString(Json.encodeToString(stageProgress)))

        AcrWindowsStatusType.entries.forEach { type ->
            val status = AcrWindowsStatusData(type)
            assertEquals(status, Json.decodeFromString(Json.encodeToString(status)))
        }
    }
}
