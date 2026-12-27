package kurou.kodriver.domain.engine

import kurou.kodriver.domain.iracingwindows.model.IracingWindowsEngineWarningType
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsEngineWarningSpeechEventTest {
    @Test
    fun `種類ごとの既定文言を持ちRootキーで解決済み文言を保持する`() {
        val events = IracingWindowsEngineWarningType.entries.map { IracingWindowsEngineWarningSpeechEvent(it) }

        assertEquals(listOf("水温警告", "燃圧警告", "油圧警告", "油温警告"), events.map { it.narratedText })
        events.forEach { assertEquals(IracingWindowsReadoutItemKey.EngineWarning.Root, it.readoutItemKey) }
        assertEquals("水温注意", events.first().withResolvedText("水温注意").resolvedText)
    }
}
