package kurou.kodriver.domain.model

import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class AceWindowsReadoutItemKeyTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerAceWindowsReadoutItemKeys()
    }

    @Test
    fun `ACE keys retain legacy order and every key round trips`() {
        assertEquals(26, ACE_WINDOWS_READOUT_ITEM_KEYS.size)
        assertEquals(AceWindowsReadoutItemKey.VehicleApproach.Root, ACE_WINDOWS_READOUT_ITEM_KEYS.first())
        assertEquals(AceWindowsReadoutItemKey.CarGap.Root, ACE_WINDOWS_READOUT_ITEM_KEYS.last())
        assertEquals(
            ACE_WINDOWS_READOUT_ITEM_KEYS.filterIsInstance<ReadoutItemKey.TopLevel>(),
            ReadoutItemKey.topLevelEntriesOf(Simulator.AceWindows),
        )
        ACE_WINDOWS_READOUT_ITEM_KEYS.forEach { key -> assertEquals(key, ReadoutItemKey.fromValue(key.value)) }
    }

    @Test
    fun `TopLevelではないサブ項目の読み上げは既定で有効になる`() {
        assertEquals(
            true,
            emptyMap<ReadoutItemKey, Boolean>().readoutEnabled(AceWindowsReadoutItemKey.FfbClipping.DetailEnabled),
        )
    }

    @Test
    fun `ACE TopLevel keys keep their default values and order`() {
        // 自動読み上げ・開始音・キュー（null は非対応）の順。
        assertEquals(
            mapOf<ReadoutItemKey.TopLevel, Triple<Boolean, Boolean, Boolean?>>(
                AceWindowsReadoutItemKey.Flag.Root to Triple(true, true, false),
                AceWindowsReadoutItemKey.VehicleApproach.Root to Triple(true, false, null),
                AceWindowsReadoutItemKey.RemainingFuelLaps.Root to Triple(true, true, true),
                AceWindowsReadoutItemKey.RemainingFuel.Root to Triple(true, true, true),
                AceWindowsReadoutItemKey.TyreTemperature.Root to Triple(true, true, true),
                AceWindowsReadoutItemKey.BrakeTemperature.Root to Triple(false, true, true),
                AceWindowsReadoutItemKey.MyBestLap.Root to Triple(false, true, false),
                AceWindowsReadoutItemKey.FfbClipping.Root to Triple(false, false, false),
            ),
            ACE_WINDOWS_READOUT_ITEM_KEYS.filterIsInstance<ReadoutItemKey.TopLevel>().associateWith { key ->
                Triple(key.autoReadoutEnabledDefault, key.startSoundEnabledDefault, key.queueEnabledDefault)
            },
        )
        assertEquals(Simulator.AceWindows, aceWindowsReadoutSpec.simulator)
        assertEquals(
            listOf(
                AceWindowsReadoutItemKey.Flag.Root,
                AceWindowsReadoutItemKey.VehicleApproach.Root,
                AceWindowsReadoutItemKey.RemainingFuelLaps.Root,
                AceWindowsReadoutItemKey.RemainingFuel.Root,
                AceWindowsReadoutItemKey.TyreTemperature.Root,
                AceWindowsReadoutItemKey.BrakeTemperature.Root,
                AceWindowsReadoutItemKey.MyBestLap.Root,
                AceWindowsReadoutItemKey.FfbClipping.Root,
            ),
            aceWindowsReadoutSpec.defaultAutoReadoutOrder,
        )
        assertEquals(ACE_WINDOWS_READOUT_ITEM_KEYS, ReadoutItemKeyRegistry.specOf(Simulator.AceWindows).keys)
    }
}
