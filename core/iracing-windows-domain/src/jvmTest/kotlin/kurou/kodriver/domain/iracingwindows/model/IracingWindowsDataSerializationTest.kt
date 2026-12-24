package kurou.kodriver.domain.iracingwindows.model

import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsDataSerializationTest {
    @Test
    fun `配信するモデルはJSONへの変換と復元で値が変わらない`() {
        IracingWindowsSessionState.entries.forEach { sessionState ->
            val status =
                IracingWindowsStatusData(
                    isConnected = true,
                    tickCount = 123_456,
                    sessionState = sessionState,
                    isOnTrack = true,
                    isInGarage = false,
                    onPitRoad = true,
                    sessionFlags = 0x0001_0004,
                    carLeftRight = IracingWindowsCarLeftRight.CAR_LEFT,
                )
            assertEquals(status, Json.decodeFromString(Json.encodeToString(status)))
        }

        val telemetry =
            IracingWindowsTelemetryData(
                speedMetersPerSecond = 55.5f,
                rpm = 7_250.5f,
                gear = -1,
                lap = 3,
                lapCompleted = 2,
                lastLapTimeSeconds = 91.25f,
                bestLapTimeSeconds = -1f,
                fuelLevelLiters = 42.5f,
                fuelLevelPercent = 0.55f,
            )
        assertEquals(telemetry, Json.decodeFromString(Json.encodeToString(telemetry)))
    }

    @Test
    fun `carLeftRightを含まない旧版サーバーのJSONはOFFとして復元する`() {
        val json =
            """{"isConnected":true,"tickCount":1,"sessionState":"RACING",""" +
                """"isOnTrack":true,"isInGarage":false,"onPitRoad":false,"sessionFlags":0}"""

        assertEquals(
            IracingWindowsCarLeftRight.OFF,
            Json.decodeFromString<IracingWindowsStatusData>(json).carLeftRight,
        )
    }
}
