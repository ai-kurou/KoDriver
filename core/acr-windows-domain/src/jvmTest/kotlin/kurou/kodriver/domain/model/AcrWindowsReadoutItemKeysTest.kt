package kurou.kodriver.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals

class AcrWindowsReadoutItemKeysTest {
    @Test
    fun `登録するとACRのブレーキ温度が既定値つきで引ける`() {
        registerAcrWindowsReadoutItemKeys()

        val key = AcrWindowsReadoutItemKey.BrakeTemperature.Root
        val spec = ReadoutItemKeyRegistry.specOf(Simulator.AcrWindows)
        assertEquals(listOf<ReadoutItemKey>(key, AcrWindowsReadoutItemKey.BrakeTemperature.OverheatWarning), spec.keys)
        assertEquals(listOf<ReadoutItemKey>(key), spec.defaultAutoReadoutOrder)
        assertEquals(mapOf<ReadoutItemKey, Boolean>(key to false), spec.autoReadoutEnabledStateDefault)
        assertEquals(mapOf<ReadoutItemKey, Boolean>(key to true), spec.startSoundEnabledStateDefault)
        assertEquals(mapOf<ReadoutItemKey, Boolean>(key to true), spec.queueEnabledStateDefault)
        assertEquals(key, ReadoutItemKeyRegistry.fromValue("acr_windows_auto_brake_temperature"))
        val manualReadout = requireNotNull(spec.manualReadout)
        assertEquals(emptyMap(), manualReadout.itemPhrases)
        val definition = manualReadout.itemDefinitions.values.single()
        assertEquals(key.value, definition.key)
        assertEquals(ManualReadoutItemCategory.BRAKE, definition.category)
        assertEquals("ブレーキ温度", definition.name)
        assertEquals("ブレーキ温度は{celsius}℃", definition.textDefault)
        assertEquals("ブレーキ温度は500℃", definition.previewFormatter(definition.textDefault))
        assertEquals(listOf("{other}"), definition.findUnknownPlaceholders("{celsius}{other}"))
    }
}
