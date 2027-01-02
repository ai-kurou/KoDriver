@file:Suppress("TooManyFunctions")

package kurou.kodriver.feature.acewindowsnarrator

import androidx.lifecycle.viewModelScope
import io.mockk.Runs
import io.mockk.clearMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.slot
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kurou.kodriver.domain.acewindows.model.AceWindowsBrakeTemperatureData
import kurou.kodriver.domain.acewindows.model.AceWindowsCarGapData
import kurou.kodriver.domain.acewindows.model.AceWindowsFfbClippingData
import kurou.kodriver.domain.acewindows.model.AceWindowsFlagData
import kurou.kodriver.domain.acewindows.model.AceWindowsFlagType
import kurou.kodriver.domain.acewindows.model.AceWindowsFuelData
import kurou.kodriver.domain.acewindows.model.AceWindowsMyBestLapData
import kurou.kodriver.domain.acewindows.model.AceWindowsNearbyVehicleData
import kurou.kodriver.domain.acewindows.model.AceWindowsRemainingFuelLapsData
import kurou.kodriver.domain.acewindows.model.AceWindowsTyreCarcassTemperatureData
import kurou.kodriver.domain.acewindows.model.AceWindowsVehicleApproachData
import kurou.kodriver.domain.acewindows.model.aceWindowsManualReadoutItemDefinitions
import kurou.kodriver.domain.acewindows.model.aceWindowsManualReadoutItemTextDefault
import kurou.kodriver.domain.acewindows.repository.AceWindowsBrakeTemperaturePreferencesRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsBrakeTemperatureRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsCarGapRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsFfbClippingRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsFlagPreferencesRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsFlagRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsFuelRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsMyBestLapRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsRemainingFuelLapsPreferencesRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsRemainingFuelLapsRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsRemainingFuelPreferencesRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsTyreCarcassTemperatureRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsTyreTemperaturePreferencesRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsVehicleApproachPreferencesRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsVehicleApproachRepository
import kurou.kodriver.domain.acewindows.usecase.AceWindowsVehicleApproachThresholdsUseCases
import kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsBrakeTemperatureReadoutUseCase
import kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsFfbClippingReadoutUseCase
import kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsFlagReadoutUseCase
import kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsFuelReadoutUseCase
import kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsManualReadoutUseCase
import kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsMyBestLapReadoutUseCase
import kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsTyreTemperatureReadoutUseCase
import kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsVehicleApproachReadoutUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsBrakeTemperatureEnabledStatesUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsBrakeTemperatureHighThresholdUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsBrakeTemperatureUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsCarGapUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsFfbClippingUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsFlagEnabledStatesUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsFlagUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsFuelUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsMyBestLapUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsRemainingFuelLapsThresholdUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsRemainingFuelLapsUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsRemainingFuelThresholdPercentUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsTyreCarcassTemperatureUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsTyreTemperatureEnabledStatesUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsTyreTemperatureHighThresholdUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsVehicleApproachEnabledStatesUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsVehicleApproachUseCase
import kurou.kodriver.domain.autoreadout.repository.AutoReadoutPreferencesRepository
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutOrderUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveResolvedAutoReadoutOrderUseCase
import kurou.kodriver.domain.autoreadout.usecase.ResolveAutoReadoutOrderUseCase
import kurou.kodriver.domain.captureError
import kurou.kodriver.domain.debug.model.DebugReadoutRequest
import kurou.kodriver.domain.debug.repository.DebugReadoutRequestRepository
import kurou.kodriver.domain.debug.usecase.ObserveDebugReadoutRequestUseCase
import kurou.kodriver.domain.engine.AceWindowsBlackFlag
import kurou.kodriver.domain.engine.AceWindowsBlackWhiteFlag
import kurou.kodriver.domain.engine.AceWindowsBlueFlag
import kurou.kodriver.domain.engine.AceWindowsBrakeOverheat
import kurou.kodriver.domain.engine.AceWindowsFfbClipping
import kurou.kodriver.domain.engine.AceWindowsGreenFlag
import kurou.kodriver.domain.engine.AceWindowsManualReadoutText
import kurou.kodriver.domain.engine.AceWindowsMyBestLap
import kurou.kodriver.domain.engine.AceWindowsOrangeCircleFlag
import kurou.kodriver.domain.engine.AceWindowsRedFlag
import kurou.kodriver.domain.engine.AceWindowsRedYellowStripesFlag
import kurou.kodriver.domain.engine.AceWindowsRemainingFuelLapsWarning
import kurou.kodriver.domain.engine.AceWindowsRemainingFuelWarning
import kurou.kodriver.domain.engine.AceWindowsTyreOverheat
import kurou.kodriver.domain.engine.AceWindowsVehicleApproach
import kurou.kodriver.domain.engine.AceWindowsWhiteFlag
import kurou.kodriver.domain.engine.AceWindowsYellowFlag
import kurou.kodriver.domain.engine.DebugReadoutText
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.engine.TextToSpeechEngine
import kurou.kodriver.domain.manualreadout.model.ManualReadoutItemRequest
import kurou.kodriver.domain.manualreadout.model.ManualReadoutRequest
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutHotkeyRepository
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutItemRequestRepository
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutItemSpokenRepository
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutRequestRepository
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutSetPreferencesRepository
import kurou.kodriver.domain.manualreadout.usecase.NotifyManualReadoutItemSpokenUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutHotkeyPressesUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutItemRequestsUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutRequestsUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutSetsUseCase
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.Celsius
import kurou.kodriver.domain.model.CelsiusReading
import kurou.kodriver.domain.model.FuelPercent
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.model.registerAceWindowsReadoutItemKeys
import kurou.kodriver.domain.repository.QueuePreferencesRepository
import kurou.kodriver.domain.repository.SimulatorPreferencesRepository
import kurou.kodriver.domain.telemetrylog.model.NarrationOutcome
import kurou.kodriver.domain.telemetrylog.model.NarrationSource
import kurou.kodriver.domain.telemetrylog.model.NewTelemetryLog
import kurou.kodriver.domain.telemetrylog.repository.TelemetryLogRepository
import kurou.kodriver.domain.telemetrylog.usecase.SaveTelemetryLogUseCase
import kurou.kodriver.domain.usecase.ObserveQueueEnabledStatesUseCase
import kurou.kodriver.domain.usecase.ObserveSelectedSimulatorUseCase
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class AceWindowsNarratorViewModelTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerAceWindowsReadoutItemKeys()
    }

    private val manualRequests = MutableSharedFlow<ManualReadoutRequest>()
    private val manualHotkeyPresses = MutableSharedFlow<ManualReadoutRequest>()
    private val manualItemRequests = MutableSharedFlow<ManualReadoutItemRequest>()
    private val manualSets = MutableStateFlow(listOf(ManualReadoutSet("set-1")))
    private val manualRequestRepository: ManualReadoutRequestRepository = mockk()
    private val manualHotkeyRepository: ManualReadoutHotkeyRepository = mockk()
    private val manualItemRequestRepository: ManualReadoutItemRequestRepository = mockk()
    private val notifiedSpoken = mutableListOf<ManualReadoutItemRequest>()
    private val manualItemSpokenRepository =
        object : ManualReadoutItemSpokenRepository {
            override fun observeSpoken(): Flow<ManualReadoutItemRequest> = emptyFlow()

            override suspend fun notifySpoken(request: ManualReadoutItemRequest) {
                notifiedSpoken.add(request)
            }
        }
    private val manualSetRepository: ManualReadoutSetPreferencesRepository = mockk()

    private val debugRequests = MutableSharedFlow<DebugReadoutRequest>()
    private val debugRequestRepository: DebugReadoutRequestRepository = mockk()

    private val testDispatcher = UnconfinedTestDispatcher()

    private val bestLapTimeRepository: AceWindowsMyBestLapRepository = mockk()

    private val fuelRepository: AceWindowsFuelRepository = mockk()

    private val remainingFuelPreferencesRepository: AceWindowsRemainingFuelPreferencesRepository = mockk()

    private val remainingFuelLapsRepository: AceWindowsRemainingFuelLapsRepository = mockk()

    private val remainingFuelLapsPreferencesRepository: AceWindowsRemainingFuelLapsPreferencesRepository = mockk()

    private val simulatorPreferencesRepository: SimulatorPreferencesRepository = mockk()

    private val autoReadoutPreferencesRepository: AutoReadoutPreferencesRepository = mockk()

    private val telemetryLogRepository: TelemetryLogRepository = mockk()

    private val queuePreferencesRepository: QueuePreferencesRepository = mockk()

    private val flagRepository: AceWindowsFlagRepository = mockk()

    private val flagPreferencesRepository: AceWindowsFlagPreferencesRepository = mockk()

    private val brakeTemperatureRepository: AceWindowsBrakeTemperatureRepository = mockk()

    private val brakeTemperaturePreferencesRepository: AceWindowsBrakeTemperaturePreferencesRepository = mockk()

    private val ffbClippingRepository: AceWindowsFfbClippingRepository = mockk()

    private val tyreCarcassTemperatureRepository: AceWindowsTyreCarcassTemperatureRepository = mockk()

    private val tyreTemperaturePreferencesRepository: AceWindowsTyreTemperaturePreferencesRepository = mockk()

    private val vehicleApproachRepository: AceWindowsVehicleApproachRepository = mockk()

    private val gapRepository: AceWindowsCarGapRepository = mockk()

    private val vehicleApproachPreferencesRepository: AceWindowsVehicleApproachPreferencesRepository = mockk()

    private val ttsEngine: TextToSpeechEngine = mockk()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun narratorUseCases() =
        NarratorUseCases(
            DetermineAceWindowsMyBestLapReadoutUseCase(),
            DetermineAceWindowsFuelReadoutUseCase(),
            DetermineAceWindowsFlagReadoutUseCase(),
            DetermineAceWindowsTyreTemperatureReadoutUseCase(),
            DetermineAceWindowsBrakeTemperatureReadoutUseCase(),
            DetermineAceWindowsVehicleApproachReadoutUseCase(),
            DetermineAceWindowsFfbClippingReadoutUseCase(),
            DetermineAceWindowsManualReadoutUseCase(),
        )

    @Suppress("LongParameterList")
    private fun createViewModel(
        fuelChannel: Channel<AceWindowsFuelData>,
        ttsEngine: TextToSpeechEngine,
        flagChannel: Channel<AceWindowsFlagData> = Channel(Channel.UNLIMITED),
        tyreCarcassTemperatureChannel: Channel<AceWindowsTyreCarcassTemperatureData> = Channel(Channel.UNLIMITED),
        vehicleApproachChannel: Channel<AceWindowsVehicleApproachData> = Channel(Channel.UNLIMITED),
        gapChannel: Channel<AceWindowsCarGapData> = Channel(Channel.UNLIMITED),
        bestLapTimeChannel: Channel<AceWindowsMyBestLapData> = Channel(Channel.UNLIMITED),
        remainingFuelLapsChannel: Channel<AceWindowsRemainingFuelLapsData> = Channel(Channel.UNLIMITED),
        brakeTemperatureChannel: Channel<AceWindowsBrakeTemperatureData> = Channel(Channel.UNLIMITED),
        ffbClippingChannel: Channel<AceWindowsFfbClippingData> = Channel(Channel.UNLIMITED),
        currentTimeMs: () -> Long = { 0L },
        readoutText: suspend (SpeechEvent) -> String? = { it.narratedText },
    ): AceWindowsNarratorViewModel {
        every { fuelRepository.fuelStream() } returns fuelChannel.receiveAsFlow()
        every { flagRepository.flagStream() } returns flagChannel.receiveAsFlow()
        every {
            tyreCarcassTemperatureRepository.tyreCarcassTemperatureStream()
        } returns tyreCarcassTemperatureChannel.receiveAsFlow()
        every {
            vehicleApproachRepository.vehicleApproachStream()
        } returns vehicleApproachChannel.receiveAsFlow()
        every {
            brakeTemperatureRepository.brakeTemperatureStream()
        } returns brakeTemperatureChannel.receiveAsFlow()
        every { ffbClippingRepository.ffbClippingStream() } returns ffbClippingChannel.receiveAsFlow()
        every { gapRepository.carGapStream() } returns gapChannel.receiveAsFlow()
        every { bestLapTimeRepository.myBestLapStream() } returns bestLapTimeChannel.receiveAsFlow()
        every {
            remainingFuelLapsRepository.remainingFuelLapsStream()
        } returns remainingFuelLapsChannel.receiveAsFlow()
        every { debugRequestRepository.observeRequests() } returns debugRequests
        every { manualRequestRepository.observeRequests() } returns manualRequests
        every { manualHotkeyRepository.pressStream() } returns manualHotkeyPresses
        every { manualItemRequestRepository.observeRequests() } returns manualItemRequests
        every { manualSetRepository.observeSets() } returns manualSets
        return AceWindowsNarratorViewModel(
            manualReadoutUseCases =
                ManualReadoutUseCases(
                    ObserveManualReadoutRequestsUseCase(manualRequestRepository),
                    ObserveManualReadoutHotkeyPressesUseCase(manualHotkeyRepository),
                    ObserveManualReadoutItemRequestsUseCase(manualItemRequestRepository),
                    NotifyManualReadoutItemSpokenUseCase(manualItemSpokenRepository),
                    ObserveManualReadoutSetsUseCase(manualSetRepository),
                ),
            observeDebugReadoutRequest = ObserveDebugReadoutRequestUseCase(debugRequestRepository),
            narratorUseCases = narratorUseCases(),
            myBestLapUseCases =
                MyBestLapUseCases(
                    observeBestLapTime = ObserveAceWindowsMyBestLapUseCase(bestLapTimeRepository),
                ),
            remainingFuelUseCases =
                RemainingFuelUseCases(
                    observeAceWindowsFuel = ObserveAceWindowsFuelUseCase(fuelRepository),
                    observeThresholdPercent =
                        ObserveAceWindowsRemainingFuelThresholdPercentUseCase(remainingFuelPreferencesRepository),
                ),
            remainingFuelLapsUseCases =
                RemainingFuelLapsUseCases(
                    observeAceWindowsRemainingFuelLaps =
                        ObserveAceWindowsRemainingFuelLapsUseCase(remainingFuelLapsRepository),
                    observeThreshold =
                        ObserveAceWindowsRemainingFuelLapsThresholdUseCase(remainingFuelLapsPreferencesRepository),
                ),
            simulatorUseCases =
                SimulatorUseCases(ObserveSelectedSimulatorUseCase(simulatorPreferencesRepository)),
            readoutListUseCases =
                ReadoutListUseCases(
                    observeAutoReadoutEnabledStates =
                        ObserveAutoReadoutEnabledStatesUseCase(autoReadoutPreferencesRepository),
                    observeAutoReadoutOrder =
                        ObserveResolvedAutoReadoutOrderUseCase(
                            ObserveAutoReadoutOrderUseCase(autoReadoutPreferencesRepository),
                            ResolveAutoReadoutOrderUseCase(),
                        ),
                    observeQueueEnabledStates = ObserveQueueEnabledStatesUseCase(queuePreferencesRepository),
                ),
            flagUseCases =
                FlagUseCases(
                    observeAceWindowsFlag = ObserveAceWindowsFlagUseCase(flagRepository),
                    observeFlagEnabledStates = ObserveAceWindowsFlagEnabledStatesUseCase(flagPreferencesRepository),
                ),
            tyreTemperatureUseCases =
                TyreTemperatureUseCases(
                    observeAceWindowsTyreCarcassTemperature =
                        ObserveAceWindowsTyreCarcassTemperatureUseCase(tyreCarcassTemperatureRepository),
                    observeHighThreshold =
                        ObserveAceWindowsTyreTemperatureHighThresholdUseCase(tyreTemperaturePreferencesRepository),
                    observeTyreTemperatureEnabledStates =
                        ObserveAceWindowsTyreTemperatureEnabledStatesUseCase(tyreTemperaturePreferencesRepository),
                ),
            vehicleApproachUseCases =
                VehicleApproachUseCases(
                    observeVehicleApproach = ObserveAceWindowsVehicleApproachUseCase(vehicleApproachRepository),
                    observeEnabledStates =
                        ObserveAceWindowsVehicleApproachEnabledStatesUseCase(vehicleApproachPreferencesRepository),
                    thresholds = AceWindowsVehicleApproachThresholdsUseCases(vehicleApproachPreferencesRepository),
                ),
            carGapUseCases = CarGapUseCases(ObserveAceWindowsCarGapUseCase(gapRepository)),
            brakeTemperatureUseCases = createBrakeTemperatureUseCases(),
            ffbClippingUseCases = FfbClippingUseCases(ObserveAceWindowsFfbClippingUseCase(ffbClippingRepository)),
            eventProcessor =
                AceWindowsNarratorEventProcessor(
                    ttsEngine = ttsEngine,
                    saveTelemetryLog = SaveTelemetryLogUseCase(telemetryLogRepository),
                    readoutText = readoutText,
                ),
            currentTimeMs = currentTimeMs,
        )
    }

    private fun createBrakeTemperatureUseCases() =
        BrakeTemperatureUseCases(
            observeAceWindowsBrakeTemperature = ObserveAceWindowsBrakeTemperatureUseCase(brakeTemperatureRepository),
            observeHighThreshold =
                ObserveAceWindowsBrakeTemperatureHighThresholdUseCase(brakeTemperaturePreferencesRepository),
            observeBrakeTemperatureEnabledStates =
                ObserveAceWindowsBrakeTemperatureEnabledStatesUseCase(brakeTemperaturePreferencesRepository),
        )

    @Test
    fun `ViewModelのスコープ終了で手動とデバッグの要求購読を解除する`() =
        runTest(testDispatcher) {
            stubReadoutDefaults(thresholdPercent = 30)
            val viewModel = createViewModel(Channel(Channel.UNLIMITED), ttsEngine)
            try {
                runCurrent()
                assertEquals(1, manualRequests.subscriptionCount.value)
                assertEquals(1, manualHotkeyPresses.subscriptionCount.value)
                assertEquals(1, debugRequests.subscriptionCount.value)
            } finally {
                viewModel.viewModelScope.cancel()
            }
            runCurrent()
            assertEquals(0, manualRequests.subscriptionCount.value)
            assertEquals(0, manualHotkeyPresses.subscriptionCount.value)
            assertEquals(0, debugRequests.subscriptionCount.value)
        }

    @Test
    fun `一覧の依頼はキュー設定が無効でも項目なし文言を末尾に追加してログ保存する`() =
        runTest(testDispatcher) {
            assertManualReadout(hotkey = false)
        }

    @Test
    fun `ホットキーの依頼も項目なし文言を末尾に追加してログ保存する`() =
        runTest(testDispatcher) {
            assertManualReadout(hotkey = true)
        }

    @Test
    fun `音声の項目依頼は保存済みセットに関係なく指定項目を既定文言で読む`() =
        runTest(testDispatcher) {
            val itemKey = AceWindowsReadoutItemKey.MyBestLap.Root
            val key = itemKey
            val text = aceWindowsManualReadoutItemTextDefault(itemKey.value).replace("{laptime}", "1分23秒456")
            val event = AceWindowsManualReadoutText(key, text, text)
            val json = slot<String>()
            manualSets.update { emptyList() }
            stubReadoutDefaults(thresholdPercent = 30, queueEnabledOverrides = mapOf(key to false))
            every { ttsEngine.currentReadoutItemKey } returns null
            every { ttsEngine.speak(event, false, true) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                100L,
                                Simulator.AceWindows,
                                key,
                                text,
                                NarrationOutcome.SPOKEN,
                                NarrationSource.VOICE,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                json.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            val bestLapChannel = Channel<AceWindowsMyBestLapData>(Channel.UNLIMITED)
            val viewModel =
                createViewModel(
                    Channel(Channel.UNLIMITED),
                    ttsEngine,
                    bestLapTimeChannel = bestLapChannel,
                    currentTimeMs = { 100L },
                )
            try {
                runCurrent()
                bestLapChannel.send(AceWindowsMyBestLapData(83_456))
                runCurrent()
                manualItemRequests.emit(ManualReadoutItemRequest(Simulator.AceWindows, itemKey.value))
                runCurrent()
                verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
                verify(exactly = 1) { ttsEngine.speak(event, false, true) }
                coVerify(exactly = 1) {
                    telemetryLogRepository.saveTelemetryLog(
                        NewTelemetryLog(
                            100L,
                            Simulator.AceWindows,
                            key,
                            text,
                            NarrationOutcome.SPOKEN,
                            NarrationSource.VOICE,
                            json.captured,
                        ),
                    )
                }
                confirmVerified(ttsEngine, telemetryLogRepository)
            } finally {
                viewModel.viewModelScope.cancel()
            }
        }

    @Test
    fun `音声の項目依頼が開始音なしの指定なら開始音を鳴らさず読み上げる`() =
        runTest(testDispatcher) {
            val itemKey = AceWindowsReadoutItemKey.MyBestLap.Root
            val key = itemKey
            val text = aceWindowsManualReadoutItemTextDefault(itemKey.value).replace("{laptime}", "1分23秒456")
            val event = AceWindowsManualReadoutText(key, text, text)
            val json = slot<String>()
            manualSets.update { emptyList() }
            stubReadoutDefaults(thresholdPercent = 30, queueEnabledOverrides = mapOf(key to false))
            every { ttsEngine.currentReadoutItemKey } returns null
            every { ttsEngine.speak(event, false, true, false) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                100L,
                                Simulator.AceWindows,
                                key,
                                text,
                                NarrationOutcome.SPOKEN,
                                NarrationSource.VOICE,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                json.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            val bestLapChannel = Channel<AceWindowsMyBestLapData>(Channel.UNLIMITED)
            val viewModel =
                createViewModel(
                    Channel(Channel.UNLIMITED),
                    ttsEngine,
                    bestLapTimeChannel = bestLapChannel,
                    currentTimeMs = { 100L },
                )
            try {
                runCurrent()
                bestLapChannel.send(AceWindowsMyBestLapData(83_456))
                runCurrent()
                val request =
                    ManualReadoutItemRequest(
                        Simulator.AceWindows,
                        itemKey.value,
                        playStartSound = false,
                        matchedPhrase = "自己ベスト",
                    )
                manualItemRequests.emit(request)
                runCurrent()
                assertEquals(listOf(request), notifiedSpoken)
                verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
                verify(exactly = 1) { ttsEngine.speak(event, false, true, false) }
                coVerify(exactly = 1) {
                    telemetryLogRepository.saveTelemetryLog(
                        NewTelemetryLog(
                            100L,
                            Simulator.AceWindows,
                            key,
                            text,
                            NarrationOutcome.SPOKEN,
                            NarrationSource.VOICE,
                            json.captured,
                        ),
                    )
                }
                confirmVerified(ttsEngine, telemetryLogRepository)
            } finally {
                viewModel.viewModelScope.cancel()
            }
        }

    @Test
    fun `音声の項目依頼はACE以外のシミュレーター宛てなら読まない`() =
        runTest(testDispatcher) {
            val bestLapChannel = Channel<AceWindowsMyBestLapData>(Channel.UNLIMITED)
            stubReadoutDefaults(thresholdPercent = 30)
            val viewModel =
                createViewModel(Channel(Channel.UNLIMITED), ttsEngine, bestLapTimeChannel = bestLapChannel)
            try {
                runCurrent()
                bestLapChannel.send(AceWindowsMyBestLapData(83_456))
                runCurrent()
                manualItemRequests.emit(
                    ManualReadoutItemRequest(Simulator.LmuWindows, AceWindowsReadoutItemKey.MyBestLap.Root.value),
                )
                runCurrent()
                confirmVerified(ttsEngine, telemetryLogRepository)
                assertEquals(emptyList(), notifiedSpoken)
            } finally {
                viewModel.viewModelScope.cancel()
            }
        }

    @Test
    fun `音声の項目依頼の読み上げが例外で失敗しても記録して次の依頼を処理する`() =
        runTest(testDispatcher) {
            val itemKey = AceWindowsReadoutItemKey.MyBestLap.Root
            val key = itemKey
            val text = aceWindowsManualReadoutItemTextDefault(itemKey.value).replace("{laptime}", "1分23秒456")
            val event = AceWindowsManualReadoutText(key, text, text)
            val json = slot<String>()
            stubReadoutDefaults(thresholdPercent = 30, queueEnabledOverrides = mapOf(key to false))
            var failing = true
            every { ttsEngine.currentReadoutItemKey } returns null
            every { ttsEngine.speak(event, false, true) } answers {
                if (failing) error("tts error")
            }
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                100L,
                                Simulator.AceWindows,
                                key,
                                text,
                                NarrationOutcome.SPOKEN,
                                NarrationSource.VOICE,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                json.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            val errorCapture = Class.forName("kurou.kodriver.domain.ErrorCaptureKt").kotlin
            val captured = slot<Throwable>()
            mockkStatic(errorCapture)
            every { captureError(capture(captured)) } returns Unit
            val bestLapChannel = Channel<AceWindowsMyBestLapData>(Channel.UNLIMITED)
            val viewModel =
                createViewModel(
                    Channel(Channel.UNLIMITED),
                    ttsEngine,
                    bestLapTimeChannel = bestLapChannel,
                    currentTimeMs = { 100L },
                )
            try {
                runCurrent()
                bestLapChannel.send(AceWindowsMyBestLapData(83_456))
                runCurrent()
                manualItemRequests.emit(ManualReadoutItemRequest(Simulator.AceWindows, itemKey.value))
                runCurrent()
                assertTrue(captured.isCaptured)
                failing = false
                manualItemRequests.emit(ManualReadoutItemRequest(Simulator.AceWindows, itemKey.value))
                runCurrent()
                verify(exactly = 2) { ttsEngine.currentReadoutItemKey }
                verify(exactly = 2) { ttsEngine.speak(event, false, true) }
                verify(exactly = 1) { captureError(captured.captured) }
                coVerify(exactly = 1) {
                    telemetryLogRepository.saveTelemetryLog(
                        NewTelemetryLog(
                            100L,
                            Simulator.AceWindows,
                            key,
                            text,
                            NarrationOutcome.SPOKEN,
                            NarrationSource.VOICE,
                            json.captured,
                        ),
                    )
                }
                confirmVerified(ttsEngine, telemetryLogRepository, errorCapture)
            } finally {
                unmockkStatic(errorCapture)
                viewModel.viewModelScope.cancel()
            }
        }

    @Test
    fun `手動燃料は受信からの経過時間とシミュレーター切替に応じて読み上げる`() =
        runTest(testDispatcher) {
            assertManualReadouts(
                ManualCase(
                    hotkey = false,
                    fuelAgeMs = 5_000L,
                    expectedText = "燃料は残り43%",
                ),
                ManualCase(
                    hotkey = false,
                    fuelAgeMs = 5_001L,
                    expectedText = "燃料残量はデータがありません",
                ),
                ManualCase(
                    hotkey = true,
                    expectedText = "燃料残量はデータがありません",
                ),
                ManualCase(
                    hotkey = false,
                    fuelAgeMs = 0L,
                    expectedText = "後43、後43",
                    concatenate = true,
                ),
                ManualCase(
                    hotkey = false,
                    fuelAgeMs = 0L,
                    expectedText = "燃料残量はデータがありません",
                    switchSimulator = true,
                ),
            )
        }

    @Test
    fun `手動燃料周回数は受信からの経過時間とシミュレーター切替に応じて読み上げる`() =
        runTest(testDispatcher) {
            assertManualReadouts(
                ManualCase(
                    hotkey = false,
                    valueAgeMs = 5_000L,
                    expectedText = "燃料は残り約5周",
                    itemKeys = listOf(AceWindowsReadoutItemKey.RemainingFuelLaps.Root.value),
                ),
                ManualCase(
                    hotkey = false,
                    valueAgeMs = 5_001L,
                    expectedText = "燃料残り周回数はデータがありません",
                    itemKeys = listOf(AceWindowsReadoutItemKey.RemainingFuelLaps.Root.value),
                ),
                ManualCase(
                    hotkey = true,
                    expectedText = "燃料残り周回数はデータがありません",
                    itemKeys = listOf(AceWindowsReadoutItemKey.RemainingFuelLaps.Root.value),
                ),
                ManualCase(
                    hotkey = false,
                    valueAgeMs = 0L,
                    expectedText = "燃料残り周回数はデータがありません",
                    switchSimulator = true,
                    itemKeys = listOf(AceWindowsReadoutItemKey.RemainingFuelLaps.Root.value),
                ),
            )
        }

    @Test
    fun `手動自己ベストラップは経過時間によらず最後の値を読み上げシミュレーター切替でクリアする`() =
        runTest(testDispatcher) {
            assertManualReadouts(
                ManualCase(
                    hotkey = false,
                    valueAgeMs = 5_000L,
                    expectedText = "自己ベストラップ 1分23秒456",
                    itemKeys = listOf(AceWindowsReadoutItemKey.MyBestLap.Root.value),
                ),
                ManualCase(
                    hotkey = false,
                    valueAgeMs = 60_000L,
                    expectedText = "自己ベストラップ 1分23秒456",
                    itemKeys = listOf(AceWindowsReadoutItemKey.MyBestLap.Root.value),
                ),
                ManualCase(
                    hotkey = true,
                    valueAgeMs = 0L,
                    expectedText = "自己ベストラップはデータがありません",
                    switchSimulator = true,
                    itemKeys = listOf(AceWindowsReadoutItemKey.MyBestLap.Root.value),
                ),
            )
        }

    @Test
    fun `手動タイヤ温度は受信からの経過時間とシミュレーター切替に応じて読み上げる`() =
        runTest(testDispatcher) {
            assertManualReadouts(
                ManualCase(
                    hotkey = false,
                    valueAgeMs = 5_000L,
                    expectedText = "フロントレフトのタイヤ温度は85℃",
                    itemKeys = listOf(AceWindowsReadoutItemKey.TyreTemperature.Root.value),
                ),
                ManualCase(
                    hotkey = false,
                    expectedText = "タイヤ温度はデータがありません",
                    itemKeys = listOf(AceWindowsReadoutItemKey.TyreTemperature.Root.value),
                ),
                ManualCase(
                    hotkey = false,
                    valueAgeMs = 5_001L,
                    expectedText = "タイヤ温度はデータがありません",
                    itemKeys = listOf(AceWindowsReadoutItemKey.TyreTemperature.Root.value),
                ),
                ManualCase(
                    hotkey = true,
                    valueAgeMs = 0L,
                    expectedText = "タイヤ温度はデータがありません",
                    switchSimulator = true,
                    itemKeys = listOf(AceWindowsReadoutItemKey.TyreTemperature.Root.value),
                ),
            )
        }

    @Test
    fun `手動前後車ギャップは受信からの経過時間とシミュレーター切替に応じて読み上げる`() =
        runTest(testDispatcher) {
            assertManualReadouts(
                ManualCase(
                    hotkey = false,
                    valueAgeMs = 5_000L,
                    expectedText = "前方1.5秒、後方2.3秒",
                    itemKeys = listOf(AceWindowsReadoutItemKey.CarGap.Root.value),
                ),
                ManualCase(
                    hotkey = false,
                    expectedText = "前後車とのギャップはデータがありません",
                    itemKeys = listOf(AceWindowsReadoutItemKey.CarGap.Root.value),
                ),
                ManualCase(
                    hotkey = false,
                    valueAgeMs = 5_001L,
                    expectedText = "前後車とのギャップはデータがありません",
                    itemKeys = listOf(AceWindowsReadoutItemKey.CarGap.Root.value),
                ),
                ManualCase(
                    hotkey = true,
                    valueAgeMs = 0L,
                    expectedText = "前後車とのギャップはデータがありません",
                    switchSimulator = true,
                    itemKeys = listOf(AceWindowsReadoutItemKey.CarGap.Root.value),
                ),
            )
        }

    @Test
    fun `手動ブレーキ温度は受信からの経過時間とシミュレーター切替に応じて読み上げる`() =
        runTest(testDispatcher) {
            assertManualReadouts(
                ManualCase(
                    hotkey = false,
                    valueAgeMs = 5_000L,
                    expectedText = "フロントレフトのブレーキ温度は485℃",
                    itemKeys = listOf(AceWindowsReadoutItemKey.BrakeTemperature.Root.value),
                ),
                ManualCase(
                    hotkey = false,
                    expectedText = "ブレーキ温度はデータがありません",
                    itemKeys = listOf(AceWindowsReadoutItemKey.BrakeTemperature.Root.value),
                ),
                ManualCase(
                    hotkey = false,
                    valueAgeMs = 5_001L,
                    expectedText = "ブレーキ温度はデータがありません",
                    itemKeys = listOf(AceWindowsReadoutItemKey.BrakeTemperature.Root.value),
                ),
                ManualCase(
                    hotkey = true,
                    valueAgeMs = 0L,
                    expectedText = "ブレーキ温度はデータがありません",
                    switchSimulator = true,
                    itemKeys = listOf(AceWindowsReadoutItemKey.BrakeTemperature.Root.value),
                ),
            )
        }

    private data class ManualCase(
        val hotkey: Boolean,
        val expectedText: String,
        val fuelAgeMs: Long? = null,
        val valueAgeMs: Long? = null,
        val concatenate: Boolean = false,
        val switchSimulator: Boolean = false,
        val itemKeys: List<String>? = null,
    )

    private suspend fun TestScope.assertManualReadouts(vararg cases: ManualCase) {
        cases.forEach { case ->
            clearMocks(
                manualRequestRepository,
                manualHotkeyRepository,
                manualItemRequestRepository,
                manualSetRepository,
                debugRequestRepository,
                bestLapTimeRepository,
                fuelRepository,
                remainingFuelPreferencesRepository,
                remainingFuelLapsRepository,
                remainingFuelLapsPreferencesRepository,
                simulatorPreferencesRepository,
                autoReadoutPreferencesRepository,
                telemetryLogRepository,
                queuePreferencesRepository,
                flagRepository,
                flagPreferencesRepository,
                brakeTemperatureRepository,
                brakeTemperaturePreferencesRepository,
                ffbClippingRepository,
                tyreCarcassTemperatureRepository,
                tyreTemperaturePreferencesRepository,
                vehicleApproachRepository,
                gapRepository,
                vehicleApproachPreferencesRepository,
                ttsEngine,
            )
            assertManualReadout(
                hotkey = case.hotkey,
                fuelAgeMs = case.fuelAgeMs,
                expectedText = case.expectedText,
                concatenate = case.concatenate,
                switchSimulator = case.switchSimulator,
                valueAgeMs = case.valueAgeMs,
                itemKeys = case.itemKeys,
            )
        }
    }

    private suspend fun TestScope.assertManualReadout(
        hotkey: Boolean,
        fuelAgeMs: Long? = null,
        expectedText: String = "読み上げる項目がありません",
        concatenate: Boolean = false,
        switchSimulator: Boolean = false,
        valueAgeMs: Long? = null,
        itemKeys: List<String>? = null,
    ) {
        val fuelKey = AceWindowsReadoutItemKey.RemainingFuel.Root
        val items = itemKeys ?: if (concatenate) listOf(fuelKey.value, fuelKey.value) else listOf(fuelKey.value)
        // 開始音・ログ・優先度のキーは先頭の対応項目の event キーで、対応項目がなければ燃料残量になる。
        val key =
            aceWindowsManualReadoutItemDefinitions[items.first()]?.eventKey as? AceWindowsReadoutItemKey ?: fuelKey
        val event = AceWindowsManualReadoutText(key, expectedText, expectedText)
        if (expectedText != "読み上げる項目がありません") {
            manualSets.update { listOf(ManualReadoutSet("set-1", items)) }
        }
        if (concatenate) {
            manualSets.update {
                listOf(ManualReadoutSet("set-1", items, mapOf(fuelKey.value to "後{percent}")))
            }
        }
        val json = slot<String>()
        stubReadoutDefaults(thresholdPercent = 30, queueEnabledOverrides = mapOf(key to false))
        every { ttsEngine.currentReadoutItemKey } returns null
        every { ttsEngine.speak(event, false, true) } just Runs
        coEvery {
            telemetryLogRepository.saveTelemetryLog(
                match {
                    it ==
                        NewTelemetryLog(
                            100L,
                            Simulator.AceWindows,
                            key,
                            event.text,
                            NarrationOutcome.SPOKEN,
                            NarrationSource.MANUAL,
                            it.telemetryJson,
                        )
                },
            )
        } answers {
            json.captured = firstArg<NewTelemetryLog>().telemetryJson
        }
        val selected = MutableStateFlow<Simulator>(Simulator.AceWindows)
        every { simulatorPreferencesRepository.selectedSimulator() } returns selected
        every { autoReadoutPreferencesRepository.observeAutoReadoutEnabledStates(Simulator.Gt7Ps5.id) } returns
            MutableStateFlow(emptyMap())
        every { autoReadoutPreferencesRepository.observeAutoReadoutOrder(Simulator.Gt7Ps5.id) } returns
            MutableStateFlow(emptyList())
        var nowMs = 100L - (fuelAgeMs ?: 0L)
        val fuelChannel = Channel<AceWindowsFuelData>(Channel.UNLIMITED)
        val lapsChannel = Channel<AceWindowsRemainingFuelLapsData>(Channel.UNLIMITED)
        val bestLapChannel = Channel<AceWindowsMyBestLapData>(Channel.UNLIMITED)
        val tyreChannel = Channel<AceWindowsTyreCarcassTemperatureData>(Channel.UNLIMITED)
        val gapChannel = Channel<AceWindowsCarGapData>(Channel.UNLIMITED)
        val brakeChannel = Channel<AceWindowsBrakeTemperatureData>(Channel.UNLIMITED)
        val viewModel =
            createViewModel(
                fuelChannel,
                ttsEngine,
                gapChannel = gapChannel,
                remainingFuelLapsChannel = lapsChannel,
                bestLapTimeChannel = bestLapChannel,
                tyreCarcassTemperatureChannel = tyreChannel,
                brakeTemperatureChannel = brakeChannel,
                currentTimeMs = { nowMs },
            )
        try {
            val request = ManualReadoutRequest(Simulator.AceWindows, "set-1")
            runCurrent()
            if (fuelAgeMs != null) {
                fuelChannel.send(AceWindowsFuelData(FuelPercent(42.5)))
                runCurrent()
            }
            if (valueAgeMs != null) {
                nowMs = 100L - valueAgeMs
                sendManualReadoutValue(
                    items,
                    ManualValueChannels(bestLapChannel, tyreChannel, brakeChannel, gapChannel, lapsChannel),
                )
                runCurrent()
            }
            nowMs = 100L
            if (switchSimulator) {
                selected.update { Simulator.Gt7Ps5 }
                runCurrent()
                selected.update { Simulator.AceWindows }
                runCurrent()
            }
            if (hotkey) {
                manualHotkeyPresses.emit(request)
            } else {
                manualRequests.emit(request)
            }
            runCurrent()
            verifyManualReadout(event, json.captured)
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }

    private class ManualValueChannels(
        val bestLap: Channel<AceWindowsMyBestLapData>,
        val tyre: Channel<AceWindowsTyreCarcassTemperatureData>,
        val brake: Channel<AceWindowsBrakeTemperatureData>,
        val gap: Channel<AceWindowsCarGapData>,
        val laps: Channel<AceWindowsRemainingFuelLapsData>,
    )

    private suspend fun sendManualReadoutValue(
        items: List<String>,
        channels: ManualValueChannels,
    ) {
        when {
            AceWindowsReadoutItemKey.MyBestLap.Root.value in items -> {
                channels.bestLap.send(AceWindowsMyBestLapData(83_456))
            }

            AceWindowsReadoutItemKey.TyreTemperature.Root.value in items -> {
                channels.tyre.send(tyreCarcassTemperature(84.5f))
            }

            AceWindowsReadoutItemKey.BrakeTemperature.Root.value in items -> {
                channels.brake.send(brakeTemperature(fl = 484.5f))
            }

            AceWindowsReadoutItemKey.CarGap.Root.value in items -> {
                channels.gap.send(AceWindowsCarGapData(1.5f, -2.34f))
            }

            else -> {
                channels.laps.send(AceWindowsRemainingFuelLapsData(remainingLaps = 5.9f))
            }
        }
    }

    private suspend fun verifyManualReadout(
        event: AceWindowsManualReadoutText,
        json: String,
    ) {
        val logged = Json.parseToJsonElement(json).jsonObject
        assertEquals(setOf("state", "settings", "observedAtMs"), logged.keys)
        assertEquals("100", logged.getValue("observedAtMs").jsonPrimitive.content)
        verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
        verify(exactly = 1) { ttsEngine.speak(event, false, true) }
        coVerify(exactly = 1) {
            telemetryLogRepository.saveTelemetryLog(
                NewTelemetryLog(
                    100L,
                    Simulator.AceWindows,
                    event.readoutItemKey,
                    event.text,
                    NarrationOutcome.SPOKEN,
                    NarrationSource.MANUAL,
                    json,
                ),
            )
        }
        verify(exactly = 1) { manualRequestRepository.observeRequests() }
        verify(exactly = 1) { manualHotkeyRepository.pressStream() }
        verify(exactly = 1) { manualSetRepository.observeSets() }
        confirmVerified(
            ttsEngine,
            telemetryLogRepository,
            manualRequestRepository,
            manualHotkeyRepository,
            manualSetRepository,
        )
    }

    @Test
    fun `別シミュレーター宛てとセットなしとACE未選択の依頼は読み上げない`() =
        runTest(testDispatcher) {
            val selected = MutableStateFlow<Simulator>(Simulator.AceWindows)
            stubReadoutDefaults(thresholdPercent = 30)
            every { simulatorPreferencesRepository.selectedSimulator() } returns selected
            every {
                autoReadoutPreferencesRepository.observeAutoReadoutEnabledStates(Simulator.LmuWindows.id)
            } returns MutableStateFlow(emptyMap())
            every {
                autoReadoutPreferencesRepository.observeAutoReadoutOrder(Simulator.LmuWindows.id)
            } returns MutableStateFlow(emptyList())
            val viewModel = createViewModel(Channel(Channel.UNLIMITED), ttsEngine)
            try {
                runCurrent()
                manualRequests.emit(ManualReadoutRequest(Simulator.LmuWindows, "set-1"))
                manualRequests.emit(ManualReadoutRequest(Simulator.AceWindows, "missing"))
                runCurrent()
                selected.value = Simulator.LmuWindows
                runCurrent()
                manualRequests.emit(ManualReadoutRequest(Simulator.AceWindows, "set-1"))
                manualHotkeyPresses.emit(ManualReadoutRequest(Simulator.LmuWindows, "set-1"))
                manualHotkeyPresses.emit(ManualReadoutRequest(Simulator.AceWindows, "missing"))
                manualHotkeyPresses.emit(ManualReadoutRequest(Simulator.AceWindows, "set-1"))
                runCurrent()
                verify(exactly = 1) { manualRequestRepository.observeRequests() }
                verify(exactly = 1) { manualHotkeyRepository.pressStream() }
                verify(exactly = 4) { manualSetRepository.observeSets() }
                confirmVerified(
                    ttsEngine,
                    telemetryLogRepository,
                    manualRequestRepository,
                    manualHotkeyRepository,
                    manualSetRepository,
                )
            } finally {
                viewModel.viewModelScope.cancel()
            }
        }

    @Test
    fun `自由文言の解決に失敗しても次のテレメトリを収集して読み上げる`() =
        runTest(testDispatcher) {
            val channel = Channel<AceWindowsFlagData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            val key = AceWindowsReadoutItemKey.Flag.Root
            stubReadoutDefaults(thresholdPercent = 30)
            val skippedJson = slot<String>()
            val spokenJson = slot<String>()
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                0L,
                                Simulator.AceWindows,
                                key,
                                "",
                                NarrationOutcome.SKIPPED,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                skippedJson.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                0L,
                                Simulator.AceWindows,
                                key,
                                "復旧",
                                NarrationOutcome.SPOKEN,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                spokenJson.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            createViewModel(
                fuelChannel = Channel(Channel.UNLIMITED),
                flagChannel = channel,
                ttsEngine = tts,
                readoutText = {
                    if (it == AceWindowsBlueFlag()) error("preference error")
                    "復旧"
                },
            )

            channel.send(flag(AceWindowsFlagType.NO_FLAG))
            channel.send(flag(AceWindowsFlagType.BLUE_FLAG))
            channel.send(flag(AceWindowsFlagType.RED_FLAG))

            assertEquals(listOf<SpeechEvent>(AceWindowsRedFlag("復旧")), spokenTexts)
            verify(exactly = 1) { tts.currentReadoutItemKey }
            verify(exactly = 1) { tts.speak(AceWindowsRedFlag("復旧"), false) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        0L,
                        Simulator.AceWindows,
                        key,
                        "",
                        NarrationOutcome.SKIPPED,
                        NarrationSource.AUTO,
                        skippedJson.captured,
                    ),
                )
            }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        0L,
                        Simulator.AceWindows,
                        key,
                        "復旧",
                        NarrationOutcome.SPOKEN,
                        NarrationSource.AUTO,
                        spokenJson.captured,
                    ),
                )
            }
            confirmVerified(tts, telemetryLogRepository)
        }

    @Test
    fun `残量が閾値以下になると読み上げる`() =
        runTest(testDispatcher) {
            val channel = Channel<AceWindowsFuelData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(thresholdPercent = 30)
            createViewModel(fuelChannel = channel, ttsEngine = ttsEngine, readoutText = { "残り20%" })

            channel.send(fuel(50.0))
            channel.send(fuel(20.0))

            assertEquals(
                listOf<SpeechEvent>(AceWindowsRemainingFuelWarning(20, "残り20%")),
                spokenTexts,
            )
        }

    @Test
    fun `手動読み上げ中に燃料残量警告が読まれなかった場合は手動の終了後に再度判定して読み上げる`() =
        runTest(testDispatcher) {
            val channel = Channel<AceWindowsFuelData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            every { ttsEngine.currentReadoutItemKey } returns AceWindowsReadoutItemKey.MyBestLap.Root
            every { ttsEngine.currentIsManual } returns true
            stubReadoutDefaults(
                thresholdPercent = 30,
                queueEnabledOverrides = mapOf(AceWindowsReadoutItemKey.RemainingFuel.Root to false),
            )
            createViewModel(fuelChannel = channel, ttsEngine = ttsEngine)

            channel.send(fuel(20.0))
            assertEquals(emptyList<SpeechEvent>(), spokenTexts)

            every { ttsEngine.currentReadoutItemKey } returns null
            every { ttsEngine.currentIsManual } returns false
            channel.send(fuel(20.0))
            channel.send(fuel(19.0))

            assertEquals(
                listOf<SpeechEvent>(AceWindowsRemainingFuelWarning(20, "燃料は残り20%")),
                spokenTexts,
            )
        }

    @Test
    fun `給油後は燃料残量警告を再度読み上げる`() =
        runTest(testDispatcher) {
            val channel = Channel<AceWindowsFuelData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(thresholdPercent = 30)
            createViewModel(fuelChannel = channel, ttsEngine = ttsEngine)

            channel.send(fuel(50.0))
            channel.send(fuel(20.0))
            channel.send(fuel(20.0))
            channel.send(fuel(80.0))
            channel.send(fuel(20.0))

            assertEquals(
                listOf<SpeechEvent>(
                    AceWindowsRemainingFuelWarning(20, "燃料は残り20%"),
                    AceWindowsRemainingFuelWarning(20, "燃料は残り20%"),
                ),
                spokenTexts,
            )
        }

    @Test
    fun `読み上げが発生したら現在と直前の燃料データを保存する`() =
        runTest(testDispatcher) {
            val channel = Channel<AceWindowsFuelData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val telemetryJsonSlot = slot<String>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(thresholdPercent = 30)
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                123_456L,
                                Simulator.AceWindows,
                                AceWindowsReadoutItemKey.RemainingFuel.Root,
                                "燃料は残り20%",
                                NarrationOutcome.QUEUED,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            ) && it.telemetryJson.let { it.isNotEmpty() }
                    },
                )
            } just Runs
            createViewModel(fuelChannel = channel, ttsEngine = ttsEngine, currentTimeMs = { 123_456L })

            channel.send(fuel(50.0))
            channel.send(fuel(20.0))

            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        telemetryJsonSlot.captured = it.telemetryJson
                        it ==
                            NewTelemetryLog(
                                123_456L,
                                Simulator.AceWindows,
                                AceWindowsReadoutItemKey.RemainingFuel.Root,
                                "燃料は残り20%",
                                NarrationOutcome.QUEUED,
                                NarrationSource.AUTO,
                                telemetryJsonSlot.captured,
                            )
                    },
                )
            }
            assertEquals(true, telemetryJsonSlot.captured.contains(""""previousFuel":{"remainingPercent":50.0}"""))
            assertEquals(true, telemetryJsonSlot.captured.contains(""""fuel":{"remainingPercent":20.0}"""))
            confirmVerified(telemetryLogRepository)
            assertEquals(true, telemetryJsonSlot.captured.contains(""""observedAtMs":123456"""))
        }

    @Test
    fun `燃料残量項目が無効のときは読み上げない`() =
        runTest(testDispatcher) {
            val channel = Channel<AceWindowsFuelData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(
                thresholdPercent = 30,
                enabledOverrides = mapOf(AceWindowsReadoutItemKey.RemainingFuel.Root to false),
            )
            createViewModel(fuelChannel = channel, ttsEngine = ttsEngine)

            channel.send(fuel(50.0))
            channel.send(fuel(20.0))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `燃料残り周回数が閾値以下になると読み上げる`() =
        runTest(testDispatcher) {
            val remainingFuelLapsChannel = Channel<AceWindowsRemainingFuelLapsData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(thresholdPercent = 30, remainingFuelLapsThreshold = 2)
            stubRemainingFuelLapsTelemetryLog()
            createViewModel(
                fuelChannel = Channel(Channel.UNLIMITED),
                ttsEngine = ttsEngine,
                remainingFuelLapsChannel = remainingFuelLapsChannel,
            )

            remainingFuelLapsChannel.send(AceWindowsRemainingFuelLapsData(remainingLaps = 3.5f))
            remainingFuelLapsChannel.send(AceWindowsRemainingFuelLapsData(remainingLaps = 2.5f))
            remainingFuelLapsChannel.send(AceWindowsRemainingFuelLapsData(remainingLaps = 2.1f))
            remainingFuelLapsChannel.send(AceWindowsRemainingFuelLapsData(remainingLaps = 1.9f))

            assertEquals(
                listOf<SpeechEvent>(
                    AceWindowsRemainingFuelLapsWarning(2, "燃料は残り約2周"),
                    AceWindowsRemainingFuelLapsWarning(1, "燃料は残り約1周"),
                ),
                spokenTexts,
            )
        }

    @Test
    fun `燃料残り周回数の読み上げ時に現在と直前のデータを保存する`() =
        runTest(testDispatcher) {
            val remainingFuelLapsChannel = Channel<AceWindowsRemainingFuelLapsData>(Channel.UNLIMITED)
            val telemetryJsonSlot = slot<String>()
            val ttsEngine = mockTts(mutableListOf())
            stubReadoutDefaults(thresholdPercent = 30, remainingFuelLapsThreshold = 3)
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                123_456L,
                                Simulator.AceWindows,
                                AceWindowsReadoutItemKey.RemainingFuelLaps.Root,
                                "燃料は残り約3周",
                                NarrationOutcome.QUEUED,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            ) && it.telemetryJson.let { it.isNotEmpty() }
                    },
                )
            } just Runs
            createViewModel(
                fuelChannel = Channel(Channel.UNLIMITED),
                ttsEngine = ttsEngine,
                remainingFuelLapsChannel = remainingFuelLapsChannel,
                currentTimeMs = { 123_456L },
            )

            remainingFuelLapsChannel.send(AceWindowsRemainingFuelLapsData(remainingLaps = 4.5f))
            remainingFuelLapsChannel.send(AceWindowsRemainingFuelLapsData(remainingLaps = 3.5f))

            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        telemetryJsonSlot.captured = it.telemetryJson
                        it ==
                            NewTelemetryLog(
                                123_456L,
                                Simulator.AceWindows,
                                AceWindowsReadoutItemKey.RemainingFuelLaps.Root,
                                "燃料は残り約3周",
                                NarrationOutcome.QUEUED,
                                NarrationSource.AUTO,
                                telemetryJsonSlot.captured,
                            )
                    },
                )
            }
            assertEquals(
                true,
                telemetryJsonSlot.captured.contains(""""previousRemainingFuelLaps":{"remainingLaps":4.5}"""),
            )
            assertEquals(true, telemetryJsonSlot.captured.contains(""""remainingFuelLaps":{"remainingLaps":3.5}"""))
            confirmVerified(telemetryLogRepository)
        }

    @Test
    fun `燃料残り周回数項目が無効のときは読み上げない`() =
        runTest(testDispatcher) {
            val remainingFuelLapsChannel = Channel<AceWindowsRemainingFuelLapsData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(
                thresholdPercent = 30,
                enabledOverrides = mapOf(AceWindowsReadoutItemKey.RemainingFuelLaps.Root to false),
            )
            createViewModel(
                fuelChannel = Channel(Channel.UNLIMITED),
                ttsEngine = ttsEngine,
                remainingFuelLapsChannel = remainingFuelLapsChannel,
            )

            remainingFuelLapsChannel.send(AceWindowsRemainingFuelLapsData(remainingLaps = 1.5f))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    private fun stubRemainingFuelLapsTelemetryLog() {
        coEvery {
            telemetryLogRepository.saveTelemetryLog(
                NewTelemetryLog(
                    0L,
                    Simulator.AceWindows,
                    AceWindowsReadoutItemKey.RemainingFuelLaps.Root,
                    "燃料は残り約3周",
                    NarrationOutcome.SPOKEN,
                    NarrationSource.AUTO,
                    "{}",
                ),
            )
        } just Runs
    }

    /**
     * simulator/enabledStates/autoReadoutOrder/thresholdの標準スタブをまとめて設定する。
     * ViewModelがコンストラクタ内で即座にFlowを購読・combineするため、必ず [createViewModel] の前に呼ぶこと。
     */
    @Suppress("LongParameterList")
    private fun stubReadoutDefaults(
        thresholdPercent: Int,
        enabledOverrides: Map<ReadoutItemKey, Boolean> = emptyMap(),
        orderOverride: List<ReadoutItemKey> = listOf(AceWindowsReadoutItemKey.RemainingFuel.Root),
        flagEnabledOverrides: Map<ReadoutItemKey, Boolean> = emptyMap(),
        tyreTemperatureHighThresholdCelsius: Int = 90,
        tyreTemperatureEnabledOverrides: Map<ReadoutItemKey, Boolean> = emptyMap(),
        vehicleApproachEnabledOverrides: Map<ReadoutItemKey, Boolean> =
            mapOf(
                AceWindowsReadoutItemKey.VehicleApproach.Root to true,
                AceWindowsReadoutItemKey.VehicleApproach.StartReadout to true,
            ),
        vehicleApproachThresholdMeters: Double = 10.0,
        remainingFuelLapsThreshold: Int = 3,
        selectedSimulator: Simulator = Simulator.AceWindows,
        queueEnabledOverrides: Map<ReadoutItemKey, Boolean> = emptyMap(),
        brakeTemperatureHighThresholdCelsius: Int = 800,
        brakeTemperatureEnabledOverrides: Map<ReadoutItemKey, Boolean> = emptyMap(),
    ) {
        every {
            brakeTemperaturePreferencesRepository.observeHighThresholdCelsius()
        } returns MutableStateFlow(Celsius(brakeTemperatureHighThresholdCelsius))
        every {
            brakeTemperaturePreferencesRepository.observeEnabledStates()
        } returns MutableStateFlow(brakeTemperatureEnabledOverrides)
        every { simulatorPreferencesRepository.selectedSimulator() } returns MutableStateFlow(selectedSimulator)
        every {
            autoReadoutPreferencesRepository.observeAutoReadoutEnabledStates(selectedSimulator.id)
        } returns MutableStateFlow(enabledOverrides)
        every {
            autoReadoutPreferencesRepository.observeAutoReadoutOrder(selectedSimulator.id)
        } returns MutableStateFlow(orderOverride)
        every {
            remainingFuelPreferencesRepository.observeThresholdPercent()
        } returns MutableStateFlow(thresholdPercent)
        every {
            remainingFuelLapsPreferencesRepository.observeThresholdLaps()
        } returns MutableStateFlow(remainingFuelLapsThreshold)
        every {
            queuePreferencesRepository.observeQueueEnabledStates()
        } returns MutableStateFlow(queueEnabledOverrides)
        every { flagPreferencesRepository.observeFlagEnabledStates() } returns MutableStateFlow(flagEnabledOverrides)
        every {
            tyreTemperaturePreferencesRepository.observeHighThresholdCelsius()
        } returns MutableStateFlow(Celsius(tyreTemperatureHighThresholdCelsius))
        every {
            tyreTemperaturePreferencesRepository.observeEnabledStates()
        } returns MutableStateFlow(tyreTemperatureEnabledOverrides)
        every {
            vehicleApproachPreferencesRepository.observeEnabledStates()
        } returns MutableStateFlow(vehicleApproachEnabledOverrides)
        every {
            vehicleApproachPreferencesRepository.observeThresholdMeters()
        } returns MutableStateFlow(vehicleApproachThresholdMeters)
        coEvery {
            telemetryLogRepository.saveTelemetryLog(
                NewTelemetryLog(
                    0L,
                    Simulator.AceWindows,
                    AceWindowsReadoutItemKey.RemainingFuel.Root,
                    "燃料は残り20%",
                    NarrationOutcome.SPOKEN,
                    NarrationSource.AUTO,
                    "{}",
                ),
            )
        } just Runs
    }

    @Test
    fun `ACE以外のシミュレーターを選択中は各テレメトリを読み上げない`() =
        runTest(testDispatcher) {
            val fuelChannel = Channel<AceWindowsFuelData>(Channel.UNLIMITED)
            val flagChannel = Channel<AceWindowsFlagData>(Channel.UNLIMITED)
            val tyreCarcassTemperatureChannel = Channel<AceWindowsTyreCarcassTemperatureData>(Channel.UNLIMITED)
            val vehicleApproachChannel = Channel<AceWindowsVehicleApproachData>(Channel.UNLIMITED)
            val brakeTemperatureChannel = Channel<AceWindowsBrakeTemperatureData>(Channel.UNLIMITED)
            val bestLapTimeChannel = Channel<AceWindowsMyBestLapData>(Channel.UNLIMITED)
            val remainingFuelLapsChannel = Channel<AceWindowsRemainingFuelLapsData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(
                thresholdPercent = 30,
                enabledOverrides =
                    mapOf(
                        AceWindowsReadoutItemKey.MyBestLap.Root to true,
                        AceWindowsReadoutItemKey.BrakeTemperature.Root to true,
                    ),
                remainingFuelLapsThreshold = 2,
                selectedSimulator = Simulator.LmuWindows,
            )
            createViewModel(
                fuelChannel = fuelChannel,
                ttsEngine = ttsEngine,
                flagChannel = flagChannel,
                tyreCarcassTemperatureChannel = tyreCarcassTemperatureChannel,
                vehicleApproachChannel = vehicleApproachChannel,
                bestLapTimeChannel = bestLapTimeChannel,
                remainingFuelLapsChannel = remainingFuelLapsChannel,
                brakeTemperatureChannel = brakeTemperatureChannel,
            )

            fuelChannel.send(fuel(50.0))
            fuelChannel.send(fuel(20.0))
            flagChannel.send(flag(AceWindowsFlagType.NO_FLAG))
            flagChannel.send(flag(AceWindowsFlagType.WHITE_FLAG))
            tyreCarcassTemperatureChannel.send(tyreCarcassTemperature(fl = 85.0f))
            tyreCarcassTemperatureChannel.send(tyreCarcassTemperature(fl = 95.0f))
            vehicleApproachChannel.send(vehicleApproach(distanceMeters = 5.0))
            brakeTemperatureChannel.send(brakeTemperature(fl = 850.0f))
            bestLapTimeChannel.send(bestLapTime(90_000))
            bestLapTimeChannel.send(bestLapTime(89_000))
            remainingFuelLapsChannel.send(AceWindowsRemainingFuelLapsData(remainingLaps = 3.5f))
            remainingFuelLapsChannel.send(AceWindowsRemainingFuelLapsData(remainingLaps = 2.5f))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
            verify(exactly = 0) {
                ttsEngine.speak(AceWindowsRemainingFuelWarning(20, "燃料は残り20%"), false)
                ttsEngine.speak(AceWindowsWhiteFlag("ホワイトフラッグ"), false)
                ttsEngine.speak(AceWindowsTyreOverheat(95, WheelIndex.FRONT_LEFT, "タイヤ過熱 フロントレフト 95度"), false)
                ttsEngine.speak(AceWindowsVehicleApproach("車両接近"), false)
                ttsEngine.speak(AceWindowsBrakeOverheat(800, WheelIndex.FRONT_LEFT, "ブレーキ過熱 フロントレフト 800度"), false)
                ttsEngine.speak(AceWindowsMyBestLap(89_000, "自己ベストラップ更新 1分29秒000"), false)
                ttsEngine.speak(AceWindowsRemainingFuelLapsWarning(2, "燃料は残り約2周"), false)
            }
            confirmVerified(ttsEngine)
        }

    @Test
    fun `フラッグが変化すると読み上げる`() =
        runTest(testDispatcher) {
            val fuelChannel = Channel<AceWindowsFuelData>(Channel.UNLIMITED)
            val flagChannel = Channel<AceWindowsFlagData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(thresholdPercent = 30)
            createViewModel(fuelChannel = fuelChannel, ttsEngine = ttsEngine, flagChannel = flagChannel)

            flagChannel.send(flag(AceWindowsFlagType.NO_FLAG))
            listOf(
                AceWindowsFlagType.WHITE_FLAG,
                AceWindowsFlagType.GREEN_FLAG,
                AceWindowsFlagType.RED_FLAG,
                AceWindowsFlagType.BLUE_FLAG,
                AceWindowsFlagType.YELLOW_FLAG,
                AceWindowsFlagType.BLACK_FLAG,
                AceWindowsFlagType.BLACK_WHITE_FLAG,
                AceWindowsFlagType.ORANGE_CIRCLE_FLAG,
                AceWindowsFlagType.RED_YELLOW_STRIPES_FLAG,
            ).forEach { type ->
                flagChannel.send(flag(type))
            }

            assertEquals<List<SpeechEvent>>(
                listOf(
                    AceWindowsWhiteFlag("ホワイトフラッグ"),
                    AceWindowsGreenFlag("グリーンフラッグ"),
                    AceWindowsRedFlag("レッドフラッグ"),
                    AceWindowsBlueFlag("ブルーフラッグ"),
                    AceWindowsYellowFlag("イエローフラッグ"),
                    AceWindowsBlackFlag("ブラックフラッグ"),
                    AceWindowsBlackWhiteFlag("ブラック・ホワイトフラッグ"),
                    AceWindowsOrangeCircleFlag("オレンジボールフラッグ、車両に不具合があります"),
                    AceWindowsRedYellowStripesFlag("レッド・イエローストライプフラッグ、路面が滑りやすいです"),
                ),
                spokenTexts,
            )
        }

    @Test
    fun `フラッグ項目が無効のときは読み上げない`() =
        runTest(testDispatcher) {
            val fuelChannel = Channel<AceWindowsFuelData>(Channel.UNLIMITED)
            val flagChannel = Channel<AceWindowsFlagData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(
                thresholdPercent = 30,
                enabledOverrides = mapOf(AceWindowsReadoutItemKey.Flag.Root to false),
            )
            createViewModel(fuelChannel = fuelChannel, ttsEngine = ttsEngine, flagChannel = flagChannel)

            flagChannel.send(flag(AceWindowsFlagType.NO_FLAG))
            listOf(
                AceWindowsFlagType.WHITE_FLAG,
                AceWindowsFlagType.GREEN_FLAG,
                AceWindowsFlagType.RED_FLAG,
                AceWindowsFlagType.BLUE_FLAG,
                AceWindowsFlagType.YELLOW_FLAG,
                AceWindowsFlagType.BLACK_FLAG,
                AceWindowsFlagType.BLACK_WHITE_FLAG,
                AceWindowsFlagType.ORANGE_CIRCLE_FLAG,
                AceWindowsFlagType.RED_YELLOW_STRIPES_FLAG,
            ).forEach { type ->
                flagChannel.send(flag(type))
            }

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `個別のフラッグ項目が無効のときは読み上げない`() =
        runTest(testDispatcher) {
            val fuelChannel = Channel<AceWindowsFuelData>(Channel.UNLIMITED)
            val flagChannel = Channel<AceWindowsFlagData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(
                thresholdPercent = 30,
                flagEnabledOverrides =
                    mapOf(
                        AceWindowsReadoutItemKey.Flag.WhiteFlag to false,
                        AceWindowsReadoutItemKey.Flag.GreenFlag to false,
                        AceWindowsReadoutItemKey.Flag.RedFlag to false,
                        AceWindowsReadoutItemKey.Flag.BlueFlag to false,
                        AceWindowsReadoutItemKey.Flag.YellowFlag to false,
                        AceWindowsReadoutItemKey.Flag.BlackFlag to false,
                        AceWindowsReadoutItemKey.Flag.BlackWhiteFlag to false,
                        AceWindowsReadoutItemKey.Flag.OrangeCircleFlag to false,
                        AceWindowsReadoutItemKey.Flag.RedYellowStripesFlag to false,
                    ),
            )
            createViewModel(fuelChannel = fuelChannel, ttsEngine = ttsEngine, flagChannel = flagChannel)

            flagChannel.send(flag(AceWindowsFlagType.NO_FLAG))
            listOf(
                AceWindowsFlagType.WHITE_FLAG,
                AceWindowsFlagType.GREEN_FLAG,
                AceWindowsFlagType.RED_FLAG,
                AceWindowsFlagType.BLUE_FLAG,
                AceWindowsFlagType.YELLOW_FLAG,
                AceWindowsFlagType.BLACK_FLAG,
                AceWindowsFlagType.BLACK_WHITE_FLAG,
                AceWindowsFlagType.ORANGE_CIRCLE_FLAG,
                AceWindowsFlagType.RED_YELLOW_STRIPES_FLAG,
            ).forEach { type ->
                flagChannel.send(flag(type))
            }

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `タイヤが高温になると判定時に解決した本文を保持して読み上げる`() =
        runTest(testDispatcher) {
            val fuelChannel = Channel<AceWindowsFuelData>(Channel.UNLIMITED)
            val tyreCarcassTemperatureChannel = Channel<AceWindowsTyreCarcassTemperatureData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(thresholdPercent = 30, tyreTemperatureHighThresholdCelsius = 90)
            createViewModel(
                fuelChannel = fuelChannel,
                ttsEngine = ttsEngine,
                tyreCarcassTemperatureChannel = tyreCarcassTemperatureChannel,
                readoutText = { "過熱注意 95度" },
            )

            tyreCarcassTemperatureChannel.send(tyreCarcassTemperature(fl = 85.0f))
            tyreCarcassTemperatureChannel.send(tyreCarcassTemperature(fl = 95.0f))

            assertEquals(
                listOf<SpeechEvent>(AceWindowsTyreOverheat(95, WheelIndex.FRONT_LEFT, "過熱注意 95度")),
                spokenTexts,
            )
        }

    @Test
    fun `タイヤ温度項目が無効のときは読み上げない`() =
        runTest(testDispatcher) {
            val fuelChannel = Channel<AceWindowsFuelData>(Channel.UNLIMITED)
            val tyreCarcassTemperatureChannel = Channel<AceWindowsTyreCarcassTemperatureData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(
                thresholdPercent = 30,
                enabledOverrides = mapOf(AceWindowsReadoutItemKey.TyreTemperature.Root to false),
                tyreTemperatureHighThresholdCelsius = 90,
            )
            createViewModel(
                fuelChannel = fuelChannel,
                ttsEngine = ttsEngine,
                tyreCarcassTemperatureChannel = tyreCarcassTemperatureChannel,
            )

            tyreCarcassTemperatureChannel.send(tyreCarcassTemperature(fl = 85.0f))
            tyreCarcassTemperatureChannel.send(tyreCarcassTemperature(fl = 95.0f))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `ブレーキ温度が保存した閾値以上になると読み上げる`() =
        runTest(testDispatcher) {
            val brakeTemperatureChannel = Channel<AceWindowsBrakeTemperatureData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(
                thresholdPercent = 30,
                enabledOverrides = mapOf(AceWindowsReadoutItemKey.BrakeTemperature.Root to true),
                brakeTemperatureHighThresholdCelsius = 700,
            )
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                0L,
                                Simulator.AceWindows,
                                AceWindowsReadoutItemKey.BrakeTemperature.Root,
                                "ブレーキ過熱 フロントレフト 710度",
                                NarrationOutcome.QUEUED,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            ) &&
                            it.telemetryJson.let {
                                it.contains(
                                    """"brakeTemperature":{"wheels":{"FRONT_LEFT":710.0}}""",
                                )
                            }
                    },
                )
            } just Runs
            createViewModel(
                fuelChannel = Channel(Channel.UNLIMITED),
                ttsEngine = ttsEngine,
                brakeTemperatureChannel = brakeTemperatureChannel,
            )

            brakeTemperatureChannel.send(brakeTemperature(fl = 650.0f))
            brakeTemperatureChannel.send(brakeTemperature(fl = 710.0f))

            assertEquals(
                listOf<SpeechEvent>(AceWindowsBrakeOverheat(710, WheelIndex.FRONT_LEFT, "ブレーキ過熱 フロントレフト 710度")),
                spokenTexts,
            )
        }

    @Test
    fun `FFBクリッピングが発生すると固定文言を読み上げ連続では読み上げない`() =
        runTest(testDispatcher) {
            val ffbClippingChannel = Channel<AceWindowsFfbClippingData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(
                thresholdPercent = 30,
                enabledOverrides = mapOf(AceWindowsReadoutItemKey.FfbClipping.Root to true),
                queueEnabledOverrides = mapOf(AceWindowsReadoutItemKey.FfbClipping.Root to true),
            )
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                0L,
                                Simulator.AceWindows,
                                AceWindowsReadoutItemKey.FfbClipping.Root,
                                "FFBクリッピング",
                                NarrationOutcome.QUEUED,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            ) && it.telemetryJson.let { it.contains(""""ffbClipping":{"ffbStrength":1.0}""") }
                    },
                )
            } just Runs
            createViewModel(
                fuelChannel = Channel(Channel.UNLIMITED),
                ttsEngine = ttsEngine,
                ffbClippingChannel = ffbClippingChannel,
            )

            ffbClippingChannel.send(ffbClipping(0.5f))
            ffbClippingChannel.send(ffbClipping(1.0f))
            ffbClippingChannel.send(ffbClipping(1.0f))

            assertEquals(listOf<SpeechEvent>(AceWindowsFfbClipping("FFBクリッピング")), spokenTexts)
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                0L,
                                Simulator.AceWindows,
                                AceWindowsReadoutItemKey.FfbClipping.Root,
                                "FFBクリッピング",
                                NarrationOutcome.QUEUED,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            ) && it.telemetryJson.let { it.contains(""""ffbClipping":{"ffbStrength":1.0}""") }
                    },
                )
            }
            confirmVerified(telemetryLogRepository)
        }

    @Test
    fun `ACE以外へ切り替えて戻ると自動読み上げの判定状態を取り直す`() =
        runTest(testDispatcher) {
            val selected = MutableStateFlow<Simulator>(Simulator.AceWindows)
            val ffbClippingChannel = Channel<AceWindowsFfbClippingData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(
                thresholdPercent = 30,
                enabledOverrides = mapOf(AceWindowsReadoutItemKey.FfbClipping.Root to true),
                queueEnabledOverrides = mapOf(AceWindowsReadoutItemKey.FfbClipping.Root to true),
            )
            every { simulatorPreferencesRepository.selectedSimulator() } returns selected
            every {
                autoReadoutPreferencesRepository.observeAutoReadoutEnabledStates(Simulator.LmuWindows.id)
            } returns MutableStateFlow(emptyMap())
            every {
                autoReadoutPreferencesRepository.observeAutoReadoutOrder(Simulator.LmuWindows.id)
            } returns MutableStateFlow(emptyList())
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                0L,
                                Simulator.AceWindows,
                                AceWindowsReadoutItemKey.FfbClipping.Root,
                                "FFBクリッピング",
                                NarrationOutcome.QUEUED,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } just Runs
            createViewModel(
                fuelChannel = Channel(Channel.UNLIMITED),
                ttsEngine = ttsEngine,
                ffbClippingChannel = ffbClippingChannel,
            )

            ffbClippingChannel.send(ffbClipping(1.0f))
            selected.value = Simulator.LmuWindows
            runCurrent()
            selected.value = Simulator.AceWindows
            runCurrent()
            ffbClippingChannel.send(ffbClipping(1.0f))
            runCurrent()

            assertEquals(
                listOf<SpeechEvent>(
                    AceWindowsFfbClipping("FFBクリッピング"),
                    AceWindowsFfbClipping("FFBクリッピング"),
                ),
                spokenTexts,
            )
            coVerify(exactly = 2) {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                0L,
                                Simulator.AceWindows,
                                AceWindowsReadoutItemKey.FfbClipping.Root,
                                "FFBクリッピング",
                                NarrationOutcome.QUEUED,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            }
            confirmVerified(telemetryLogRepository)
        }

    @Test
    fun `FFBクリッピングの一覧スイッチが無効のときは読み上げない`() =
        runTest(testDispatcher) {
            val ffbClippingChannel = Channel<AceWindowsFfbClippingData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(
                thresholdPercent = 30,
                enabledOverrides = mapOf(AceWindowsReadoutItemKey.FfbClipping.Root to false),
            )
            createViewModel(
                fuelChannel = Channel(Channel.UNLIMITED),
                ttsEngine = ttsEngine,
                ffbClippingChannel = ffbClippingChannel,
            )

            ffbClippingChannel.send(ffbClipping(1.0f))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `ブレーキ温度の一覧スイッチが無効のときは読み上げない`() =
        runTest(testDispatcher) {
            val brakeTemperatureChannel = Channel<AceWindowsBrakeTemperatureData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(
                thresholdPercent = 30,
                enabledOverrides = mapOf(AceWindowsReadoutItemKey.BrakeTemperature.Root to false),
            )
            createViewModel(
                fuelChannel = Channel(Channel.UNLIMITED),
                ttsEngine = ttsEngine,
                brakeTemperatureChannel = brakeTemperatureChannel,
            )

            brakeTemperatureChannel.send(brakeTemperature(fl = 850.0f))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `ブレーキの過熱警告スイッチが無効のときは読み上げない`() =
        runTest(testDispatcher) {
            val brakeTemperatureChannel = Channel<AceWindowsBrakeTemperatureData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(
                thresholdPercent = 30,
                enabledOverrides = mapOf(AceWindowsReadoutItemKey.BrakeTemperature.Root to true),
                brakeTemperatureEnabledOverrides =
                    mapOf(AceWindowsReadoutItemKey.BrakeTemperature.OverheatWarning to false),
            )
            createViewModel(
                fuelChannel = Channel(Channel.UNLIMITED),
                ttsEngine = ttsEngine,
                brakeTemperatureChannel = brakeTemperatureChannel,
            )

            brakeTemperatureChannel.send(brakeTemperature(fl = 850.0f))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `過熱警告スイッチが無効のときは読み上げない`() =
        runTest(testDispatcher) {
            val fuelChannel = Channel<AceWindowsFuelData>(Channel.UNLIMITED)
            val tyreCarcassTemperatureChannel = Channel<AceWindowsTyreCarcassTemperatureData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(
                thresholdPercent = 30,
                tyreTemperatureHighThresholdCelsius = 90,
                tyreTemperatureEnabledOverrides =
                    mapOf(AceWindowsReadoutItemKey.TyreTemperature.OverheatWarning to false),
            )
            createViewModel(
                fuelChannel = fuelChannel,
                ttsEngine = ttsEngine,
                tyreCarcassTemperatureChannel = tyreCarcassTemperatureChannel,
            )

            tyreCarcassTemperatureChannel.send(tyreCarcassTemperature(fl = 85.0f))
            tyreCarcassTemperatureChannel.send(tyreCarcassTemperature(fl = 95.0f))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `読み上げが発生したら現在と直前のタイヤカーカス温度を保存する`() =
        runTest(testDispatcher) {
            val fuelChannel = Channel<AceWindowsFuelData>(Channel.UNLIMITED)
            val tyreCarcassTemperatureChannel = Channel<AceWindowsTyreCarcassTemperatureData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val telemetryJsonSlot = slot<String>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(thresholdPercent = 30, tyreTemperatureHighThresholdCelsius = 90)
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                123_456L,
                                Simulator.AceWindows,
                                AceWindowsReadoutItemKey.TyreTemperature.Root,
                                "タイヤ過熱 フロントレフト 95度",
                                NarrationOutcome.QUEUED,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            ) && it.telemetryJson.let { it.isNotEmpty() }
                    },
                )
            } just Runs
            createViewModel(
                fuelChannel = fuelChannel,
                ttsEngine = ttsEngine,
                tyreCarcassTemperatureChannel = tyreCarcassTemperatureChannel,
                currentTimeMs = { 123_456L },
            )

            tyreCarcassTemperatureChannel.send(tyreCarcassTemperature(fl = 85.0f))
            tyreCarcassTemperatureChannel.send(tyreCarcassTemperature(fl = 95.0f))

            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        telemetryJsonSlot.captured = it.telemetryJson
                        it ==
                            NewTelemetryLog(
                                123_456L,
                                Simulator.AceWindows,
                                AceWindowsReadoutItemKey.TyreTemperature.Root,
                                "タイヤ過熱 フロントレフト 95度",
                                NarrationOutcome.QUEUED,
                                NarrationSource.AUTO,
                                telemetryJsonSlot.captured,
                            )
                    },
                )
            }
            assertEquals(
                true,
                telemetryJsonSlot.captured.contains(
                    """"previousTyreCarcassTemperature":{"wheels":{"FRONT_LEFT":85.0}}""",
                ),
            )
            assertEquals(
                true,
                telemetryJsonSlot.captured.contains(""""tyreCarcassTemperature":{"wheels":{"FRONT_LEFT":95.0}}"""),
            )
            assertEquals(true, telemetryJsonSlot.captured.contains(""""observedAtMs":123456"""))
            confirmVerified(telemetryLogRepository)
        }

    @Test
    fun `閾値内に車両が入ると読み上げる`() =
        runTest(testDispatcher) {
            val fuelChannel = Channel<AceWindowsFuelData>(Channel.UNLIMITED)
            val vehicleApproachChannel = Channel<AceWindowsVehicleApproachData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(
                thresholdPercent = 30,
                orderOverride = listOf(AceWindowsReadoutItemKey.VehicleApproach.Root),
            )
            createViewModel(
                fuelChannel = fuelChannel,
                ttsEngine = ttsEngine,
                vehicleApproachChannel = vehicleApproachChannel,
            )

            vehicleApproachChannel.send(vehicleApproach(distanceMeters = 5.0))

            assertEquals(listOf<SpeechEvent>(AceWindowsVehicleApproach("車両接近")), spokenTexts)
        }

    @Test
    fun `保存した車両接近文言をログに記録する`() =
        runTest(testDispatcher) {
            val fuelChannel = Channel<AceWindowsFuelData>(Channel.UNLIMITED)
            val vehicleApproachChannel = Channel<AceWindowsVehicleApproachData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(
                thresholdPercent = 30,
                orderOverride = listOf(AceWindowsReadoutItemKey.VehicleApproach.Root),
            )
            val json = slot<String>()
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                0L,
                                Simulator.AceWindows,
                                AceWindowsReadoutItemKey.VehicleApproach.Root,
                                "周囲に注意",
                                NarrationOutcome.SPOKEN,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                json.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            createViewModel(
                fuelChannel = fuelChannel,
                ttsEngine = ttsEngine,
                vehicleApproachChannel = vehicleApproachChannel,
                readoutText = { "周囲に注意" },
            )

            vehicleApproachChannel.send(vehicleApproach(distanceMeters = 5.0))

            assertEquals(listOf<SpeechEvent>(AceWindowsVehicleApproach("周囲に注意")), spokenTexts)
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) { ttsEngine.speak(AceWindowsVehicleApproach("周囲に注意"), false) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        0L,
                        Simulator.AceWindows,
                        AceWindowsReadoutItemKey.VehicleApproach.Root,
                        "周囲に注意",
                        NarrationOutcome.SPOKEN,
                        NarrationSource.AUTO,
                        json.captured,
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `車両接近項目が無効のときは読み上げない`() =
        runTest(testDispatcher) {
            val fuelChannel = Channel<AceWindowsFuelData>(Channel.UNLIMITED)
            val vehicleApproachChannel = Channel<AceWindowsVehicleApproachData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(
                thresholdPercent = 30,
                vehicleApproachEnabledOverrides = mapOf(AceWindowsReadoutItemKey.VehicleApproach.Root to false),
            )
            createViewModel(
                fuelChannel = fuelChannel,
                ttsEngine = ttsEngine,
                vehicleApproachChannel = vehicleApproachChannel,
            )

            vehicleApproachChannel.send(vehicleApproach(distanceMeters = 5.0))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `接近開始時の読み上げが無効のときは読み上げない`() =
        runTest(testDispatcher) {
            val fuelChannel = Channel<AceWindowsFuelData>(Channel.UNLIMITED)
            val vehicleApproachChannel = Channel<AceWindowsVehicleApproachData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(
                thresholdPercent = 30,
                vehicleApproachEnabledOverrides =
                    mapOf(
                        AceWindowsReadoutItemKey.VehicleApproach.Root to true,
                        AceWindowsReadoutItemKey.VehicleApproach.StartReadout to false,
                    ),
            )
            createViewModel(
                fuelChannel = fuelChannel,
                ttsEngine = ttsEngine,
                vehicleApproachChannel = vehicleApproachChannel,
            )

            vehicleApproachChannel.send(vehicleApproach(distanceMeters = 5.0))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `閾値より遠い場合は読み上げない`() =
        runTest(testDispatcher) {
            val fuelChannel = Channel<AceWindowsFuelData>(Channel.UNLIMITED)
            val vehicleApproachChannel = Channel<AceWindowsVehicleApproachData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(thresholdPercent = 30)
            createViewModel(
                fuelChannel = fuelChannel,
                ttsEngine = ttsEngine,
                vehicleApproachChannel = vehicleApproachChannel,
            )

            vehicleApproachChannel.send(vehicleApproach(distanceMeters = 20.0))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `接近状態が継続しても再度読み上げない`() =
        runTest(testDispatcher) {
            val fuelChannel = Channel<AceWindowsFuelData>(Channel.UNLIMITED)
            val vehicleApproachChannel = Channel<AceWindowsVehicleApproachData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(thresholdPercent = 30)
            createViewModel(
                fuelChannel = fuelChannel,
                ttsEngine = ttsEngine,
                vehicleApproachChannel = vehicleApproachChannel,
            )

            vehicleApproachChannel.send(vehicleApproach(distanceMeters = 5.0))
            vehicleApproachChannel.send(vehicleApproach(distanceMeters = 5.0))

            assertEquals(listOf<SpeechEvent>(AceWindowsVehicleApproach("車両接近")), spokenTexts)
        }

    @Test
    fun `車両が離れて再接近すると再度読み上げる`() =
        runTest(testDispatcher) {
            val fuelChannel = Channel<AceWindowsFuelData>(Channel.UNLIMITED)
            val vehicleApproachChannel = Channel<AceWindowsVehicleApproachData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(thresholdPercent = 30)
            createViewModel(
                fuelChannel = fuelChannel,
                ttsEngine = ttsEngine,
                vehicleApproachChannel = vehicleApproachChannel,
            )

            vehicleApproachChannel.send(vehicleApproach(distanceMeters = 5.0))
            vehicleApproachChannel.send(vehicleApproach(distanceMeters = 20.0))
            vehicleApproachChannel.send(vehicleApproach(distanceMeters = 5.0))

            assertEquals(
                listOf<SpeechEvent>(
                    AceWindowsVehicleApproach("車両接近"),
                    AceWindowsVehicleApproach("車両接近"),
                ),
                spokenTexts,
            )
        }

    @Test
    fun `読み上げが発生したら現在と直前の車両接近データを保存する`() =
        runTest(testDispatcher) {
            val fuelChannel = Channel<AceWindowsFuelData>(Channel.UNLIMITED)
            val vehicleApproachChannel = Channel<AceWindowsVehicleApproachData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val telemetryJsons = mutableListOf<String>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(
                thresholdPercent = 30,
                orderOverride = listOf(AceWindowsReadoutItemKey.VehicleApproach.Root),
            )
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                123_456L,
                                Simulator.AceWindows,
                                AceWindowsReadoutItemKey.VehicleApproach.Root,
                                "車両接近",
                                NarrationOutcome.SPOKEN,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }
            createViewModel(
                fuelChannel = fuelChannel,
                ttsEngine = ttsEngine,
                vehicleApproachChannel = vehicleApproachChannel,
                currentTimeMs = { 123_456L },
            )

            vehicleApproachChannel.send(vehicleApproach(distanceMeters = 20.0))
            vehicleApproachChannel.send(vehicleApproach(distanceMeters = 5.0))

            assertEquals(1, telemetryJsons.size)
            assertEquals(
                true,
                telemetryJsons.single().contains(
                    """"previousVehicleApproach":{"nearbyVehicles":[{"distanceMeters":20.0}]}""",
                ),
            )
            assertEquals(
                true,
                telemetryJsons.single().contains(""""vehicleApproach":{"nearbyVehicles":[{"distanceMeters":5.0}]}"""),
            )
            assertEquals(true, telemetryJsons.single().contains(""""observedAtMs":123456"""))
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        123_456L,
                        Simulator.AceWindows,
                        AceWindowsReadoutItemKey.VehicleApproach.Root,
                        "車両接近",
                        NarrationOutcome.SPOKEN,
                        NarrationSource.AUTO,
                        telemetryJsons.single(),
                    ),
                )
            }
            confirmVerified(telemetryLogRepository)
        }

    @Test
    fun `自己ベストが更新されると読み上げる`() =
        runTest(testDispatcher) {
            val fuelChannel = Channel<AceWindowsFuelData>(Channel.UNLIMITED)
            val bestLapTimeChannel = Channel<AceWindowsMyBestLapData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(
                thresholdPercent = 30,
                enabledOverrides = mapOf(AceWindowsReadoutItemKey.MyBestLap.Root to true),
                orderOverride = listOf(AceWindowsReadoutItemKey.MyBestLap.Root),
            )
            createViewModel(
                fuelChannel = fuelChannel,
                ttsEngine = ttsEngine,
                bestLapTimeChannel = bestLapTimeChannel,
            )

            bestLapTimeChannel.send(bestLapTime(90_000))
            bestLapTimeChannel.send(bestLapTime(89_000))

            assertEquals(
                listOf<SpeechEvent>(AceWindowsMyBestLap(89_000, "自己ベストラップ更新 1分29秒000")),
                spokenTexts,
            )
        }

    @Test
    fun `自己ベストラップ項目が無効のときは読み上げない`() =
        runTest(testDispatcher) {
            val fuelChannel = Channel<AceWindowsFuelData>(Channel.UNLIMITED)
            val bestLapTimeChannel = Channel<AceWindowsMyBestLapData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(
                thresholdPercent = 30,
                enabledOverrides = mapOf(AceWindowsReadoutItemKey.MyBestLap.Root to false),
            )
            createViewModel(
                fuelChannel = fuelChannel,
                ttsEngine = ttsEngine,
                bestLapTimeChannel = bestLapTimeChannel,
            )

            bestLapTimeChannel.send(bestLapTime(90_000))
            bestLapTimeChannel.send(bestLapTime(89_000))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `読み上げが発生したら現在と直前のベストラップデータを保存する`() =
        runTest(testDispatcher) {
            val fuelChannel = Channel<AceWindowsFuelData>(Channel.UNLIMITED)
            val bestLapTimeChannel = Channel<AceWindowsMyBestLapData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val telemetryJsons = mutableListOf<String>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(
                thresholdPercent = 30,
                enabledOverrides = mapOf(AceWindowsReadoutItemKey.MyBestLap.Root to true),
                orderOverride = listOf(AceWindowsReadoutItemKey.MyBestLap.Root),
            )
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                123_456L,
                                Simulator.AceWindows,
                                AceWindowsReadoutItemKey.MyBestLap.Root,
                                "自己ベストラップ更新 1分29秒000",
                                NarrationOutcome.SPOKEN,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }
            createViewModel(
                fuelChannel = fuelChannel,
                ttsEngine = ttsEngine,
                bestLapTimeChannel = bestLapTimeChannel,
                currentTimeMs = { 123_456L },
            )

            bestLapTimeChannel.send(bestLapTime(90_000))
            bestLapTimeChannel.send(bestLapTime(89_000))

            assertEquals(1, telemetryJsons.size)
            assertEquals(
                true,
                telemetryJsons.single().contains(""""previousBestLapTime":{"bestLapTimeMs":90000,"currentLap":0}"""),
            )
            assertEquals(
                true,
                telemetryJsons.single().contains(""""bestLapTime":{"bestLapTimeMs":89000,"currentLap":0}"""),
            )
            assertEquals(true, telemetryJsons.single().contains(""""observedAtMs":123456"""))
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        123_456L,
                        Simulator.AceWindows,
                        AceWindowsReadoutItemKey.MyBestLap.Root,
                        "自己ベストラップ更新 1分29秒000",
                        NarrationOutcome.SPOKEN,
                        NarrationSource.AUTO,
                        telemetryJsons.single(),
                    ),
                )
            }
            confirmVerified(telemetryLogRepository)
        }

    private fun bestLapTime(bestLapTimeMs: Int) = AceWindowsMyBestLapData(bestLapTimeMs = bestLapTimeMs)

    private fun vehicleApproach(distanceMeters: Double) =
        AceWindowsVehicleApproachData(nearbyVehicles = listOf(AceWindowsNearbyVehicleData(distanceMeters)))

    private fun flag(flagType: AceWindowsFlagType) = AceWindowsFlagData(flag = flagType)

    private fun mockTts(spokenTexts: MutableList<SpeechEvent>): TextToSpeechEngine {
        every { ttsEngine.currentReadoutItemKey } returns null
        every { ttsEngine.currentIsManual } returns false
        every {
            ttsEngine.speak(
                capture(spokenTexts),
                capture(mutableListOf<Boolean>()),
                capture(mutableListOf<Boolean>()),
            )
        } just Runs
        return ttsEngine
    }

    private fun fuel(remainingPercent: Double) = AceWindowsFuelData(remainingPercent = FuelPercent(remainingPercent))

    private fun ffbClipping(strength: Float) = AceWindowsFfbClippingData(ffbStrength = strength)

    private fun brakeTemperature(fl: Float) =
        AceWindowsBrakeTemperatureData(wheels = mapOf(WheelIndex.FRONT_LEFT to CelsiusReading(fl)))

    private fun tyreCarcassTemperature(fl: Float) =
        AceWindowsTyreCarcassTemperatureData(wheels = mapOf(WheelIndex.FRONT_LEFT to CelsiusReading(fl)))

    @Test
    fun `デバッグ要求は未受信かつ項目無効でも読み上げ他シミュレーターと空白は読み上げない`() =
        runTest(testDispatcher) {
            val key = ReadoutItemKey.topLevelEntriesOf(Simulator.AceWindows).first()
            val request = DebugReadoutRequest(Simulator.AceWindows, key, "入力 {laps}")
            val spokenJson = slot<String>()
            val skippedJson = slot<String>()
            stubReadoutDefaults(
                thresholdPercent = 30,
                enabledOverrides = mapOf(key to false),
                vehicleApproachEnabledOverrides = mapOf(key to false),
            )
            every { ttsEngine.currentReadoutItemKey } returns null
            every { ttsEngine.speak(DebugReadoutText(key, request.text), false) } just Runs
            val expectedLog =
                NewTelemetryLog(
                    createdAt = 123L,
                    simulator = Simulator.AceWindows,
                    readoutItemKey = key,
                    narratedText = request.text,
                    narrationOutcome = NarrationOutcome.SPOKEN,
                    narrationSource = NarrationSource.AUTO,
                    telemetryJson = "",
                )
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            expectedLog.copy(telemetryJson = it.telemetryJson)
                    },
                )
            } answers {
                spokenJson.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            expectedLog.copy(
                                narratedText = "",
                                narrationOutcome = NarrationOutcome.SKIPPED,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                skippedJson.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            val viewModel =
                createViewModel(
                    fuelChannel = Channel(Channel.UNLIMITED),
                    ttsEngine = ttsEngine,
                    currentTimeMs = { 123L },
                )
            try {
                Simulator.entries.filter { it != Simulator.AceWindows }.forEach { simulator ->
                    debugRequests.emit(request.copy(simulator = simulator))
                }
                debugRequests.emit(request)
                debugRequests.emit(request.copy(text = " \n\t "))
                val json = Json.parseToJsonElement(spokenJson.captured).jsonObject
                assertEquals("true", json.getValue("debugReadout").jsonPrimitive.content)
                assertEquals("123", json.getValue("observedAtMs").jsonPrimitive.content)
                assertEquals(true, json.containsKey("state"))
                assertEquals(true, json.containsKey("settings"))
                assertEquals(setOf("state", "settings", "observedAtMs", "debugReadout"), json.keys)
                assertEquals(spokenJson.captured, skippedJson.captured)
                verify(exactly = 1) { debugRequestRepository.observeRequests() }
                verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
                verify(exactly = 1) { ttsEngine.speak(DebugReadoutText(key, request.text), false) }
                verify(exactly = 0) { ttsEngine.speak(DebugReadoutText(key, " \n\t "), false) }
                coVerify(exactly = 1) {
                    telemetryLogRepository.saveTelemetryLog(
                        expectedLog.copy(telemetryJson = spokenJson.captured),
                    )
                }
                coVerify(exactly = 1) {
                    telemetryLogRepository.saveTelemetryLog(
                        expectedLog.copy(
                            narratedText = "",
                            narrationOutcome = NarrationOutcome.SKIPPED,
                            telemetryJson = skippedJson.captured,
                        ),
                    )
                }
                confirmVerified(debugRequestRepository, ttsEngine, telemetryLogRepository)
            } finally {
                viewModel.viewModelScope.cancel()
            }
        }
}
