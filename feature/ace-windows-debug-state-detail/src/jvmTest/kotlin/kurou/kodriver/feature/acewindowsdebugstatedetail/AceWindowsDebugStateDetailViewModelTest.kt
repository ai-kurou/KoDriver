package kurou.kodriver.feature.acewindowsdebugstatedetail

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
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.acewindows.model.AceWindowsBrakeTemperatureData
import kurou.kodriver.domain.acewindows.model.AceWindowsCarGapData
import kurou.kodriver.domain.acewindows.model.AceWindowsCarLocation
import kurou.kodriver.domain.acewindows.model.AceWindowsFfbClippingData
import kurou.kodriver.domain.acewindows.model.AceWindowsFlagData
import kurou.kodriver.domain.acewindows.model.AceWindowsFlagType
import kurou.kodriver.domain.acewindows.model.AceWindowsFuelData
import kurou.kodriver.domain.acewindows.model.AceWindowsMyBestLapData
import kurou.kodriver.domain.acewindows.model.AceWindowsOverallPositionData
import kurou.kodriver.domain.acewindows.model.AceWindowsRemainingFuelLapsData
import kurou.kodriver.domain.acewindows.model.AceWindowsStatusData
import kurou.kodriver.domain.acewindows.model.AceWindowsStatusType
import kurou.kodriver.domain.acewindows.model.AceWindowsTyreCarcassTemperatureData
import kurou.kodriver.domain.acewindows.model.AceWindowsVehicleApproachData
import kurou.kodriver.domain.acewindows.repository.AceWindowsBrakeTemperatureRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsCarGapRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsFfbClippingRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsFlagRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsFuelRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsMyBestLapRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsOverallPositionRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsRemainingFuelLapsRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsStatusRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsTyreCarcassTemperatureRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsVehicleApproachRepository
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsBrakeTemperatureUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsCarGapUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsFfbClippingUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsFlagUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsFuelUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsMyBestLapUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsOverallPositionUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsRemainingFuelLapsUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsStatusUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsTyreCarcassTemperatureUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsVehicleApproachUseCase
import kurou.kodriver.domain.captureError
import kurou.kodriver.domain.debug.model.DebugReadoutRequest
import kurou.kodriver.domain.debug.repository.DebugStateCardOrderPreferencesRepository
import kurou.kodriver.domain.debug.usecase.DebugStateCardOrderUseCases
import kurou.kodriver.domain.debug.usecase.ObserveDebugStateCardOrderUseCase
import kurou.kodriver.domain.debug.usecase.RequestDebugReadoutUseCase
import kurou.kodriver.domain.debug.usecase.ResolveDebugStateCardOrderUseCase
import kurou.kodriver.domain.debug.usecase.SaveDebugStateCardOrderUseCase
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.FuelPercent
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.model.registerAceWindowsReadoutItemKeys
import org.junit.After
import org.junit.Before
import java.io.IOException
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
@Suppress("TooManyFunctions", "LongMethod")
class AceWindowsDebugStateDetailViewModelTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerAceWindowsReadoutItemKeys()
    }

    private val requestDebugReadout: RequestDebugReadoutUseCase = mockk(relaxUnitFun = true)

    private val testDispatcher = UnconfinedTestDispatcher()

    private val overallPositionRepository: AceWindowsOverallPositionRepository = mockk()

    private val gapRepository: AceWindowsCarGapRepository = mockk()

    private val fuelRepository: AceWindowsFuelRepository = mockk()

    private val flagRepository: AceWindowsFlagRepository = mockk()

    private val statusRepository: AceWindowsStatusRepository = mockk()

    private val tyreCarcassTemperatureRepository: AceWindowsTyreCarcassTemperatureRepository = mockk()

    private val brakeTemperatureRepository: AceWindowsBrakeTemperatureRepository = mockk()

    private val ffbClippingRepository: AceWindowsFfbClippingRepository = mockk()

    private val vehicleApproachRepository: AceWindowsVehicleApproachRepository = mockk()

    private val bestLapTimeRepository: AceWindowsMyBestLapRepository = mockk()

    private val remainingFuelLapsRepository: AceWindowsRemainingFuelLapsRepository = mockk()

    // 保存は Unit の suspend 関数のため、呼び出しを coVerify で検証する。
    private val cardOrderRepository: DebugStateCardOrderPreferencesRepository = mockk(relaxUnitFun = true)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `受信が3秒途絶えたら未取得に戻し再受信で復帰する`() =
        runTest {
            val flow = MutableSharedFlow<AceWindowsFuelData>()
            every { overallPositionRepository.overallPositionStream() } returns emptyFlow()
            every { gapRepository.carGapStream() } returns emptyFlow()
            every { fuelRepository.fuelStream() } returns flow
            every { flagRepository.flagStream() } returns emptyFlow()
            every { statusRepository.statusStream() } returns emptyFlow()
            every { tyreCarcassTemperatureRepository.tyreCarcassTemperatureStream() } returns emptyFlow()
            every { brakeTemperatureRepository.brakeTemperatureStream() } returns emptyFlow()
            every { ffbClippingRepository.ffbClippingStream() } returns emptyFlow()
            every { vehicleApproachRepository.vehicleApproachStream() } returns emptyFlow()
            every { bestLapTimeRepository.myBestLapStream() } returns emptyFlow()
            every { remainingFuelLapsRepository.remainingFuelLapsStream() } returns emptyFlow()
            every { cardOrderRepository.observeCardOrder() } returns MutableStateFlow(emptyList())
            val viewModel = createViewModel()
            viewModel.uiState.first()
            testScheduler.runCurrent()

            val data = AceWindowsFuelData(remainingPercent = FuelPercent(50.0))
            flow.emit(data)
            // 期限前に受信すると、そこから改めて3秒を数える。
            advanceTimeBy(2_000)
            flow.emit(data)
            advanceTimeBy(2_999)
            assertEquals(
                data,
                viewModel.uiState
                    .first()
                    .aceWindows.fuel,
            )

            advanceTimeBy(2)
            val stale = viewModel.uiState.first()
            assertEquals(AceWindowsDebugState(), stale.aceWindows)
            assertEquals(setOf(AceWindowsDebugStateCardKey.SIMULATOR), stale.enabledCardKeys)

            flow.emit(data)
            testScheduler.runCurrent()
            val recovered = viewModel.uiState.first()
            assertEquals(data, recovered.aceWindows.fuel)
            assertEquals(
                setOf(AceWindowsDebugStateCardKey.SIMULATOR, AceWindowsDebugStateCardKey.FUEL_CONSUMPTION),
                recovered.enabledCardKeys,
            )
            verify(exactly = 1) { overallPositionRepository.overallPositionStream() }
            verify(exactly = 1) { gapRepository.carGapStream() }
            verify(exactly = 1) { fuelRepository.fuelStream() }
            verify(exactly = 1) { flagRepository.flagStream() }
            verify(exactly = 1) { statusRepository.statusStream() }
            verify(exactly = 1) { tyreCarcassTemperatureRepository.tyreCarcassTemperatureStream() }
            verify(exactly = 1) { brakeTemperatureRepository.brakeTemperatureStream() }
            verify(exactly = 1) { ffbClippingRepository.ffbClippingStream() }
            verify(exactly = 1) { vehicleApproachRepository.vehicleApproachStream() }
            verify(exactly = 1) { bestLapTimeRepository.myBestLapStream() }
            verify(exactly = 1) { remainingFuelLapsRepository.remainingFuelLapsStream() }
            verify(exactly = 1) { cardOrderRepository.observeCardOrder() }
            confirmVerified(
                overallPositionRepository,
                gapRepository,
                fuelRepository,
                flagRepository,
                statusRepository,
                tyreCarcassTemperatureRepository,
                brakeTemperatureRepository,
                ffbClippingRepository,
                vehicleApproachRepository,
                bestLapTimeRepository,
                remainingFuelLapsRepository,
                cardOrderRepository,
            )
        }

    private fun createViewModel() =
        AceWindowsDebugStateDetailViewModel(
            requestDebugReadout = requestDebugReadout,
            aceWindowsUseCases =
                AceWindowsDebugStateUseCases(
                    observeFuel = ObserveAceWindowsFuelUseCase(fuelRepository),
                    observeFlag = ObserveAceWindowsFlagUseCase(flagRepository),
                    observeStatus = ObserveAceWindowsStatusUseCase(statusRepository),
                    observeTyreCarcassTemperature =
                        ObserveAceWindowsTyreCarcassTemperatureUseCase(
                            tyreCarcassTemperatureRepository,
                        ),
                    observeVehicleApproach = ObserveAceWindowsVehicleApproachUseCase(vehicleApproachRepository),
                    observeBestLapTime = ObserveAceWindowsMyBestLapUseCase(bestLapTimeRepository),
                    observeRemainingFuelLaps = ObserveAceWindowsRemainingFuelLapsUseCase(remainingFuelLapsRepository),
                    observeGap = ObserveAceWindowsCarGapUseCase(gapRepository),
                    observeOverallPosition = ObserveAceWindowsOverallPositionUseCase(overallPositionRepository),
                    observeBrakeTemperature = ObserveAceWindowsBrakeTemperatureUseCase(brakeTemperatureRepository),
                    observeFfbClipping = ObserveAceWindowsFfbClippingUseCase(ffbClippingRepository),
                ),
            cardOrderUseCases =
                DebugStateCardOrderUseCases(
                    keys = AceWindowsDebugStateCardKey.entries,
                    observeCardOrder = ObserveDebugStateCardOrderUseCase(cardOrderRepository),
                    resolveCardOrder = ResolveDebugStateCardOrderUseCase(),
                    saveCardOrder = SaveDebugStateCardOrderUseCase(cardOrderRepository),
                ),
        )

    @Test
    fun `未受信でもシミュレーターカードは常に有効になる`() =
        runTest {
            every { overallPositionRepository.overallPositionStream() } returns emptyFlow()
            every { gapRepository.carGapStream() } returns emptyFlow()
            every { fuelRepository.fuelStream() } returns emptyFlow()
            every { flagRepository.flagStream() } returns emptyFlow()
            every { statusRepository.statusStream() } returns emptyFlow()
            every { tyreCarcassTemperatureRepository.tyreCarcassTemperatureStream() } returns emptyFlow()
            every { brakeTemperatureRepository.brakeTemperatureStream() } returns emptyFlow()
            every { ffbClippingRepository.ffbClippingStream() } returns emptyFlow()
            every { vehicleApproachRepository.vehicleApproachStream() } returns emptyFlow()
            every { bestLapTimeRepository.myBestLapStream() } returns emptyFlow()
            every { remainingFuelLapsRepository.remainingFuelLapsStream() } returns emptyFlow()
            every { cardOrderRepository.observeCardOrder() } returns MutableStateFlow(emptyList())
            val viewModel = createViewModel()
            val keys = ReadoutItemKey.topLevelEntriesOf(Simulator.AceWindows)
            assertEquals(keys.first(), viewModel.uiState.first().selectedReadoutItemKey)
            viewModel.requestReadout()
            viewModel.updateDebugReadoutText(" \n\t ")
            viewModel.requestReadout()
            viewModel.selectReadoutItem("unknown")
            viewModel.selectReadoutItem(AceWindowsReadoutItemKey.MyBestLap.DetailEnabled.value)
            viewModel.selectReadoutItem("foreign_simulator_key")
            assertEquals(keys.first(), viewModel.uiState.first().selectedReadoutItemKey)
            viewModel.selectReadoutItem(keys.last().value)
            viewModel.updateDebugReadoutText("入力 {laps}")
            viewModel.requestReadout()
            val inputState = viewModel.uiState.first { it.debugReadoutText == "入力 {laps}" }
            assertEquals(keys.last(), inputState.selectedReadoutItemKey)
            coVerify(exactly = 1) {
                requestDebugReadout(DebugReadoutRequest(Simulator.AceWindows, keys.last(), "入力 {laps}"))
            }

            testScheduler.runCurrent()

            val state = viewModel.uiState.first()

            assertEquals(setOf(AceWindowsDebugStateCardKey.SIMULATOR), state.enabledCardKeys)
            assertEquals(AceWindowsDebugState(), state.aceWindows)
            assertEquals(null, state.aceWindows.gap)
            assertFalse(AceWindowsDebugStateCardKey.CAR_GAP in state.enabledCardKeys)
            assertEquals(defaultDebugStateCardOrder, state.cardOrder)
            verify(exactly = 1) { overallPositionRepository.overallPositionStream() }
            verify(exactly = 1) { gapRepository.carGapStream() }
            verify(exactly = 1) { fuelRepository.fuelStream() }
            verify(exactly = 1) { flagRepository.flagStream() }
            verify(exactly = 1) { statusRepository.statusStream() }
            verify(exactly = 1) { tyreCarcassTemperatureRepository.tyreCarcassTemperatureStream() }
            verify(exactly = 1) { brakeTemperatureRepository.brakeTemperatureStream() }
            verify(exactly = 1) { ffbClippingRepository.ffbClippingStream() }
            verify(exactly = 1) { vehicleApproachRepository.vehicleApproachStream() }
            verify(exactly = 1) { bestLapTimeRepository.myBestLapStream() }
            verify(exactly = 1) { remainingFuelLapsRepository.remainingFuelLapsStream() }
            verify(exactly = 1) { cardOrderRepository.observeCardOrder() }
            confirmVerified(
                requestDebugReadout,
                overallPositionRepository,
                gapRepository,
                fuelRepository,
                flagRepository,
                statusRepository,
                tyreCarcassTemperatureRepository,
                brakeTemperatureRepository,
                ffbClippingRepository,
                vehicleApproachRepository,
                bestLapTimeRepository,
                remainingFuelLapsRepository,
                cardOrderRepository,
            )
        }

    @Test
    fun `燃料の受信だけで対応カードを有効にして状態を反映する`() =
        runTest {
            val flow = MutableSharedFlow<AceWindowsFuelData>()
            every { overallPositionRepository.overallPositionStream() } returns emptyFlow()
            every { gapRepository.carGapStream() } returns emptyFlow()
            every { fuelRepository.fuelStream() } returns flow
            every { flagRepository.flagStream() } returns emptyFlow()
            every { statusRepository.statusStream() } returns emptyFlow()
            every { tyreCarcassTemperatureRepository.tyreCarcassTemperatureStream() } returns emptyFlow()
            every { brakeTemperatureRepository.brakeTemperatureStream() } returns emptyFlow()
            every { ffbClippingRepository.ffbClippingStream() } returns emptyFlow()
            every { vehicleApproachRepository.vehicleApproachStream() } returns emptyFlow()
            every { bestLapTimeRepository.myBestLapStream() } returns emptyFlow()
            every { remainingFuelLapsRepository.remainingFuelLapsStream() } returns emptyFlow()
            every { cardOrderRepository.observeCardOrder() } returns MutableStateFlow(emptyList())
            val viewModel = createViewModel()
            viewModel.uiState.first()
            testScheduler.runCurrent()

            val data = AceWindowsFuelData(remainingPercent = FuelPercent(50.0))
            flow.emit(data)
            testScheduler.runCurrent()
            val state = viewModel.uiState.first()

            assertEquals(data, state.aceWindows.fuel)
            assertEquals(
                setOf(AceWindowsDebugStateCardKey.SIMULATOR, AceWindowsDebugStateCardKey.FUEL_CONSUMPTION),
                state.enabledCardKeys,
            )
            verify(exactly = 1) { overallPositionRepository.overallPositionStream() }
            verify(exactly = 1) { gapRepository.carGapStream() }
            verify(exactly = 1) { fuelRepository.fuelStream() }
            verify(exactly = 1) { flagRepository.flagStream() }
            verify(exactly = 1) { statusRepository.statusStream() }
            verify(exactly = 1) { tyreCarcassTemperatureRepository.tyreCarcassTemperatureStream() }
            verify(exactly = 1) { brakeTemperatureRepository.brakeTemperatureStream() }
            verify(exactly = 1) { ffbClippingRepository.ffbClippingStream() }
            verify(exactly = 1) { vehicleApproachRepository.vehicleApproachStream() }
            verify(exactly = 1) { bestLapTimeRepository.myBestLapStream() }
            verify(exactly = 1) { remainingFuelLapsRepository.remainingFuelLapsStream() }
            verify(exactly = 1) { cardOrderRepository.observeCardOrder() }
            confirmVerified(
                overallPositionRepository,
                gapRepository,
                fuelRepository,
                flagRepository,
                statusRepository,
                tyreCarcassTemperatureRepository,
                brakeTemperatureRepository,
                ffbClippingRepository,
                vehicleApproachRepository,
                bestLapTimeRepository,
                remainingFuelLapsRepository,
                cardOrderRepository,
            )
        }

    @Test
    fun `ギャップの受信だけで対応カードを有効にして状態を反映する`() =
        runTest {
            val flow = MutableSharedFlow<AceWindowsCarGapData>()
            every { overallPositionRepository.overallPositionStream() } returns emptyFlow()
            every { gapRepository.carGapStream() } returns flow
            every { fuelRepository.fuelStream() } returns emptyFlow()
            every { flagRepository.flagStream() } returns emptyFlow()
            every { statusRepository.statusStream() } returns emptyFlow()
            every { tyreCarcassTemperatureRepository.tyreCarcassTemperatureStream() } returns emptyFlow()
            every { brakeTemperatureRepository.brakeTemperatureStream() } returns emptyFlow()
            every { ffbClippingRepository.ffbClippingStream() } returns emptyFlow()
            every { vehicleApproachRepository.vehicleApproachStream() } returns emptyFlow()
            every { bestLapTimeRepository.myBestLapStream() } returns emptyFlow()
            every { remainingFuelLapsRepository.remainingFuelLapsStream() } returns emptyFlow()
            every { cardOrderRepository.observeCardOrder() } returns MutableStateFlow(emptyList())
            val viewModel = createViewModel()
            viewModel.uiState.first()
            testScheduler.runCurrent()

            val data = AceWindowsCarGapData(1.26f, -2.34f)
            flow.emit(data)
            testScheduler.runCurrent()
            val state = viewModel.uiState.first()

            assertEquals(data, state.aceWindows.gap)
            assertEquals(
                setOf(AceWindowsDebugStateCardKey.SIMULATOR, AceWindowsDebugStateCardKey.CAR_GAP),
                state.enabledCardKeys,
            )
            val updated = AceWindowsCarGapData(0.0f, Float.NaN)
            flow.emit(updated)
            testScheduler.runCurrent()
            assertEquals(
                updated,
                viewModel.uiState
                    .first()
                    .aceWindows.gap,
            )
            assertTrue(AceWindowsDebugStateCardKey.CAR_GAP in viewModel.uiState.first().enabledCardKeys)

            verify(exactly = 1) { overallPositionRepository.overallPositionStream() }
            verify(exactly = 1) { gapRepository.carGapStream() }
            verify(exactly = 1) { fuelRepository.fuelStream() }
            verify(exactly = 1) { flagRepository.flagStream() }
            verify(exactly = 1) { statusRepository.statusStream() }
            verify(exactly = 1) { tyreCarcassTemperatureRepository.tyreCarcassTemperatureStream() }
            verify(exactly = 1) { brakeTemperatureRepository.brakeTemperatureStream() }
            verify(exactly = 1) { ffbClippingRepository.ffbClippingStream() }
            verify(exactly = 1) { vehicleApproachRepository.vehicleApproachStream() }
            verify(exactly = 1) { bestLapTimeRepository.myBestLapStream() }
            verify(exactly = 1) { remainingFuelLapsRepository.remainingFuelLapsStream() }
            verify(exactly = 1) { cardOrderRepository.observeCardOrder() }
            confirmVerified(
                overallPositionRepository,
                gapRepository,
                fuelRepository,
                flagRepository,
                statusRepository,
                tyreCarcassTemperatureRepository,
                brakeTemperatureRepository,
                ffbClippingRepository,
                vehicleApproachRepository,
                bestLapTimeRepository,
                remainingFuelLapsRepository,
                cardOrderRepository,
            )
        }

    @Test
    fun `総合順位の受信だけで対応カードを有効にして状態を反映する`() =
        runTest {
            val flow = MutableSharedFlow<AceWindowsOverallPositionData>()
            every { overallPositionRepository.overallPositionStream() } returns flow
            every { gapRepository.carGapStream() } returns emptyFlow()
            every { fuelRepository.fuelStream() } returns emptyFlow()
            every { flagRepository.flagStream() } returns emptyFlow()
            every { statusRepository.statusStream() } returns emptyFlow()
            every { tyreCarcassTemperatureRepository.tyreCarcassTemperatureStream() } returns emptyFlow()
            every { brakeTemperatureRepository.brakeTemperatureStream() } returns emptyFlow()
            every { ffbClippingRepository.ffbClippingStream() } returns emptyFlow()
            every { vehicleApproachRepository.vehicleApproachStream() } returns emptyFlow()
            every { bestLapTimeRepository.myBestLapStream() } returns emptyFlow()
            every { remainingFuelLapsRepository.remainingFuelLapsStream() } returns emptyFlow()
            every { cardOrderRepository.observeCardOrder() } returns MutableStateFlow(emptyList())
            val viewModel = createViewModel()
            viewModel.uiState.first()
            testScheduler.runCurrent()

            val data = AceWindowsOverallPositionData(3, 20)
            flow.emit(data)
            testScheduler.runCurrent()
            val state = viewModel.uiState.first()

            assertEquals(data, state.aceWindows.overallPosition)
            assertEquals(
                setOf(AceWindowsDebugStateCardKey.SIMULATOR, AceWindowsDebugStateCardKey.CAR_GAP),
                state.enabledCardKeys,
            )
            val updated = AceWindowsOverallPositionData(0, 0)
            flow.emit(updated)
            testScheduler.runCurrent()
            assertEquals(
                updated,
                viewModel.uiState
                    .first()
                    .aceWindows.overallPosition,
            )
            assertTrue(AceWindowsDebugStateCardKey.CAR_GAP in viewModel.uiState.first().enabledCardKeys)

            verify(exactly = 1) { overallPositionRepository.overallPositionStream() }
            verify(exactly = 1) { gapRepository.carGapStream() }
            verify(exactly = 1) { fuelRepository.fuelStream() }
            verify(exactly = 1) { flagRepository.flagStream() }
            verify(exactly = 1) { statusRepository.statusStream() }
            verify(exactly = 1) { tyreCarcassTemperatureRepository.tyreCarcassTemperatureStream() }
            verify(exactly = 1) { brakeTemperatureRepository.brakeTemperatureStream() }
            verify(exactly = 1) { ffbClippingRepository.ffbClippingStream() }
            verify(exactly = 1) { vehicleApproachRepository.vehicleApproachStream() }
            verify(exactly = 1) { bestLapTimeRepository.myBestLapStream() }
            verify(exactly = 1) { remainingFuelLapsRepository.remainingFuelLapsStream() }
            verify(exactly = 1) { cardOrderRepository.observeCardOrder() }
            confirmVerified(
                overallPositionRepository,
                gapRepository,
                fuelRepository,
                flagRepository,
                statusRepository,
                tyreCarcassTemperatureRepository,
                brakeTemperatureRepository,
                ffbClippingRepository,
                vehicleApproachRepository,
                bestLapTimeRepository,
                remainingFuelLapsRepository,
                cardOrderRepository,
            )
        }

    @Test
    fun `フラッグの受信だけで対応カードを有効にして状態を反映する`() =
        runTest {
            val flow = MutableSharedFlow<AceWindowsFlagData>()
            every { overallPositionRepository.overallPositionStream() } returns emptyFlow()
            every { gapRepository.carGapStream() } returns emptyFlow()
            every { fuelRepository.fuelStream() } returns emptyFlow()
            every { flagRepository.flagStream() } returns flow
            every { statusRepository.statusStream() } returns emptyFlow()
            every { tyreCarcassTemperatureRepository.tyreCarcassTemperatureStream() } returns emptyFlow()
            every { brakeTemperatureRepository.brakeTemperatureStream() } returns emptyFlow()
            every { ffbClippingRepository.ffbClippingStream() } returns emptyFlow()
            every { vehicleApproachRepository.vehicleApproachStream() } returns emptyFlow()
            every { bestLapTimeRepository.myBestLapStream() } returns emptyFlow()
            every { remainingFuelLapsRepository.remainingFuelLapsStream() } returns emptyFlow()
            every { cardOrderRepository.observeCardOrder() } returns MutableStateFlow(emptyList())
            val viewModel = createViewModel()
            viewModel.uiState.first()
            testScheduler.runCurrent()

            val data = AceWindowsFlagData(flag = AceWindowsFlagType.GREEN_FLAG)
            flow.emit(data)
            testScheduler.runCurrent()
            val state = viewModel.uiState.first()

            assertEquals(data, state.aceWindows.flag)
            assertEquals(
                setOf(AceWindowsDebugStateCardKey.SIMULATOR, AceWindowsDebugStateCardKey.FLAG_INFO),
                state.enabledCardKeys,
            )
            verify(exactly = 1) { overallPositionRepository.overallPositionStream() }
            verify(exactly = 1) { gapRepository.carGapStream() }
            verify(exactly = 1) { fuelRepository.fuelStream() }
            verify(exactly = 1) { flagRepository.flagStream() }
            verify(exactly = 1) { statusRepository.statusStream() }
            verify(exactly = 1) { tyreCarcassTemperatureRepository.tyreCarcassTemperatureStream() }
            verify(exactly = 1) { brakeTemperatureRepository.brakeTemperatureStream() }
            verify(exactly = 1) { ffbClippingRepository.ffbClippingStream() }
            verify(exactly = 1) { vehicleApproachRepository.vehicleApproachStream() }
            verify(exactly = 1) { bestLapTimeRepository.myBestLapStream() }
            verify(exactly = 1) { remainingFuelLapsRepository.remainingFuelLapsStream() }
            verify(exactly = 1) { cardOrderRepository.observeCardOrder() }
            confirmVerified(
                overallPositionRepository,
                gapRepository,
                fuelRepository,
                flagRepository,
                statusRepository,
                tyreCarcassTemperatureRepository,
                brakeTemperatureRepository,
                ffbClippingRepository,
                vehicleApproachRepository,
                bestLapTimeRepository,
                remainingFuelLapsRepository,
                cardOrderRepository,
            )
        }

    @Test
    fun `ステータスの受信だけで対応カードを有効にして状態を反映する`() =
        runTest {
            val flow = MutableSharedFlow<AceWindowsStatusData>()
            every { overallPositionRepository.overallPositionStream() } returns emptyFlow()
            every { gapRepository.carGapStream() } returns emptyFlow()
            every { fuelRepository.fuelStream() } returns emptyFlow()
            every { flagRepository.flagStream() } returns emptyFlow()
            every { statusRepository.statusStream() } returns flow
            every { tyreCarcassTemperatureRepository.tyreCarcassTemperatureStream() } returns emptyFlow()
            every { brakeTemperatureRepository.brakeTemperatureStream() } returns emptyFlow()
            every { ffbClippingRepository.ffbClippingStream() } returns emptyFlow()
            every { vehicleApproachRepository.vehicleApproachStream() } returns emptyFlow()
            every { bestLapTimeRepository.myBestLapStream() } returns emptyFlow()
            every { remainingFuelLapsRepository.remainingFuelLapsStream() } returns emptyFlow()
            every { cardOrderRepository.observeCardOrder() } returns MutableStateFlow(emptyList())
            val viewModel = createViewModel()
            viewModel.uiState.first()
            testScheduler.runCurrent()

            val data = AceWindowsStatusData(AceWindowsStatusType.LIVE, AceWindowsCarLocation.TRACK)
            flow.emit(data)
            testScheduler.runCurrent()
            val state = viewModel.uiState.first()

            assertEquals(data, state.aceWindows.status)
            assertEquals(
                setOf(AceWindowsDebugStateCardKey.SIMULATOR, AceWindowsDebugStateCardKey.VEHICLE_LOCATION),
                state.enabledCardKeys,
            )
            verify(exactly = 1) { overallPositionRepository.overallPositionStream() }
            verify(exactly = 1) { gapRepository.carGapStream() }
            verify(exactly = 1) { fuelRepository.fuelStream() }
            verify(exactly = 1) { flagRepository.flagStream() }
            verify(exactly = 1) { statusRepository.statusStream() }
            verify(exactly = 1) { tyreCarcassTemperatureRepository.tyreCarcassTemperatureStream() }
            verify(exactly = 1) { brakeTemperatureRepository.brakeTemperatureStream() }
            verify(exactly = 1) { ffbClippingRepository.ffbClippingStream() }
            verify(exactly = 1) { vehicleApproachRepository.vehicleApproachStream() }
            verify(exactly = 1) { bestLapTimeRepository.myBestLapStream() }
            verify(exactly = 1) { remainingFuelLapsRepository.remainingFuelLapsStream() }
            verify(exactly = 1) { cardOrderRepository.observeCardOrder() }
            confirmVerified(
                overallPositionRepository,
                gapRepository,
                fuelRepository,
                flagRepository,
                statusRepository,
                tyreCarcassTemperatureRepository,
                brakeTemperatureRepository,
                ffbClippingRepository,
                vehicleApproachRepository,
                bestLapTimeRepository,
                remainingFuelLapsRepository,
                cardOrderRepository,
            )
        }

    @Test
    fun `タイヤカーカス温度の受信だけで対応カードを有効にして状態を反映する`() =
        runTest {
            val flow = MutableSharedFlow<AceWindowsTyreCarcassTemperatureData>()
            every { overallPositionRepository.overallPositionStream() } returns emptyFlow()
            every { gapRepository.carGapStream() } returns emptyFlow()
            every { fuelRepository.fuelStream() } returns emptyFlow()
            every { flagRepository.flagStream() } returns emptyFlow()
            every { statusRepository.statusStream() } returns emptyFlow()
            every { tyreCarcassTemperatureRepository.tyreCarcassTemperatureStream() } returns flow
            every { brakeTemperatureRepository.brakeTemperatureStream() } returns emptyFlow()
            every { ffbClippingRepository.ffbClippingStream() } returns emptyFlow()
            every { vehicleApproachRepository.vehicleApproachStream() } returns emptyFlow()
            every { bestLapTimeRepository.myBestLapStream() } returns emptyFlow()
            every { remainingFuelLapsRepository.remainingFuelLapsStream() } returns emptyFlow()
            every { cardOrderRepository.observeCardOrder() } returns MutableStateFlow(emptyList())
            val viewModel = createViewModel()
            viewModel.uiState.first()
            testScheduler.runCurrent()

            val data = AceWindowsTyreCarcassTemperatureData(wheels = emptyMap())
            flow.emit(data)
            testScheduler.runCurrent()
            val state = viewModel.uiState.first()

            assertEquals(data, state.aceWindows.tyreCarcassTemperature)
            assertEquals(
                setOf(AceWindowsDebugStateCardKey.SIMULATOR, AceWindowsDebugStateCardKey.TYRE_CARCASS_TEMPERATURE),
                state.enabledCardKeys,
            )
            verify(exactly = 1) { overallPositionRepository.overallPositionStream() }
            verify(exactly = 1) { gapRepository.carGapStream() }
            verify(exactly = 1) { fuelRepository.fuelStream() }
            verify(exactly = 1) { flagRepository.flagStream() }
            verify(exactly = 1) { statusRepository.statusStream() }
            verify(exactly = 1) { tyreCarcassTemperatureRepository.tyreCarcassTemperatureStream() }
            verify(exactly = 1) { brakeTemperatureRepository.brakeTemperatureStream() }
            verify(exactly = 1) { ffbClippingRepository.ffbClippingStream() }
            verify(exactly = 1) { vehicleApproachRepository.vehicleApproachStream() }
            verify(exactly = 1) { bestLapTimeRepository.myBestLapStream() }
            verify(exactly = 1) { remainingFuelLapsRepository.remainingFuelLapsStream() }
            verify(exactly = 1) { cardOrderRepository.observeCardOrder() }
            confirmVerified(
                overallPositionRepository,
                gapRepository,
                fuelRepository,
                flagRepository,
                statusRepository,
                tyreCarcassTemperatureRepository,
                brakeTemperatureRepository,
                ffbClippingRepository,
                vehicleApproachRepository,
                bestLapTimeRepository,
                remainingFuelLapsRepository,
                cardOrderRepository,
            )
        }

    @Test
    fun `ブレーキ温度の受信だけで対応カードを有効にして状態を反映する`() =
        runTest {
            val flow = MutableSharedFlow<AceWindowsBrakeTemperatureData>()
            every { overallPositionRepository.overallPositionStream() } returns emptyFlow()
            every { gapRepository.carGapStream() } returns emptyFlow()
            every { fuelRepository.fuelStream() } returns emptyFlow()
            every { flagRepository.flagStream() } returns emptyFlow()
            every { statusRepository.statusStream() } returns emptyFlow()
            every { tyreCarcassTemperatureRepository.tyreCarcassTemperatureStream() } returns emptyFlow()
            every { brakeTemperatureRepository.brakeTemperatureStream() } returns flow
            every { ffbClippingRepository.ffbClippingStream() } returns emptyFlow()
            every { vehicleApproachRepository.vehicleApproachStream() } returns emptyFlow()
            every { bestLapTimeRepository.myBestLapStream() } returns emptyFlow()
            every { remainingFuelLapsRepository.remainingFuelLapsStream() } returns emptyFlow()
            every { cardOrderRepository.observeCardOrder() } returns MutableStateFlow(emptyList())
            val viewModel = createViewModel()
            viewModel.uiState.first()
            testScheduler.runCurrent()

            val data = AceWindowsBrakeTemperatureData(wheels = emptyMap())
            flow.emit(data)
            testScheduler.runCurrent()
            val state = viewModel.uiState.first()

            assertEquals(data, state.aceWindows.brakeTemperature)
            assertEquals(
                setOf(AceWindowsDebugStateCardKey.SIMULATOR, AceWindowsDebugStateCardKey.BRAKE_TEMPERATURE),
                state.enabledCardKeys,
            )
            verify(exactly = 1) { overallPositionRepository.overallPositionStream() }
            verify(exactly = 1) { gapRepository.carGapStream() }
            verify(exactly = 1) { fuelRepository.fuelStream() }
            verify(exactly = 1) { flagRepository.flagStream() }
            verify(exactly = 1) { statusRepository.statusStream() }
            verify(exactly = 1) { tyreCarcassTemperatureRepository.tyreCarcassTemperatureStream() }
            verify(exactly = 1) { brakeTemperatureRepository.brakeTemperatureStream() }
            verify(exactly = 1) { ffbClippingRepository.ffbClippingStream() }
            verify(exactly = 1) { vehicleApproachRepository.vehicleApproachStream() }
            verify(exactly = 1) { bestLapTimeRepository.myBestLapStream() }
            verify(exactly = 1) { remainingFuelLapsRepository.remainingFuelLapsStream() }
            verify(exactly = 1) { cardOrderRepository.observeCardOrder() }
            confirmVerified(
                overallPositionRepository,
                gapRepository,
                fuelRepository,
                flagRepository,
                statusRepository,
                tyreCarcassTemperatureRepository,
                brakeTemperatureRepository,
                ffbClippingRepository,
                vehicleApproachRepository,
                bestLapTimeRepository,
                remainingFuelLapsRepository,
                cardOrderRepository,
            )
        }

    @Test
    fun `FFBクリッピングの受信だけで対応カードを有効にして状態を反映する`() =
        runTest {
            val flow = MutableSharedFlow<AceWindowsFfbClippingData>()
            every { overallPositionRepository.overallPositionStream() } returns emptyFlow()
            every { gapRepository.carGapStream() } returns emptyFlow()
            every { fuelRepository.fuelStream() } returns emptyFlow()
            every { flagRepository.flagStream() } returns emptyFlow()
            every { statusRepository.statusStream() } returns emptyFlow()
            every { tyreCarcassTemperatureRepository.tyreCarcassTemperatureStream() } returns emptyFlow()
            every { brakeTemperatureRepository.brakeTemperatureStream() } returns emptyFlow()
            every { ffbClippingRepository.ffbClippingStream() } returns flow
            every { vehicleApproachRepository.vehicleApproachStream() } returns emptyFlow()
            every { bestLapTimeRepository.myBestLapStream() } returns emptyFlow()
            every { remainingFuelLapsRepository.remainingFuelLapsStream() } returns emptyFlow()
            every { cardOrderRepository.observeCardOrder() } returns MutableStateFlow(emptyList())
            val viewModel = createViewModel()
            viewModel.uiState.first()
            testScheduler.runCurrent()

            val data = AceWindowsFfbClippingData(ffbStrength = 0.5f)
            flow.emit(data)
            testScheduler.runCurrent()
            val state = viewModel.uiState.first()

            assertEquals(data, state.aceWindows.ffbClipping)
            assertEquals(
                setOf(AceWindowsDebugStateCardKey.SIMULATOR, AceWindowsDebugStateCardKey.FFB_CLIPPING),
                state.enabledCardKeys,
            )
            verify(exactly = 1) { overallPositionRepository.overallPositionStream() }
            verify(exactly = 1) { gapRepository.carGapStream() }
            verify(exactly = 1) { fuelRepository.fuelStream() }
            verify(exactly = 1) { flagRepository.flagStream() }
            verify(exactly = 1) { statusRepository.statusStream() }
            verify(exactly = 1) { tyreCarcassTemperatureRepository.tyreCarcassTemperatureStream() }
            verify(exactly = 1) { brakeTemperatureRepository.brakeTemperatureStream() }
            verify(exactly = 1) { ffbClippingRepository.ffbClippingStream() }
            verify(exactly = 1) { vehicleApproachRepository.vehicleApproachStream() }
            verify(exactly = 1) { bestLapTimeRepository.myBestLapStream() }
            verify(exactly = 1) { remainingFuelLapsRepository.remainingFuelLapsStream() }
            verify(exactly = 1) { cardOrderRepository.observeCardOrder() }
            confirmVerified(
                overallPositionRepository,
                gapRepository,
                fuelRepository,
                flagRepository,
                statusRepository,
                tyreCarcassTemperatureRepository,
                brakeTemperatureRepository,
                ffbClippingRepository,
                vehicleApproachRepository,
                bestLapTimeRepository,
                remainingFuelLapsRepository,
                cardOrderRepository,
            )
        }

    @Test
    fun `周辺車両の受信だけで対応カードを有効にして状態を反映する`() =
        runTest {
            val flow = MutableSharedFlow<AceWindowsVehicleApproachData>()
            every { overallPositionRepository.overallPositionStream() } returns emptyFlow()
            every { gapRepository.carGapStream() } returns emptyFlow()
            every { fuelRepository.fuelStream() } returns emptyFlow()
            every { flagRepository.flagStream() } returns emptyFlow()
            every { statusRepository.statusStream() } returns emptyFlow()
            every { tyreCarcassTemperatureRepository.tyreCarcassTemperatureStream() } returns emptyFlow()
            every { brakeTemperatureRepository.brakeTemperatureStream() } returns emptyFlow()
            every { ffbClippingRepository.ffbClippingStream() } returns emptyFlow()
            every { vehicleApproachRepository.vehicleApproachStream() } returns flow
            every { bestLapTimeRepository.myBestLapStream() } returns emptyFlow()
            every { remainingFuelLapsRepository.remainingFuelLapsStream() } returns emptyFlow()
            every { cardOrderRepository.observeCardOrder() } returns MutableStateFlow(emptyList())
            val viewModel = createViewModel()
            viewModel.uiState.first()
            testScheduler.runCurrent()

            val data = AceWindowsVehicleApproachData(nearbyVehicles = emptyList())
            flow.emit(data)
            testScheduler.runCurrent()
            val state = viewModel.uiState.first()

            assertEquals(data, state.aceWindows.vehicleApproach)
            assertEquals(
                setOf(AceWindowsDebugStateCardKey.SIMULATOR, AceWindowsDebugStateCardKey.SIDE_BY_SIDE_VEHICLES),
                state.enabledCardKeys,
            )
            verify(exactly = 1) { overallPositionRepository.overallPositionStream() }
            verify(exactly = 1) { gapRepository.carGapStream() }
            verify(exactly = 1) { fuelRepository.fuelStream() }
            verify(exactly = 1) { flagRepository.flagStream() }
            verify(exactly = 1) { statusRepository.statusStream() }
            verify(exactly = 1) { tyreCarcassTemperatureRepository.tyreCarcassTemperatureStream() }
            verify(exactly = 1) { brakeTemperatureRepository.brakeTemperatureStream() }
            verify(exactly = 1) { ffbClippingRepository.ffbClippingStream() }
            verify(exactly = 1) { vehicleApproachRepository.vehicleApproachStream() }
            verify(exactly = 1) { bestLapTimeRepository.myBestLapStream() }
            verify(exactly = 1) { remainingFuelLapsRepository.remainingFuelLapsStream() }
            verify(exactly = 1) { cardOrderRepository.observeCardOrder() }
            confirmVerified(
                overallPositionRepository,
                gapRepository,
                fuelRepository,
                flagRepository,
                statusRepository,
                tyreCarcassTemperatureRepository,
                brakeTemperatureRepository,
                ffbClippingRepository,
                vehicleApproachRepository,
                bestLapTimeRepository,
                remainingFuelLapsRepository,
                cardOrderRepository,
            )
        }

    @Test
    fun `ベストラップの受信だけで対応カードを有効にして状態を反映する`() =
        runTest {
            val flow = MutableSharedFlow<AceWindowsMyBestLapData>()
            every { overallPositionRepository.overallPositionStream() } returns emptyFlow()
            every { gapRepository.carGapStream() } returns emptyFlow()
            every { fuelRepository.fuelStream() } returns emptyFlow()
            every { flagRepository.flagStream() } returns emptyFlow()
            every { statusRepository.statusStream() } returns emptyFlow()
            every { tyreCarcassTemperatureRepository.tyreCarcassTemperatureStream() } returns emptyFlow()
            every { brakeTemperatureRepository.brakeTemperatureStream() } returns emptyFlow()
            every { ffbClippingRepository.ffbClippingStream() } returns emptyFlow()
            every { vehicleApproachRepository.vehicleApproachStream() } returns emptyFlow()
            every { bestLapTimeRepository.myBestLapStream() } returns flow
            every { remainingFuelLapsRepository.remainingFuelLapsStream() } returns emptyFlow()
            every { cardOrderRepository.observeCardOrder() } returns MutableStateFlow(emptyList())
            val viewModel = createViewModel()
            viewModel.uiState.first()
            testScheduler.runCurrent()

            val data = AceWindowsMyBestLapData(bestLapTimeMs = 83_456)
            flow.emit(data)
            testScheduler.runCurrent()
            val state = viewModel.uiState.first()

            assertEquals(data, state.aceWindows.bestLapTime)
            assertEquals(
                setOf(AceWindowsDebugStateCardKey.SIMULATOR, AceWindowsDebugStateCardKey.BEST_LAP),
                state.enabledCardKeys,
            )
            verify(exactly = 1) { overallPositionRepository.overallPositionStream() }
            verify(exactly = 1) { gapRepository.carGapStream() }
            verify(exactly = 1) { fuelRepository.fuelStream() }
            verify(exactly = 1) { flagRepository.flagStream() }
            verify(exactly = 1) { statusRepository.statusStream() }
            verify(exactly = 1) { tyreCarcassTemperatureRepository.tyreCarcassTemperatureStream() }
            verify(exactly = 1) { brakeTemperatureRepository.brakeTemperatureStream() }
            verify(exactly = 1) { ffbClippingRepository.ffbClippingStream() }
            verify(exactly = 1) { vehicleApproachRepository.vehicleApproachStream() }
            verify(exactly = 1) { bestLapTimeRepository.myBestLapStream() }
            verify(exactly = 1) { remainingFuelLapsRepository.remainingFuelLapsStream() }
            verify(exactly = 1) { cardOrderRepository.observeCardOrder() }
            confirmVerified(
                overallPositionRepository,
                gapRepository,
                fuelRepository,
                flagRepository,
                statusRepository,
                tyreCarcassTemperatureRepository,
                brakeTemperatureRepository,
                ffbClippingRepository,
                vehicleApproachRepository,
                bestLapTimeRepository,
                remainingFuelLapsRepository,
                cardOrderRepository,
            )
        }

    @Test
    fun `燃料残り周数の受信だけで対応カードを有効にして状態を反映する`() =
        runTest {
            val flow = MutableSharedFlow<AceWindowsRemainingFuelLapsData>()
            every { overallPositionRepository.overallPositionStream() } returns emptyFlow()
            every { gapRepository.carGapStream() } returns emptyFlow()
            every { fuelRepository.fuelStream() } returns emptyFlow()
            every { flagRepository.flagStream() } returns emptyFlow()
            every { statusRepository.statusStream() } returns emptyFlow()
            every { tyreCarcassTemperatureRepository.tyreCarcassTemperatureStream() } returns emptyFlow()
            every { brakeTemperatureRepository.brakeTemperatureStream() } returns emptyFlow()
            every { ffbClippingRepository.ffbClippingStream() } returns emptyFlow()
            every { vehicleApproachRepository.vehicleApproachStream() } returns emptyFlow()
            every { bestLapTimeRepository.myBestLapStream() } returns emptyFlow()
            every { remainingFuelLapsRepository.remainingFuelLapsStream() } returns flow
            every { cardOrderRepository.observeCardOrder() } returns MutableStateFlow(emptyList())
            val viewModel = createViewModel()
            viewModel.uiState.first()
            testScheduler.runCurrent()

            val data = AceWindowsRemainingFuelLapsData(remainingLaps = 3.5f)
            flow.emit(data)
            testScheduler.runCurrent()
            val state = viewModel.uiState.first()

            assertEquals(data, state.aceWindows.remainingFuelLaps)
            assertEquals(
                setOf(AceWindowsDebugStateCardKey.SIMULATOR, AceWindowsDebugStateCardKey.FUEL_CONSUMPTION),
                state.enabledCardKeys,
            )
            verify(exactly = 1) { overallPositionRepository.overallPositionStream() }
            verify(exactly = 1) { gapRepository.carGapStream() }
            verify(exactly = 1) { fuelRepository.fuelStream() }
            verify(exactly = 1) { flagRepository.flagStream() }
            verify(exactly = 1) { statusRepository.statusStream() }
            verify(exactly = 1) { tyreCarcassTemperatureRepository.tyreCarcassTemperatureStream() }
            verify(exactly = 1) { brakeTemperatureRepository.brakeTemperatureStream() }
            verify(exactly = 1) { ffbClippingRepository.ffbClippingStream() }
            verify(exactly = 1) { vehicleApproachRepository.vehicleApproachStream() }
            verify(exactly = 1) { bestLapTimeRepository.myBestLapStream() }
            verify(exactly = 1) { remainingFuelLapsRepository.remainingFuelLapsStream() }
            verify(exactly = 1) { cardOrderRepository.observeCardOrder() }
            confirmVerified(
                overallPositionRepository,
                gapRepository,
                fuelRepository,
                flagRepository,
                statusRepository,
                tyreCarcassTemperatureRepository,
                brakeTemperatureRepository,
                ffbClippingRepository,
                vehicleApproachRepository,
                bestLapTimeRepository,
                remainingFuelLapsRepository,
                cardOrderRepository,
            )
        }

    @Test
    fun `全ストリームを集約し更新しても受信済みカードを維持する`() =
        runTest {
            val flow = MutableStateFlow(AceWindowsFuelData(remainingPercent = FuelPercent(50.0)))
            every { overallPositionRepository.overallPositionStream() } returns
                MutableStateFlow(AceWindowsOverallPositionData(3, 20))
            every { gapRepository.carGapStream() } returns MutableStateFlow(AceWindowsCarGapData(1.26f, -2.34f))
            every { fuelRepository.fuelStream() } returns flow
            every { flagRepository.flagStream() } returns
                MutableStateFlow(AceWindowsFlagData(flag = AceWindowsFlagType.GREEN_FLAG))
            every { statusRepository.statusStream() } returns
                MutableStateFlow(AceWindowsStatusData(AceWindowsStatusType.LIVE, AceWindowsCarLocation.TRACK))
            every { tyreCarcassTemperatureRepository.tyreCarcassTemperatureStream() } returns
                MutableStateFlow(AceWindowsTyreCarcassTemperatureData(wheels = emptyMap()))
            every { brakeTemperatureRepository.brakeTemperatureStream() } returns
                MutableStateFlow(AceWindowsBrakeTemperatureData(wheels = emptyMap()))
            every { ffbClippingRepository.ffbClippingStream() } returns
                MutableStateFlow(AceWindowsFfbClippingData(ffbStrength = 1.0f))
            every { vehicleApproachRepository.vehicleApproachStream() } returns
                MutableStateFlow(AceWindowsVehicleApproachData(nearbyVehicles = emptyList()))
            every { bestLapTimeRepository.myBestLapStream() } returns
                MutableStateFlow(AceWindowsMyBestLapData(bestLapTimeMs = 83_456))
            every { remainingFuelLapsRepository.remainingFuelLapsStream() } returns
                MutableStateFlow(AceWindowsRemainingFuelLapsData(remainingLaps = 3.5f))
            every { cardOrderRepository.observeCardOrder() } returns MutableStateFlow(emptyList())
            val viewModel = createViewModel()
            viewModel.uiState.first()
            testScheduler.runCurrent()

            assertEquals(aceWindowsSupportedCardKeys, viewModel.uiState.first().enabledCardKeys)
            assertEquals(
                AceWindowsDebugState(
                    gap = AceWindowsCarGapData(1.26f, -2.34f),
                    overallPosition = AceWindowsOverallPositionData(3, 20),
                    fuel = AceWindowsFuelData(remainingPercent = FuelPercent(50.0)),
                    flag = AceWindowsFlagData(flag = AceWindowsFlagType.GREEN_FLAG),
                    status = AceWindowsStatusData(AceWindowsStatusType.LIVE, AceWindowsCarLocation.TRACK),
                    tyreCarcassTemperature = AceWindowsTyreCarcassTemperatureData(wheels = emptyMap()),
                    brakeTemperature = AceWindowsBrakeTemperatureData(wheels = emptyMap()),
                    ffbClipping = AceWindowsFfbClippingData(ffbStrength = 1.0f),
                    vehicleApproach = AceWindowsVehicleApproachData(nearbyVehicles = emptyList()),
                    bestLapTime = AceWindowsMyBestLapData(bestLapTimeMs = 83_456),
                    remainingFuelLaps = AceWindowsRemainingFuelLapsData(remainingLaps = 3.5f),
                ),
                viewModel.uiState.first().aceWindows,
            )
            flow.update { AceWindowsFuelData(remainingPercent = FuelPercent(42.0)) }
            testScheduler.runCurrent()
            assertEquals(
                FuelPercent(42.0),
                viewModel.uiState
                    .first()
                    .aceWindows.fuel
                    ?.remainingPercent,
            )
            assertEquals(aceWindowsSupportedCardKeys, viewModel.uiState.first().enabledCardKeys)
            verify(exactly = 1) { overallPositionRepository.overallPositionStream() }
            verify(exactly = 1) { gapRepository.carGapStream() }
            verify(exactly = 1) { fuelRepository.fuelStream() }
            verify(exactly = 1) { flagRepository.flagStream() }
            verify(exactly = 1) { statusRepository.statusStream() }
            verify(exactly = 1) { tyreCarcassTemperatureRepository.tyreCarcassTemperatureStream() }
            verify(exactly = 1) { brakeTemperatureRepository.brakeTemperatureStream() }
            verify(exactly = 1) { ffbClippingRepository.ffbClippingStream() }
            verify(exactly = 1) { vehicleApproachRepository.vehicleApproachStream() }
            verify(exactly = 1) { bestLapTimeRepository.myBestLapStream() }
            verify(exactly = 1) { remainingFuelLapsRepository.remainingFuelLapsStream() }
            verify(exactly = 1) { cardOrderRepository.observeCardOrder() }
            confirmVerified(
                overallPositionRepository,
                gapRepository,
                fuelRepository,
                flagRepository,
                statusRepository,
                tyreCarcassTemperatureRepository,
                brakeTemperatureRepository,
                ffbClippingRepository,
                vehicleApproachRepository,
                bestLapTimeRepository,
                remainingFuelLapsRepository,
                cardOrderRepository,
            )
        }

    @Test
    fun `保存済み順序の非対応カードを除外して不足するACEカードを補完する`() =
        runTest {
            every { overallPositionRepository.overallPositionStream() } returns emptyFlow()
            every { gapRepository.carGapStream() } returns emptyFlow()
            every { fuelRepository.fuelStream() } returns emptyFlow()
            every { flagRepository.flagStream() } returns emptyFlow()
            every { statusRepository.statusStream() } returns emptyFlow()
            every { tyreCarcassTemperatureRepository.tyreCarcassTemperatureStream() } returns emptyFlow()
            every { brakeTemperatureRepository.brakeTemperatureStream() } returns emptyFlow()
            every { ffbClippingRepository.ffbClippingStream() } returns emptyFlow()
            every { vehicleApproachRepository.vehicleApproachStream() } returns emptyFlow()
            every { bestLapTimeRepository.myBestLapStream() } returns emptyFlow()
            every { remainingFuelLapsRepository.remainingFuelLapsStream() } returns emptyFlow()
            val persisted =
                MutableStateFlow(listOf("BEST_LAP", "VEHICLE_CLASS"))
            every { cardOrderRepository.observeCardOrder() } returns persisted
            val viewModel = createViewModel()
            viewModel.uiState.first()
            testScheduler.runCurrent()

            assertEquals(
                listOf(AceWindowsDebugStateCardKey.BEST_LAP) +
                    defaultDebugStateCardOrder.filter { it != AceWindowsDebugStateCardKey.BEST_LAP },
                viewModel.uiState.first().cardOrder,
            )
            persisted.update { defaultDebugStateCardOrder.reversed().map { it.name } }
            testScheduler.runCurrent()
            assertEquals(defaultDebugStateCardOrder.reversed(), viewModel.uiState.first().cardOrder)
            verify(exactly = 1) { overallPositionRepository.overallPositionStream() }
            verify(exactly = 1) { gapRepository.carGapStream() }
            verify(exactly = 1) { fuelRepository.fuelStream() }
            verify(exactly = 1) { flagRepository.flagStream() }
            verify(exactly = 1) { statusRepository.statusStream() }
            verify(exactly = 1) { tyreCarcassTemperatureRepository.tyreCarcassTemperatureStream() }
            verify(exactly = 1) { brakeTemperatureRepository.brakeTemperatureStream() }
            verify(exactly = 1) { ffbClippingRepository.ffbClippingStream() }
            verify(exactly = 1) { vehicleApproachRepository.vehicleApproachStream() }
            verify(exactly = 1) { bestLapTimeRepository.myBestLapStream() }
            verify(exactly = 1) { remainingFuelLapsRepository.remainingFuelLapsStream() }
            verify(exactly = 1) { cardOrderRepository.observeCardOrder() }
            confirmVerified(
                overallPositionRepository,
                gapRepository,
                fuelRepository,
                flagRepository,
                statusRepository,
                tyreCarcassTemperatureRepository,
                brakeTemperatureRepository,
                ffbClippingRepository,
                vehicleApproachRepository,
                bestLapTimeRepository,
                remainingFuelLapsRepository,
                cardOrderRepository,
            )
        }

    @Test
    fun `moveCardは即座に順序を反映して保存し保存前の通知でも巻き戻らない`() =
        runTest {
            every { overallPositionRepository.overallPositionStream() } returns emptyFlow()
            every { gapRepository.carGapStream() } returns emptyFlow()
            every { fuelRepository.fuelStream() } returns emptyFlow()
            every { flagRepository.flagStream() } returns emptyFlow()
            every { statusRepository.statusStream() } returns emptyFlow()
            every { tyreCarcassTemperatureRepository.tyreCarcassTemperatureStream() } returns emptyFlow()
            every { brakeTemperatureRepository.brakeTemperatureStream() } returns emptyFlow()
            every { ffbClippingRepository.ffbClippingStream() } returns emptyFlow()
            every { vehicleApproachRepository.vehicleApproachStream() } returns emptyFlow()
            every { bestLapTimeRepository.myBestLapStream() } returns emptyFlow()
            every { remainingFuelLapsRepository.remainingFuelLapsStream() } returns emptyFlow()
            val persisted = MutableStateFlow(emptyList<String>())
            every { cardOrderRepository.observeCardOrder() } returns persisted
            val viewModel = createViewModel()
            viewModel.uiState.first()
            testScheduler.runCurrent()
            val expected = defaultDebugStateCardOrder.toMutableList().apply { add(2, removeAt(0)) }

            viewModel.moveCard(0, 2)
            testScheduler.runCurrent()
            assertEquals(expected, viewModel.uiState.first().cardOrder)
            persisted.update { defaultDebugStateCardOrder.reversed().map { it.name } }
            testScheduler.runCurrent()
            assertEquals(expected, viewModel.uiState.first().cardOrder)
            verify(exactly = 1) { overallPositionRepository.overallPositionStream() }
            verify(exactly = 1) { gapRepository.carGapStream() }
            verify(exactly = 1) { fuelRepository.fuelStream() }
            verify(exactly = 1) { flagRepository.flagStream() }
            verify(exactly = 1) { statusRepository.statusStream() }
            verify(exactly = 1) { tyreCarcassTemperatureRepository.tyreCarcassTemperatureStream() }
            verify(exactly = 1) { brakeTemperatureRepository.brakeTemperatureStream() }
            verify(exactly = 1) { ffbClippingRepository.ffbClippingStream() }
            verify(exactly = 1) { vehicleApproachRepository.vehicleApproachStream() }
            verify(exactly = 1) { bestLapTimeRepository.myBestLapStream() }
            verify(exactly = 1) { remainingFuelLapsRepository.remainingFuelLapsStream() }
            verify(exactly = 1) { cardOrderRepository.observeCardOrder() }
            coVerify(exactly = 1) { cardOrderRepository.saveCardOrder(expected.map { it.name }) }
            confirmVerified(
                overallPositionRepository,
                gapRepository,
                fuelRepository,
                flagRepository,
                statusRepository,
                tyreCarcassTemperatureRepository,
                brakeTemperatureRepository,
                ffbClippingRepository,
                vehicleApproachRepository,
                bestLapTimeRepository,
                remainingFuelLapsRepository,
                cardOrderRepository,
            )
        }

    @Test
    fun `読み上げ要求が失敗しても記録して例外を伝播させない`() =
        runTest {
            val error = IOException("fail")
            val errorCapture = Class.forName("kurou.kodriver.domain.ErrorCaptureKt").kotlin
            mockkStatic(errorCapture)
            every { captureError(error) } returns Unit
            every { overallPositionRepository.overallPositionStream() } returns emptyFlow()
            every { gapRepository.carGapStream() } returns emptyFlow()
            every { fuelRepository.fuelStream() } returns emptyFlow()
            every { flagRepository.flagStream() } returns emptyFlow()
            every { statusRepository.statusStream() } returns emptyFlow()
            every { tyreCarcassTemperatureRepository.tyreCarcassTemperatureStream() } returns emptyFlow()
            every { brakeTemperatureRepository.brakeTemperatureStream() } returns emptyFlow()
            every { ffbClippingRepository.ffbClippingStream() } returns emptyFlow()
            every { vehicleApproachRepository.vehicleApproachStream() } returns emptyFlow()
            every { bestLapTimeRepository.myBestLapStream() } returns emptyFlow()
            every { remainingFuelLapsRepository.remainingFuelLapsStream() } returns emptyFlow()
            every { cardOrderRepository.observeCardOrder() } returns MutableStateFlow(emptyList())
            val keys = ReadoutItemKey.topLevelEntriesOf(Simulator.AceWindows)
            val request = DebugReadoutRequest(Simulator.AceWindows, keys.first(), "入力")
            coEvery { requestDebugReadout(request) } throws error
            try {
                val viewModel = createViewModel()
                viewModel.updateDebugReadoutText("入力")

                viewModel.requestReadout()

                verify(exactly = 1) { captureError(error) }
            } finally {
                unmockkStatic(errorCapture)
            }
            coVerify(exactly = 1) { requestDebugReadout(request) }
            verify(exactly = 1) { overallPositionRepository.overallPositionStream() }
            verify(exactly = 1) { gapRepository.carGapStream() }
            verify(exactly = 1) { fuelRepository.fuelStream() }
            verify(exactly = 1) { flagRepository.flagStream() }
            verify(exactly = 1) { statusRepository.statusStream() }
            verify(exactly = 1) { tyreCarcassTemperatureRepository.tyreCarcassTemperatureStream() }
            verify(exactly = 1) { brakeTemperatureRepository.brakeTemperatureStream() }
            verify(exactly = 1) { ffbClippingRepository.ffbClippingStream() }
            verify(exactly = 1) { vehicleApproachRepository.vehicleApproachStream() }
            verify(exactly = 1) { bestLapTimeRepository.myBestLapStream() }
            verify(exactly = 1) { remainingFuelLapsRepository.remainingFuelLapsStream() }
            verify(exactly = 1) { cardOrderRepository.observeCardOrder() }
            confirmVerified(
                requestDebugReadout,
                overallPositionRepository,
                gapRepository,
                fuelRepository,
                flagRepository,
                statusRepository,
                tyreCarcassTemperatureRepository,
                brakeTemperatureRepository,
                ffbClippingRepository,
                vehicleApproachRepository,
                bestLapTimeRepository,
                remainingFuelLapsRepository,
                cardOrderRepository,
            )
        }
}
