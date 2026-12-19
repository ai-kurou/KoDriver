package kurou.kodriver.domain.lmuwindows.model

import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class LmuWindowsFfbDataTest {
    @Test
    fun `JSONへシリアライズして復元できる`() {
        val data = LmuWindowsFfbData(ffbTorque = 0.5f, steeringShaftTorque = -3.25)

        assertEquals(data, Json.decodeFromString<LmuWindowsFfbData>(Json.encodeToString(data)))
    }
}
