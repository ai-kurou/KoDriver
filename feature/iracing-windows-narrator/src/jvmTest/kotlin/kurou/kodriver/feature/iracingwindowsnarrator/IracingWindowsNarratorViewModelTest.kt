package kurou.kodriver.feature.iracingwindowsnarrator

import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveResolvedAutoReadoutOrderUseCase
import kurou.kodriver.domain.debug.model.DebugReadoutRequest
import kurou.kodriver.domain.debug.usecase.ObserveDebugReadoutRequestUseCase
import kurou.kodriver.domain.engine.IracingWindowsEngineWarningSpeechEvent
import kurou.kodriver.domain.engine.IracingWindowsFfbClippingSpeechEvent
import kurou.kodriver.domain.engine.IracingWindowsFlagSpeechEvent
import kurou.kodriver.domain.engine.IracingWindowsIncidentPointSpeechEvent
import kurou.kodriver.domain.engine.IracingWindowsManualReadoutText
import kurou.kodriver.domain.engine.IracingWindowsMyBestLapSpeechEvent
import kurou.kodriver.domain.engine.IracingWindowsPitLimiterSpeechEvent
import kurou.kodriver.domain.engine.IracingWindowsRemainingFuelLapsSpeechEvent
import kurou.kodriver.domain.engine.IracingWindowsRemainingFuelSpeechEvent
import kurou.kodriver.domain.engine.IracingWindowsVehicleApproachSpeechEvent
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsCarLeftRight
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsEngineWarningData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsEngineWarningType
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagReadoutTextKey
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagType
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsIncidentCountData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsIncidentPointTarget
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsPitLimiterData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsSessionState
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsStatusData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsTelemetryData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsVehicleApproachData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsVehicleApproachReadoutTextKey
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsEngineWarningReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsFfbClippingReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsFlagReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsIncidentPointReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsManualReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsMyBestLapReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsPitLimiterReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsRemainingFuelLapsReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsRemainingFuelReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsVehicleApproachReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsEngineWarningEnabledStatesUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsEngineWarningUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsFlagEnabledStatesUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsFlagUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsIncidentCountUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsIncidentPointTargetUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsPitLimiterUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsRemainingFuelLapsThresholdLapsUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsRemainingFuelThresholdPercentUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsStatusUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsTelemetryUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsVehicleApproachEnabledStatesUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsVehicleApproachSkipFirstLapUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsVehicleApproachSustainedDurationUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsVehicleApproachUseCase
import kurou.kodriver.domain.manualreadout.model.ManualReadoutItemRequest
import kurou.kodriver.domain.manualreadout.model.ManualReadoutRequest
import kurou.kodriver.domain.manualreadout.usecase.NotifyManualReadoutItemSpokenUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutHotkeyPressesUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutItemRequestsUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutRequestsUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutSetsUseCase
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.model.manualReadoutNoDataText
import kurou.kodriver.domain.model.registerIracingWindowsReadoutItemKeys
import kurou.kodriver.domain.telemetrylog.model.NarrationSource
import kurou.kodriver.domain.usecase.ObserveQueueEnabledStatesUseCase
import kurou.kodriver.domain.usecase.ObserveSelectedSimulatorUseCase
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

@OptIn(ExperimentalCoroutinesApi::class)
@Suppress("TooManyFunctions")
class IracingWindowsNarratorViewModelTest {
    private val selected = MutableStateFlow(Simulator.IracingWindows)
    private val flags = MutableSharedFlow<IracingWindowsFlagData>()
    private val listStates = MutableStateFlow<Map<ReadoutItemKey, Boolean>>(emptyMap())
    private val detailStates = MutableStateFlow<Map<ReadoutItemKey, Boolean>>(emptyMap())
    private val order = listOf<ReadoutItemKey>(IracingWindowsReadoutItemKey.Flag.Root)
    private val queue = mapOf<ReadoutItemKey, Boolean>(IracingWindowsReadoutItemKey.Flag.Root to true)
    private val processor: IracingWindowsNarratorEventProcessor = mockk()
    private val vehicleApproaches = MutableSharedFlow<IracingWindowsVehicleApproachData>()
    private val vehicleStates = MutableStateFlow<Map<ReadoutItemKey, Boolean>>(emptyMap())
    private val observeVehicle: ObserveIracingWindowsVehicleApproachUseCase = mockk()
    private val observeVehicleStates: ObserveIracingWindowsVehicleApproachEnabledStatesUseCase = mockk()
    private val observeDuration: ObserveIracingWindowsVehicleApproachSustainedDurationUseCase = mockk()
    private val observeSkipFirstLap: ObserveIracingWindowsVehicleApproachSkipFirstLapUseCase = mockk()
    private val skipFirstLap = MutableStateFlow(true)
    private var nowMs = 1234L
    private val telemetry = MutableSharedFlow<IracingWindowsTelemetryData>()
    private val observeTelemetry: ObserveIracingWindowsTelemetryUseCase = mockk()

    private val observeFuelThreshold: ObserveIracingWindowsRemainingFuelThresholdPercentUseCase = mockk()

    private val statuses = MutableSharedFlow<IracingWindowsStatusData>()
    private val observeStatus: ObserveIracingWindowsStatusUseCase = mockk()
    private val observeFuelLapsThreshold: ObserveIracingWindowsRemainingFuelLapsThresholdLapsUseCase = mockk()

