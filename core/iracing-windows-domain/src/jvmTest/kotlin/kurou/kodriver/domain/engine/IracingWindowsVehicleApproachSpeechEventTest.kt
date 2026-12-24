package kurou.kodriver.domain.engine

import kurou.kodriver.domain.iracingwindows.model.IracingWindowsVehicleApproachReadoutTextKey
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsVehicleApproachSpeechEventTest {
    @Test
    fun `状況ごとの初期文言を持ち解決済み文言を差し替えられる`() {
        val events =
            IracingWindowsVehicleApproachReadoutTextKey.entries.map { IracingWindowsVehicleApproachSpeechEvent(it) }

        assertEquals(
            listOf("カーレフト", "カーライト", "スリーワイド", "キープライト", "キープレフト"),
            events.map { it.narratedText },
        )
        assertEquals(IracingWindowsReadoutItemKey.VehicleApproach.Root, events.first().readoutItemKey)
        assertEquals("左", events.first().withResolvedText("左").resolvedText)
    }
}
