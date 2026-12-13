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
        val remaining = AcrWindowsReadoutItemKey.RemainingDistance.Root
        assertEquals(
            listOf<ReadoutItemKey>(
                key,
                AcrWindowsReadoutItemKey.BrakeTemperature.OverheatWarning,
                tyre,
                AcrWindowsReadoutItemKey.TyrePressure.LowWarning,
                AcrWindowsReadoutItemKey.TyrePressure.HighWarning,
                remaining,
                AcrWindowsReadoutItemKey.RemainingDistance.DetailEnabled,
                AcrWindowsReadoutItemKey.RemainingDistance.ProgressDetailEnabled,
            ),
            spec.keys,
        )
        assertEquals(listOf<ReadoutItemKey>(key, tyre, remaining), spec.defaultAutoReadoutOrder)
        assertEquals(
            mapOf<ReadoutItemKey, Boolean>(key to false, tyre to false, remaining to false),
            spec.autoReadoutEnabledStateDefault,
        )
        assertEquals(
            mapOf<ReadoutItemKey, Boolean>(key to true, tyre to true, remaining to true),
            spec.startSoundEnabledStateDefault,
        )
        assertEquals(
            mapOf<ReadoutItemKey, Boolean>(key to true, tyre to true, remaining to true),
            spec.queueEnabledStateDefault,
        )
        assertEquals(key, ReadoutItemKeyRegistry.fromValue("acr_windows_auto_brake_temperature"))
        val manualReadout = requireNotNull(spec.manualReadout)
        assertEquals(
            mapOf(
                key.value to listOf("ブレーキ温度", "ブレーキの温度", "ブレーキ熱"),
                tyre.value to listOf("タイヤ空気圧", "タイヤの空気圧", "空気圧"),
                remaining.value to listOf("残り距離", "ステージの残り距離", "ステージの残り"),
            ),
            manualReadout.itemPhrases,
        )
        assertEquals(
            ManualReadoutPhraseMatch(key.value, "ブレーキの温度"),
            matchAcrWindowsManualReadoutPhrase(listOf("ブレーキの温度を教えて")),
        )
        assertEquals(
            ManualReadoutPhraseMatch(tyre.value, "タイヤの空気圧"),
            matchAcrWindowsManualReadoutPhrase(listOf("タイヤの空気圧を教えて")),
        )
        val definition = manualReadout.itemDefinitions.getValue(key.value)
        assertEquals(key.value, definition.key)
        assertEquals(ManualReadoutItemCategory.BRAKE, definition.category)
        assertEquals("ブレーキ温度", definition.name)
        assertEquals("{wheel}のブレーキ温度は{celsius}℃", definition.textDefault)
        assertEquals("フロントレフトのブレーキ温度は500℃", definition.previewFormatter(definition.textDefault))
        assertEquals(listOf("{other}"), definition.findUnknownPlaceholders("{wheel}{celsius}{other}"))
        val tyreDefinition = manualReadout.itemDefinitions.getValue(tyre.value)
        assertEquals(ManualReadoutItemCategory.TYRE, tyreDefinition.category)
        assertEquals("タイヤ空気圧", tyreDefinition.name)
        assertEquals("{wheel}のタイヤ空気圧は{kpa}キロパスカル", tyreDefinition.textDefault)
        assertEquals("フロントレフトのタイヤ空気圧は190キロパスカル", tyreDefinition.previewFormatter(tyreDefinition.textDefault))
        assertEquals(listOf("{other}"), tyreDefinition.findUnknownPlaceholders("{wheel}{kpa}{other}"))
        val remainingDefinition = manualReadout.itemDefinitions.getValue(remaining.value)
        assertEquals(ManualReadoutItemCategory.DISTANCE, remainingDefinition.category)
        assertEquals("残り距離", remainingDefinition.name)
        assertEquals("残り距離は{distance}です", remainingDefinition.textDefault)
        assertEquals("残り距離は2.3キロです", remainingDefinition.previewFormatter(remainingDefinition.textDefault))
        assertEquals(listOf("{other}"), remainingDefinition.findUnknownPlaceholders("{distance}{other}"))
        assertEquals(
            ManualReadoutPhraseMatch(remaining.value, "残り距離"),
            matchAcrWindowsManualReadoutPhrase(listOf("残り距離を教えて")),
        )
    }
}
