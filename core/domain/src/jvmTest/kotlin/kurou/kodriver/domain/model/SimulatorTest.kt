package kurou.kodriver.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals

class SimulatorTest {
    @Test
    fun `正式リリース前のシミュレーターはACEとACR`() {
        assertEquals(listOf(Simulator.AceWindows, Simulator.AcrWindows), Simulator.entries.filter { it.isPreRelease })
    }
}
