package kurou.kodriver.feature.main

import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.gt7ps5.model.Gt7Ps5TelemetryData
import kurou.kodriver.domain.gt7ps5.repository.Gt7Ps5Repository
import kurou.kodriver.domain.gt7ps5.usecase.CheckGt7Ps5ConnectionUseCase
import kurou.kodriver.domain.model.CONNECTION_CHECK_INTERVAL_MS_DEFAULT
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.repository.SimulatorPreferencesRepository
import kurou.kodriver.domain.serverconnection.repository.ConsoleAddressPreferencesRepository
import kurou.kodriver.domain.serverconnection.usecase.ObserveConsoleAddressUseCase
import kurou.kodriver.domain.usecase.ObserveSelectedSimulatorUseCase
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class ConnectionBannerViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `購読前は既定状態を保持し購読終了後は状態更新を停止する`() =
        runTest {
            val fakes = BannerFakes(connected = setOf(Simulator.LmuWindows))
            val viewModel = createViewModel(fakes)
            dispatcher.scheduler.runCurrent()
            assertEquals(ConnectionBannerVmUiState(), viewModel.uiState.first())
            val collectionJob = launch(start = CoroutineStart.UNDISPATCHED) { viewModel.uiState.collect() }
            dispatcher.scheduler.runCurrent()
            assertEquals(ConnectionBannerVmStatus.CONNECTED, viewModel.uiState.first().connectionStatus)

            collectionJob.cancelAndJoin()
            dispatcher.scheduler.runCurrent()
            fakes.lmu.isConnected = false
            dispatcher.scheduler.advanceTimeBy(CONNECTION_CHECK_INTERVAL_MS_DEFAULT)
            dispatcher.scheduler.runCurrent()
            assertEquals(ConnectionBannerVmStatus.CONNECTED, viewModel.uiState.first().connectionStatus)
            dispatcher.scheduler.runCurrent()
        }

    @Test
    fun `選択中シミュレーターの接続確認結果を反映する`() =
        runTest {
            listOf(Simulator.LmuWindows, Simulator.Gt7Ps5, Simulator.AceWindows).forEach { simulator ->
                val fakes = BannerFakes(connected = setOf(simulator))
                val viewModel = createViewModel(fakes, FakeSimulatorPreferencesRepository(simulator))
                val collectionJob = launch(start = CoroutineStart.UNDISPATCHED) { viewModel.uiState.collect() }

                dispatcher.scheduler.runCurrent()

                assertEquals(
                    ConnectionBannerVmStatus.CONNECTED,
                    viewModel.uiState.first().connectionStatus,
                    "$simulator",
                )
                collectionJob.cancelAndJoin()
            }
        }

    @Test
    fun `別のシミュレーターへ切り替えると切り替え先の接続確認を開始する`() =
        runTest {
            listOf(
                Simulator.Gt7Ps5 to Simulator.LmuWindows,
                Simulator.LmuWindows to Simulator.Gt7Ps5,
                Simulator.LmuWindows to Simulator.AceWindows,
            ).forEach { (from, to) ->
                val simulatorRepository = FakeSimulatorPreferencesRepository(initial = from)
                val viewModel = createViewModel(BannerFakes(connected = setOf(to)), simulatorRepository)
                val collectionJob = launch(start = CoroutineStart.UNDISPATCHED) { viewModel.uiState.collect() }
                dispatcher.scheduler.runCurrent()

                simulatorRepository.saveSelectedSimulator(to)
                dispatcher.scheduler.runCurrent()

                assertEquals(
                    ConnectionBannerVmStatus.CONNECTED,
                    viewModel.uiState.first().connectionStatus,
                    "$from -> $to",
                )
                collectionJob.cancelAndJoin()
            }
        }

    @Test
    fun `接続確認で例外が発生しても未接続として監視を継続する`() =
        runTest {
            listOf(Simulator.LmuWindows, Simulator.Gt7Ps5, Simulator.AceWindows).forEach { simulator ->
                val fakes = BannerFakes(connected = emptySet(), failFirstCheck = true)
                val viewModel = createViewModel(fakes, FakeSimulatorPreferencesRepository(simulator))
                val collectionJob = launch(start = CoroutineStart.UNDISPATCHED) { viewModel.uiState.collect() }
                dispatcher.scheduler.runCurrent()
                assertEquals(
                    ConnectionBannerVmStatus.DISCONNECTED,
                    viewModel.uiState.first().connectionStatus,
                    "$simulator",
                )

                fakes.setConnected(simulator)
                dispatcher.scheduler.advanceTimeBy(CONNECTION_CHECK_INTERVAL_MS_DEFAULT)
                dispatcher.scheduler.runCurrent()

                assertEquals(
                    ConnectionBannerVmStatus.CONNECTED,
                    viewModel.uiState.first().connectionStatus,
                    "$simulator",
                )
                collectionJob.cancelAndJoin()
            }
        }

    @Test
    fun `GT7選択時にコンソールIP未設定であればIP_NOT_CONFIGUREDを返す`() =
        runTest {
            val simulatorRepository = FakeSimulatorPreferencesRepository(initial = Simulator.Gt7Ps5)
            val viewModel =
                createViewModel(
                    simulatorRepository = simulatorRepository,
                    consoleAddressRepository = FakeConsoleAddressPreferencesRepository(initial = null),
                )
            val collectionJob = launch(start = CoroutineStart.UNDISPATCHED) { viewModel.uiState.collect() }
            dispatcher.scheduler.runCurrent()

            assertEquals(ConnectionBannerVmStatus.IP_NOT_CONFIGURED, viewModel.uiState.first().connectionStatus)
            collectionJob.cancelAndJoin()
        }

    @Test
    fun `ACEから別シミュレーターへ切り替えるとGT7の接続確認を開始する`() =
        runTest {
            val simulatorRepository = FakeSimulatorPreferencesRepository(initial = Simulator.AceWindows)
            val viewModel =
                createViewModel(
                    BannerFakes(connected = setOf(Simulator.AceWindows)),
                    simulatorRepository = simulatorRepository,
                    consoleAddressRepository = FakeConsoleAddressPreferencesRepository(initial = null),
                )
            val collectionJob = launch(start = CoroutineStart.UNDISPATCHED) { viewModel.uiState.collect() }
            dispatcher.scheduler.runCurrent()
            assertEquals(ConnectionBannerVmStatus.CONNECTED, viewModel.uiState.first().connectionStatus)

            simulatorRepository.saveSelectedSimulator(Simulator.Gt7Ps5)
            dispatcher.scheduler.runCurrent()

            assertEquals(ConnectionBannerVmStatus.IP_NOT_CONFIGURED, viewModel.uiState.first().connectionStatus)
            collectionJob.cancelAndJoin()
        }

    @Test
    fun `GT7選択時にコンソールIPが設定されると接続確認を開始する`() =
        runTest {
            val simulatorRepository = FakeSimulatorPreferencesRepository(initial = Simulator.Gt7Ps5)
            val consoleAddressRepository = FakeConsoleAddressPreferencesRepository(initial = null)
            val viewModel =
                createViewModel(
                    BannerFakes(connected = setOf(Simulator.Gt7Ps5)),
                    simulatorRepository = simulatorRepository,
                    consoleAddressRepository = consoleAddressRepository,
                )
            val collectionJob = launch(start = CoroutineStart.UNDISPATCHED) { viewModel.uiState.collect() }
            dispatcher.scheduler.runCurrent()
            assertEquals(ConnectionBannerVmStatus.IP_NOT_CONFIGURED, viewModel.uiState.first().connectionStatus)

            consoleAddressRepository.save("192.168.1.100")
            dispatcher.scheduler.runCurrent()

            assertEquals(ConnectionBannerVmStatus.CONNECTED, viewModel.uiState.first().connectionStatus)
            collectionJob.cancelAndJoin()
        }

    private fun createViewModel(
        fakes: BannerFakes = BannerFakes(),
        simulatorRepository: SimulatorPreferencesRepository = FakeSimulatorPreferencesRepository(),
        consoleAddressRepository: ConsoleAddressPreferencesRepository =
            FakeConsoleAddressPreferencesRepository(initial = "192.168.1.1"),
    ) = ConnectionBannerViewModel(
        checkLmuConnection = fakes.lmu,
        checkAceConnection = fakes.ace,
        checkAcrConnection = fakes.acr,
        checkIracingConnection = fakes.iracing,
        checkGt7Ps5Connection = CheckGt7Ps5ConnectionUseCase(fakes.gt7),
        observeConsoleAddress = ObserveConsoleAddressUseCase(consoleAddressRepository),
        observeSelectedSimulator = ObserveSelectedSimulatorUseCase(simulatorRepository),
    )
}

