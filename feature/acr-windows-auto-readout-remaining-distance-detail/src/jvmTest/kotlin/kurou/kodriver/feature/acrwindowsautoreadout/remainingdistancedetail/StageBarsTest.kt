package kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail

import kotlin.test.Test
import kotlin.test.assertEquals

class StageBarsTest {
    @Test
    fun `設定した距離がゴール手前5kmの範囲で占める割合を返し、範囲外は0から1に収める`() {
        assertEquals(0.1f, remainingZoneFraction(500))
        assertEquals(0.2f, remainingZoneFraction(1000))
        assertEquals(1f, remainingZoneFraction(5000))
        assertEquals(1f, remainingZoneFraction(8000))
        assertEquals(0f, remainingZoneFraction(-100))
    }
}
