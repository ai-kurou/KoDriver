package kurou.kodriver.feature.lmuwindowsdebugstatedetail

import kotlin.test.Test
import kotlin.test.assertEquals

class CarGapFormatterTest {
    @Test
    fun `クラス内順位と車両数は整数で表示しnullは欠損表示にする`() {
        listOf(1 to "1", 20 to "20", 0 to "0", null to "--").forEach { (input, expected) ->
            assertEquals(expected, formatClassPosition(input), "入力=$input")
        }
    }

    @Test
    fun `ギャップ秒は符号とゼロを保持して小数1桁で表示し非有限値は欠損表示にしnullは車両なしを表示する`() {
        listOf(
            1.0 to "1.0",
            1.26 to "1.3",
            -2.34 to "-2.3",
            0.0 to "0.0",
            -0.0 to "-0.0",
            Double.NaN to "--",
            Double.POSITIVE_INFINITY to "--",
            Double.NEGATIVE_INFINITY to "--",
            null to "なし",
        ).forEach { (input, expected) ->
            assertEquals(expected, formatCarGapSeconds(input), "入力=$input")
        }
    }
}
