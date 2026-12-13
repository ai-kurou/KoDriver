package kurou.kodriver.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals

class HotkeyRegistrationStateTest {
    @Test
    fun `競合と登録失敗だけを問題として扱う`() {
        assertEquals(
            listOf(false, false, false, true, true),
            listOf(
                HotkeyRegistrationState.Unsupported,
                HotkeyRegistrationState.Registering,
                HotkeyRegistrationState.Registered,
                HotkeyRegistrationState.Conflict,
                HotkeyRegistrationState.Failed(errorCode = 5),
            ).map { it.isProblem },
        )
    }
}
