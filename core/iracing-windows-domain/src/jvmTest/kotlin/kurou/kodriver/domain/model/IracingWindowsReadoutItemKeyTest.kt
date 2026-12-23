package kurou.kodriver.domain.model

import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class IracingWindowsReadoutItemKeyTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerIracingWindowsReadoutItemKeys()
    }

    @Test
    fun `フラッグのキーは既定値と順序を保ち登録後に値から復元できる`() {
        assertEquals(listOf<ReadoutItemKey>(IracingWindowsReadoutItemKey.Flag.Root), IRACING_WINDOWS_READOUT_ITEM_KEYS)
        assertEquals("iracing_windows_auto_flag", IracingWindowsReadoutItemKey.Flag.Root.value)
        // 自動読み上げ・開始音・キュー（キューは割り込みなしの false）の順。
        assertEquals(
            Triple(true, true, false),
            IracingWindowsReadoutItemKey.Flag.Root.let {
                Triple(it.autoReadoutEnabledDefault, it.startSoundEnabledDefault, it.queueEnabledDefault)
            },
        )
        assertEquals(Simulator.IracingWindows, iracingWindowsReadoutSpec.simulator)
        val expectedOrder = listOf<ReadoutItemKey>(IracingWindowsReadoutItemKey.Flag.Root)
        assertEquals(expectedOrder, iracingWindowsReadoutSpec.defaultAutoReadoutOrder)
        assertNull(iracingWindowsReadoutSpec.manualReadout)
        assertEquals(IRACING_WINDOWS_READOUT_ITEM_KEYS, ReadoutItemKeyRegistry.specOf(Simulator.IracingWindows).keys)
        assertEquals(
            IracingWindowsReadoutItemKey.Flag.Root,
            ReadoutItemKey.fromValue("iracing_windows_auto_flag"),
        )
    }
}
