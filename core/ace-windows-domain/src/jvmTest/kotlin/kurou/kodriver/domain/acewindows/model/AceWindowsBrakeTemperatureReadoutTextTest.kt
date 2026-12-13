package kurou.kodriver.domain.acewindows.model

import kurou.kodriver.domain.model.WheelIndex
import kotlin.test.Test
import kotlin.test.assertEquals

class AceWindowsBrakeTemperatureReadoutTextTest {
    @Test
    fun `過熱の既定文言は温度プレースホルダーを含み温度に置換する`() {
        val template = ACE_WINDOWS_BRAKE_TEMPERATURE_OVERHEAT_READOUT_TEXT_DEFAULT
        assertEquals("ブレーキ過熱 {wheel} {celsius}度", template)
        assertEquals(
            "ブレーキ過熱 フロントレフト 800度",
            formatAceWindowsBrakeOverheatReadoutText(template, WheelIndex.FRONT_LEFT, 800),
        )
        assertEquals(emptyList(), findUnknownAceWindowsBrakeOverheatReadoutPlaceholders(template))
    }

    @Test
    fun `輪名は4輪それぞれの読み上げ名に置換され未知のトークンだけが報告される`() {
        val names = WheelIndex.entries.map { formatAceWindowsBrakeOverheatReadoutText("{wheel}", it, 0) }
        assertEquals(listOf("フロントレフト", "フロントライト", "リアレフト", "リアライト"), names)
        assertEquals(
            listOf("{foo}"),
            findUnknownAceWindowsBrakeOverheatReadoutPlaceholders("{wheel}{celsius}{foo}{foo}"),
        )
    }

    @Test
    fun `手動読み上げ用の置換は輪名を扱わない`() {
        val template = "{wheel}{celsius}{x}{wheel}"
        assertEquals("{wheel}800{x}{wheel}", formatAceWindowsBrakeTemperatureReadoutText(template, 800))
        assertEquals(listOf("{wheel}", "{x}"), findUnknownAceWindowsBrakeTemperatureReadoutPlaceholders(template))
    }
}
