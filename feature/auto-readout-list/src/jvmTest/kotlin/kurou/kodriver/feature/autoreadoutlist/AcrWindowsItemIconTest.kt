package kurou.kodriver.feature.autoreadoutlist

import dev.vicart.compose.material.symbols.MaterialSymbols
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kotlin.test.Test
import kotlin.test.assertEquals

class AcrWindowsItemIconTest {
    @Test
    fun `ブレーキ温度は温度計のアイコンを返す`() {
        assertEquals(
            MaterialSymbols.DEVICE_THERMOSTAT,
            acrWindowsItemIcon(AcrWindowsReadoutItemKey.BrakeTemperature.Root),
        )
    }

    @Test
    fun `残り距離は定規のアイコンを返す`() {
        assertEquals(
            MaterialSymbols.STRAIGHTEN,
            acrWindowsItemIcon(AcrWindowsReadoutItemKey.RemainingDistance.Root),
        )
    }
}
