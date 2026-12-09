package kurou.kodriver.domain.model

import kurou.kodriver.domain.acrwindows.model.matchAcrWindowsManualReadoutPhrase
import kurou.kodriver.domain.util.ManualReadoutPhraseMatch
import kotlin.test.Test
import kotlin.test.assertEquals

class AcrWindowsReadoutItemKeysTest {
    @Test
    fun `登録するとACRの読み上げ項目が既定値つきで引ける`() {
        registerAcrWindowsReadoutItemKeys()

        val key = AcrWindowsReadoutItemKey.BrakeTemperature.Root
        val spec = ReadoutItemKeyRegistry.specOf(Simulator.AcrWindows)
        val tyre = AcrWindowsReadoutItemKey.TyrePressure.Root
        assertEquals(
            listOf<ReadoutItemKey>(
                key,
                AcrWindowsReadoutItemKey.BrakeTemperature.OverheatWarning,
                tyre,
                AcrWindowsReadoutItemKey.TyrePressure.LowWarning,
                AcrWindowsReadoutItemKey.TyrePressure.HighWarning,
            ),
            spec.keys,
        )
        assertEquals(listOf<ReadoutItemKey>(key, tyre), spec.defaultAutoReadoutOrder)
        assertEquals(mapOf<ReadoutItemKey, Boolean>(key to false, tyre to false), spec.autoReadoutEnabledStateDefault)
        assertEquals(mapOf<ReadoutItemKey, Boolean>(key to true, tyre to true), spec.startSoundEnabledStateDefault)
        assertEquals(mapOf<ReadoutItemKey, Boolean>(key to true, tyre to true), spec.queueEnabledStateDefault)
        assertEquals(key, ReadoutItemKeyRegistry.fromValue("acr_windows_auto_brake_temperature"))
        val manualReadout = requireNotNull(spec.manualReadout)
        assertEquals(
            mapOf(key.value to listOf("ブレーキ温度", "ブレーキの温度", "ブレーキ熱")),
            manualReadout.itemPhrases,
        )
        assertEquals(
            ManualReadoutPhraseMatch(key.value, "ブレーキの温度"),
            matchAcrWindowsManualReadoutPhrase(listOf("ブレーキの温度を教えて")),
        )
        val definition = manualReadout.itemDefinitions.values.single()
        assertEquals(key.value, definition.key)
        assertEquals(ManualReadoutItemCategory.BRAKE, definition.category)
        assertEquals("ブレーキ温度", definition.name)
        assertEquals("ブレーキ温度は{celsius}℃", definition.textDefault)
        assertEquals("ブレーキ温度は500℃", definition.previewFormatter(definition.textDefault))
        assertEquals(listOf("{other}"), definition.findUnknownPlaceholders("{celsius}{other}"))
    }
}
