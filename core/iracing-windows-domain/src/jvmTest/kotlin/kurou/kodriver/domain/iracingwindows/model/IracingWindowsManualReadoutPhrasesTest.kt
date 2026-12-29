package kurou.kodriver.domain.iracingwindows.model

import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKeyRegistry
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.model.registerIracingWindowsReadoutItemKeys
import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsManualReadoutPhrasesTest {
    @Test
    fun `すべての手動読み上げ項目に語句があり、語句の発話から項目を選べて registry からも引ける`() {
        registerIracingWindowsReadoutItemKeys()

        assertEquals(iracingWindowsManualReadoutItemDefinitions.keys, iracingWindowsManualReadoutItemPhrases.keys)
        val match = matchIracingWindowsManualReadoutPhrase(listOf("自己 ベスト ラップ"))
        assertEquals(IracingWindowsReadoutItemKey.MyBestLap.Root.value, match?.itemKey)
        assertEquals("自己ベストラップ", match?.phrase)
        assertEquals(
            IracingWindowsReadoutItemKey.RemainingFuel.Root.value,
            matchIracingWindowsManualReadoutPhrase(listOf("ガソリン"))?.itemKey,
        )
        assertEquals(
            IracingWindowsReadoutItemKey.RemainingFuelLaps.Root.value,
            matchIracingWindowsManualReadoutPhrase(listOf("燃料 あと 何周"))?.itemKey,
        )
        assertEquals(
            IracingWindowsReadoutItemKey.EngineWarning.Root.value,
            matchIracingWindowsManualReadoutPhrase(listOf("エンジン 警告"))?.itemKey,
        )
        assertEquals(
            IracingWindowsReadoutItemKey.IncidentPoint.Root.value,
            matchIracingWindowsManualReadoutPhrase(listOf("インシデント ポイント"))?.itemKey,
        )
        assertEquals(
            IracingWindowsReadoutItemKey.FfbClipping.Root.value,
            matchIracingWindowsManualReadoutPhrase(listOf("FFB 出力"))?.itemKey,
        )
        assertEquals(
            iracingWindowsManualReadoutItemPhrases,
            ReadoutItemKeyRegistry.manualReadoutSpecOf(Simulator.IracingWindows.id)?.itemPhrases,
        )
    }
}
