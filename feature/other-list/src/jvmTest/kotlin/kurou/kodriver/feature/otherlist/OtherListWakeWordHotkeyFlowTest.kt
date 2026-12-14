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
    fun `登録状態のisProblemをhasProblemに流す`() =
        runTest {
            val repository =
                object : WakeWordHotkeyRepository {
                    override fun pressStream() = flowOf<Unit>()

                    override fun registrationStateStream() = flowOf(HotkeyRegistrationState.Conflict)

                    override suspend fun retryRegistration() = Unit
                }

            assertEquals(
                true,
                OtherListWakeWordHotkeyFlow(ObserveWakeWordHotkeyRegistrationStateUseCase(repository))
                    .hasProblem
                    .first(),
            )
        }
}
