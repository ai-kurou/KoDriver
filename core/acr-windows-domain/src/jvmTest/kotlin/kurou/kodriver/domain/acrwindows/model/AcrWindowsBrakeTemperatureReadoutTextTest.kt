package kurou.kodriver.domain.acrwindows.model

import kurou.kodriver.domain.model.WheelIndex
import kotlin.test.Test
import kotlin.test.assertEquals

class AcrWindowsBrakeTemperatureReadoutTextTest {
    @Test
    fun `過熱の既定文言は輪名と温度に置換し既知のプレースホルダーは未知に含めない`() {
        val template = ACR_WINDOWS_BRAKE_TEMPERATURE_OVERHEAT_READOUT_TEXT_DEFAULT
        assertEquals("ブレーキ過熱 {wheel} {celsius}度", template)
        WheelIndex.entries.zip(listOf("フロントレフト", "フロントライト", "リアレフト", "リアライト")).forEach { (wheel, name) ->
            assertEquals("ブレーキ過熱 $name 800度", formatAcrWindowsBrakeOverheatReadoutText(template, wheel, 800))
        }
        assertEquals(emptyList(), findUnknownAcrWindowsBrakeOverheatReadoutPlaceholders(template))
        assertEquals(listOf("{x}"), findUnknownAcrWindowsBrakeOverheatReadoutPlaceholders("{wheel}{celsius}{x}"))
    }

    @Test
    fun `温度のみの置換は輪名を置換しない`() {
        assertEquals("{wheel}800", formatAcrWindowsBrakeTemperatureReadoutText("{wheel}{celsius}", 800))
    }

    @Test
    fun `未知のプレースホルダーは重複なく返しそのまま残す`() {
        val template = "{wheel}{celsius}{x}{wheel}"
        assertEquals("{wheel}800{x}{wheel}", formatAcrWindowsBrakeTemperatureReadoutText(template, 800))
        assertEquals(listOf("{wheel}", "{x}"), findUnknownAcrWindowsBrakeTemperatureReadoutPlaceholders(template))
    }
}
