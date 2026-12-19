package kurou.kodriver.domain.lmuwindows.model

import kotlin.test.Test
import kotlin.test.assertEquals

class LmuWindowsFfbClippingDataTest {
    @Test
    fun `isClipping は出力値の絶対値が 1_0 以上のときだけ true になり非有限値は false になる`() {
        listOf(
            0.0f to false,
            0.99f to false,
            1.0f to true,
            1.2f to true,
            -0.99f to false,
            -1.0f to true,
            -1.5f to true,
            Float.NaN to false,
            Float.POSITIVE_INFINITY to false,
        ).forEach { (torque, expected) ->
            assertEquals(expected, LmuWindowsFfbClippingData(torque).isClipping, "torque=$torque")
        }
    }
}