    private val observeSelected: ObserveSelectedSimulatorUseCase = mockk()
    private val requests = MutableSharedFlow<ManualReadoutRequest>()
    private val hotkeyPresses = MutableSharedFlow<ManualReadoutRequest>()
    private val observeRequests: ObserveManualReadoutRequestsUseCase = mockk()
    private val observeHotkeys: ObserveManualReadoutHotkeyPressesUseCase = mockk()
    private val observeSets: ObserveManualReadoutSetsUseCase = mockk()
    private val observeFlag: ObserveIracingWindowsFlagUseCase = mockk()
    private val itemRequests = MutableSharedFlow<ManualReadoutItemRequest>()
    private val observeItemRequests: ObserveManualReadoutItemRequestsUseCase = mockk()
    private val notifySpoken: NotifyManualReadoutItemSpokenUseCase = mockk()
    private val observeFlagStates: ObserveIracingWindowsFlagEnabledStatesUseCase = mockk()
    private val observeListStates: ObserveAutoReadoutEnabledStatesUseCase = mockk()
    private val observeOrder: ObserveResolvedAutoReadoutOrderUseCase = mockk()
    private val observeQueue: ObserveQueueEnabledStatesUseCase = mockk()
    private val debugRequests = MutableSharedFlow<DebugReadoutRequest>()
    private val observeDebugRequests: ObserveDebugReadoutRequestUseCase = mockk()

    private val engineWarnings = MutableSharedFlow<IracingWindowsEngineWarningData>()
    private val engineWarningStates = MutableStateFlow<Map<ReadoutItemKey, Boolean>>(emptyMap())
    private val observeEngineWarning: ObserveIracingWindowsEngineWarningUseCase = mockk()
    private val observeEngineWarningStates: ObserveIracingWindowsEngineWarningEnabledStatesUseCase = mockk()

    private val incidentCounts = MutableSharedFlow<IracingWindowsIncidentCountData>()
    private val observeIncidentCount: ObserveIracingWindowsIncidentCountUseCase = mockk()

    private val incidentTarget = MutableStateFlow(IracingWindowsIncidentPointTarget.TEAM)
    private val observeIncidentTarget: ObserveIracingWindowsIncidentPointTargetUseCase = mockk()

    private val pitLimiters = MutableSharedFlow<IracingWindowsPitLimiterData>()
    private val observePitLimiter: ObserveIracingWindowsPitLimiterUseCase = mockk()

    private fun flagData(vararg types: IracingWindowsFlagType) = IracingWindowsFlagData(types.toSet())

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        registerIracingWindowsReadoutItemKeys()
        every { observeSelected() } returns selected
        every { observePitLimiter() } returns pitLimiters
        every { observeRequests() } returns requests
        every { observeHotkeys() } returns hotkeyPresses
        every { observeFlag() } returns flags
        every { observeItemRequests() } returns itemRequests
        every { observeTelemetry() } returns telemetry
        every { observeFuelThreshold() } returns flowOf(30)
        every { observeFlagStates() } returns detailStates
        every { observeStatus() } returns statuses
        every { observeFuelLapsThreshold() } returns flowOf(3)
        every { observeEngineWarning() } returns engineWarnings
        every { observeEngineWarningStates() } returns engineWarningStates
        every { observeIncidentCount() } returns incidentCounts
        every { observeIncidentTarget() } returns incidentTarget
        every { observeVehicle() } returns vehicleApproaches
        every { observeVehicleStates() } returns vehicleStates
        every { observeDuration() } returns flowOf(4)
        every { observeSkipFirstLap() } returns skipFirstLap
        every { observeListStates(Simulator.IracingWindows.id) } returns listStates
        every { observeListStates(Simulator.LmuWindows.id) } returns listStates
        every { observeOrder(Simulator.IracingWindows) } returns flowOf(order)
        every { observeOrder(Simulator.LmuWindows) } returns flowOf(emptyList())
        every { observeQueue() } returns flowOf(queue)
        every { observeDebugRequests() } returns debugRequests
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() =
        IracingWindowsNarratorViewModel(
            flagUseCases =
                IracingWindowsFlagUseCases(
                    observeFlag,
                    observeFlagStates,
                    DetermineIracingWindowsFlagReadoutUseCase(),
                ),
            vehicleApproachUseCases =
                IracingWindowsVehicleApproachUseCases(
                    observeVehicle,
                    observeVehicleStates,
                    observeDuration,
                    DetermineIracingWindowsVehicleApproachReadoutUseCase(),
                    observeSkipFirstLap,
                ),
            drivingUseCases =
                IracingWindowsDrivingUseCases(
                    observeTelemetry,
                    DetermineIracingWindowsMyBestLapReadoutUseCase(),
                    observeFuelThreshold,
                    DetermineIracingWindowsRemainingFuelReadoutUseCase(),
                    IracingWindowsEngineWarningUseCases(
                        observeEngineWarning,
                        observeEngineWarningStates,
                        DetermineIracingWindowsEngineWarningReadoutUseCase(),
                    ),
                    IracingWindowsIncidentPointUseCases(
                        observeIncidentCount,
                        DetermineIracingWindowsIncidentPointReadoutUseCase(),
                        observeIncidentTarget,
                    ),
                    IracingWindowsRemainingFuelLapsUseCases(
                        observeStatus,
                        observeFuelLapsThreshold,
                        DetermineIracingWindowsRemainingFuelLapsReadoutUseCase(),
                    ),
                    DetermineIracingWindowsFfbClippingReadoutUseCase(),
                    IracingWindowsPitLimiterUseCases(
                        observePitLimiter,
                        DetermineIracingWindowsPitLimiterReadoutUseCase(),
                    ),
                ),
            readoutListUseCases =
                IracingWindowsReadoutListUseCases(
                    observeSelected,
                    observeListStates,
                    observeOrder,
                    observeQueue,
                ),
            manualReadoutUseCases =
                IracingWindowsManualReadoutUseCases(
                    observeRequests,
                    observeHotkeys,
                    observeSets,
                    observeItemRequests,
                    notifySpoken,
                    DetermineIracingWindowsManualReadoutUseCase(),
                    observeDebugRequests,
                ),
            eventProcessor = processor,
            currentTimeMs = { nowMs },
        )

