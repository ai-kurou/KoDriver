package kurou.kodriver.feature.acrwindowsnarrator

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import io.mockk.verifySequence
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStageProgressData
import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsBrakeTemperaturePreferencesRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsRemainingDistancePreferencesRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsStageProgressRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsTyrePressurePreferencesRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsVehicleRepository
import kurou.kodriver.domain.acrwindows.usecase.DetermineAcrWindowsBrakeTemperatureReadoutUseCase
import kurou.kodriver.domain.acrwindows.usecase.DetermineAcrWindowsManualReadoutUseCase
import kurou.kodriver.domain.acrwindows.usecase.DetermineAcrWindowsRemainingDistanceReadoutUseCase
import kurou.kodriver.domain.acrwindows.usecase.DetermineAcrWindowsStageProgressMilestoneUseCase
import kurou.kodriver.domain.acrwindows.usecase.DetermineAcrWindowsTyrePressureReadoutUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsBrakeTemperatureEnabledStatesUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsBrakeTemperatureHighThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsRemainingDistanceThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsStageProgressDivisionsUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsStageProgressUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsTyrePressureEnabledStatesUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsTyrePressureHighThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsTyrePressureLowThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsVehicleUseCase
import kurou.kodriver.domain.autoreadout.repository.AutoReadoutPreferencesRepository
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutOrderUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveResolvedAutoReadoutOrderUseCase
import kurou.kodriver.domain.autoreadout.usecase.ResolveAutoReadoutOrderUseCase
import kurou.kodriver.domain.engine.AcrWindowsBrakeOverheat
import kurou.kodriver.domain.engine.AcrWindowsManualReadoutText
import kurou.kodriver.domain.engine.AcrWindowsRemainingDistance
import kurou.kodriver.domain.engine.AcrWindowsSpeechEvent
import kurou.kodriver.domain.engine.AcrWindowsStageProgressMilestone
import kurou.kodriver.domain.engine.AcrWindowsTyrePressureLow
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
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.Celsius
import kurou.kodriver.domain.model.CelsiusReading
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.PressureKpa
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.model.registerAcrWindowsReadoutItemKeys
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
import kotlin.test.assertContains
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class AcrWindowsNarratorViewModelTest {
    private val simulator = MutableStateFlow<Simulator>(Simulator.LmuWindows)
    private val vehicles = MutableSharedFlow<AcrWindowsVehicleData>()
    private val stageProgresses = MutableSharedFlow<AcrWindowsStageProgressData>()
    private val simulatorRepository: SimulatorPreferencesRepository = mockk()
    private val autoReadoutRepository: AutoReadoutPreferencesRepository = mockk()
    private val queueRepository: QueuePreferencesRepository = mockk()
    private val vehicleRepository: AcrWindowsVehicleRepository = mockk()
    private val stageProgressRepository: AcrWindowsStageProgressRepository = mockk()
    private val brakeRepository: AcrWindowsBrakeTemperaturePreferencesRepository = mockk()
    private val tyreRepository: AcrWindowsTyrePressurePreferencesRepository = mockk()
    private val remainingDistanceRepository: AcrWindowsRemainingDistancePreferencesRepository = mockk()
    private val ttsEngine: TextToSpeechEngine = mockk()
    private val telemetryLogRepository: TelemetryLogRepository = mockk()
    private val itemRequests = MutableSharedFlow<ManualReadoutItemRequest>()
    private val itemRequestRepository: ManualReadoutItemRequestRepository = mockk()
    private val spokenRepository: ManualReadoutItemSpokenRepository = mockk()
    private val requests = MutableSharedFlow<ManualReadoutRequest>()
    private val hotkeyPresses = MutableSharedFlow<ManualReadoutRequest>()
    private val requestRepository: ManualReadoutRequestRepository = mockk()
    private val hotkeyRepository: ManualReadoutHotkeyRepository = mockk()
    private val setRepository: ManualReadoutSetPreferencesRepository = mockk()

    @BeforeTest
    fun setUp() {
        registerAcrWindowsReadoutItemKeys()
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `項目依頼には鮮度内の現在値を手動で読み上げ読み上げたときだけ通知する`() =
        runTest {
            val root = AcrWindowsReadoutItemKey.BrakeTemperature.Root
            val current =
                AcrWindowsManualReadoutText(
                    "フロントレフトのブレーキ温度は500℃",
                    AcrWindowsReadoutItemKey.BrakeTemperature.Root,
                    resolvedText = "フロントレフトのブレーキ温度は500℃",
                )
            val stale = ManualReadoutItemRequest(Simulator.AcrWindows, root.value, playStartSound = false)
            val jsons = mutableListOf<String>()
            var nowMs = 1000L
            var text: String? = "フロントレフトのブレーキ温度は500℃"
            stubPreferences()
            every { ttsEngine.currentReadoutItemKey } returns null
            every { ttsEngine.speak(current, false, true, false) } returns Unit
            coEvery { spokenRepository.notifySpoken(stale) } returns Unit
            val expectedLog =
                NewTelemetryLog(
                    createdAt = 1000L,
                    simulator = Simulator.AcrWindows,
                    readoutItemKey = root,
                    narratedText = "フロントレフトのブレーキ温度は500℃",
                    narrationOutcome = NarrationOutcome.SPOKEN,
                    narrationSource = NarrationSource.VOICE,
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
                jsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            expectedLog.copy(
                                createdAt = 7000L,
                                narratedText = "",
                                narrationOutcome = NarrationOutcome.SKIPPED,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                jsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }
            val resolved = mutableListOf<String>()
            createViewModel(currentTimeMs = { nowMs }) { event ->
                resolved += (event as AcrWindowsManualReadoutText).text
                text
            }

            // ACR 非選択中の依頼は無視する。
            itemRequests.emit(stale)
            simulator.value = Simulator.AcrWindows
            vehicles.emit(vehicle(500f))
            // 他シミュレーター宛ては無視する。
            itemRequests.emit(stale.copy(simulator = Simulator.LmuWindows))
            itemRequests.emit(stale)
            // 鮮度切れはデータ無しの文言になる。本文を解決できなければ読み上げ通知しない。
            nowMs = 7000L
            text = null
            itemRequests.emit(stale)
            runCurrent()

            assertEquals(listOf("フロントレフトのブレーキ温度は500℃", "ブレーキ温度はデータがありません"), resolved)
            assertContains(jsons.first(), "\"vehicle\":{")
            assertContains(jsons.last(), "\"vehicle\":null")
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) { ttsEngine.speak(current, false, true, false) }
            coVerify(exactly = 1) { spokenRepository.notifySpoken(stale) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    expectedLog.copy(telemetryJson = jsons.first()),
                )
            }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    expectedLog.copy(
                        createdAt = 7000L,
                        narratedText = "",
                        narrationOutcome = NarrationOutcome.SKIPPED,
                        telemetryJson = jsons.last(),
                    ),
                )
            }
            confirmVerified(ttsEngine, spokenRepository, telemetryLogRepository)
        }

    @Test
    fun `残り距離の項目依頼には鮮度内のステージ進捗から残り距離を手動で読み上げ鮮度切れはデータ無しにする`() =
        runTest {
            val root = AcrWindowsReadoutItemKey.RemainingDistance.Root
            val request = ManualReadoutItemRequest(Simulator.AcrWindows, root.value, playStartSound = false)
            val event = AcrWindowsManualReadoutText("残り距離は4キロです", root, resolvedText = "残り距離は4キロです")
            val jsons = mutableListOf<String>()
            var nowMs = 1000L
            var text: String? = "残り距離は4キロです"
            stubPreferences()
            every { ttsEngine.currentReadoutItemKey } returns null
            every { ttsEngine.speak(event, false, true, false) } returns Unit
            coEvery { spokenRepository.notifySpoken(request) } returns Unit
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 1000L,
                                simulator = Simulator.AcrWindows,
                                readoutItemKey = root,
                                narratedText = "残り距離は4キロです",
                                narrationOutcome = NarrationOutcome.SPOKEN,
                                narrationSource = NarrationSource.VOICE,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                jsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 7000L,
                                simulator = Simulator.AcrWindows,
                                readoutItemKey = root,
                                narratedText = "",
                                narrationOutcome = NarrationOutcome.SKIPPED,
                                narrationSource = NarrationSource.VOICE,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                jsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }
            val resolved = mutableListOf<String>()
            createViewModel(currentTimeMs = { nowMs }) { readoutEvent ->
                resolved += (readoutEvent as AcrWindowsManualReadoutText).text
                text
            }

            simulator.value = Simulator.AcrWindows
            stageProgresses.emit(AcrWindowsStageProgressData(1000f, 5000f))
            itemRequests.emit(request)
            // 受信から5秒を超えたステージ進捗は使わず、データ無しの文言になる。本文を解決できなければ読み上げ通知しない。
            nowMs = 7000L
            text = null
            itemRequests.emit(request)
            runCurrent()

            assertEquals(listOf("残り距離は4キロです", "残り距離はデータがありません"), resolved)
            assertContains(jsons.first(), "\"stageProgress\":{")
            assertContains(jsons.last(), "\"stageProgress\":null")
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) { ttsEngine.speak(event, false, true, false) }
            coVerify(exactly = 1) { spokenRepository.notifySpoken(request) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 1000L,
                        simulator = Simulator.AcrWindows,
                        readoutItemKey = root,
                        narratedText = "残り距離は4キロです",
                        narrationOutcome = NarrationOutcome.SPOKEN,
                        narrationSource = NarrationSource.VOICE,
                        telemetryJson = jsons.first(),
                    ),
                )
            }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 7000L,
                        simulator = Simulator.AcrWindows,
                        readoutItemKey = root,
                        narratedText = "",
                        narrationOutcome = NarrationOutcome.SKIPPED,
                        narrationSource = NarrationSource.VOICE,
                        telemetryJson = jsons.last(),
                    ),
                )
            }
            confirmVerified(ttsEngine, spokenRepository, telemetryLogRepository)
        }

    @Test
    fun `再生ボタンとホットキーの依頼には保存済みセットの文言を開始音つきで読み上げる`() =
        runTest {
            val root = AcrWindowsReadoutItemKey.BrakeTemperature.Root
            val set = ManualReadoutSet("set", listOf(root.value), mapOf(root.value to "今{celsius}度"))
            val event =
                AcrWindowsManualReadoutText(
                    "今500度",
                    AcrWindowsReadoutItemKey.BrakeTemperature.Root,
                    resolvedText = "今500度",
                )
            val request = ManualReadoutRequest(Simulator.AcrWindows, "set")
            val json = mutableListOf<String>()
            stubPreferences()
            every { setRepository.observeSets() } returns flowOf(listOf(set))
            every { ttsEngine.currentReadoutItemKey } returns null
            every { ttsEngine.speak(event, false, true, true) } returns Unit
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 1000L,
                                simulator = Simulator.AcrWindows,
                                readoutItemKey = root,
                                narratedText = "今500度",
                                narrationOutcome = NarrationOutcome.SPOKEN,
                                narrationSource = NarrationSource.MANUAL,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                json.add(firstArg<NewTelemetryLog>().telemetryJson)
            }
            createViewModel { (it as AcrWindowsManualReadoutText).text }

            // ACR 非選択中の依頼は読まない。
            requests.emit(request)
            simulator.value = Simulator.AcrWindows
            vehicles.emit(vehicle(500f))
            // 他シミュレーター宛て・存在しないセットは無視する。
            requests.emit(request.copy(simulator = Simulator.LmuWindows))
            requests.emit(request.copy(setId = "missing"))
            requests.emit(request)
            hotkeyPresses.emit(request)
            runCurrent()

            verify(exactly = 4) { setRepository.observeSets() }
            verify(exactly = 2) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 2) { ttsEngine.speak(event, false, true, true) }
            assertEquals(2, json.size)
            json.forEach { telemetryJson ->
                coVerify(exactly = 2) {
                    telemetryLogRepository.saveTelemetryLog(
                        NewTelemetryLog(
                            createdAt = 1000L,
                            simulator = Simulator.AcrWindows,
                            readoutItemKey = root,
                            narratedText = "今500度",
                            narrationOutcome = NarrationOutcome.SPOKEN,
                            narrationSource = NarrationSource.MANUAL,
                            telemetryJson = telemetryJson,
                        ),
                    )
                }
            }
            confirmVerified(setRepository, ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `ACR選択中の過熱を読み上げてログに保存し本文を解決できなければスキップする`() =
        runTest {
            val root = AcrWindowsReadoutItemKey.BrakeTemperature.Root
            val event = AcrWindowsBrakeOverheat(600, WheelIndex.FRONT_LEFT, resolvedText = "過熱")
            val acrId = Simulator.AcrWindows.id
            val lmuId = Simulator.LmuWindows.id
            val queuedJsons = mutableListOf<String>()
            val skippedJsons = mutableListOf<String>()
            stubPreferences()
            every { ttsEngine.speak(event, true, false, true) } returns Unit
            val expectedLog =
                NewTelemetryLog(
                    createdAt = 1000L,
                    simulator = Simulator.AcrWindows,
                    readoutItemKey = root,
                    narratedText = "過熱",
                    narrationOutcome = NarrationOutcome.QUEUED,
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
                queuedJsons.add(firstArg<NewTelemetryLog>().telemetryJson)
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
                skippedJsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }
            createViewModel()

            // ACR 以外を選択中は車両データもステージ進捗も購読しない。
            assertEquals(0, vehicles.subscriptionCount.value)
            assertEquals(0, stageProgresses.subscriptionCount.value)
            simulator.value = Simulator.AcrWindows
            vehicles.emit(vehicle(600f))
            vehicles.emit(vehicle(500f))
            vehicles.emit(vehicle(600f))
            runCurrent()

            assertContains(queuedJsons.single(), "\"previousVehicle\":null")
            assertContains(skippedJsons.single(), "\"previousVehicle\":{")
            verify(exactly = 1) { simulatorRepository.selectedSimulator() }
            verify(exactly = 1) { autoReadoutRepository.observeAutoReadoutEnabledStates(lmuId) }
            verify(exactly = 1) { autoReadoutRepository.observeAutoReadoutEnabledStates(acrId) }
            verify(exactly = 1) { autoReadoutRepository.observeAutoReadoutOrder(lmuId) }
            verify(exactly = 1) { autoReadoutRepository.observeAutoReadoutOrder(acrId) }
            verify(exactly = 1) { queueRepository.observeQueueEnabledStates() }
            verify(exactly = 1) { vehicleRepository.vehicleStream() }
            verify(exactly = 1) { stageProgressRepository.stageProgressStream() }
            verify(exactly = 1) { brakeRepository.observeHighThresholdCelsius() }
            verify(exactly = 1) { brakeRepository.observeEnabledStates() }
            verify(exactly = 1) { tyreRepository.observeLowThresholdKpa() }
            verify(exactly = 1) { tyreRepository.observeHighThresholdKpa() }
            verify(exactly = 1) { tyreRepository.observeEnabledStates() }
            verify(exactly = 1) { remainingDistanceRepository.observeThresholdMeters() }
            verify(exactly = 1) { remainingDistanceRepository.observeProgressDivisions() }
            verify(exactly = 1) { ttsEngine.speak(event, true, false, true) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    expectedLog.copy(telemetryJson = queuedJsons.single()),
                )
            }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    expectedLog.copy(
                        narratedText = "",
                        narrationOutcome = NarrationOutcome.SKIPPED,
                        telemetryJson = skippedJsons.single(),
                    ),
                )
            }
            confirmVerified(
                simulatorRepository,
                autoReadoutRepository,
                queueRepository,
                vehicleRepository,
                stageProgressRepository,
                brakeRepository,
                tyreRepository,
                remainingDistanceRepository,
                ttsEngine,
                telemetryLogRepository,
            )
        }

    @Test
    fun `一覧でタイヤ空気圧を有効にすると低下を読み上げてログに保存する`() =
        runTest {
            val root = AcrWindowsReadoutItemKey.TyrePressure.Root
            val event = AcrWindowsTyrePressureLow(PressureKpa(170.0), WheelIndex.FRONT_LEFT, resolvedText = "過熱")
            val jsons = mutableListOf<String>()
            stubPreferences()
            every { autoReadoutRepository.observeAutoReadoutEnabledStates(Simulator.AcrWindows.id) } returns
                flowOf(mapOf(root to true))
            every { ttsEngine.speak(event, true, false, true) } returns Unit
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 1000L,
                                simulator = Simulator.AcrWindows,
                                readoutItemKey = root,
                                narratedText = "過熱",
                                narrationOutcome = NarrationOutcome.QUEUED,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                jsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }
            simulator.value = Simulator.AcrWindows
            createViewModel()

            vehicles.emit(vehicle(500f).copy(tyrePressures = mapOf(WheelIndex.entries.first() to PressureKpa(170.0))))
            runCurrent()

            assertContains(jsons.single(), "tyrePressureLow=true")
            verify(exactly = 1) { ttsEngine.speak(event, true, false, true) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 1000L,
                        simulator = Simulator.AcrWindows,
                        readoutItemKey = root,
                        narratedText = "過熱",
                        narrationOutcome = NarrationOutcome.QUEUED,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = jsons.single(),
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `一覧で残り距離を有効にするとステージ進捗が設定した距離以下に入った時に読み上げてログに保存する`() =
        runTest {
            val root = AcrWindowsReadoutItemKey.RemainingDistance.Root
            val progressDetail = AcrWindowsReadoutItemKey.RemainingDistance.ProgressDetailEnabled
            val event = AcrWindowsRemainingDistance(2000, resolvedText = "過熱")
            val jsons = mutableListOf<String>()
            stubPreferences()
            every { remainingDistanceRepository.observeThresholdMeters() } returns flowOf(2000)
            every { autoReadoutRepository.observeAutoReadoutEnabledStates(Simulator.AcrWindows.id) } returns
                flowOf(mapOf(root to true, progressDetail to false))
            every { ttsEngine.speak(event, true, false, true) } returns Unit
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 1000L,
                                simulator = Simulator.AcrWindows,
                                readoutItemKey = root,
                                narratedText = "過熱",
                                narrationOutcome = NarrationOutcome.QUEUED,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                jsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }
            simulator.value = Simulator.AcrWindows
            createViewModel()

            vehicles.emit(vehicle(500f))
            stageProgresses.emit(AcrWindowsStageProgressData(0f, 5000f))
            // 残り1500mは既定の1000mでは読み上げないが、設定した2000m以下なので読み上げる。
            stageProgresses.emit(AcrWindowsStageProgressData(3500f, 5000f))
            runCurrent()

            assertContains(jsons.single(), "\"previousStageProgress\":{")
            assertContains(jsons.single(), "remainingDistanceAnnounced=false")
            verify(exactly = 1) { ttsEngine.speak(event, true, false, true) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 1000L,
                        simulator = Simulator.AcrWindows,
                        readoutItemKey = root,
                        narratedText = "過熱",
                        narrationOutcome = NarrationOutcome.QUEUED,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = jsons.single(),
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `コースを設定した等分数で区切った位置を通過した時に読み上げてログに保存する`() =
        runTest {
            val root = AcrWindowsReadoutItemKey.RemainingDistance.Root
            val event = AcrWindowsStageProgressMilestone(2, 3, resolvedText = "過熱")
            val jsons = mutableListOf<String>()
            stubPreferences()
            every { remainingDistanceRepository.observeProgressDivisions() } returns flowOf(3)
            every { autoReadoutRepository.observeAutoReadoutEnabledStates(Simulator.AcrWindows.id) } returns
                flowOf(mapOf(root to true))
            every { ttsEngine.speak(event, true, false, true) } returns Unit
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 1000L,
                                simulator = Simulator.AcrWindows,
                                readoutItemKey = root,
                                narratedText = "過熱",
                                narrationOutcome = NarrationOutcome.QUEUED,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                jsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }
            simulator.value = Simulator.AcrWindows
            createViewModel()

            vehicles.emit(vehicle(500f))
            stageProgresses.emit(AcrWindowsStageProgressData(0f, 6000f))
            // 3等分の2つ目の位置（4000m）を通過した。残り距離は既定の1000mより大きいので、区切りだけを読み上げる。
            stageProgresses.emit(AcrWindowsStageProgressData(4100f, 6000f))
            runCurrent()

            assertContains(jsons.single(), "announcedStageProgressFraction")
            verify(exactly = 1) { ttsEngine.speak(event, true, false, true) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 1000L,
                        simulator = Simulator.AcrWindows,
                        readoutItemKey = root,
                        narratedText = "過熱",
                        narrationOutcome = NarrationOutcome.QUEUED,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = jsons.single(),
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `同じサンプルで残り距離と区切りの両方が成立したときは残り距離を先に読み上げる`() =
        runTest {
            val root = AcrWindowsReadoutItemKey.RemainingDistance.Root
            val remainingEvent = AcrWindowsRemainingDistance(1000, resolvedText = "過熱")
            val milestoneEvent = AcrWindowsStageProgressMilestone(1, 2, resolvedText = "過熱")
            val jsons = mutableListOf<String>()
            stubPreferences()
            every { autoReadoutRepository.observeAutoReadoutEnabledStates(Simulator.AcrWindows.id) } returns
                flowOf(mapOf(root to true))
            every { ttsEngine.speak(remainingEvent, true, false, true) } returns Unit
            every { ttsEngine.speak(milestoneEvent, true, false, true) } returns Unit
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 1000L,
                                simulator = Simulator.AcrWindows,
                                readoutItemKey = root,
                                narratedText = "過熱",
                                narrationOutcome = NarrationOutcome.QUEUED,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                jsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }
            simulator.value = Simulator.AcrWindows
            createViewModel(readoutText = { "過熱" })

            vehicles.emit(vehicle(500f))
            stageProgresses.emit(AcrWindowsStageProgressData(0f, 2000f))
            // 2000mのコースの半分（残り1000m）で、区切りと残り距離が同時に成立する。
            stageProgresses.emit(AcrWindowsStageProgressData(1000f, 2000f))
            runCurrent()

            verifySequence {
                ttsEngine.speak(remainingEvent, true, false, true)
                ttsEngine.speak(milestoneEvent, true, false, true)
            }
            // 2つのイベントは同じサンプルから生まれるため、テレメトリ JSON は同一になる。
            assertEquals(listOf(jsons[0], jsons[0]), jsons)
            coVerify(exactly = 2) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 1000L,
                        simulator = Simulator.AcrWindows,
                        readoutItemKey = root,
                        narratedText = "過熱",
                        narrationOutcome = NarrationOutcome.QUEUED,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = jsons[0],
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `ACRから離れて戻ったときは離れる前のステージ進捗を基準にせず途中からの受信は読み上げない`() =
        runTest {
            val root = AcrWindowsReadoutItemKey.RemainingDistance.Root
            val progressDetail = AcrWindowsReadoutItemKey.RemainingDistance.ProgressDetailEnabled
            val event = AcrWindowsRemainingDistance(1000, resolvedText = "過熱")
            stubPreferences()
            every { autoReadoutRepository.observeAutoReadoutEnabledStates(Simulator.AcrWindows.id) } returns
                flowOf(mapOf(root to true, progressDetail to false))
            every { ttsEngine.speak(event, true, false, true) } returns Unit
            val jsons = mutableListOf<String>()
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 1000L,
                                simulator = Simulator.AcrWindows,
                                readoutItemKey = root,
                                narratedText = "過熱",
                                narrationOutcome = NarrationOutcome.QUEUED,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                jsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }
            simulator.value = Simulator.AcrWindows
            createViewModel()
            vehicles.emit(vehicle(500f))
            stageProgresses.emit(AcrWindowsStageProgressData(0f, 5000f))
            stageProgresses.emit(AcrWindowsStageProgressData(4000f, 5000f))

            simulator.value = Simulator.LmuWindows
            simulator.value = Simulator.AcrWindows
            // 戻った直後に既に設定値以下の位置から受信を再開しても読み上げない。
            vehicles.emit(vehicle(500f))
            stageProgresses.emit(AcrWindowsStageProgressData(4500f, 5000f))
            runCurrent()

            verify(exactly = 1) { ttsEngine.speak(event, true, false, true) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 1000L,
                        simulator = Simulator.AcrWindows,
                        readoutItemKey = root,
                        narratedText = "過熱",
                        narrationOutcome = NarrationOutcome.QUEUED,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = jsons.single(),
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `走行中でない間のステージ進捗は判定せず走行に戻ると直前の状態から判定する`() =
        runTest {
            val root = AcrWindowsReadoutItemKey.RemainingDistance.Root
            val progressDetail = AcrWindowsReadoutItemKey.RemainingDistance.ProgressDetailEnabled
            val event = AcrWindowsRemainingDistance(1000, resolvedText = "過熱")
            val jsons = mutableListOf<String>()
            stubPreferences()
            every { autoReadoutRepository.observeAutoReadoutEnabledStates(Simulator.AcrWindows.id) } returns
                flowOf(mapOf(root to true, progressDetail to false))
            every { ttsEngine.speak(event, true, false, true) } returns Unit
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 1000L,
                                simulator = Simulator.AcrWindows,
                                readoutItemKey = root,
                                narratedText = "過熱",
                                narrationOutcome = NarrationOutcome.QUEUED,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                jsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }
            simulator.value = Simulator.AcrWindows
            createViewModel()

            vehicles.emit(vehicle(500f))
            stageProgresses.emit(AcrWindowsStageProgressData(0f, 5000f))
            vehicles.emit(vehicle(500f).copy(isActive = false))
            stageProgresses.emit(AcrWindowsStageProgressData(4500f, 5000f))
            runCurrent()
            verify(exactly = 0) { ttsEngine.speak(event, true, false, true) }

            vehicles.emit(vehicle(500f))
            stageProgresses.emit(AcrWindowsStageProgressData(4000f, 5000f))
            runCurrent()

            assertContains(jsons.single(), "previousDistanceTraveledMeters=0.0")
            verify(exactly = 1) { ttsEngine.speak(event, true, false, true) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 1000L,
                        simulator = Simulator.AcrWindows,
                        readoutItemKey = root,
                        narratedText = "過熱",
                        narrationOutcome = NarrationOutcome.QUEUED,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = jsons.single(),
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `ACR以外へ切り替えて戻ると過熱の判定状態を取り直す`() =
        runTest {
            val event = AcrWindowsBrakeOverheat(700, WheelIndex.entries.first(), resolvedText = "過熱")
            stubPreferences()
            every { ttsEngine.speak(event, true, false, true) } returns Unit
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 1000L,
                                simulator = Simulator.AcrWindows,
                                readoutItemKey = AcrWindowsReadoutItemKey.BrakeTemperature.Root,
                                narratedText = "過熱",
                                narrationOutcome = NarrationOutcome.QUEUED,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } returns Unit
            simulator.value = Simulator.AcrWindows
            createViewModel(readoutText = { "過熱" })

            vehicles.emit(vehicle(700f))
            simulator.value = Simulator.LmuWindows
            runCurrent()
            simulator.value = Simulator.AcrWindows
            runCurrent()
            vehicles.emit(vehicle(700f))
            runCurrent()

            verify(exactly = 2) { ttsEngine.speak(event, true, false, true) }
            coVerify(exactly = 2) {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 1000L,
                                simulator = Simulator.AcrWindows,
                                readoutItemKey = AcrWindowsReadoutItemKey.BrakeTemperature.Root,
                                narratedText = "過熱",
                                narrationOutcome = NarrationOutcome.QUEUED,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `ACRの選択を外すと処理待ちの車両データは判定しない`() =
        runTest {
            val event = AcrWindowsBrakeOverheat(700, WheelIndex.entries.first(), resolvedText = "過熱")
            stubPreferences()
            val spokenWhileSelected = mutableListOf<Simulator>()
            every { ttsEngine.speak(event, true, false, true) } answers {
                spokenWhileSelected += simulator.value
            }
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 1000L,
                                simulator = Simulator.AcrWindows,
                                readoutItemKey = AcrWindowsReadoutItemKey.BrakeTemperature.Root,
                                narratedText = "過熱",
                                narrationOutcome = NarrationOutcome.QUEUED,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } returns Unit
            val gate = CompletableDeferred<Unit>()
            simulator.value = Simulator.AcrWindows
            createViewModel(readoutText = {
                gate.await()
                "過熱"
            })

            // 1件目の本文解決を止めている間に、次の車両データを処理待ちにして ACR の選択を外す。
            vehicles.emit(vehicle(700f))
            val queued = launch { vehicles.emit(vehicle(700f)) }
            runCurrent()
            simulator.value = Simulator.LmuWindows
            runCurrent()
            gate.complete(Unit)
            runCurrent()
            queued.join()
            simulator.value = Simulator.AcrWindows
            runCurrent()
            vehicles.emit(vehicle(700f))
            runCurrent()

            // 戻った後の車両データだけを読み上げる。
            assertEquals(listOf<Simulator>(Simulator.AcrWindows), spokenWhileSelected)
            verify(exactly = 1) { ttsEngine.speak(event, true, false, true) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 1000L,
                                simulator = Simulator.AcrWindows,
                                readoutItemKey = AcrWindowsReadoutItemKey.BrakeTemperature.Root,
                                narratedText = "過熱",
                                narrationOutcome = NarrationOutcome.QUEUED,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    private fun stubPreferences() {
        val root = AcrWindowsReadoutItemKey.BrakeTemperature.Root
        val acrId = Simulator.AcrWindows.id
        val lmuId = Simulator.LmuWindows.id
        every { simulatorRepository.selectedSimulator() } returns simulator
        every { autoReadoutRepository.observeAutoReadoutEnabledStates(lmuId) } returns flowOf(emptyMap())
        every { autoReadoutRepository.observeAutoReadoutEnabledStates(acrId) } returns flowOf(mapOf(root to true))
        every { autoReadoutRepository.observeAutoReadoutOrder(lmuId) } returns flowOf(emptyList())
        every { autoReadoutRepository.observeAutoReadoutOrder(acrId) } returns flowOf(emptyList())
        every { queueRepository.observeQueueEnabledStates() } returns flowOf(emptyMap())
        every { vehicleRepository.vehicleStream() } returns vehicles
        every { stageProgressRepository.stageProgressStream() } returns stageProgresses
        every { remainingDistanceRepository.observeThresholdMeters() } returns flowOf(1000)
        every { remainingDistanceRepository.observeProgressDivisions() } returns flowOf(2)
        every { brakeRepository.observeHighThresholdCelsius() } returns flowOf(Celsius(600))
        every { brakeRepository.observeEnabledStates() } returns flowOf(emptyMap())
        every { tyreRepository.observeLowThresholdKpa() } returns flowOf(PressureKpa(180.0))
        every { tyreRepository.observeHighThresholdKpa() } returns flowOf(PressureKpa(240.0))
        every { tyreRepository.observeEnabledStates() } returns flowOf(emptyMap())
    }

    /** 本文の解決は1回目だけ成功する。 */
    private fun createViewModel(
        currentTimeMs: () -> Long = { 1000L },
        readoutText: suspend (AcrWindowsSpeechEvent) -> String? = failingAfterFirst(),
    ) {
        every { itemRequestRepository.observeRequests() } returns itemRequests
        every { requestRepository.observeRequests() } returns requests
        every { hotkeyRepository.pressStream() } returns hotkeyPresses
        AcrWindowsNarratorViewModel(
            observeSelectedSimulator = ObserveSelectedSimulatorUseCase(simulatorRepository),
            readoutListUseCases =
                ReadoutListUseCases(
                    ObserveAutoReadoutEnabledStatesUseCase(autoReadoutRepository),
                    ObserveResolvedAutoReadoutOrderUseCase(
                        ObserveAutoReadoutOrderUseCase(autoReadoutRepository),
                        ResolveAutoReadoutOrderUseCase(),
                    ),
                    ObserveQueueEnabledStatesUseCase(queueRepository),
                ),
            itemUseCases =
                ReadoutItemUseCases(
                    brakeTemperature =
                        BrakeTemperatureUseCases(
                            ObserveAcrWindowsVehicleUseCase(vehicleRepository),
                            ObserveAcrWindowsBrakeTemperatureHighThresholdUseCase(brakeRepository),
                            ObserveAcrWindowsBrakeTemperatureEnabledStatesUseCase(brakeRepository),
                            DetermineAcrWindowsBrakeTemperatureReadoutUseCase(),
                        ),
                    tyrePressure =
                        TyrePressureUseCases(
                            ObserveAcrWindowsTyrePressureLowThresholdUseCase(tyreRepository),
                            ObserveAcrWindowsTyrePressureHighThresholdUseCase(tyreRepository),
                            ObserveAcrWindowsTyrePressureEnabledStatesUseCase(tyreRepository),
                            DetermineAcrWindowsTyrePressureReadoutUseCase(),
                        ),
                    remainingDistance =
                        RemainingDistanceUseCases(
                            ObserveAcrWindowsStageProgressUseCase(stageProgressRepository),
                            ObserveAcrWindowsRemainingDistanceThresholdUseCase(remainingDistanceRepository),
                            ObserveAcrWindowsStageProgressDivisionsUseCase(remainingDistanceRepository),
                            DetermineAcrWindowsRemainingDistanceReadoutUseCase(),
                            DetermineAcrWindowsStageProgressMilestoneUseCase(),
                        ),
                ),
            manualReadoutUseCases =
                ManualReadoutUseCases(
                    ObserveManualReadoutRequestsUseCase(requestRepository),
                    ObserveManualReadoutHotkeyPressesUseCase(hotkeyRepository),
                    ObserveManualReadoutSetsUseCase(setRepository),
                    ObserveManualReadoutItemRequestsUseCase(itemRequestRepository),
                    NotifyManualReadoutItemSpokenUseCase(spokenRepository),
                    DetermineAcrWindowsManualReadoutUseCase(),
                ),
            eventProcessor =
                AcrWindowsNarratorEventProcessor(
                    ttsEngine,
                    SaveTelemetryLogUseCase(telemetryLogRepository),
                    readoutText,
                ),
            currentTimeMs = currentTimeMs,
        )
    }

    private fun failingAfterFirst(): suspend (AcrWindowsSpeechEvent) -> String? {
        var resolveCount = 0
        return { if (resolveCount++ == 0) "過熱" else error("文言を取得できない") }
    }

    private fun vehicle(celsius: Float) =
        AcrWindowsVehicleData(
            isActive = true,
            speedKmh = 0f,
            engineRpm = 0,
            gear = 0,
            brakeTemperatures = mapOf(WheelIndex.entries.first() to CelsiusReading(celsius)),
            tyrePressures = emptyMap(),
        )
}
