package kurou.kodriver.domain.model

import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class Gt7Ps5ReadoutItemKeyTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerGt7Ps5ReadoutItemKeys()
    }

    @Test
    fun `GT7 keys retain legacy order and every key round trips`() {
        assertEquals(8, GT7_PS5_READOUT_ITEM_KEYS.size)
        assertEquals(Gt7Ps5ReadoutItemKey.MyBestLap.Root, GT7_PS5_READOUT_ITEM_KEYS.first())
        assertEquals(Gt7Ps5ReadoutItemKey.TyreTemperature.OverheatWarning, GT7_PS5_READOUT_ITEM_KEYS.last())
        assertEquals(
            GT7_PS5_READOUT_ITEM_KEYS.filterIsInstance<ReadoutItemKey.TopLevel>(),
            ReadoutItemKey.topLevelEntriesOf(Simulator.Gt7Ps5),
        )
        GT7_PS5_READOUT_ITEM_KEYS.forEach { key -> assertEquals(key, ReadoutItemKey.fromValue(key.value)) }
    }

    @Test
    fun `GT7 TopLevel keys keep their default values and order`() {
        // 自動読み上げ・開始音・キュー（null は非対応）の順。
        assertEquals(
            mapOf<ReadoutItemKey.TopLevel, Triple<Boolean, Boolean, Boolean?>>(
                Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root to Triple(true, true, true),
                Gt7Ps5ReadoutItemKey.RemainingFuel.Root to Triple(true, true, true),
                Gt7Ps5ReadoutItemKey.TyreTemperature.Root to Triple(true, true, true),
                Gt7Ps5ReadoutItemKey.MyBestLap.Root to Triple(true, true, false),
            ),
            GT7_PS5_READOUT_ITEM_KEYS.filterIsInstance<ReadoutItemKey.TopLevel>().associateWith { key ->
                Triple(key.autoReadoutEnabledDefault, key.startSoundEnabledDefault, key.queueEnabledDefault)
            },
        )
        assertEquals(Simulator.Gt7Ps5, gt7Ps5ReadoutSpec.simulator)
        assertEquals(
            listOf(
                Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root,
                Gt7Ps5ReadoutItemKey.RemainingFuel.Root,
                Gt7Ps5ReadoutItemKey.TyreTemperature.Root,
                Gt7Ps5ReadoutItemKey.MyBestLap.Root,
            ),
            gt7Ps5ReadoutSpec.defaultAutoReadoutOrder,
        )
        assertEquals(GT7_PS5_READOUT_ITEM_KEYS, ReadoutItemKeyRegistry.specOf(Simulator.Gt7Ps5).keys)
    }
}
