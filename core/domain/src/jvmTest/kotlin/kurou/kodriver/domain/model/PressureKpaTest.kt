package kurou.kodriver.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals

class PressureKpaTest {
    @Test
    fun `psiとkPaを相互に変換し小数第一位に丸めて表記する`() {
        assertEquals(PressureKpa(26.0 * KPA_PER_PSI), pressureKpaFromPsi(26.0))
        assertEquals(26.0, pressureKpaFromPsi(26.0).psi, 1e-9)
        assertEquals(
            listOf("0.0", "26.0", "26.1", "35.0", "-0.3", "NaN"),
            listOf(
                PressureKpa(0.0),
                pressureKpaFromPsi(26.04),
                PressureKpa(180.0),
                pressureKpaFromPsi(34.96),
                pressureKpaFromPsi(-0.3),
                PressureKpa(Double.NaN),
            ).map { it.formatPsi() },
        )
    }
}
