package kurou.kodriver.feature.otherlist

import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.gt7ps5.repository.Gt7Ps5UdpPortPreferencesRepository
import kurou.kodriver.domain.gt7ps5.usecase.ObserveGt7Ps5UdpPortUseCase
import kurou.kodriver.domain.repository.SharedMemoryPollingIntervalPreferencesRepository
import kurou.kodriver.domain.serverconnection.repository.ConsoleAddressPreferencesRepository
import kurou.kodriver.domain.serverconnection.repository.ServerIpPreferencesRepository
import kurou.kodriver.domain.serverconnection.usecase.ObserveConsoleAddressUseCase
import kurou.kodriver.domain.serverconnection.usecase.ObserveServerIpUseCase
import kurou.kodriver.domain.usecase.ObserveSharedMemoryPollingIntervalUseCase
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class OtherListConnectionFlowTest {
    private val serverIpRepository: ServerIpPreferencesRepository = mockk()
    private val consoleAddressRepository: ConsoleAddressPreferencesRepository = mockk()
    private val consolePortRepository: Gt7Ps5UdpPortPreferencesRepository = mockk()
    private val pollingIntervalRepository: SharedMemoryPollingIntervalPreferencesRepository = mockk()

    @Test
    fun `初期状態と4つの接続情報の更新を反映する`() =
        runTest {
            val serverIp = MutableStateFlow<String?>(null)
            val consoleAddress = MutableStateFlow<String?>(null)
            val consolePort = MutableStateFlow(33740)
            every { serverIpRepository.serverIp() } returns serverIp
            every { consoleAddressRepository.consoleAddress() } returns consoleAddress
            every { consolePortRepository.port() } returns consolePort
            val pollingInterval = MutableStateFlow(100L)
            every { pollingIntervalRepository.intervalMs() } returns pollingInterval
            val flow = createFlow()

            assertEquals(OtherListConnectionUiState(), flow.uiState.first())
            val updatedState =
                async(UnconfinedTestDispatcher(testScheduler)) {
                    flow.uiState.first { it == OtherListConnectionUiState("192.168.1.2", "192.168.1.3", 33741, 50L) }
                }
            serverIp.update { "192.168.1.2" }
            consoleAddress.update { "192.168.1.3" }
            consolePort.update { 33741 }
            pollingInterval.update { 50L }

            assertEquals(OtherListConnectionUiState("192.168.1.2", "192.168.1.3", 33741, 50L), updatedState.await())
            verify(exactly = 1) { serverIpRepository.serverIp() }
            verify(exactly = 1) { consoleAddressRepository.consoleAddress() }
            verify(exactly = 1) { consolePortRepository.port() }
            verify(exactly = 1) { pollingIntervalRepository.intervalMs() }
            confirmVerified(
                serverIpRepository,
                consoleAddressRepository,
                consolePortRepository,
                pollingIntervalRepository,
            )
        }

    @Test
    fun `省略したUseCaseは呼び出さず初期値を返す`() =
        runTest {
            every { consoleAddressRepository.consoleAddress() } returns MutableStateFlow("192.168.1.3")
            every { consolePortRepository.port() } returns MutableStateFlow(33741)
            val flow =
                OtherListConnectionFlow(
                    observeServerIp = null,
                    observeConsoleAddress = ObserveConsoleAddressUseCase(consoleAddressRepository),
                    observeGt7Ps5UdpPort = ObserveGt7Ps5UdpPortUseCase(consolePortRepository),
                    observeSharedMemoryPollingInterval = null,
                )

            assertEquals(OtherListConnectionUiState(null, "192.168.1.3", 33741), flow.uiState.first())
            verify(exactly = 0) { serverIpRepository.serverIp() }
            verify(exactly = 1) { consoleAddressRepository.consoleAddress() }
            verify(exactly = 1) { consolePortRepository.port() }
            verify(exactly = 0) { pollingIntervalRepository.intervalMs() }
            confirmVerified(
                serverIpRepository,
                consoleAddressRepository,
                consolePortRepository,
                pollingIntervalRepository,
            )
        }

    private fun createFlow() =
        OtherListConnectionFlow(
            observeServerIp = ObserveServerIpUseCase(serverIpRepository),
            observeConsoleAddress = ObserveConsoleAddressUseCase(consoleAddressRepository),
            observeGt7Ps5UdpPort = ObserveGt7Ps5UdpPortUseCase(consolePortRepository),
            observeSharedMemoryPollingInterval =
                ObserveSharedMemoryPollingIntervalUseCase(pollingIntervalRepository),
        )
}
