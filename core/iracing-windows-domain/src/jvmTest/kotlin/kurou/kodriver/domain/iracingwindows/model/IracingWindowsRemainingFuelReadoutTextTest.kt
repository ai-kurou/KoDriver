package kurou.kodriver.domain.iracingwindows.model

import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsRemainingFuelReadoutTextTest {
    @Test
    fun `既定文言の残量パーセントを置換する`() {
        assertEquals(
            "燃料は残り30%",
            formatIracingWindowsRemainingFuelReadoutText(
                IRACING_WINDOWS_REMAINING_FUEL_READOUT_TEXT_DEFAULT,
                30,
            ),
        )
    }
}
