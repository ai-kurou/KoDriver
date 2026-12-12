package kurou.kodriver.domain.lmuwindows.model

import kurou.kodriver.domain.model.WheelIndex
import kotlin.test.Test
import kotlin.test.assertEquals

class LmuWindowsTyreTemperatureReadoutTextTest {
    @Test
    fun `低温の既定文言は温度プレースホルダーを含み温度に置換する`() {
        val template = LMU_WINDOWS_TYRE_TEMPERATURE_COLD_READOUT_TEXT_DEFAULT

        assertEquals("タイヤ低温{celsius}℃", template)
        assertEquals("タイヤ低温30℃", formatLmuWindowsTyreTemperatureReadoutText(template, 30))
        assertEquals(emptyList(), findUnknownLmuWindowsTyreTemperatureReadoutPlaceholders(template))
    }

    @Test
    fun `過熱の既定文言は輪名と温度のプレースホルダーを含み輪名と温度に置換する`() {
        val template = LMU_WINDOWS_TYRE_TEMPERATURE_OVERHEAT_READOUT_TEXT_DEFAULT

        assertEquals("タイヤ過熱 {wheel} {celsius}℃", template)
        assertEquals(emptyList(), findUnknownLmuWindowsTyreOverheatReadoutPlaceholders(template))
        listOf(
            WheelIndex.FRONT_LEFT to "フロントレフト",
            WheelIndex.FRONT_RIGHT to "フロントライト",
            WheelIndex.REAR_LEFT to "リアレフト",
            WheelIndex.REAR_RIGHT to "リアライト",
        ).forEach { (wheel, name) ->
            assertEquals("タイヤ過熱 $name 95℃", formatLmuWindowsTyreOverheatReadoutText(template, wheel, 95))
        }
    }

    @Test
    fun `過熱文言の未知トークンは輪名と温度を除いて返す`() {
        assertEquals(
            listOf("{x}"),
            findUnknownLmuWindowsTyreOverheatReadoutPlaceholders("{wheel}{x}{celsius}{x}"),
        )
    }
}
