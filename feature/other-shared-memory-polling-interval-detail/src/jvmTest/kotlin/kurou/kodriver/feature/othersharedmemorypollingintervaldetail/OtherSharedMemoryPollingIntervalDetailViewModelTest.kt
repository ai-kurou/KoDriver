package kurou.kodriver.feature.othersharedmemorypollingintervaldetail

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.repository.SharedMemoryPollingIntervalPreferencesRepository
import kurou.kodriver.domain.usecase.ObserveSharedMemoryPollingIntervalUseCase
import kurou.kodriver.domain.usecase.SaveSharedMemoryPollingIntervalUseCase
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class OtherSharedMemoryPollingIntervalDetailViewModelTest {
    private val repository: SharedMemoryPollingIntervalPreferencesRepository = mockk()

    private val intervalFlow = MutableStateFlow(50L)

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `保存済みの間隔をUiStateで返し選んだ間隔を保存して反映する`() =
        runTest {
            every { repository.intervalMs() } returns intervalFlow
            coEvery { repository.saveIntervalMs(200L) } answers { intervalFlow.update { 200L } }
            val viewModel =
                OtherSharedMemoryPollingIntervalDetailViewModel(
                    observeSharedMemoryPollingInterval = ObserveSharedMemoryPollingIntervalUseCase(repository),
                    saveSharedMemoryPollingInterval = SaveSharedMemoryPollingIntervalUseCase(repository),
                )

            assertEquals(OtherSharedMemoryPollingIntervalDetailUiState(intervalMs = 50L), viewModel.uiState.first())
            viewModel.onIntervalSelected(200L)
            assertEquals(OtherSharedMemoryPollingIntervalDetailUiState(intervalMs = 200L), viewModel.uiState.first())

            verify(exactly = 1) { repository.intervalMs() }
            coVerify(exactly = 1) { repository.saveIntervalMs(200L) }
            confirmVerified(repository)
        }
}
