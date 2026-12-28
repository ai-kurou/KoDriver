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
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsRemainingFuelLapsPreferencesRepository
import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsRemainingFuelLapsUseCasesTest {
    private val repository: IracingWindowsRemainingFuelLapsPreferencesRepository = mockk()

    @Test
    fun `閾値と文言をRepositoryから購読する`() =
        runTest {
            every { repository.observeThresholdLaps() } returns flowOf(2)
            every { repository.observeReadoutText() } returns flowOf("あと{laps}周")
            every { repository.observeEmptyReadoutText() } returns flowOf("ガス欠間近")

            assertEquals(2, ObserveIracingWindowsRemainingFuelLapsThresholdLapsUseCase(repository)().first())
            assertEquals("あと{laps}周", ObserveIracingWindowsRemainingFuelLapsReadoutTextUseCase(repository)().first())
            assertEquals("ガス欠間近", ObserveIracingWindowsRemainingFuelLapsEmptyReadoutTextUseCase(repository)().first())

            verify(exactly = 1) { repository.observeThresholdLaps() }
            verify(exactly = 1) { repository.observeReadoutText() }
            verify(exactly = 1) { repository.observeEmptyReadoutText() }
            confirmVerified(repository)
        }

    @Test
    fun `閾値はそのまま、文言は前後の空白を除いてRepositoryへ保存する`() =
        runTest {
            coEvery { repository.saveThresholdLaps(2) } returns Unit
            coEvery { repository.saveReadoutText("あと{laps}周") } returns Unit
            coEvery { repository.saveEmptyReadoutText("ガス欠間近") } returns Unit

            SaveIracingWindowsRemainingFuelLapsThresholdLapsUseCase(repository)(2)
            SaveIracingWindowsRemainingFuelLapsReadoutTextUseCase(repository)(" あと{laps}周 ")
            SaveIracingWindowsRemainingFuelLapsEmptyReadoutTextUseCase(repository)(" ガス欠間近 ")

            coVerify(exactly = 1) { repository.saveThresholdLaps(2) }
            coVerify(exactly = 1) { repository.saveReadoutText("あと{laps}周") }
            coVerify(exactly = 1) { repository.saveEmptyReadoutText("ガス欠間近") }
            confirmVerified(repository)
        }
}
