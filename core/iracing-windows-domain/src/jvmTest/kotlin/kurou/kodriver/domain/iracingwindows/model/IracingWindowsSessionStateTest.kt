package kurou.kodriver.domain.iracingwindows.model

import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsSessionStateTest {
    @Test
    fun `fromRaw は定義済みの値を対応する状態にし未定義の値は UNKNOWN にする`() {
        val actual = listOf(0, 1, 2, 3, 4, 5, 6, 7, -1).map(IracingWindowsSessionState::fromRaw)

        assertEquals(
            listOf(
                IracingWindowsSessionState.INVALID,
                IracingWindowsSessionState.GET_IN_CAR,
                IracingWindowsSessionState.WARMUP,
                IracingWindowsSessionState.PARADE_LAPS,
                IracingWindowsSessionState.RACING,
                IracingWindowsSessionState.CHECKERED,
                IracingWindowsSessionState.COOL_DOWN,
                IracingWindowsSessionState.UNKNOWN,
                IracingWindowsSessionState.UNKNOWN,
            ),
            actual,
        )
    }
}
