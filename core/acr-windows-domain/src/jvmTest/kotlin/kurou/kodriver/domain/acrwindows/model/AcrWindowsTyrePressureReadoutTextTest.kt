package kurou.kodriver.domain.acrwindows.model

import kotlin.test.Test
import kotlin.test.assertEquals

class AcrWindowsTyrePressureReadoutTextTest {
    @Test
    fun `低下と上昇の既定文言はkPaのプレースホルダーを含み値に置換する`() {
        listOf(
            ACR_WINDOWS_TYRE_PRESSURE_LOW_READOUT_TEXT_DEFAULT to "タイヤ空気圧は180キロパスカル以下",
            ACR_WINDOWS_TYRE_PRESSURE_HIGH_READOUT_TEXT_DEFAULT to "タイヤ空気圧は180キロパスカル以上",
        ).forEach { (template, expected) ->
            assertEquals(expected, formatAcrWindowsTyrePressureReadoutText(template, 180))
            assertEquals(emptyList(), findUnknownAcrWindowsTyrePressureReadoutPlaceholders(template))
        }
    }

    @Test
    fun `未知のプレースホルダーは重複なく返しそのまま残す`() {
        val template = "{wheel}{kpa}{x}{wheel}"
        assertEquals("{wheel}180{x}{wheel}", formatAcrWindowsTyrePressureReadoutText(template, 180))
        assertEquals(listOf("{wheel}", "{x}"), findUnknownAcrWindowsTyrePressureReadoutPlaceholders(template))
    }
}
