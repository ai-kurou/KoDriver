package kurou.kodriver.domain.usecase

import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.model.SHARED_MEMORY_POLLING_INTERVAL_MS_MAX
import kurou.kodriver.domain.model.SHARED_MEMORY_POLLING_INTERVAL_MS_MIN
import kurou.kodriver.domain.repository.SharedMemoryPollingIntervalPreferencesRepository
import kotlin.test.Test
import kotlin.test.assertFailsWith

class SaveSharedMemoryPollingIntervalUseCaseTest {
    private val repository: SharedMemoryPollingIntervalPreferencesRepository = mockk(relaxUnitFun = true)

    @Test
    fun `範囲内の値を保存できる`() =
        runTest {
            val useCase = SaveSharedMemoryPollingIntervalUseCase(repository)

            useCase(SHARED_MEMORY_POLLING_INTERVAL_MS_MIN)
            useCase(50L)
            useCase(SHARED_MEMORY_POLLING_INTERVAL_MS_MAX)

            coVerify(exactly = 1) { repository.saveIntervalMs(SHARED_MEMORY_POLLING_INTERVAL_MS_MIN) }
            coVerify(exactly = 1) { repository.saveIntervalMs(50L) }
            coVerify(exactly = 1) { repository.saveIntervalMs(SHARED_MEMORY_POLLING_INTERVAL_MS_MAX) }
            confirmVerified(repository)
        }

    @Test
    fun `範囲外の値はIllegalArgumentExceptionをスローする`() =
        runTest {
            assertFailsWith<IllegalArgumentException> {
                SaveSharedMemoryPollingIntervalUseCase(repository)(SHARED_MEMORY_POLLING_INTERVAL_MS_MIN - 1)
            }

            assertFailsWith<IllegalArgumentException> {
                SaveSharedMemoryPollingIntervalUseCase(repository)(SHARED_MEMORY_POLLING_INTERVAL_MS_MAX + 1)
            }

            confirmVerified(repository)
        }
}
