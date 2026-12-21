package kurou.kodriver.feature.otherserveripdetail

import io.mockk.clearMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.captureError
import kurou.kodriver.domain.serverconnection.model.DiscoveredServer
import kurou.kodriver.domain.serverconnection.repository.ServerConnectivityRepository
import kurou.kodriver.domain.serverconnection.repository.ServerIpPreferencesRepository
import kurou.kodriver.domain.serverconnection.repository.WindowsServerDiscoveryRepository
import kurou.kodriver.domain.serverconnection.usecase.CheckAccessLocalNetworkPermissionGrantedUseCase
import kurou.kodriver.domain.serverconnection.usecase.CheckServerConnectivityUseCase
import kurou.kodriver.domain.serverconnection.usecase.DiscoverWindowsServersUseCase
import kurou.kodriver.domain.serverconnection.usecase.ObserveServerIpUseCase
import kurou.kodriver.domain.serverconnection.usecase.SaveServerIpUseCase
import java.io.IOException
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class OtherServerIpDetailViewModelTest {
    private val testDispatcher = UnconfinedTestDispatcher()

    private val repository: ServerIpPreferencesRepository = mockk()

    private val ipFlow = MutableStateFlow<String?>("192.168.1.1")

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(
        reachable: Boolean = true,
        discoveredServers: List<DiscoveredServer> = emptyList(),
    ) = OtherServerIpDetailViewModel(
        observeServerIp = ObserveServerIpUseCase(repository),
        validateServerIpAddress = ValidateServerIpAddressUseCase(),
        saveServerIpWithConnectivityCheck =
            SaveServerIpWithConnectivityCheckUseCase(
                validateServerIpAddress = ValidateServerIpAddressUseCase(),
                checkServerConnectivity = CheckServerConnectivityUseCase(ServerConnectivityRepository { reachable }),
                saveServerIp = SaveServerIpUseCase(repository),
            ),
        discoverWindowsServers =
            DiscoverWindowsServersUseCase(
                WindowsServerDiscoveryRepository { flowOf(discoveredServers) },
            ),
        checkAccessLocalNetworkPermissionGranted =
            CheckAccessLocalNetworkPermissionGrantedUseCase(FakeAccessLocalNetworkPermissionRepository()),
    )

    @Test
    fun `保存済みのIPアドレスをUiStateで返す`() =
        runTest {
            every { repository.serverIp() } returns ipFlow
            val viewModel = createViewModel()

            val expected = OtherServerIpDetailUiState(inputIp = "192.168.1.1", isInputValid = true)
            assertEquals(expected, viewModel.uiState.first())
            verify(exactly = 1) { repository.serverIp() }
            confirmVerified(repository)
        }

    @Test
    fun `IPアドレスを入力するとUiStateが更新される`() =
        runTest {
            val cases =
                listOf(
                    IpInputCase(label = "通常の入力", input = "10.0.0.1", expectedIp = "10.0.0.1"),
                    IpInputCase(label = "区切りのカンマ", input = "10,0,0.1", expectedIp = "10.0.0.1"),
                )
            cases.forEach { case ->
                clearMocks(repository)
                every { repository.serverIp() } returns ipFlow
                val viewModel = createViewModel()

                viewModel.onIpChanged(case.input)

                assertEquals(
                    OtherServerIpDetailUiState(inputIp = case.expectedIp, isInputValid = true),
                    viewModel.uiState.first(),
                    "${case.label}（入力: ${case.input}）",
                )
                verify(exactly = 1) { repository.serverIp() }
                confirmVerified(repository)
            }
        }

    private data class IpInputCase(
        val label: String,
        val input: String,
        val expectedIp: String,
    )

    @Test
    fun `不正なIPアドレスを入力するとisInputValidがfalseになる`() =
        runTest {
            val invalidInputs = listOf("invalid", "256.0.0.1")
            invalidInputs.forEach { input ->
                clearMocks(repository)
                every { repository.serverIp() } returns ipFlow
                val viewModel = createViewModel()

                viewModel.onIpChanged(input)

                assertFalse(viewModel.uiState.first().isInputValid, "入力 $input は不正と判定されるべき")
                verify(exactly = 1) { repository.serverIp() }
                confirmVerified(repository)
            }
        }

    @Test
    fun `サーバーに到達可能な場合は保存されisSavedがtrueになる`() =
        runTest {
            every { repository.serverIp() } returns ipFlow
            coEvery { repository.saveServerIp("10.0.0.2") } answers { ipFlow.update { "10.0.0.2" } }
            val viewModel = createViewModel(reachable = true)

            viewModel.onIpChanged("10.0.0.2")
            viewModel.onSave()

            assertEquals("10.0.0.2", ipFlow.first())
            assertTrue(viewModel.uiState.first().isSaved)
            verify(exactly = 1) { repository.serverIp() }
            coVerify(exactly = 1) { repository.saveServerIp("10.0.0.2") }
            confirmVerified(repository)
        }

    @Test
    fun `不正なIPアドレスは保存されない`() =
        runTest {
            every { repository.serverIp() } returns ipFlow
            val viewModel = createViewModel(reachable = true)

            viewModel.onIpChanged("bad")
            viewModel.onSave()

            assertEquals("192.168.1.1", ipFlow.first())
            verify(exactly = 1) { repository.serverIp() }
            confirmVerified(repository)
        }

    @Test
    fun `サーバーに到達不可能な場合は警告が表示されisSavedはfalseのまま`() =
        runTest {
            every { repository.serverIp() } returns ipFlow
            val viewModel = createViewModel(reachable = false)

            viewModel.onIpChanged("10.0.0.1")
            viewModel.onSave()

            assertTrue(viewModel.uiState.first().connectivityWarning)
            assertFalse(viewModel.uiState.first().isSaved)
            verify(exactly = 1) { repository.serverIp() }
            confirmVerified(repository)
        }

    @Test
    fun `到達不可能でもonSaveAnywayで保存できる`() =
        runTest {
            every { repository.serverIp() } returns ipFlow
            coEvery { repository.saveServerIp("10.0.0.1") } answers { ipFlow.update { "10.0.0.1" } }
            val viewModel = createViewModel(reachable = false)

            viewModel.onIpChanged("10.0.0.1")
            viewModel.onSave()
            viewModel.onSaveAnyway()

            assertEquals("10.0.0.1", ipFlow.first())
            assertTrue(viewModel.uiState.first().isSaved)
            verify(exactly = 1) { repository.serverIp() }
            coVerify(exactly = 1) { repository.saveServerIp("10.0.0.1") }
            confirmVerified(repository)
        }

    @Test
    fun `検出済みサーバーがあっても保存済みになったら検出ダイアログを表示しない`() =
        runTest {
            every { repository.serverIp() } returns ipFlow
            coEvery { repository.saveServerIp("10.0.0.1") } answers { ipFlow.update { "10.0.0.1" } }
            val viewModel =
                createViewModel(
                    reachable = false,
                    discoveredServers =
                        listOf(
                            DiscoveredServer(hostName = "DESKTOP-ABC123", ipAddress = "192.168.1.10"),
                        ),
                )

            viewModel.onIpChanged("10.0.0.1")
            viewModel.onSave()
            viewModel.onSaveAnyway()

            val state = viewModel.uiState.first()
            assertTrue(state.isSaved)
            assertFalse(state.isDiscoveryDialogVisible)
            verify(exactly = 1) { repository.serverIp() }
            coVerify(exactly = 1) { repository.saveServerIp("10.0.0.1") }
            confirmVerified(repository)
        }

    @Test
    fun `onDismissで入力内容と警告がリセットされる`() =
        runTest {
            every { repository.serverIp() } returns ipFlow
            val viewModel = createViewModel(reachable = false)

            viewModel.onIpChanged("10.0.0.99")
            viewModel.onSave()
            viewModel.onDismiss()

            val state = viewModel.uiState.first()
            assertEquals("192.168.1.1", state.inputIp)
            assertFalse(state.connectivityWarning)
            assertFalse(state.isSaved)
            verify(exactly = 1) { repository.serverIp() }
            confirmVerified(repository)
        }

    @Test
    fun `保存済みIPがない場合は空文字を返す`() =
        runTest {
            every { repository.serverIp() } returns MutableStateFlow(null)
            val viewModel = createViewModel()

            assertEquals(OtherServerIpDetailUiState(inputIp = "", isInputValid = true), viewModel.uiState.first())
            verify(exactly = 1) { repository.serverIp() }
            confirmVerified(repository)
        }

    @Test
    fun `境界値の255は有効と判定される`() =
        runTest {
            every { repository.serverIp() } returns ipFlow
            val viewModel = createViewModel()

            viewModel.onIpChanged("255.255.255.255")

            assertTrue(viewModel.uiState.first().isInputValid)
            verify(exactly = 1) { repository.serverIp() }
            confirmVerified(repository)
        }

    @Test
    fun `保存に失敗するとsaveFailedがtrueになる`() =
        runTest {
            every { repository.serverIp() } returns ipFlow
            coEvery { repository.saveServerIp("10.0.0.1") } throws IOException("保存失敗")
            val viewModel = createViewModel(reachable = true)

            viewModel.onIpChanged("10.0.0.1")
            viewModel.onSave()

            assertTrue(viewModel.uiState.first().saveFailed)
            verify(exactly = 1) { repository.serverIp() }
            coVerify(exactly = 1) { repository.saveServerIp("10.0.0.1") }
            confirmVerified(repository)
        }

    @Test
    fun `保存失敗後にIPを編集すると失敗状態が解除される`() =
        runTest {
            every { repository.serverIp() } returns ipFlow
            coEvery { repository.saveServerIp("10.0.0.1") } throws IOException("保存失敗")
            val viewModel = createViewModel(reachable = true)

            viewModel.onIpChanged("10.0.0.1")
            viewModel.onSave()
            viewModel.onIpChanged("10.0.0.2")

            assertEquals(ServerIpSaveStatus.Idle, viewModel.uiState.first().saveStatus)
            verify(exactly = 1) { repository.serverIp() }
            coVerify(exactly = 1) { repository.saveServerIp("10.0.0.1") }
            confirmVerified(repository)
        }

    @Test
    fun `保存失敗後に再度保存が成功するとsaveFailedがfalseにリセットされる`() =
        runTest {
            every { repository.serverIp() } returns ipFlow
            coEvery { repository.saveServerIp("10.0.0.1") } throws IOException("保存失敗") andThenAnswer {
                ipFlow.update { "10.0.0.1" }
            }
            val viewModel = createViewModel(reachable = true)

            viewModel.onIpChanged("10.0.0.1")
            viewModel.onSave()
            viewModel.onSave()

            assertFalse(viewModel.uiState.first().saveFailed)
            verify(exactly = 1) { repository.serverIp() }
            coVerify(exactly = 2) { repository.saveServerIp("10.0.0.1") }
            confirmVerified(repository)
        }

    @Test
    fun `接続確認が例外で失敗しても記録して確認中を解除する`() =
        runTest {
            val error = IOException("fail")
            val errorCapture = Class.forName("kurou.kodriver.domain.ErrorCaptureKt").kotlin
            mockkStatic(errorCapture)
            every { captureError(error) } returns Unit
            every { repository.serverIp() } returns ipFlow
            try {
                val viewModel =
                    OtherServerIpDetailViewModel(
                        observeServerIp = ObserveServerIpUseCase(repository),
                        validateServerIpAddress = ValidateServerIpAddressUseCase(),
                        saveServerIpWithConnectivityCheck =
                            SaveServerIpWithConnectivityCheckUseCase(
                                validateServerIpAddress = ValidateServerIpAddressUseCase(),
                                checkServerConnectivity =
                                    CheckServerConnectivityUseCase(
                                        ServerConnectivityRepository { throw error },
                                    ),
                                saveServerIp = SaveServerIpUseCase(repository),
                            ),
                        discoverWindowsServers =
                            DiscoverWindowsServersUseCase(
                                WindowsServerDiscoveryRepository { flowOf(emptyList()) },
                            ),
                        checkAccessLocalNetworkPermissionGranted =
                            CheckAccessLocalNetworkPermissionGrantedUseCase(
                                FakeAccessLocalNetworkPermissionRepository(),
                            ),
                    )
                viewModel.uiState.launchIn(backgroundScope)
                runCurrent()

                viewModel.onSave()
                runCurrent()

                assertFalse(viewModel.uiState.value.isCheckingConnectivity)
                verify(exactly = 1) { captureError(error) }
                confirmVerified(errorCapture)
            } finally {
                unmockkStatic(errorCapture)
            }
            verify(exactly = 1) { repository.serverIp() }
            confirmVerified(repository)
        }
}