    private fun expectProcess(
        previous: IracingWindowsFlagData?,
        current: IracingWindowsFlagData,
        events: List<IracingWindowsFlagSpeechEvent>,
    ) {
        coEvery { processor.processFlag(previous, current, events, order, queue, 1234L) } just Runs
    }

    private fun verifyProcess(
        previous: IracingWindowsFlagData?,
        current: IracingWindowsFlagData,
        events: List<IracingWindowsFlagSpeechEvent>,
    ) = coVerify(exactly = 1) { processor.processFlag(previous, current, events, order, queue, 1234L) }

    @Test
    fun `新しく立ったフラッグを読み上げ項目の設定に従って処理へ渡す`() =
        runTest {
            val none = flagData()
            val green = flagData(IracingWindowsFlagType.GREEN)
            val greenBlue = flagData(IracingWindowsFlagType.GREEN, IracingWindowsFlagType.BLUE)
            val greenEvent = IracingWindowsFlagSpeechEvent(IracingWindowsFlagReadoutTextKey.GREEN)
            val blueEvent = IracingWindowsFlagSpeechEvent(IracingWindowsFlagReadoutTextKey.BLUE)
            expectProcess(null, none, emptyList())
            expectProcess(none, green, listOf(greenEvent))
            expectProcess(green, greenBlue, listOf(blueEvent))
            expectProcess(greenBlue, none, emptyList())
            createViewModel()

            flags.emit(none)
            flags.emit(green)
            // 詳細のスイッチで個別のフラッグを無効にすると、そのフラッグは読み上げない。
            detailStates.value = mapOf(IracingWindowsReadoutItemKey.Flag.GreenFlag to false)
            flags.emit(greenBlue)
            flags.emit(none)

            verifyProcess(null, none, emptyList())
            verifyProcess(none, green, listOf(greenEvent))
            verifyProcess(green, greenBlue, listOf(blueEvent))
            verifyProcess(greenBlue, none, emptyList())
            verify(exactly = 1) { observeSelected() }
            confirmVerified(processor, observeSelected)
        }

    @Test
    fun `自己ベストラップの更新を処理へ渡し選択が外れると状態を破棄する`() =
        runTest {
            fun data(best: Float) = IracingWindowsTelemetryData(0f, 0f, 0, 2, 1, 0f, best, 0f, 0f)
            val unmeasured = data(-1f)
            val best = data(83f)
            val event = IracingWindowsMyBestLapSpeechEvent(83_000)
            listStates.value = mapOf(IracingWindowsReadoutItemKey.MyBestLap.Root to true)
            coEvery { processor.processMyBestLap(unmeasured, emptyList(), order, queue, 1234L) } just Runs
            coEvery { processor.processMyBestLap(best, listOf(event), order, queue, 1234L) } just Runs
            coEvery { processor.processMyBestLap(best, emptyList(), order, queue, 1234L) } just Runs
            coEvery { processor.processRemainingFuel(unmeasured, emptyList(), order, queue, 1234L) } just Runs
            coEvery { processor.processRemainingFuel(best, emptyList(), order, queue, 1234L) } just Runs
            createViewModel()

            telemetry.emit(unmeasured)
            telemetry.emit(best)
            selected.value = Simulator.LmuWindows
            selected.value = Simulator.IracingWindows
            telemetry.emit(best)

            coVerify(exactly = 1) { processor.processMyBestLap(unmeasured, emptyList(), order, queue, 1234L) }
            coVerify(exactly = 1) { processor.processMyBestLap(best, listOf(event), order, queue, 1234L) }
            coVerify(exactly = 1) { processor.processMyBestLap(best, emptyList(), order, queue, 1234L) }
            coVerify(exactly = 1) { processor.processRemainingFuel(unmeasured, emptyList(), order, queue, 1234L) }
            coVerify(exactly = 2) { processor.processRemainingFuel(best, emptyList(), order, queue, 1234L) }
            confirmVerified(processor)
        }

    @Test
    fun `燃料残量が閾値以下になると処理へ渡し選択が外れると状態を破棄する`() =
        runTest {
            val data = IracingWindowsTelemetryData(0f, 0f, 0, 2, 1, 0f, -1f, 0f, 0.2f)
            val events = listOf(IracingWindowsRemainingFuelSpeechEvent(20))
            coEvery { processor.processMyBestLap(data, emptyList(), order, queue, 1234L) } just Runs
            coEvery { processor.processRemainingFuel(data, events, order, queue, 1234L) } just Runs
            coEvery { processor.processRemainingFuel(data, emptyList(), order, queue, 1234L) } just Runs
            createViewModel()

            telemetry.emit(data)
            telemetry.emit(data)
            selected.value = Simulator.LmuWindows
            selected.value = Simulator.IracingWindows
            telemetry.emit(data)

            coVerify(exactly = 3) { processor.processMyBestLap(data, emptyList(), order, queue, 1234L) }
            coVerify(exactly = 2) { processor.processRemainingFuel(data, events, order, queue, 1234L) }
            coVerify(exactly = 1) { processor.processRemainingFuel(data, emptyList(), order, queue, 1234L) }
            confirmVerified(processor)
        }

