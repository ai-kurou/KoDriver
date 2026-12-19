package kurou.kodriver.feature.lmuwindowsdebugstatedetail

import kotlin.test.Test
import kotlin.test.assertEquals

class FfbTorqueFormatterTest {
    @Test
    fun `小数3桁に丸め非有限値は欠損表示にする`() {
        assertEquals("1.235", formatFfbTorque(1.23456))
        assertEquals("-0.5", formatFfbTorque(-0.5))
        assertEquals("--", formatFfbTorque(Double.NaN))
        assertEquals("--", formatFfbTorque(Double.POSITIVE_INFINITY))
    }

    @Test
    fun `正規化値の絶対値が1以上のときだけクリッピングと判定する`() {
        assertEquals(false, isFfbNormalizedClipping(0.99f))
        assertEquals(true, isFfbNormalizedClipping(1.0f))
        assertEquals(true, isFfbNormalizedClipping(-1.5f))
        assertEquals(false, isFfbNormalizedClipping(Float.NaN))
        assertEquals(false, isFfbNormalizedClipping(Float.POSITIVE_INFINITY))
    }
}
