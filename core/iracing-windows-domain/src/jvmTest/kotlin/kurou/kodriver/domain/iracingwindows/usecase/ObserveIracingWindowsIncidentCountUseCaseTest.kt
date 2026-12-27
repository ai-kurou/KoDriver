package kurou.kodriver.domain.iracingwindows.usecase

import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsIncidentCountData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsSessionState
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsStatusData
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsStatusRepository
import kotlin.test.Test
import kotlin.test.assertEquals

class ObserveIracingWindowsIncidentCountUseCaseTest {
    private val repository: IracingWindowsStatusRepository = mockk()

    private fun status(
        tickCount: Int,
        my: Int,
        driver: Int,
        team: Int,
    ) = IracingWindowsStatusData(
        isConnected = true,
        tickCount = tickCount,
        sessionState = IracingWindowsSessionState.RACING,
        isOnTrack = true,
        isInGarage = false,
        onPitRoad = false,
        sessionFlags = 0,
        myIncidentCount = my,
        driverIncidentCount = driver,
        teamIncidentCount = team,
    )

    @Test
    fun `インシデント数を作り、数が変わらない状態の更新は流さない`() =
        runTest {
            every { repository.statusStream() } returns
                flowOf(status(1, 0, 0, 0), status(2, 0, 0, 0), status(3, 1, 2, 3))

            val result = ObserveIracingWindowsIncidentCountUseCase(repository)().toList()

            assertEquals(
                listOf(IracingWindowsIncidentCountData(0, 0, 0), IracingWindowsIncidentCountData(1, 2, 3)),
                result,
            )
            verify(exactly = 1) { repository.statusStream() }
            confirmVerified(repository)
        }
}
