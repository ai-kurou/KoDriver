package kurou.kodriver.domain.iracingwindows.model

import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsIncidentPointReadoutTextTest {
    @Test
    fun `既定文言は累計ポイントを展開する`() {
        val template = IRACING_WINDOWS_INCIDENT_POINT_READOUT_TEXT_DEFAULT
        assertEquals("インシデント {points}ポイント", template)
        assertEquals("インシデント 4ポイント", formatIracingWindowsIncidentPointReadoutText(template, 4))
        assertEquals(emptyList(), findUnknownIracingWindowsIncidentPointReadoutPlaceholders(template))
    }

    @Test
    fun `未知のプレースホルダーは置換せず列挙する`() {
        assertEquals("12 {x}", formatIracingWindowsIncidentPointReadoutText("{points} {x}", 12))
        assertEquals(listOf("{x}"), findUnknownIracingWindowsIncidentPointReadoutPlaceholders("{points} {x} {x}"))
    }
}
