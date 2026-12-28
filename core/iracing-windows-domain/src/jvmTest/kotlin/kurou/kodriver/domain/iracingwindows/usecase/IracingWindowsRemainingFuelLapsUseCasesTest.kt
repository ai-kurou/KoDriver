package kurou.kodriver.domain.iracingwindows.usecase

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
}
