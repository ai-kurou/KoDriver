package kurou.kodriver.feature.otherconsoleipdetail

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.gt7ps5.repository.Gt7Ps5UdpPortPreferencesRepository
import kurou.kodriver.domain.gt7ps5.usecase.ObserveGt7Ps5UdpPortUseCase
import kurou.kodriver.domain.gt7ps5.usecase.SaveGt7Ps5UdpPortUseCase
import kurou.kodriver.domain.serverconnection.model.DiscoveredConsole
import kurou.kodriver.domain.serverconnection.model.DiscoveredConsoleStatus
import kurou.kodriver.domain.serverconnection.repository.AccessLocalNetworkPermissionRepository
import kurou.kodriver.domain.serverconnection.repository.ConsoleAddressPreferencesRepository
import kurou.kodriver.domain.serverconnection.repository.Ps5ConsoleDiscoveryRepository
import kurou.kodriver.domain.serverconnection.usecase.CheckAccessLocalNetworkPermissionGrantedUseCase
import kurou.kodriver.domain.serverconnection.usecase.DiscoverPs5ConsolesUseCase
import kurou.kodriver.domain.serverconnection.usecase.ObserveConsoleAddressUseCase
import kurou.kodriver.domain.serverconnection.usecase.SaveConsoleAddressUseCase
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** PS5 の検索まわり（検索の開始・停止、選択ダイアログ、権限）の ViewModel テスト。 */
@OptIn(ExperimentalCoroutinesApi::class)
class OtherConsoleIpDetailDiscoveryViewModelTest {
    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var addressRepository: DiscoveryTestAddressRepository
    private var portRepository = DiscoveryTestPortRepository(initial = 33740)
    private val discoveryRepository = FakePs5ConsoleDiscoveryRepository()
    private val permissionRepository = FakeAccessLocalNetworkPermissionRepository()
    private lateinit var viewModel: OtherConsoleIpDetailViewModel

    private val ps5Ready = DiscoveredConsole("PS5-001", "192.168.1.20", DiscoveredConsoleStatus.Ready)
    private val ps5Standby = DiscoveredConsole("PS5-002", "192.168.1.21", DiscoveredConsoleStatus.Standby)

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        addressRepository = DiscoveryTestAddressRepository("192.168.1.1")
        viewModel = buildViewModel()
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun buildViewModel() =
        OtherConsoleIpDetailViewModel(
            observeConsoleAddress = ObserveConsoleAddressUseCase(addressRepository),
            saveConsoleAddress = SaveConsoleAddressUseCase(addressRepository),
            observeGt7Ps5UdpPort = ObserveGt7Ps5UdpPortUseCase(portRepository),
            saveGt7Ps5UdpPort = SaveGt7Ps5UdpPortUseCase(portRepository),
            discoverPs5Consoles = DiscoverPs5ConsolesUseCase(discoveryRepository),
            checkAccessLocalNetworkPermissionGranted =
                CheckAccessLocalNetworkPermissionGrantedUseCase(permissionRepository),
        )

    @Test
    fun `PS5が見つかると一覧と選択ダイアログを表示し、OKで選んだIPが入力欄に入る`() =
        runTest {
            discoveryRepository.result = flowOf(listOf(ps5Ready, ps5Standby))
            viewModel = buildViewModel()

            val found = viewModel.uiState.first()
            assertEquals(Ps5SearchState.Found, found.ps5SearchState)
            assertEquals(listOf(ps5Ready, ps5Standby), found.discoveredConsoles)
            assertTrue(found.isDiscoveryDialogVisible)
            assertEquals(ps5Ready, found.selectedDiscoveredConsole)

            viewModel.onDiscoveredConsoleSelected(ps5Standby)
            assertEquals(ps5Standby, viewModel.uiState.first().selectedDiscoveredConsole)
            viewModel.onDiscoveryDialogConfirm()

            val confirmed = viewModel.uiState.first()
            assertEquals("192.168.1.21", confirmed.inputAddress)
            assertFalse(confirmed.isDiscoveryDialogVisible)
        }

    @Test
    fun `選択せずにOKを押すと先頭のPS5のIPが入り、見つかっていなければ何もしない`() =
        runTest {
            viewModel.onDiscoveryDialogConfirm()
            assertEquals("192.168.1.1", viewModel.uiState.first().inputAddress)

            discoveryRepository.result = flowOf(listOf(ps5Ready, ps5Standby))
            viewModel = buildViewModel()
            viewModel.uiState.first()
            viewModel.onDiscoveryDialogConfirm()

            assertEquals("192.168.1.20", viewModel.uiState.first().inputAddress)
        }

