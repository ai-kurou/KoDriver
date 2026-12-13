package kurou.kodriver.domain.lmuwindows.model

import kurou.kodriver.domain.model.WheelIndex
import kotlin.test.Test
import kotlin.test.assertEquals

class LmuWindowsBrakeWearReadoutTextTest {
    @Test
    fun `既定文言の輪名と残量を置換する`() {
        assertEquals(
            "ブレーキ摩耗 フロントライト 残り30%",
            formatLmuWindowsBrakeWearWarningReadoutText(
                LMU_WINDOWS_BRAKE_WEAR_READOUT_TEXT_DEFAULT,
                WheelIndex.FRONT_RIGHT,
                30,
            ),
        )
    }

    @Test
    fun `警告文言では輪名と残量以外を未知のプレースホルダーとして返す`() {
        assertEquals(
            listOf("{x}"),
            findUnknownLmuWindowsBrakeWearWarningReadoutPlaceholders("{wheel}{x}{percent}{x}"),
        )
    }

    @Test
    fun `手動読み上げ用の残量文言は残量だけを置換し輪名は未知のプレースホルダーとして返す`() {
        assertEquals("ブレーキは残り30%", formatLmuWindowsBrakeWearReadoutText("ブレーキは残り{percent}%", 30))
        assertEquals(
            listOf("{wheel}"),
            findUnknownLmuWindowsBrakeWearReadoutPlaceholders("{wheel}{percent}"),
        )
    }
}
