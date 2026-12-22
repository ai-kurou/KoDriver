package kurou.kodriver.core.designsystem

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class SimulatorUiIdTest {
    @Test
    fun `永続化済みのsimulatorIdと対応し未対応のIDはnullまたは例外になる`() {
        val expected =
            mapOf(
                "lmu_windows" to SimulatorUiId.LmuWindows,
                "gt7_ps5" to SimulatorUiId.Gt7Ps5,
                "ace_windows" to SimulatorUiId.AceWindows,
                "acr_windows" to SimulatorUiId.AcrWindows,
                "iracing_windows" to SimulatorUiId.IracingWindows,
            )

        assertEquals(expected.values.toSet(), SimulatorUiId.entries.toSet())
        for ((id, uiId) in expected) {
            assertEquals(uiId, SimulatorUiId.fromId(id))
            assertEquals(uiId, SimulatorUiId.require(id))
        }
        assertNull(SimulatorUiId.fromId("unknown"))
        assertFailsWith<IllegalStateException> { SimulatorUiId.require("unknown") }
    }
}