    @Test
    fun `再検索の結果に無い機器を選んでいても、一覧にある機器が選択・確定される`() =
        runTest {
            discoveryRepository.result = flowOf(listOf(ps5Ready, ps5Standby))
            viewModel = buildViewModel()
            viewModel.uiState.first()
            viewModel.onDiscoveredConsoleSelected(ps5Standby)

            discoveryRepository.result = flowOf(listOf(ps5Ready))
            viewModel.onRetrySearch()

            val retried = viewModel.uiState.first { it.discoveredConsoles == listOf(ps5Ready) }
            assertEquals(ps5Ready, retried.selectedDiscoveredConsole)
            viewModel.onDiscoveryDialogConfirm()
            assertEquals("192.168.1.20", viewModel.uiState.first().inputAddress)
        }

    @Test
    fun `ダイアログを閉じても、選択ボタンで再表示できる`() =
        runTest {
            discoveryRepository.result = flowOf(listOf(ps5Ready))
            viewModel = buildViewModel()

            viewModel.onDiscoveryDialogDismiss()
            assertFalse(viewModel.uiState.first().isDiscoveryDialogVisible)

            viewModel.onShowDiscoveredConsoles()
            assertTrue(viewModel.uiState.first().isDiscoveryDialogVisible)
        }

    @Test
    fun `検索中はSearchingを表示し、検索が終わって見つからなければNotFoundになる`() =
        runTest {
            val searching = MutableSharedFlow<List<DiscoveredConsole>>()
            discoveryRepository.result = searching
            viewModel = buildViewModel()
            assertEquals(Ps5SearchState.Searching, viewModel.uiState.first().ps5SearchState)

            discoveryRepository.result = flowOf(emptyList())
            viewModel = buildViewModel()
            assertEquals(Ps5SearchState.NotFound, viewModel.uiState.first().ps5SearchState)
        }

    @Test
    fun `見つからなかったときのもう一度検索で、検索をやり直す`() =
        runTest {
            viewModel.uiState.first()
            assertEquals(1, discoveryRepository.discoverCount)

            viewModel.onRetrySearch()
            viewModel.uiState.first()

            assertEquals(2, discoveryRepository.discoverCount)
        }

    @Test
    fun `SimHub経由のポートでは検索せず、ゲーム機に直接接続するポートへ戻すと検索する`() =
        runTest {
            discoveryRepository.result = flowOf(listOf(ps5Ready))
            viewModel = buildViewModel()
            viewModel.uiState.first()
            viewModel.onDiscoveryDialogDismiss()

            viewModel.onPortSelected(33741)
            val simHub = viewModel.uiState.first()
            assertEquals(Ps5SearchState.Hidden, simHub.ps5SearchState)
            assertFalse(simHub.isDiscoveryDialogVisible)

            viewModel.onPortSelected(33740)
            val direct = viewModel.uiState.first()
            assertEquals(Ps5SearchState.Found, direct.ps5SearchState)
            // 検索をやり直し、閉じていたダイアログも再表示する
            assertTrue(direct.isDiscoveryDialogVisible)
            assertEquals(2, discoveryRepository.discoverCount)
        }

    @Test
    fun `保存済みポートが33741なら検索しない`() =
        runTest {
            portRepository = DiscoveryTestPortRepository(initial = 33741)
            viewModel = buildViewModel()

            assertEquals(Ps5SearchState.Hidden, viewModel.uiState.first().ps5SearchState)
            assertEquals(0, discoveryRepository.discoverCount)
        }

    @Test
    fun `ローカルネットワークの許可がない間は検索せず、許可されて戻ると検索を始める`() =
        runTest {
            permissionRepository.granted = false
            viewModel = buildViewModel()

            assertEquals(Ps5SearchState.PermissionRequired, viewModel.uiState.first().ps5SearchState)
            assertEquals(0, discoveryRepository.discoverCount)

            permissionRepository.granted = true
            viewModel.onResumed()

            assertEquals(Ps5SearchState.NotFound, viewModel.uiState.first().ps5SearchState)
            assertEquals(1, discoveryRepository.discoverCount)
        }
}

private class DiscoveryTestAddressRepository(
    initial: String?,
) : ConsoleAddressPreferencesRepository {
    private val flow = MutableStateFlow(initial)

    override fun consoleAddress(): Flow<String?> = flow

    override suspend fun saveConsoleAddress(address: String) {
        flow.update { address }
    }
}

private class DiscoveryTestPortRepository(
    initial: Int,
) : Gt7Ps5UdpPortPreferencesRepository {
    private val flow = MutableStateFlow(initial)

    override fun port(): Flow<Int> = flow

    override suspend fun savePort(port: Int) {
        flow.update { port }
    }
}

private class FakePs5ConsoleDiscoveryRepository(
    var result: Flow<List<DiscoveredConsole>> = flowOf(emptyList()),
) : Ps5ConsoleDiscoveryRepository {
    var discoverCount = 0

    override fun discover(): Flow<List<DiscoveredConsole>> {
        discoverCount++
        return result
    }
}

private class FakeAccessLocalNetworkPermissionRepository(
    var granted: Boolean = true,
) : AccessLocalNetworkPermissionRepository {
    override fun isGranted(): Boolean = granted
}
