package kurou.kodriver.domain.acewindows.model

import kurou.kodriver.domain.model.WheelIndex
import kotlin.test.Test
import kotlin.test.assertEquals

class AceWindowsTyreTemperatureReadoutTextTest {
    @Test
    fun `過熱の既定文言は輪名と温度のプレースホルダーを含み置換する`() {
        val template = ACE_WINDOWS_TYRE_TEMPERATURE_OVERHEAT_READOUT_TEXT_DEFAULT
        assertEquals("タイヤ過熱 {wheel} {celsius}度", template)
        assertEquals("タイヤ過熱 フロントレフト 30度", formatAceWindowsTyreOverheatReadoutText(template, WheelIndex.FRONT_LEFT, 30))
        assertEquals(emptyList(), findUnknownAceWindowsTyreOverheatReadoutPlaceholders(template))
    }

    @Test
    fun `輪名は4輪それぞれの読み上げ名に置換され未知のトークンだけが報告される`() {
        val names =
            WheelIndex.entries.map { formatAceWindowsTyreOverheatReadoutText("{wheel}", it, 0) }
        assertEquals(listOf("フロントレフト", "フロントライト", "リアレフト", "リアライト"), names)
        assertEquals(
            listOf("{foo}"),
            findUnknownAceWindowsTyreOverheatReadoutPlaceholders("{wheel}{celsius}{foo}{foo}"),
        )
    }

    @Test
    fun `手動読み上げ用の置換は輪名を扱わない`() {
        assertEquals("{wheel} 30度", formatAceWindowsTyreTemperatureReadoutText("{wheel} {celsius}度", 30))
        assertEquals(listOf("{wheel}"), findUnknownAceWindowsTyreTemperatureReadoutPlaceholders("{wheel}{celsius}"))
    }
}
