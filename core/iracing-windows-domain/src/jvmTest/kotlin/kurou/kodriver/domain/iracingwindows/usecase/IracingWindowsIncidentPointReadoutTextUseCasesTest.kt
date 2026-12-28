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
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsIncidentPointTarget
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsIncidentPointPreferencesRepository
import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsIncidentPointReadoutTextUseCasesTest {
    private val repository: IracingWindowsIncidentPointPreferencesRepository = mockk()

    @Test
    fun `ObserveはRepositoryの値を流しSaveは正規化した文言を保存する`() =
        runTest {
            every { repository.observeReadoutText() } returns flowOf("更新{points}")
            coEvery { repository.saveReadoutText("保存{points}") } returns Unit

            assertEquals("更新{points}", ObserveIracingWindowsIncidentPointReadoutTextUseCase(repository)().first())
            SaveIracingWindowsIncidentPointReadoutTextUseCase(repository)("  保存{points}  ")

            verify(exactly = 1) { repository.observeReadoutText() }
            coVerify(exactly = 1) { repository.saveReadoutText("保存{points}") }
            confirmVerified(repository)
        }

    @Test
    fun `対象のObserveとSaveはRepositoryへ委譲する`() =
        runTest {
            val target = IracingWindowsIncidentPointTarget.MY
            every { repository.observeTarget() } returns flowOf(target)
            coEvery { repository.saveTarget(target) } returns Unit

            assertEquals(target, ObserveIracingWindowsIncidentPointTargetUseCase(repository)().first())
            SaveIracingWindowsIncidentPointTargetUseCase(repository)(target)

            verify(exactly = 1) { repository.observeTarget() }
            coVerify(exactly = 1) { repository.saveTarget(target) }
            confirmVerified(repository)
        }
}
