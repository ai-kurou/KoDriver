package kurou.kodriver.domain.engine

import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsIncidentPointSpeechEventTest {
    @Test
    fun `累計ポイントを既定文言に展開し解決済み文言を保持する`() {
        val event = IracingWindowsIncidentPointSpeechEvent(4)

        assertEquals("インシデント 4ポイント", event.narratedText)
        assertEquals(IracingWindowsReadoutItemKey.IncidentPoint.Root, event.readoutItemKey)
        assertEquals(IracingWindowsIncidentPointSpeechEvent(4, "解決済み"), event.withResolvedText("解決済み"))
    }
}
