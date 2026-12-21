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

    @Test
    fun `isClipping は FFBTorque の絶対値が 1_0 以上のときだけ true になる`() {
        assertEquals(false, LmuWindowsFfbData(ffbTorque = 0.99f, steeringShaftTorque = 0.0).isClipping)
        assertEquals(true, LmuWindowsFfbData(ffbTorque = -1.0f, steeringShaftTorque = 0.0).isClipping)
    }
}
