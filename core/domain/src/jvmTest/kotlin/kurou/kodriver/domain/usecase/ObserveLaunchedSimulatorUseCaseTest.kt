package kurou.kodriver.domain.usecase

import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.repository.SimulatorProcessRepository
import kotlin.test.Test
import kotlin.test.assertEquals

class ObserveLaunchedSimulatorUseCaseTest {
    private val repository: SimulatorProcessRepository = mockk()

    @Test
    fun `Repositoryが流した起動済みシミュレーターをそのまま返す`() =
        runTest {
            every { repository.observeLaunchedSimulators() } returns flowOf(Simulator.LmuWindows, Simulator.AceWindows)

            assertEquals(
                listOf(Simulator.LmuWindows, Simulator.AceWindows),
                ObserveLaunchedSimulatorUseCase(repository)().toList(),
            )
            verify(exactly = 1) { repository.observeLaunchedSimulators() }
            confirmVerified(repository)
        }
}