private class BannerFakes(
    connected: Set<Simulator> = emptySet(),
    failFirstCheck: Boolean = false,
) {
    private val failures = if (failFirstCheck) 1 else 0
    val lmu = FakeLmuBannerConnectionChecker(Simulator.LmuWindows in connected, failures)
    val ace = FakeAceBannerConnectionChecker(Simulator.AceWindows in connected, failures)
    val acr = FakeAcrBannerConnectionChecker(Simulator.AcrWindows in connected, failures)
    val iracing = FakeIracingBannerConnectionChecker(Simulator.IracingWindows in connected, failures)
    val gt7 = FakeGt7Ps5Repository(Simulator.Gt7Ps5 in connected, failures)

    fun setConnected(simulator: Simulator) {
        when (simulator) {
            Simulator.LmuWindows -> lmu.isConnected = true
            Simulator.AceWindows -> ace.isConnected = true
            Simulator.Gt7Ps5 -> gt7.isConnected = true
            Simulator.AcrWindows -> acr.isConnected = true
            Simulator.IracingWindows -> iracing.isConnected = true
        }
    }
}

private class FakeLmuBannerConnectionChecker(
    var isConnected: Boolean,
    var throwCount: Int = 0,
) : LmuWindowsBannerConnectionChecker {
    override fun statusFlow() =
        flow {
            while (true) {
                val status =
                    if (throwCount > 0) {
                        throwCount--
                        ConnectionBannerVmStatus.DISCONNECTED
                    } else if (isConnected) {
                        ConnectionBannerVmStatus.CONNECTED
                    } else {
                        ConnectionBannerVmStatus.DISCONNECTED
                    }
                emit(status)
                delay(CONNECTION_CHECK_INTERVAL_MS_DEFAULT)
            }
        }
}