    @Test
    fun `FFBクリッピングの発生を処理へ渡し選択が外れると状態を破棄する`() =
        runTest {
            val data = IracingWindowsTelemetryData(0f, 0f, 0, 2, 1, 0f, -1f, 0f, 0f, 1f)
            val events = listOf(IracingWindowsFfbClippingSpeechEvent())
            listStates.value = mapOf(IracingWindowsReadoutItemKey.FfbClipping.Root to true)
            coEvery { processor.processMyBestLap(data, emptyList(), order, queue, 1234L) } just Runs
            coEvery { processor.processRemainingFuel(data, emptyList(), order, queue, 1234L) } just Runs
            coEvery { processor.processFfbClipping(data, events, order, queue, 1234L) } just Runs
            createViewModel()

            telemetry.emit(data)
            telemetry.emit(data)
            selected.value = Simulator.LmuWindows
            selected.value = Simulator.IracingWindows
            telemetry.emit(data)

            coVerify(exactly = 3) { processor.processMyBestLap(data, emptyList(), order, queue, 1234L) }
            coVerify(exactly = 3) { processor.processRemainingFuel(data, emptyList(), order, queue, 1234L) }
            coVerify(exactly = 2) { processor.processFfbClipping(data, events, order, queue, 1234L) }
            confirmVerified(processor)
        }

    @Test
    fun `ピットリミッターの入れ忘れを処理へ渡し選択が外れると状態を破棄する`() =
        runTest {
            val data = IracingWindowsPitLimiterData(true, true, false, 5f)
            val events = listOf(IracingWindowsPitLimiterSpeechEvent())
            listStates.value = mapOf(IracingWindowsReadoutItemKey.PitLimiter.Root to true)
            coEvery { processor.processPitLimiter(data, events, order, queue, 1234L) } just Runs
            createViewModel()

            pitLimiters.emit(data)
            pitLimiters.emit(data)
            selected.value = Simulator.LmuWindows
            selected.value = Simulator.IracingWindows
            pitLimiters.emit(data)

            coVerify(exactly = 2) { processor.processPitLimiter(data, events, order, queue, 1234L) }
            confirmVerified(processor)
        }

    @Test
    fun `フラッグ項目全体を無効にすると読み上げない`() =
        runTest {
            val none = flagData()
            val red = flagData(IracingWindowsFlagType.RED)
            expectProcess(null, none, emptyList())
            expectProcess(none, red, emptyList())
            createViewModel()
            listStates.value = mapOf(IracingWindowsReadoutItemKey.Flag.Root to false)

            flags.emit(none)
            flags.emit(red)

            verifyProcess(null, none, emptyList())
            verifyProcess(none, red, emptyList())
            confirmVerified(processor)
        }

    @Test
    fun `iRacingの選択が外れると前回のフラッグを破棄して再選択後は初回として扱う`() =
        runTest {
            val none = flagData()
            val green = flagData(IracingWindowsFlagType.GREEN)
            expectProcess(null, none, emptyList())
            expectProcess(null, green, emptyList())
            createViewModel()

            flags.emit(none)
            selected.value = Simulator.LmuWindows
            selected.value = Simulator.IracingWindows
            flags.emit(green)

            verifyProcess(null, none, emptyList())
            verifyProcess(null, green, emptyList())
            confirmVerified(processor)
        }

    @Test
    fun `並走車は確定と継続時間の経過で読み上げ項目の設定に従って処理へ渡す`() =
        runTest {
            val left = IracingWindowsVehicleApproachData(IracingWindowsCarLeftRight.CAR_LEFT, true)
            val start = IracingWindowsVehicleApproachSpeechEvent(IracingWindowsVehicleApproachReadoutTextKey.LEFT)
            val sustained =
                IracingWindowsVehicleApproachSpeechEvent(IracingWindowsVehicleApproachReadoutTextKey.SUSTAINED_LEFT)
            vehicleStates.value = mapOf(IracingWindowsReadoutItemKey.VehicleApproach.Sustained to true)
            val calls =
                listOf(1000L to emptyList(), 1100L to listOf(start)) +
                    (2000L..4000L step 1000L).map { it to emptyList() } +
                    (5000L to listOf(sustained))
            calls.forEach { (at, events) ->
                coEvery { processor.processVehicleApproach(left, events, order, queue, at) } just Runs
            }
            createViewModel()

            calls.forEach { (at, _) ->
                nowMs = at
                vehicleApproaches.emit(left)
            }

            calls.forEach { (at, events) ->
                coVerify(exactly = 1) { processor.processVehicleApproach(left, events, order, queue, at) }
            }
            confirmVerified(processor)
        }

