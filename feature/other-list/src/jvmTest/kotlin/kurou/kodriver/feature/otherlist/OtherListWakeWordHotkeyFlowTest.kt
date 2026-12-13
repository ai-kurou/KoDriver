package kurou.kodriver.feature.otherlist

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.model.HotkeyRegistrationState
import kurou.kodriver.domain.speechrecognition.repository.WakeWordHotkeyRepository
import kurou.kodriver.domain.speechrecognition.usecase.ObserveWakeWordHotkeyRegistrationStateUseCase
import kotlin.test.Test
import kotlin.test.assertEquals

class OtherListWakeWordHotkeyFlowTest {
    @Test
    fun `競合と失敗だけを問題として扱う`() =
        runTest {
            val expected =
                mapOf(
                    HotkeyRegistrationState.Unsupported to false,
                    HotkeyRegistrationState.Registering to false,
                    HotkeyRegistrationState.Registered to false,
                    HotkeyRegistrationState.Conflict to true,
                    HotkeyRegistrationState.Failed(1) to true,
                )
            val actual =
                expected.keys.associateWith { state ->
                    val repository =
                        object : WakeWordHotkeyRepository {
                            override fun pressStream() = flowOf<Unit>()

                            override fun registrationStateStream() = flowOf(state)

                            override suspend fun retryRegistration() = Unit
                        }
                    OtherListWakeWordHotkeyFlow(ObserveWakeWordHotkeyRegistrationStateUseCase(repository))
                        .hasProblem
                        .first()
                }
            assertEquals(expected, actual)
        }
}
