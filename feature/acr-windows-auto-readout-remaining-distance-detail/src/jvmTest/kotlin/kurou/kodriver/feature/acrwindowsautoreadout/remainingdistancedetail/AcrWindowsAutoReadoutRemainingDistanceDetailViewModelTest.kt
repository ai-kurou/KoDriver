package kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail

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
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsRemainingDistancePreferencesRepository
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsRemainingDistanceThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsRemainingDistanceThresholdUseCase
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class AcrWindowsAutoReadoutRemainingDistanceDetailViewModelTest {
    private val repository: AcrWindowsRemainingDistancePreferencesRepository = mockk()
    private val threshold = MutableStateFlow(1500)

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        every { repository.observeThresholdMeters() } returns threshold
        coEvery { repository.saveThresholdMeters(2500) } returns Unit
        coEvery { repository.saveThresholdMeters(1000) } returns Unit
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() =
        AcrWindowsAutoReadoutRemainingDistanceDetailViewModel(
            ObserveAcrWindowsRemainingDistanceThresholdUseCase(repository),
            SaveAcrWindowsRemainingDistanceThresholdUseCase(repository),
        )

    @Test
    fun `保存済みの読み上げ距離を表示し、変更とリセットを保存する`() =
        runTest {
            val viewModel = createViewModel()

            assertEquals(1500, viewModel.uiState.first { it.thresholdMeters == 1500 }.thresholdMeters)

            viewModel.onThresholdChanged(2500)
            viewModel.onThresholdReset()

            verify(exactly = 1) { repository.observeThresholdMeters() }
            coVerify(exactly = 1) { repository.saveThresholdMeters(2500) }
            coVerify(exactly = 1) { repository.saveThresholdMeters(1000) }
            confirmVerified(repository)
        }
}
