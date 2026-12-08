@file:Suppress("FunctionNaming")

package kurou.kodriver.core.acrwindowsdata.websocket

import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class WebSocketJsonTest {
    @Test
    fun `非有限値と未知のキーを含むJSONをデコードする`() {
        val result =
            webSocketJson.decodeFromString<AcrWindowsVehicleData>(
                """{"isActive": true, "speedKmh": NaN, "engineRpm": 900, "gear": 1, "brakeTemperatures": {}, "tyrePressures": {}, "unknown": 1}""",
            )

        assertTrue(result.speedKmh.isNaN())
        assertEquals(900, result.engineRpm)
    }
}
