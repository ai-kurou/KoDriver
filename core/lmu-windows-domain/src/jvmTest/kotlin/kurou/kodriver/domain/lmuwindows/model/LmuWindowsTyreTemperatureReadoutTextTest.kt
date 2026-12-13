package kurou.kodriver.domain.lmuwindows.model

import kurou.kodriver.domain.model.WheelIndex
import kotlin.test.Test
import kotlin.test.assertEquals

class LmuWindowsTyreTemperatureReadoutTextTest {
    @Test
    fun `温度プレースホルダーのみの文言は温度に置換し未知トークンを返す`() {
        val template = "温度{celsius}"

        assertEquals("温度30", formatLmuWindowsTyreTemperatureReadoutText(template, 30))
        assertEquals(listOf("{wheel}"), findUnknownLmuWindowsTyreTemperatureReadoutPlaceholders("{wheel}$template"))
    }

    @Test
    fun `低温の既定文言は輪名と温度のプレースホルダーを含み輪名と温度に置換する`() {
        val template = LMU_WINDOWS_TYRE_TEMPERATURE_COLD_READOUT_TEXT_DEFAULT

        assertEquals("タイヤ低温 {wheel} {celsius}℃", template)
        assertEquals(emptyList(), findUnknownLmuWindowsTyreColdReadoutPlaceholders(template))
        assertEquals(listOf("{x}"), findUnknownLmuWindowsTyreColdReadoutPlaceholders("{wheel}{x}{celsius}"))
        assertEquals("タイヤ低温 リアライト 30℃", formatLmuWindowsTyreColdReadoutText(template, WheelIndex.REAR_RIGHT, 30))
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
