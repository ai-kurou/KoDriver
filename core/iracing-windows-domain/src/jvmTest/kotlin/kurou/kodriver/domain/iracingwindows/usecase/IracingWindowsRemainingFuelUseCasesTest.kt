package kurou.kodriver.domain.iracingwindows.usecase

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsRemainingFuelPreferencesRepository
import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsRemainingFuelUseCasesTest {
    private val repository: IracingWindowsRemainingFuelPreferencesRepository = mockk()

    @Test
    fun `閾値と文言をRepositoryから購読する`() =
        runTest {
            every { repository.observeThresholdPercentage() } returns flowOf(45)
            every { repository.observeReadoutText() } returns flowOf("残り{percent}パーセント")

            assertEquals(45, ObserveIracingWindowsRemainingFuelThresholdPercentageUseCase(repository)().first())
            assertEquals(
                "残り{percent}パーセント",
                ObserveIracingWindowsRemainingFuelReadoutTextUseCase(repository)().first(),
            )

            verify(exactly = 1) { repository.observeThresholdPercentage() }
            verify(exactly = 1) { repository.observeReadoutText() }
            confirmVerified(repository)
        }

    @Test
    fun `閾値はそのまま、文言は前後の空白を除いて保存する`() =
        runTest {
            coEvery { repository.saveThresholdPercentage(45) } returns Unit
            coEvery { repository.saveReadoutText("残り{percent}パーセント") } returns Unit

            SaveIracingWindowsRemainingFuelThresholdPercentageUseCase(repository)(45)
            SaveIracingWindowsRemainingFuelReadoutTextUseCase(repository)("  残り{percent}パーセント  ")

            coVerify(exactly = 1) { repository.saveThresholdPercentage(45) }
            coVerify(exactly = 1) { repository.saveReadoutText("残り{percent}パーセント") }
            confirmVerified(repository)
        }
}
