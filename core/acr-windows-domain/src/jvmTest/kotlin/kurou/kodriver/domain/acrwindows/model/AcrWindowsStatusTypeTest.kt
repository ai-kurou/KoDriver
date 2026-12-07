package kurou.kodriver.domain.acrwindows.model

import kotlin.test.Test
import kotlin.test.assertEquals

class AcrWindowsStatusTypeTest {
    @Test
    fun `fromRaw は定義済みの値を対応する状態にし未定義の値は UNKNOWN にする`() {
        val actual = listOf(0, 1, 2, 3, 4).map(AcrWindowsStatusType::fromRaw)

        assertEquals(
            listOf(
                AcrWindowsStatusType.OFF,
                AcrWindowsStatusType.REPLAY,
                AcrWindowsStatusType.LIVE,
                AcrWindowsStatusType.PAUSE,
                AcrWindowsStatusType.UNKNOWN,
            ),
            actual,
        )
    }
}
