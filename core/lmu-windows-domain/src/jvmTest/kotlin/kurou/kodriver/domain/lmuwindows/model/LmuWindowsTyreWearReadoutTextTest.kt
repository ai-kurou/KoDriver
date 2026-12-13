package kurou.kodriver.domain.lmuwindows.model

import kurou.kodriver.domain.model.WheelIndex
import kotlin.test.Test
import kotlin.test.assertEquals

class LmuWindowsTyreWearReadoutTextTest {
    @Test
    fun `既定文言の閾値を置換する`() {
        assertEquals(
            "タイヤは残り30%",
            formatLmuWindowsTyreWearReadoutText("タイヤは残り{percent}%", 30),
        )
    }

    @Test
    fun `既定文言に未知のトークンはない`() {
        assertEquals(
            emptyList(),
            findUnknownLmuWindowsTyreWearWarningReadoutPlaceholders(LMU_WINDOWS_TYRE_WEAR_READOUT_TEXT_DEFAULT),
        )
        assertEquals(
            listOf("{wheel}"),
            findUnknownLmuWindowsTyreWearReadoutPlaceholders(LMU_WINDOWS_TYRE_WEAR_READOUT_TEXT_DEFAULT),
        )
        assertEquals(
            listOf("{x}"),
            findUnknownLmuWindowsTyreWearWarningReadoutPlaceholders("{wheel}{percent}{x}"),
        )
    }

    @Test
    fun `警告文言の輪名と残存率を置換する`() {
        val expected =
            mapOf(
                WheelIndex.FRONT_LEFT to "フロントレフト",
                WheelIndex.FRONT_RIGHT to "フロントライト",
                WheelIndex.REAR_LEFT to "リアレフト",
                WheelIndex.REAR_RIGHT to "リアライト",
            )
        expected.forEach { (wheel, name) ->
            assertEquals(
                "タイヤ摩耗 $name 残り42%",
                formatLmuWindowsTyreWearWarningReadoutText(LMU_WINDOWS_TYRE_WEAR_READOUT_TEXT_DEFAULT, wheel, 42),
            )
        }
    }
}