    @Test
    fun `1周目スキップは受信から5秒以内の周回番号で判定する`() =
        runTest {
            val right = IracingWindowsVehicleApproachData(IracingWindowsCarLeftRight.CAR_RIGHT, true)
            val none = IracingWindowsVehicleApproachData(IracingWindowsCarLeftRight.CLEAR, true)
            val start = IracingWindowsVehicleApproachSpeechEvent(IracingWindowsVehicleApproachReadoutTextKey.RIGHT)
            val firstLap = IracingWindowsTelemetryData(0f, 0f, 0, 1, 0, 0f, -1f, 0f, 0f)
            val calls = listOf(1000L to emptyList(), 1100L to emptyList(), 7000L to emptyList(), 7100L to listOf(start))
            coEvery { processor.processMyBestLap(firstLap, emptyList(), order, queue, 500L) } just Runs
            coEvery { processor.processRemainingFuel(firstLap, emptyList(), order, queue, 500L) } just Runs
            coEvery { processor.processVehicleApproach(none, emptyList(), order, queue, 6900L) } just Runs
            calls.forEach { (at, events) ->
                coEvery { processor.processVehicleApproach(right, events, order, queue, at) } just Runs
            }
            createViewModel()

            nowMs = 500L
            telemetry.emit(firstLap)
            calls.forEach { (at, _) ->
                // テレメトリが5秒より古くなると周回番号が分からないので読み上げる。
                if (at == 7000L) {
                    nowMs = 6900L
                    vehicleApproaches.emit(none)
                }
                nowMs = at
                vehicleApproaches.emit(right)
            }

            coVerify(exactly = 1) { processor.processMyBestLap(firstLap, emptyList(), order, queue, 500L) }
            coVerify(exactly = 1) { processor.processRemainingFuel(firstLap, emptyList(), order, queue, 500L) }
            coVerify(exactly = 1) { processor.processVehicleApproach(none, emptyList(), order, queue, 6900L) }
            calls.forEach { (at, events) ->
                coVerify(exactly = 1) { processor.processVehicleApproach(right, events, order, queue, at) }
            }
            confirmVerified(processor)
        }

    @Test
    fun `1周目スキップが無効なら1周目でも車両接近を読み上げる`() =
        runTest {
            val right = IracingWindowsVehicleApproachData(IracingWindowsCarLeftRight.CAR_RIGHT, true)
            val start = IracingWindowsVehicleApproachSpeechEvent(IracingWindowsVehicleApproachReadoutTextKey.RIGHT)
            val firstLap = IracingWindowsTelemetryData(0f, 0f, 0, 1, 0, 0f, -1f, 0f, 0f)
            skipFirstLap.value = false
            coEvery { processor.processMyBestLap(firstLap, emptyList(), order, queue, 1000L) } just Runs
            coEvery { processor.processRemainingFuel(firstLap, emptyList(), order, queue, 1000L) } just Runs
            coEvery { processor.processVehicleApproach(right, emptyList(), order, queue, 1000L) } just Runs
            coEvery { processor.processVehicleApproach(right, listOf(start), order, queue, 1100L) } just Runs
            createViewModel()

            nowMs = 1000L
            telemetry.emit(firstLap)
            vehicleApproaches.emit(right)
            nowMs = 1100L
            vehicleApproaches.emit(right)

            coVerify(exactly = 1) { processor.processMyBestLap(firstLap, emptyList(), order, queue, 1000L) }
            coVerify(exactly = 1) { processor.processRemainingFuel(firstLap, emptyList(), order, queue, 1000L) }
            coVerify(exactly = 1) { processor.processVehicleApproach(right, emptyList(), order, queue, 1000L) }
            coVerify(exactly = 1) { processor.processVehicleApproach(right, listOf(start), order, queue, 1100L) }
            confirmVerified(processor)
        }

    @Test
    fun `iRacingの選択が外れると車両接近の状態を破棄して再選択後は改めて読み上げる`() =
        runTest {
            val right = IracingWindowsVehicleApproachData(IracingWindowsCarLeftRight.CAR_RIGHT, true)
            val start = IracingWindowsVehicleApproachSpeechEvent(IracingWindowsVehicleApproachReadoutTextKey.RIGHT)
            val calls =
                listOf(
                    1000L to emptyList(),
                    1100L to listOf(start),
                    2000L to emptyList(),
                    2100L to listOf(start),
                )
            calls.forEach { (at, events) ->
                coEvery { processor.processVehicleApproach(right, events, order, queue, at) } just Runs
            }
            createViewModel()

            calls.forEach { (at, _) ->
                if (at == 2000L) {
                    selected.value = Simulator.LmuWindows
                    selected.value = Simulator.IracingWindows
                }
                nowMs = at
                vehicleApproaches.emit(right)
            }

            calls.forEach { (at, events) ->
                coVerify(exactly = 1) { processor.processVehicleApproach(right, events, order, queue, at) }
            }
            confirmVerified(processor)
        }

    @Test
    fun `手動読み上げの依頼は最後のテレメトリで読み上げ対象外の依頼と非選択中の依頼は無視する`() =
        runTest {
            val set = ManualReadoutSet("set", listOf(IracingWindowsReadoutItemKey.MyBestLap.Root.value))
            val data = IracingWindowsTelemetryData(0f, 0f, 0, 2, 1, 0f, 83f, 0f, 0f)
            val event =
                IracingWindowsManualReadoutText("自己ベストラップ 1分23秒000", IracingWindowsReadoutItemKey.MyBestLap.Root)
            every { observeSets() } returns flowOf(listOf(set))
            coEvery { processor.processMyBestLap(data, emptyList(), order, queue, 1234L) } just Runs
            coEvery { processor.processManualReadout(event, data, 1234L, true, NarrationSource.MANUAL) } returns true
            coEvery { processor.processRemainingFuel(data, emptyList(), order, queue, 1234L) } just Runs
            createViewModel()

            telemetry.emit(data)
            requests.emit(ManualReadoutRequest(Simulator.LmuWindows, "set"))
            requests.emit(ManualReadoutRequest(Simulator.IracingWindows, "missing"))
            hotkeyPresses.emit(ManualReadoutRequest(Simulator.IracingWindows, "set"))
            selected.value = Simulator.LmuWindows
            hotkeyPresses.emit(ManualReadoutRequest(Simulator.IracingWindows, "set"))

            coVerify(exactly = 1) { processor.processMyBestLap(data, emptyList(), order, queue, 1234L) }
            coVerify(exactly = 1) { processor.processManualReadout(event, data, 1234L, true, NarrationSource.MANUAL) }
            coVerify(exactly = 1) { processor.processRemainingFuel(data, emptyList(), order, queue, 1234L) }
            verify(exactly = 2) { observeSets() }
            confirmVerified(processor, observeSets)
        }

