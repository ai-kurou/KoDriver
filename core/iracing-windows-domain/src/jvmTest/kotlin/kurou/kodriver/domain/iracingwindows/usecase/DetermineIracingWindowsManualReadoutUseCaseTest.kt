package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.engine.IracingWindowsManualReadoutText
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsTelemetryData
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.MANUAL_READOUT_NO_ITEMS_TEXT
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.ReadoutItemKeyRegistry
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.model.manualReadoutNoDataText
import kurou.kodriver.domain.model.registerIracingWindowsReadoutItemKeys
import kotlin.test.Test
import kotlin.test.assertEquals

class DetermineIracingWindowsManualReadoutUseCaseTest {
    private val useCase = DetermineIracingWindowsManualReadoutUseCase()
    private val key = IracingWindowsReadoutItemKey.MyBestLap.Root

    private fun telemetry(best: Float) = IracingWindowsTelemetryData(0f, 0f, 0, 2, 1, 0f, best, 0f, 0f)

    private fun text(
        best: Float?,
        itemKeys: List<String> = listOf(key.value),
        template: String? = null,
    ): String {
        val set = ManualReadoutSet("set", itemKeys, itemTexts = template?.let { mapOf(key.value to it) }.orEmpty())
        val result = useCase.determineManualReadout(set, best?.let(::telemetry))
        assertEquals(IracingWindowsManualReadoutText(result.text, key), result)
        return result.text
    }

    @Test
    fun `自己ベストラップを既定文言または保存文言で読み上げる`() {
        assertEquals("自己ベストラップ 1分23秒456", text(83.456f))
        assertEquals("ベスト 1分23秒456", text(83.456f, template = "ベスト {laptime}"))
        assertEquals("", text(83.456f, template = " "))
    }

    @Test
    fun `未受信と未計測はデータ無しにする`() {
        val noData = manualReadoutNoDataText("自己ベストラップ")
        assertEquals(noData, text(null))
        assertEquals(noData, text(-1f))
    }

    @Test
    fun `対応する項目がなければ項目なしの文言にする`() {
        assertEquals(MANUAL_READOUT_NO_ITEMS_TEXT, text(83f, itemKeys = listOf("unknown")))
    }

    @Test
    fun `手動読み上げの項目定義はプレビュー文言を持つ`() {
        registerIracingWindowsReadoutItemKeys()
        val definitions =
            ReadoutItemKeyRegistry.manualReadoutSpecOf(Simulator.IracingWindows.id)?.itemDefinitions.orEmpty()

        assertEquals(listOf(key.value), definitions.keys.toList())
        assertEquals("ベスト 1分23秒456", definitions.getValue(key.value).previewFormatter("ベスト {laptime}"))
    }
}
