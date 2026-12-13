package kurou.kodriver.domain.lmuwindows.model

import kurou.kodriver.domain.model.WheelIndex
import kotlin.test.Test
import kotlin.test.assertEquals

class LmuWindowsBrakeTemperatureReadoutTextTest {
    @Test
    fun `既定文言の輪名と温度を置換する`() {
        assertEquals(
            "ブレーキ過熱 フロントライト 30度",
            formatLmuWindowsBrakeOverheatReadoutText(
                LMU_WINDOWS_BRAKE_TEMPERATURE_READOUT_TEXT_DEFAULT,
                WheelIndex.FRONT_RIGHT,
                30,
            ),
        )
    }

    @Test
    fun `過熱警告文言では輪名と温度以外を未知のプレースホルダーとして返す`() {
        assertEquals(
            listOf("{x}"),
            findUnknownLmuWindowsBrakeOverheatReadoutPlaceholders("{wheel}{x}{celsius}{x}"),
        )
    }

    @Test
    fun `手動読み上げ用の温度文言は温度だけを置換し輪名は未知のプレースホルダーとして返す`() {
        assertEquals("ブレーキ温度は30℃", formatLmuWindowsBrakeTemperatureReadoutText("ブレーキ温度は{celsius}℃", 30))
        assertEquals(
            listOf("{wheel}"),
            findUnknownLmuWindowsBrakeTemperatureReadoutPlaceholders("{wheel}{celsius}"),
        )
    }
}
