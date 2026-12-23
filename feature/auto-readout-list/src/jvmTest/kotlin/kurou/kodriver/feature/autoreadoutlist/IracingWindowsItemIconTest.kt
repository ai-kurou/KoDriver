package kurou.kodriver.feature.autoreadoutlist

import dev.vicart.compose.material.symbols.MaterialSymbols
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsItemIconTest {
    @Test
    fun `フラッグは旗のアイコンを返す`() {
        assertEquals(MaterialSymbols.FLAG, iracingWindowsItemIcon(IracingWindowsReadoutItemKey.Flag.Root))
    }
}
