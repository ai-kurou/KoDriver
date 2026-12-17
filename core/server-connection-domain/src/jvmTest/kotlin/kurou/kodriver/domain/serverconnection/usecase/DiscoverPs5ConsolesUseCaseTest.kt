package kurou.kodriver.domain.serverconnection.usecase

import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.serverconnection.model.DiscoveredConsole
import kurou.kodriver.domain.serverconnection.model.DiscoveredConsoleStatus
import kurou.kodriver.domain.serverconnection.repository.Ps5ConsoleDiscoveryRepository
import kotlin.test.Test
import kotlin.test.assertEquals

class DiscoverPs5ConsolesUseCaseTest {
    private val repository: Ps5ConsoleDiscoveryRepository = mockk()

    @Test
    fun `検出されたPS5の一覧を返す`() =
        runTest {
            val consoles = listOf(DiscoveredConsole("PS5-001", "192.168.1.20", DiscoveredConsoleStatus.Ready))
            every { repository.discover() } returns flowOf(consoles)

            assertEquals(consoles, DiscoverPs5ConsolesUseCase(repository)().first())

            verify(exactly = 1) { repository.discover() }
            confirmVerified(repository)
        }
}