private class FakeAceBannerConnectionChecker(
    var isConnected: Boolean,
    var throwCount: Int = 0,
) : AceWindowsBannerConnectionChecker {
    override fun statusFlow() =
        flow {
            while (true) {
                val status =
                    if (throwCount > 0) {
                        throwCount--
                        ConnectionBannerVmStatus.DISCONNECTED
                    } else if (isConnected) {
                        ConnectionBannerVmStatus.CONNECTED
                    } else {
                        ConnectionBannerVmStatus.DISCONNECTED
                    }
                emit(status)
                delay(CONNECTION_CHECK_INTERVAL_MS_DEFAULT)
            }
        }
}

private class FakeAcrBannerConnectionChecker(
    var isConnected: Boolean,
    var throwCount: Int = 0,
) : AcrWindowsBannerConnectionChecker {
    override fun statusFlow() =
        flow {
            while (true) {
                val status =
                    if (throwCount > 0) {
                        throwCount--
                        ConnectionBannerVmStatus.DISCONNECTED
                    } else if (isConnected) {
                        ConnectionBannerVmStatus.CONNECTED
                    } else {
                        ConnectionBannerVmStatus.DISCONNECTED
                    }
                emit(status)
                delay(CONNECTION_CHECK_INTERVAL_MS_DEFAULT)
            }
        }
}

private class FakeIracingBannerConnectionChecker(
    var isConnected: Boolean,
    var throwCount: Int = 0,
) : IracingWindowsBannerConnectionChecker {
    override fun statusFlow() =
        flow {
            while (true) {
                val status =
                    if (throwCount > 0) {
                        throwCount--
                        ConnectionBannerVmStatus.DISCONNECTED
                    } else if (isConnected) {
                        ConnectionBannerVmStatus.CONNECTED
                    } else {
                        ConnectionBannerVmStatus.DISCONNECTED
                    }
                emit(status)
                delay(CONNECTION_CHECK_INTERVAL_MS_DEFAULT)
            }
        }
}

private class FakeConsoleAddressPreferencesRepository(
    initial: String?,
) : ConsoleAddressPreferencesRepository {
    private val flow = MutableStateFlow(initial)

    override fun consoleAddress(): Flow<String?> = flow

    override suspend fun saveConsoleAddress(address: String) {
        flow.update { address }
    }

    fun save(address: String?) {
        flow.update { address }
    }
}

private class FakeGt7Ps5Repository(
    var isConnected: Boolean,
    var failureCount: Int = 0,
) : Gt7Ps5Repository {
    override fun telemetryStream(): Flow<Gt7Ps5TelemetryData> = emptyFlow()

    override suspend fun isConnected(): Boolean {
        if (failureCount > 0) {
            failureCount--
            error("connection check failed")
        }
        return isConnected
    }
}

private class FakeSimulatorPreferencesRepository(
    initial: Simulator = Simulator.LmuWindows,
) : SimulatorPreferencesRepository {
    val flow = MutableStateFlow(initial)

    override fun selectedSimulator(): Flow<Simulator> = flow

    override suspend fun saveSelectedSimulator(simulator: Simulator) {
        flow.update { simulator }
    }
}
