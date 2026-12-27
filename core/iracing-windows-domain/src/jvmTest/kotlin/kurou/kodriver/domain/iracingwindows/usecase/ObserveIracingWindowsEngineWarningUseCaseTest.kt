package kurou.kodriver.domain.iracingwindows.usecase

import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsEngineWarningData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsEngineWarningType
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsSessionState
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsStatusData
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsStatusRepository
import kotlin.test.Test
import kotlin.test.assertEquals

class ObserveIracingWindowsEngineWarningUseCaseTest {
    private val repository: IracingWindowsStatusRepository = mockk()

    private fun status(engineWarnings: Int) =
        IracingWindowsStatusData(
            isConnected = true,
            tickCount = 1,
            sessionState = IracingWindowsSessionState.RACING,
            isOnTrack = true,
            isInGarage = false,
            onPitRoad = false,
            sessionFlags = 0,
            engineWarnings = engineWarnings,
        )

    @Test
    fun `EngineWarnings から警告を作り、対象外のビットだけの変化は流さない`() =
        runTest {
            every { repository.statusStream() } returns
                flowOf(status(0x0001), status(0x0001 or 0x0020), status(0x0002 or 0x0004 or 0x0040), status(0x01B8))

            val result = ObserveIracingWindowsEngineWarningUseCase(repository)().toList()

            assertEquals(
                listOf(
                    setOf(IracingWindowsEngineWarningType.WATER_TEMPERATURE),
                    setOf(
                        IracingWindowsEngineWarningType.FUEL_PRESSURE,
                        IracingWindowsEngineWarningType.OIL_PRESSURE,
                        IracingWindowsEngineWarningType.OIL_TEMPERATURE,
                    ),
                    emptySet(),
                ),
                result.map { it.activeWarnings },
            )
            verify(exactly = 1) { repository.statusStream() }
            confirmVerified(repository)
        }
}