    @Test
    fun `手動の燃料残量は受信から5秒以内の値を読み超えたらデータ無しにする`() =
        runTest {
            val key = IracingWindowsReadoutItemKey.RemainingFuel.Root
            val data = IracingWindowsTelemetryData(0f, 0f, 0, 2, 1, 0f, 83f, 0f, 0.5f)
            val fresh = IracingWindowsManualReadoutText("燃料は残り50%", key)
            val stale = IracingWindowsManualReadoutText(manualReadoutNoDataText("燃料残量"), key)
            val request = ManualReadoutItemRequest(Simulator.IracingWindows, key.value, playStartSound = false)
            coEvery { processor.processMyBestLap(data, emptyList(), order, queue, 1000L) } just Runs
            coEvery { processor.processRemainingFuel(data, emptyList(), order, queue, 1000L) } just Runs
            coEvery {
                processor.processManualReadout(fresh, data, 6000L, false, NarrationSource.VOICE)
            } returns false
            coEvery {
                processor.processManualReadout(stale, data, 6001L, false, NarrationSource.VOICE)
            } returns false
            nowMs = 1000L
            createViewModel()

            telemetry.emit(data)
            nowMs = 6000L
            itemRequests.emit(request)
            nowMs = 6001L
            itemRequests.emit(request)

            coVerify(exactly = 1) { processor.processMyBestLap(data, emptyList(), order, queue, 1000L) }
            coVerify(exactly = 1) { processor.processRemainingFuel(data, emptyList(), order, queue, 1000L) }
            coVerify(exactly = 1) {
                processor.processManualReadout(fresh, data, 6000L, false, NarrationSource.VOICE)
            }
            coVerify(exactly = 1) {
                processor.processManualReadout(stale, data, 6001L, false, NarrationSource.VOICE)
            }
            confirmVerified(processor)
        }

    @Test
    fun `音声認識の依頼は開始音なしで読み上げ読み上げた場合だけ通知し非選択中は無視する`() =
        runTest {
            val data = IracingWindowsTelemetryData(0f, 0f, 0, 2, 1, 0f, 83f, 0f, 0f)
            val key = IracingWindowsReadoutItemKey.MyBestLap.Root
            val event = IracingWindowsManualReadoutText("自己ベストラップ 1分23秒000", key)
            val spoken = ManualReadoutItemRequest(Simulator.IracingWindows, key.value, playStartSound = false)
            val skipped = spoken.copy(matchedPhrase = "自己ベスト")
            coEvery { processor.processMyBestLap(data, emptyList(), order, queue, 1234L) } just Runs
            coEvery {
                processor.processManualReadout(event, data, 1234L, false, NarrationSource.VOICE)
            } returnsMany listOf(true, false)
            coEvery { notifySpoken(spoken) } just Runs
            coEvery { processor.processRemainingFuel(data, emptyList(), order, queue, 1234L) } just Runs
            createViewModel()

            telemetry.emit(data)
            itemRequests.emit(spoken)
            itemRequests.emit(skipped)
            itemRequests.emit(spoken.copy(simulator = Simulator.LmuWindows))
            selected.value = Simulator.LmuWindows
            itemRequests.emit(spoken)

            coVerify(exactly = 1) { processor.processMyBestLap(data, emptyList(), order, queue, 1234L) }
            coVerify(exactly = 2) {
                processor.processManualReadout(event, data, 1234L, false, NarrationSource.VOICE)
            }
            coVerify(exactly = 1) { notifySpoken(spoken) }
            coVerify(exactly = 1) { processor.processRemainingFuel(data, emptyList(), order, queue, 1234L) }
            confirmVerified(processor, notifySpoken)
        }

    @Test
    fun `デバッグ読み上げの依頼は選択に関係なくiRacing宛てだけ処理へ渡す`() =
        runTest {
            val key = IracingWindowsReadoutItemKey.RemainingFuel.Root
            val request = DebugReadoutRequest(Simulator.IracingWindows, key, "文言")
            coEvery { processor.processDebugReadout(request, order, queue, null, 1234L) } just Runs
            createViewModel()

            debugRequests.emit(request.copy(simulator = Simulator.LmuWindows))
            debugRequests.emit(request)

            coVerify(exactly = 1) { processor.processDebugReadout(request, order, queue, null, 1234L) }
            confirmVerified(processor)
        }

