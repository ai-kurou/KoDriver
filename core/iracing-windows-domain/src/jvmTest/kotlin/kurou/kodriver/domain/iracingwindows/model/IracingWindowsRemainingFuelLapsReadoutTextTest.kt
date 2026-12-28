package kurou.kodriver.domain.iracingwindows.model

import kurou.kodriver.domain.engine.IracingWindowsRemainingFuelLapsSpeechEvent
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsRemainingFuelLapsReadoutTextTest {
    @Test
    fun `周回数を置換しイベントは既定文言と解決済み文言を持つ`() {
        assertEquals("あと2周", formatIracingWindowsRemainingFuelLapsReadoutText("あと{laps}周", 2))
        assertEquals(
            listOf("{lap}"),
            findUnknownIracingWindowsRemainingFuelLapsReadoutPlaceholders("{laps}{lap}{lap}"),
        )
        val event = IracingWindowsRemainingFuelLapsSpeechEvent(2)
        assertEquals("燃料は残り約2周", event.narratedText)
        assertEquals("燃料は残り1周未満", IracingWindowsRemainingFuelLapsSpeechEvent(0).narratedText)
        assertEquals(IracingWindowsReadoutItemKey.RemainingFuelLaps.Root, event.readoutItemKey)
        assertEquals(IracingWindowsRemainingFuelLapsSpeechEvent(2, "解決済み"), event.withResolvedText("解決済み"))
    }
}
