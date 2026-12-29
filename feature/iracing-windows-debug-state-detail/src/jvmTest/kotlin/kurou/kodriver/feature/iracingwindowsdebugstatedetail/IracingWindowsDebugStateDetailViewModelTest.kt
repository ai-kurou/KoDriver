package kurou.kodriver.feature.iracingwindowsdebugstatedetail

import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.debug.model.DebugReadoutRequest
import kurou.kodriver.domain.debug.repository.DebugReadoutRequestRepository
import kurou.kodriver.domain.debug.usecase.DebugStateCardOrderUseCases
import kurou.kodriver.domain.debug.usecase.ObserveDebugStateCardOrderUseCase
import kurou.kodriver.domain.debug.usecase.RequestDebugReadoutUseCase
import kurou.kodriver.domain.debug.usecase.ResolveDebugStateCardOrderUseCase
import kurou.kodriver.domain.debug.usecase.SaveDebugStateCardOrderUseCase
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsCarLeftRight
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsEngineWarningData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagType
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsRemainingFuelLapsReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsStatusUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsTelemetryUseCase
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class IracingWindowsDebugStateDetailViewModelTest {
    private val statusRepository = FakeIracingWindowsStatusRepository()
    private val telemetryRepository = FakeIracingWindowsTelemetryRepository()
    private val cardOrderRepository = FakeCardOrderRepository()
    private val debugReadoutRepository: DebugReadoutRequestRepository = mockk()
    private var nowMs = 0L

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `状態とテレメトリを受信したら対応するカードを有効にして値を反映する`() =
        runTest {
            val viewModel = createViewModel()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }
            assertEquals(IracingWindowsDebugStateDetailUiState(), viewModel.uiState.value)

            val status = status()
            statusRepository.status.emit(status)
            assertEquals(status, viewModel.uiState.value.status)
            assertEquals(IracingWindowsFlagData(emptySet()), viewModel.uiState.value.flag)
            assertEquals(IracingWindowsEngineWarningData(emptySet()), viewModel.uiState.value.engineWarning)
            assertEquals(
                setOf(
                    IracingWindowsDebugStateCardKey.SIMULATOR,
                    IracingWindowsDebugStateCardKey.CONNECTION_SESSION,
                    IracingWindowsDebugStateCardKey.FLAG,
                    IracingWindowsDebugStateCardKey.TRACK_STATE,
                    IracingWindowsDebugStateCardKey.CAR_LEFT_RIGHT,
                    IracingWindowsDebugStateCardKey.ENGINE_WARNING,
                    IracingWindowsDebugStateCardKey.INCIDENT,
                ),
                viewModel.uiState.value.enabledCardKeys,
            )

            statusRepository.status.emit(status(sessionFlags = 0x0004 or 0x0100))
            assertEquals(
                IracingWindowsFlagData(setOf(IracingWindowsFlagType.GREEN, IracingWindowsFlagType.YELLOW_WAVING)),
                viewModel.uiState.value.flag,
            )

            val telemetry = telemetry()
            telemetryRepository.telemetry.emit(telemetry)
            assertEquals(telemetry, viewModel.uiState.value.telemetry)
            assertEquals(IracingWindowsDebugStateCardKey.entries.toSet(), viewModel.uiState.value.enabledCardKeys)
        }

    @Test
    fun `一定時間受信が途絶えたら状態とテレメトリを未取得へ戻し再受信で復帰する`() =
        runTest {
            val viewModel = createViewModel()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }
            statusRepository.status.emit(status())
            telemetryRepository.telemetry.emit(telemetry())

            testScheduler.advanceTimeBy(2_999L)
            assertEquals(telemetry(), viewModel.uiState.value.telemetry)

            testScheduler.advanceTimeBy(2L)
            assertEquals(IracingWindowsDebugStateDetailUiState(), viewModel.uiState.value)

            val received = status()
            statusRepository.status.emit(received)
            assertEquals(received, viewModel.uiState.value.status)
        }

    @Test
    fun `丸1周を観測したら燃料消費量を反映しテレメトリが途絶えても保持する`() =
        runTest {
            val viewModel = createViewModel()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }
            statusRepository.status.emit(status())

            listOf(1 to 50f, 2 to 48f, 2 to 45.5f, 3 to 45.4f).forEach { (lap, fuel) ->
                nowMs += 1_000L
                telemetryRepository.telemetry.emit(telemetry().copy(lap = lap, fuelLevelLiters = fuel))
            }
            assertEquals(2.5f, viewModel.uiState.value.fuelConsumptionLiters)

            testScheduler.advanceTimeBy(3_001L)
            assertEquals(null, viewModel.uiState.value.telemetry)
            assertEquals(2.5f, viewModel.uiState.value.fuelConsumptionLiters)
        }

    @Test
    fun `状態だけの更新ではテレメトリの受信時刻を更新せず途絶した周を消費量に使わない`() =
        runTest {
            val viewModel = createViewModel()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }
            statusRepository.status.emit(status())

            suspend fun observe(
                lap: Int,
                fuel: Float,
                atMs: Long,
            ) {
                nowMs = atMs
                telemetryRepository.telemetry.emit(telemetry().copy(lap = lap, fuelLevelLiters = fuel))
            }

            observe(1, 50f, 1_000L)
            observe(2, 48f, 2_000L)
            nowMs = 4_000L
            statusRepository.status.emit(status(carLeftRight = IracingWindowsCarLeftRight.CAR_LEFT))
            observe(2, 45.5f, 8_000L)
            observe(3, 45.4f, 9_000L)

            assertEquals(null, viewModel.uiState.value.fuelConsumptionLiters)
        }

    @Test
    fun `カードを移動すると並び順を反映して保存する`() =
        runTest {
            val viewModel = createViewModel()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

            viewModel.moveCard(0, 1)

            val expected =
                listOf(
                    IracingWindowsDebugStateCardKey.CONNECTION_SESSION,
                    IracingWindowsDebugStateCardKey.SIMULATOR,
                    IracingWindowsDebugStateCardKey.FLAG,
                    IracingWindowsDebugStateCardKey.VEHICLE,
                    IracingWindowsDebugStateCardKey.LAP,
                    IracingWindowsDebugStateCardKey.FUEL,
                    IracingWindowsDebugStateCardKey.TRACK_STATE,
                    IracingWindowsDebugStateCardKey.CAR_LEFT_RIGHT,
                    IracingWindowsDebugStateCardKey.ENGINE_WARNING,
                    IracingWindowsDebugStateCardKey.INCIDENT,
                    IracingWindowsDebugStateCardKey.FFB_CLIPPING,
                )
            assertEquals(expected, viewModel.uiState.value.cardOrder)
            assertEquals(expected.map { it.name }, cardOrderRepository.order.value)
        }

    @Test
    fun `選んだ項目と入力した文言でデバッグ読み上げを依頼し空白と対象外の項目は無視する`() =
        runTest {
            val key = IracingWindowsReadoutItemKey.RemainingFuel.Root
            val request = DebugReadoutRequest(Simulator.IracingWindows, key, "文言")
            coEvery { debugReadoutRepository.requestReadout(request) } just Runs
            val viewModel = createViewModel()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

            viewModel.selectReadoutItem(key.value)
            viewModel.selectReadoutItem("unknown")
            viewModel.updateDebugReadoutText(" ")
            viewModel.requestReadout()
            viewModel.updateDebugReadoutText("文言")
            viewModel.requestReadout()

            assertEquals(key, viewModel.uiState.value.selectedReadoutItemKey)
            assertEquals("文言", viewModel.uiState.value.debugReadoutText)
            coVerify(exactly = 1) { debugReadoutRepository.requestReadout(request) }
            confirmVerified(debugReadoutRepository)
        }

    private fun createViewModel() =
        IracingWindowsDebugStateDetailViewModel(
            ObserveIracingWindowsStatusUseCase(statusRepository),
            ObserveIracingWindowsTelemetryUseCase(telemetryRepository),
            DebugStateCardOrderUseCases(
                IracingWindowsDebugStateCardKey.entries,
                ObserveDebugStateCardOrderUseCase(cardOrderRepository),
                ResolveDebugStateCardOrderUseCase(),
                SaveDebugStateCardOrderUseCase(cardOrderRepository),
            ),
            RequestDebugReadoutUseCase(debugReadoutRepository),
            DetermineIracingWindowsRemainingFuelLapsReadoutUseCase(),
            currentTimeMs = { nowMs },
        )
}
