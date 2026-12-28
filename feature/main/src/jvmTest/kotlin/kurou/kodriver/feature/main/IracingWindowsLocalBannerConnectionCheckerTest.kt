package kurou.kodriver.feature.main

import io.mockk.clearMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsStatusRepository
import kurou.kodriver.domain.iracingwindows.usecase.CheckIracingWindowsConnectionUseCase
import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsLocalBannerConnectionCheckerTest {
    private val repository: IracingWindowsStatusRepository = mockk()

    @Test
    fun `接続確認の成否に応じてCONNECTEDかDISCONNECTEDを返す`() =
        runTest {
            listOf(
                true to ConnectionBannerVmStatus.CONNECTED,
                false to ConnectionBannerVmStatus.DISCONNECTED,
            ).forEach { (connected, expected) ->
                clearMocks(repository)
                coEvery { repository.isConnected() } returns connected
                val checker =
                    IracingWindowsLocalBannerConnectionChecker(CheckIracingWindowsConnectionUseCase(repository))

                val status = checker.statusFlow().first()

                assertEquals(expected, status, "接続=$connected")
                coVerify(exactly = 1) { repository.isConnected() }
                confirmVerified(repository)
            }
        }

    @Test
    fun `接続確認で例外が発生してもDISCONNECTEDとして監視を継続する`() =
        runTest {
            coEvery { repository.isConnected() } throws RuntimeException("connection check failed") andThen true
            val checker = IracingWindowsLocalBannerConnectionChecker(CheckIracingWindowsConnectionUseCase(repository))

            val statuses = checker.statusFlow().take(2).toList()

            assertEquals(ConnectionBannerVmStatus.DISCONNECTED, statuses[0])
            assertEquals(ConnectionBannerVmStatus.CONNECTED, statuses[1])
            coVerify(exactly = 2) { repository.isConnected() }
            confirmVerified(repository)
        }
}
