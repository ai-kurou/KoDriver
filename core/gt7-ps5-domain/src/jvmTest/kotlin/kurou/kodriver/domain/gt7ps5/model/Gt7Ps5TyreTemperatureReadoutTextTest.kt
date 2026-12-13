package kurou.kodriver.domain.gt7ps5.model

import kurou.kodriver.domain.model.WheelIndex
import kotlin.test.Test
import kotlin.test.assertEquals

class Gt7Ps5TyreTemperatureReadoutTextTest {
    @Test
    fun `過熱の既定文言は輪名と温度のプレースホルダーを含み置換する`() {
        val template = GT7_PS5_TYRE_TEMPERATURE_OVERHEAT_READOUT_TEXT_DEFAULT
        assertEquals("タイヤ過熱 {wheel} {celsius}度", template)
        assertEquals(
            listOf("フロントレフト", "フロントライト", "リアレフト", "リアライト"),
            WheelIndex.entries.map { formatGt7Ps5TyreOverheatReadoutText("{wheel}", it, 0) },
        )
        assertEquals("タイヤ過熱 リアライト 30度", formatGt7Ps5TyreOverheatReadoutText(template, WheelIndex.REAR_RIGHT, 30))
        assertEquals("タイヤ過熱{wheel}30℃", formatGt7Ps5TyreTemperatureReadoutText("タイヤ過熱{wheel}{celsius}℃", 30))
        assertEquals(emptyList(), findUnknownGt7Ps5TyreOverheatReadoutPlaceholders(template))
        assertEquals(listOf("{x}"), findUnknownGt7Ps5TyreOverheatReadoutPlaceholders("{wheel}{x}{celsius}"))
    }
}
