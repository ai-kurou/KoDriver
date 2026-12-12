package kurou.kodriver.domain.acrwindows.model

import kurou.kodriver.domain.model.WheelIndex
import kotlin.test.Test
import kotlin.test.assertEquals

class AcrWindowsTyrePressureReadoutTextTest {
    @Test
    fun `警告の既定文言は輪名とkPaに置換し既知のプレースホルダーは未知に含めない`() {
        listOf(
            ACR_WINDOWS_TYRE_PRESSURE_LOW_READOUT_TEXT_DEFAULT to "タイヤ空気圧低下 リアライト 170キロパスカル",
            ACR_WINDOWS_TYRE_PRESSURE_HIGH_READOUT_TEXT_DEFAULT to "タイヤ空気圧上昇 リアライト 170キロパスカル",
        ).forEach { (template, expected) ->
            assertEquals(expected, formatAcrWindowsTyrePressureWarningReadoutText(template, WheelIndex.REAR_RIGHT, 170))
            assertEquals(emptyList(), findUnknownAcrWindowsTyrePressureWarningReadoutPlaceholders(template))
        }
        assertEquals(
            listOf("{x}"),
            findUnknownAcrWindowsTyrePressureWarningReadoutPlaceholders("{wheel}{kpa}{x}"),
        )
        listOf("フロントレフト", "フロントライト", "リアレフト", "リアライト").zip(WheelIndex.entries).forEach { (name, wheel) ->
            assertEquals(name, formatAcrWindowsTyrePressureWarningReadoutText("{wheel}", wheel, 0))
        }
    }

    @Test
    fun `未知のプレースホルダーは重複なく返しそのまま残す`() {
        val template = "{wheel}{kpa}{x}{wheel}"
        assertEquals("{wheel}180{x}{wheel}", formatAcrWindowsTyrePressureReadoutText(template, 180))
        assertEquals(listOf("{wheel}", "{x}"), findUnknownAcrWindowsTyrePressureReadoutPlaceholders(template))
    }
}
