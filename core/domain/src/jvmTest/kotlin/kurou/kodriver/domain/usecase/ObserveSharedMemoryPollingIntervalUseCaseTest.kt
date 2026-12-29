package kurou.kodriver.domain.usecase

import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.repository.SharedMemoryPollingIntervalPreferencesRepository
import kotlin.test.Test
import kotlin.test.assertEquals

class ObserveSharedMemoryPollingIntervalUseCaseTest {
    private val repository: SharedMemoryPollingIntervalPreferencesRepository = mockk()

    @Test
    fun `Repositoryの間隔を返す`() =
        runTest {
            every { repository.intervalMs() } returns flowOf(25L)

            assertEquals(25L, ObserveSharedMemoryPollingIntervalUseCase(repository)().first())

            verify(exactly = 1) { repository.intervalMs() }
            confirmVerified(repository)
        }
}