    @Test
    fun `新しく立ったエンジン警告を設定に従って処理へ渡し選択が外れると前回の状態を破棄する`() =
        runTest {
            fun data(vararg types: IracingWindowsEngineWarningType) = IracingWindowsEngineWarningData(types.toSet())
            val none = data()
            val water = data(IracingWindowsEngineWarningType.WATER_TEMPERATURE)
            val waterOil =
                data(IracingWindowsEngineWarningType.WATER_TEMPERATURE, IracingWindowsEngineWarningType.OIL_PRESSURE)
            val event = IracingWindowsEngineWarningSpeechEvent(IracingWindowsEngineWarningType.WATER_TEMPERATURE)
            coEvery { processor.processEngineWarning(null, none, emptyList(), order, queue, 1234L) } just Runs
            coEvery { processor.processEngineWarning(none, water, listOf(event), order, queue, 1234L) } just Runs
            coEvery { processor.processEngineWarning(water, waterOil, emptyList(), order, queue, 1234L) } just Runs
            coEvery { processor.processEngineWarning(null, water, emptyList(), order, queue, 1234L) } just Runs
            // 既定はOFFのため、一覧側でエンジン警告の項目全体を有効にしておく。
            listStates.value = mapOf(IracingWindowsReadoutItemKey.EngineWarning.Root to true)
            createViewModel()

            engineWarnings.emit(none)
            engineWarnings.emit(water)
            // 詳細のスイッチで無効にした警告は読み上げない。
            engineWarningStates.value = mapOf(IracingWindowsReadoutItemKey.EngineWarning.OilPressure to false)
            engineWarnings.emit(waterOil)
            selected.value = Simulator.LmuWindows
            selected.value = Simulator.IracingWindows
            engineWarnings.emit(water)

            coVerify(exactly = 1) { processor.processEngineWarning(null, none, emptyList(), order, queue, 1234L) }
            coVerify(exactly = 1) { processor.processEngineWarning(none, water, listOf(event), order, queue, 1234L) }
            coVerify(exactly = 1) { processor.processEngineWarning(water, waterOil, emptyList(), order, queue, 1234L) }
            coVerify(exactly = 1) { processor.processEngineWarning(null, water, emptyList(), order, queue, 1234L) }
            confirmVerified(processor)
        }

    @Test
    fun `インシデントポイントの増加を処理へ渡し選択が外れると状態を破棄する`() =
        runTest {
            fun data(team: Int) = IracingWindowsIncidentCountData(0, 0, team)
            val event = IracingWindowsIncidentPointSpeechEvent(4)
            coEvery { processor.processIncidentPoint(data(0), emptyList(), order, queue, 1234L) } just Runs
            coEvery { processor.processIncidentPoint(data(4), listOf(event), order, queue, 1234L) } just Runs
            coEvery { processor.processIncidentPoint(data(6), emptyList(), order, queue, 1234L) } just Runs
            createViewModel()

            incidentCounts.emit(data(0))
            incidentCounts.emit(data(4))
            selected.value = Simulator.LmuWindows
            selected.value = Simulator.IracingWindows
            incidentCounts.emit(data(6))

            coVerify(exactly = 1) { processor.processIncidentPoint(data(0), emptyList(), order, queue, 1234L) }
            coVerify(exactly = 1) { processor.processIncidentPoint(data(4), listOf(event), order, queue, 1234L) }
            coVerify(exactly = 1) { processor.processIncidentPoint(data(6), emptyList(), order, queue, 1234L) }
            confirmVerified(processor)
        }

    @Test
    fun `燃料の残り周回数は状態とテレメトリから判定し手動でも読み、選択が外れると計測を破棄する`() =
        runTest {
            val status =
                IracingWindowsStatusData(
                    isConnected = true,
                    tickCount = 1,
                    sessionState = IracingWindowsSessionState.RACING,
                    isOnTrack = true,
                    isInGarage = false,
                    onPitRoad = false,
                    sessionFlags = 0,
                )

            fun data(
                lap: Int,
                fuel: Float,
            ) = IracingWindowsTelemetryData(0f, 0f, 0, lap, 0, 0f, 30f, fuel, 0f)
            val events = listOf(IracingWindowsRemainingFuelLapsSpeechEvent(3))
            val announced = data(3, 7f)
            val samples = listOf(data(1, 11f), data(2, 10f), data(2, 8f), announced)
            val afterReselect = data(4, 5f)
            (samples + afterReselect).forEach { sample ->
                coEvery { processor.processMyBestLap(sample, emptyList(), order, queue, 1234L) } just Runs
                coEvery { processor.processRemainingFuel(sample, emptyList(), order, queue, 1234L) } just Runs
            }
            coEvery { processor.processRemainingFuelLaps(announced, 2f, events, order, queue, 1234L) } just Runs
            val key = IracingWindowsReadoutItemKey.RemainingFuelLaps.Root
            val manual = IracingWindowsManualReadoutText("燃料は残り約3周", key)
            val noData = IracingWindowsManualReadoutText(manualReadoutNoDataText("燃料残り周回数"), key)
            val request = ManualReadoutItemRequest(Simulator.IracingWindows, key.value, playStartSound = false)
            coEvery {
                processor.processManualReadout(manual, announced, 1234L, false, NarrationSource.VOICE)
            } returns false
            coEvery {
                processor.processManualReadout(noData, afterReselect, 1234L, false, NarrationSource.VOICE)
            } returns false
            createViewModel()

            statuses.emit(status)
            samples.forEach { telemetry.emit(it) }
            itemRequests.emit(request)
            selected.value = Simulator.LmuWindows
            selected.value = Simulator.IracingWindows
            telemetry.emit(afterReselect)
            itemRequests.emit(request)

            coVerify(exactly = 1) {
                processor.processManualReadout(manual, announced, 1234L, false, NarrationSource.VOICE)
            }
            coVerify(exactly = 1) {
                processor.processManualReadout(noData, afterReselect, 1234L, false, NarrationSource.VOICE)
            }
            coVerify(exactly = 1) {
                processor.processRemainingFuelLaps(announced, 2f, events, order, queue, 1234L)
            }
            // 再選択後は消費量を持たないので読み上げない。
            (samples + afterReselect).forEach { sample ->
                coVerify(exactly = 1) {
                    processor.processMyBestLap(sample, emptyList(), order, queue, 1234L)
                }
                coVerify(exactly = 1) {
                    processor.processRemainingFuel(sample, emptyList(), order, queue, 1234L)
                }
            }
            confirmVerified(processor)
        }

