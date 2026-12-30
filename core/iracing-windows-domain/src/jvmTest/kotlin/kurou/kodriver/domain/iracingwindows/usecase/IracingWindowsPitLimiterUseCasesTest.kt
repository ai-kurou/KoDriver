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
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsPitLimiterPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsStatusRepository
import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsPitLimiterUseCasesTest {
    private val preferences: IracingWindowsPitLimiterPreferencesRepository = mockk()
    private val statusRepository: IracingWindowsStatusRepository = mockk()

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
    fun `状態から判定に使う値を取り出し リミッターのビットを判定する`() =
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
                    speedMetersPerSecond = 20f,
                )
            every { statusRepository.statusStream() } returns flowOf(status, status.copy(engineWarnings = 0x0001))

            val result = ObserveIracingWindowsPitLimiterUseCase(statusRepository)().toList()

            val expected = IracingWindowsPitLimiterData(true, true, true, 20f)
            assertEquals(listOf(expected, expected.copy(isLimiterActive = false)), result)
            verify(exactly = 1) { statusRepository.statusStream() }
            confirmVerified(statusRepository)
        }
}
