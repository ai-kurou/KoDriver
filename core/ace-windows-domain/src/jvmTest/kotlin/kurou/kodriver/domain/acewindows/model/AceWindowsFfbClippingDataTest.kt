package kurou.kodriver.domain.acewindows.model

import kotlin.test.Test
import kotlin.test.assertEquals

class AceWindowsFfbClippingDataTest {
    @Test
    fun `isClipping は FFB 強度の絶対値が 1_0 以上のときだけ true になる`() {
        listOf(
            0.0f to false,
            0.99f to false,
            1.0f to true,
            1.2f to true,
            -0.99f to false,
            -1.0f to true,
            -1.2f to true,
        ).forEach { (strength, expected) ->
            assertEquals(expected, AceWindowsFfbClippingData(strength).isClipping, "strength=$strength")
        }
    }
}
