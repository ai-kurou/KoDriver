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
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsSessionState
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsStatusData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsTelemetryData
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsStatusRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsTelemetryRepository
import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsTelemetryUseCasesTest {
    private val statusRepository: IracingWindowsStatusRepository = mockk()
    private val telemetryRepository: IracingWindowsTelemetryRepository = mockk()

    @Test
    fun `各 UseCase はリポジトリの値を返す`() =
        runTest {
            val status =
                IracingWindowsStatusData(
                    isConnected = true,
                    tickCount = 10,
                    sessionState = IracingWindowsSessionState.RACING,
                    isOnTrack = true,
                    isInGarage = false,
                    onPitRoad = false,
                    sessionFlags = 0,
                )
            val telemetry =
                IracingWindowsTelemetryData(
                    speedMetersPerSecond = 30f,
                    rpm = 6_000f,
                    gear = 3,
                    lap = 2,
                    lapCompleted = 1,
                    lastLapTimeSeconds = 90f,
                    bestLapTimeSeconds = 89f,
                    fuelLevelLiters = 40f,
                    fuelLevelPercent = 0.5f,
                )
            every { statusRepository.statusStream() } returns flowOf(status)
            every { telemetryRepository.telemetryStream() } returns flowOf(telemetry)
            coEvery { statusRepository.isConnected() } returns true

            assertEquals(status, ObserveIracingWindowsStatusUseCase(statusRepository)().first())
            assertEquals(telemetry, ObserveIracingWindowsTelemetryUseCase(telemetryRepository)().first())
            assertEquals(true, CheckIracingWindowsConnectionUseCase(statusRepository)())

            verify(exactly = 1) { statusRepository.statusStream() }
            verify(exactly = 1) { telemetryRepository.telemetryStream() }
            coVerify(exactly = 1) { statusRepository.isConnected() }
            confirmVerified(statusRepository, telemetryRepository)
        }
}