    @Test
    fun `状態の受信が途絶えた周は燃料の消費量にしない`() =
        runTest {
            val status =
                IracingWindowsStatusData(
                    isConnected = true,
                    tickCount = 1,
                    sessionState = IracingWindowsSessionState.RACING,
                    isOnTrack = true,
                    isInGarage = false,
                    onPitRoad = false,
                    sessionFlags = 0,
                )

            fun data(
                lap: Int,
                fuel: Float,
            ) = IracingWindowsTelemetryData(0f, 0f, 0, lap, 0, 0f, 30f, fuel, 0f)
            val samples = listOf(data(1, 11f), data(2, 10f), data(2, 8f), data(3, 7f))
            val times = listOf(1000L, 4000L, 7000L, 10_000L)
            samples.zip(times).forEach { (sample, time) ->
                coEvery { processor.processMyBestLap(sample, emptyList(), order, queue, time) } just Runs
                coEvery { processor.processRemainingFuel(sample, emptyList(), order, queue, time) } just Runs
            }
            nowMs = 1000L
            createViewModel()

            statuses.emit(status)
            samples.zip(times).forEach { (sample, time) ->
                nowMs = time
                telemetry.emit(sample)
            }

            // 3周目に入っても消費量がないので、読み上げない。
            samples.zip(times).forEach { (sample, time) ->
                coVerify(exactly = 1) { processor.processMyBestLap(sample, emptyList(), order, queue, time) }
                coVerify(exactly = 1) { processor.processRemainingFuel(sample, emptyList(), order, queue, time) }
            }
            confirmVerified(processor)
        }

    @Test
    fun `インシデントポイントは選んだ対象の増加を読み切り替えだけでは読まない`() =
        runTest {
            val first = IracingWindowsIncidentCountData(1, 0, 9)
            val second = IracingWindowsIncidentCountData(1, 0, 10)
            val third = IracingWindowsIncidentCountData(2, 0, 10)
            val event = IracingWindowsIncidentPointSpeechEvent(2)
            coEvery { processor.processIncidentPoint(first, emptyList(), order, queue, 1234L) } just Runs
            coEvery { processor.processIncidentPoint(second, emptyList(), order, queue, 1234L) } just Runs
            coEvery { processor.processIncidentPoint(third, listOf(event), order, queue, 1234L) } just Runs
            createViewModel()

            incidentCounts.emit(first)
            incidentTarget.value = IracingWindowsIncidentPointTarget.MY
            incidentCounts.emit(second)
            incidentCounts.emit(third)

            coVerify(exactly = 1) { processor.processIncidentPoint(first, emptyList(), order, queue, 1234L) }
            coVerify(exactly = 1) { processor.processIncidentPoint(second, emptyList(), order, queue, 1234L) }
            coVerify(exactly = 1) { processor.processIncidentPoint(third, listOf(event), order, queue, 1234L) }
            confirmVerified(processor)
        }

    @Test
    fun `手動のインシデントポイントは選んだ対象の最後に受信した値を読む`() =
        runTest {
            val key = IracingWindowsReadoutItemKey.IncidentPoint.Root
            val data = IracingWindowsTelemetryData(0f, 0f, 0, 2, 1, 0f, 83f, 0f, 0.5f)
            val incidents = IracingWindowsIncidentCountData(3, 0, 9)
            val event = IracingWindowsManualReadoutText("インシデント 3ポイント", key)
            val request = ManualReadoutItemRequest(Simulator.IracingWindows, key.value, playStartSound = false)
            coEvery { processor.processMyBestLap(data, emptyList(), order, queue, 1234L) } just Runs
            coEvery { processor.processRemainingFuel(data, emptyList(), order, queue, 1234L) } just Runs
            coEvery { processor.processIncidentPoint(incidents, emptyList(), order, queue, 1234L) } just Runs
            coEvery {
                processor.processManualReadout(event, data, 1234L, false, NarrationSource.VOICE)
            } returns false
            incidentTarget.value = IracingWindowsIncidentPointTarget.MY
            createViewModel()

            telemetry.emit(data)
            incidentCounts.emit(incidents)
            itemRequests.emit(request)

            coVerify(exactly = 1) { processor.processMyBestLap(data, emptyList(), order, queue, 1234L) }
            coVerify(exactly = 1) { processor.processRemainingFuel(data, emptyList(), order, queue, 1234L) }
            coVerify(exactly = 1) { processor.processIncidentPoint(incidents, emptyList(), order, queue, 1234L) }
            coVerify(exactly = 1) {
                processor.processManualReadout(event, data, 1234L, false, NarrationSource.VOICE)
            }
            confirmVerified(processor)
        }
}
