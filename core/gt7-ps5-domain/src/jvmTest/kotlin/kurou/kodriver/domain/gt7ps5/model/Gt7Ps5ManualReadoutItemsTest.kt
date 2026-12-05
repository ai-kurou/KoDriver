package kurou.kodriver.domain.gt7ps5.model

import kurou.kodriver.domain.model.Gt7Ps5ManualReadoutItem
import kurou.kodriver.domain.model.Gt7Ps5ReadoutItemKey
import kurou.kodriver.domain.model.LapEstimateNote
import kurou.kodriver.domain.model.ManualReadoutValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class Gt7Ps5ManualReadoutItemsTest {
    @Test
    fun `全項目はプレースホルダーを持ち既定文言に含まれプレビューで置換される`() {
        gt7Ps5ManualReadoutItemDefinitions.values.forEach { definition ->
            assertTrue(definition.placeholder.isNotEmpty())
            assertEquals(emptyList(), definition.findUnknownPlaceholders(definition.placeholder))
            assertTrue(definition.textDefault.contains(definition.placeholder))
            assertFalse(definition.previewFormatter(definition.textDefault).contains(definition.placeholder))
        }
    }

    @Test
    fun `定義はキー順に名前と既定文言を持ち未知キーは空文字`() {
        val definitions = gt7Ps5ManualReadoutItemDefinitions
        assertTrue(definitions.isNotEmpty())
        definitions.values.forEach { definition ->
            assertEquals(definition.name, gt7Ps5ManualReadoutItemName(definition.key))
            assertEquals(definition.textDefault, gt7Ps5ManualReadoutItemTextDefault(definition.key))
            assertTrue(definition.name.isNotBlank())
            assertTrue(definition.textDefault.isNotBlank())
        }
        assertEquals("", gt7Ps5ManualReadoutItemName("unknown"))
        assertEquals("", gt7Ps5ManualReadoutItemTextDefault("unknown"))
    }

    @Test
    fun `燃料残り周回数だけが起動後の走行を求める注記を持つ`() {
        gt7Ps5ManualReadoutItemDefinitions.values.forEach { definition ->
            val isFuelLaps = definition.key == Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root.value
            val expected = if (isFuelLaps) LapEstimateNote.AFTER_LAUNCH else null
            assertEquals(expected, definition.lapEstimateNote, definition.key)
        }
    }

    @Test
    fun `手動読み上げ値を保持する`() {
        val item = Gt7Ps5ManualReadoutItem("key", "text", ManualReadoutValue.Percent(42))
        assertEquals(ManualReadoutValue.Percent(42), item.value)
        assertEquals(null, Gt7Ps5ManualReadoutItem("key", "text", null).value)
    }
}
