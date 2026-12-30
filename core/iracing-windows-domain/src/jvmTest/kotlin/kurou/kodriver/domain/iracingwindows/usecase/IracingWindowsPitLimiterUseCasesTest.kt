package kurou.kodriver.domain.iracingwindows.usecase

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsPitLimiterData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsSessionState
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsStatusData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsTelemetryData
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsPitLimiterPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsStatusRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsTelemetryRepository
import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsPitLimiterUseCasesTest {
    private val preferences: IracingWindowsPitLimiterPreferencesRepository = mockk()
    private val statusRepository: IracingWindowsStatusRepository = mockk()
    private val telemetryRepository: IracingWindowsTelemetryRepository = mockk()

    @Test
    fun `文言を監視し 正規化して保存する`() =
        runTest {
            every { preferences.observeReadoutText() } returns flowOf("通知")
            coEvery { preferences.saveReadoutText("保存") } returns Unit

            assertEquals("通知", ObserveIracingWindowsPitLimiterReadoutTextUseCase(preferences)().first())
            SaveIracingWindowsPitLimiterReadoutTextUseCase(preferences)("保存")

            verify(exactly = 1) { preferences.observeReadoutText() }
            coVerify(exactly = 1) { preferences.saveReadoutText("保存") }
            confirmVerified(preferences)
        }

    @Test
    fun `状態とテレメトリを組み合わせ リミッターのビットを判定する`() =
        runTest {
            val status =
                IracingWindowsStatusData(
                    isConnected = true,
                    tickCount = 1,
                    sessionState = IracingWindowsSessionState.RACING,
                    isOnTrack = true,
                    isInGarage = false,
                    onPitRoad = true,
                    sessionFlags = 0,
                    engineWarnings = 0x0010,
                )
            val telemetry =
                IracingWindowsTelemetryData(
                    speedMetersPerSecond = 20f,
                    rpm = 0f,
                    gear = 1,
                    lap = 1,
                    lapCompleted = 0,
                    lastLapTimeSeconds = -1f,
                    bestLapTimeSeconds = -1f,
                    fuelLevelLiters = 1f,
                    fuelLevelPercent = 0.1f,
                )
            every { statusRepository.statusStream() } returnsMany
                listOf(flowOf(status), flowOf(status.copy(engineWarnings = 0x0001)))
            every { telemetryRepository.telemetryStream() } returns flowOf(telemetry)

            val useCase = ObserveIracingWindowsPitLimiterUseCase(statusRepository, telemetryRepository)
            val active = useCase().toList()
            val inactive = useCase().toList()

            val expected = IracingWindowsPitLimiterData(true, true, true, 20f)
            assertEquals(listOf(expected), active)
            assertEquals(listOf(expected.copy(isLimiterActive = false)), inactive)
            verify(exactly = 2) { statusRepository.statusStream() }
            verify(exactly = 2) { telemetryRepository.telemetryStream() }
            confirmVerified(statusRepository, telemetryRepository)
        }
}
