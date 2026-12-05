package kurou.kodriver.domain.usecase

import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.model.SilentOutputCause
import kurou.kodriver.domain.repository.AudioOutputStatusRepository
import kotlin.test.Test
import kotlin.test.assertEquals

class ObserveSilentOutputCauseUseCaseTest {
    private val repository: AudioOutputStatusRepository = mockk()

    @Test
    fun `Repositoryの無音の原因をそのまま流す`() =
        runTest {
            every { repository.observeSilentCause() } returns flowOf(SilentOutputCause.Muted)

            assertEquals(SilentOutputCause.Muted, ObserveSilentOutputCauseUseCase(repository)().first())

            verify(exactly = 1) { repository.observeSilentCause() }
            confirmVerified(repository)
        }
}
