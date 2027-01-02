@file:Suppress("TooManyFunctions")

package kurou.kodriver.feature.gt7ps5narrator

import androidx.lifecycle.viewModelScope
import io.mockk.Runs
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
import kurou.kodriver.domain.autoreadout.repository.AutoReadoutPreferencesRepository
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutOrderUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveResolvedAutoReadoutOrderUseCase
import kurou.kodriver.domain.autoreadout.usecase.ResolveAutoReadoutOrderUseCase
import kurou.kodriver.domain.captureError
import kurou.kodriver.domain.debug.model.DebugReadoutRequest
import kurou.kodriver.domain.debug.repository.DebugReadoutRequestRepository
import kurou.kodriver.domain.debug.usecase.ObserveDebugReadoutRequestUseCase
import kurou.kodriver.domain.engine.DebugReadoutText
import kurou.kodriver.domain.engine.Gt7Ps5ManualReadoutText
import kurou.kodriver.domain.engine.Gt7Ps5MyBestLap
import kurou.kodriver.domain.engine.Gt7Ps5RemainingFuelLapsWarning
import kurou.kodriver.domain.engine.Gt7Ps5RemainingFuelWarning
import kurou.kodriver.domain.engine.Gt7Ps5TyreOverheat
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.engine.TextToSpeechEngine
import kurou.kodriver.domain.gt7ps5.model.Gt7Ps5FuelUnit
import kurou.kodriver.domain.gt7ps5.model.Gt7Ps5TelemetryData
import kurou.kodriver.domain.gt7ps5.model.Gt7Ps5TyreTemperatureData
import kurou.kodriver.domain.gt7ps5.model.gt7Ps5ManualReadoutItemTextDefault
import kurou.kodriver.domain.gt7ps5.repository.Gt7Ps5RemainingFuelLapsPreferencesRepository
import kurou.kodriver.domain.gt7ps5.repository.Gt7Ps5RemainingFuelPreferencesRepository
import kurou.kodriver.domain.gt7ps5.repository.Gt7Ps5Repository
import kurou.kodriver.domain.gt7ps5.repository.Gt7Ps5TyreTemperaturePreferencesRepository
import kurou.kodriver.domain.gt7ps5.usecase.ObserveGt7Ps5RemainingFuelLapsThresholdUseCase
import kurou.kodriver.domain.gt7ps5.usecase.ObserveGt7Ps5RemainingFuelThresholdPercentUseCase
import kurou.kodriver.domain.gt7ps5.usecase.ObserveGt7Ps5TyreTemperatureEnabledStatesUseCase
import kurou.kodriver.domain.gt7ps5.usecase.ObserveGt7Ps5TyreTemperatureHighThresholdUseCase
import kurou.kodriver.domain.gt7ps5.usecase.ObserveGt7Ps5UseCase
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
import kurou.kodriver.domain.model.Celsius
import kurou.kodriver.domain.model.CelsiusReading
import kurou.kodriver.domain.model.Gt7Ps5ReadoutItemKey
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.model.registerGt7Ps5ReadoutItemKeys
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
@Suppress("TooManyFunctions")
class Gt7Ps5NarratorViewModelTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerGt7Ps5ReadoutItemKeys()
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

    private val telemetryRepository: Gt7Ps5Repository = mockk()

    private val remainingFuelLapsPreferencesRepository: Gt7Ps5RemainingFuelLapsPreferencesRepository = mockk()

    private val remainingFuelPreferencesRepository: Gt7Ps5RemainingFuelPreferencesRepository = mockk()

    private val tyreTemperaturePreferencesRepository: Gt7Ps5TyreTemperaturePreferencesRepository = mockk()

    private val simulatorPreferencesRepository: SimulatorPreferencesRepository = mockk()

    private val autoReadoutPreferencesRepository: AutoReadoutPreferencesRepository = mockk()

    private val telemetryLogRepository: TelemetryLogRepository = mockk()

    private val queuePreferencesRepository: QueuePreferencesRepository = mockk()

    private val ttsEngine: TextToSpeechEngine = mockk()

    private val priorityAwareTts: TextToSpeechEngine = mockk()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(
        telemetryChannel: Channel<Gt7Ps5TelemetryData>,
        ttsEngine: TextToSpeechEngine,
        currentTimeMs: () -> Long = { 0L },
        readoutText: suspend (SpeechEvent) -> String? = { it.narratedText },
    ): Gt7Ps5NarratorViewModel {
        every { manualRequestRepository.observeRequests() } returns manualRequests
        every { manualHotkeyRepository.pressStream() } returns manualHotkeyPresses
        every { manualItemRequestRepository.observeRequests() } returns manualItemRequests
        every { manualSetRepository.observeSets() } returns manualSets
        every { telemetryRepository.telemetryStream() } returns telemetryChannel.receiveAsFlow()
        every { debugRequestRepository.observeRequests() } returns debugRequests
        return Gt7Ps5NarratorViewModel(
            manualReadoutUseCases =
                ManualReadoutUseCases(
                    ObserveManualReadoutRequestsUseCase(manualRequestRepository),
                    ObserveManualReadoutHotkeyPressesUseCase(manualHotkeyRepository),
                    ObserveManualReadoutItemRequestsUseCase(manualItemRequestRepository),
                    NotifyManualReadoutItemSpokenUseCase(manualItemSpokenRepository),
                    ObserveManualReadoutSetsUseCase(manualSetRepository),
                ),
            observeDebugReadoutRequest = ObserveDebugReadoutRequestUseCase(debugRequestRepository),
            myBestLapUseCases =
                MyBestLapUseCases(
                    observeGt7Ps5 = ObserveGt7Ps5UseCase(telemetryRepository),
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
            remainingFuelLapsUseCases =
                RemainingFuelLapsUseCases(
                    observeRemainingFuelLapsThreshold =
                        ObserveGt7Ps5RemainingFuelLapsThresholdUseCase(remainingFuelLapsPreferencesRepository),
                ),
            remainingFuelUseCases =
                RemainingFuelUseCases(
                    observeRemainingFuelThresholdPercent =
                        ObserveGt7Ps5RemainingFuelThresholdPercentUseCase(remainingFuelPreferencesRepository),
                ),
            tyreTemperatureUseCases =
                TyreTemperatureUseCases(
                    observeHighThresholdCelsius =
                        ObserveGt7Ps5TyreTemperatureHighThresholdUseCase(tyreTemperaturePreferencesRepository),
                    observeTyreTemperatureEnabledStates =
                        ObserveGt7Ps5TyreTemperatureEnabledStatesUseCase(tyreTemperaturePreferencesRepository),
                ),
            eventProcessor =
                Gt7Ps5NarratorEventProcessor(
                    ttsEngine = ttsEngine,
                    saveTelemetryLog = SaveTelemetryLogUseCase(telemetryLogRepository),
                    readoutText = readoutText,
                ),
            currentTimeMs = currentTimeMs,
        )
    }

    @Test
    fun `ViewModelの終了でテレメトリと要求の購読を止め読み上げを処理しない`() =
        runTest(testDispatcher) {
            stubReadoutDefaults()
            val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
            val viewModel = createViewModel(channel, ttsEngine)
            try {
                runCurrent()
                assertEquals(1, manualRequests.subscriptionCount.value)
                assertEquals(1, manualHotkeyPresses.subscriptionCount.value)
                assertEquals(1, debugRequests.subscriptionCount.value)
                viewModel.viewModelScope.cancel()
                runCurrent()
                assertEquals(0, manualRequests.subscriptionCount.value)
                assertEquals(0, manualHotkeyPresses.subscriptionCount.value)
                assertEquals(0, debugRequests.subscriptionCount.value)
                channel.send(gt7Telemetry(bestLapTimeMs = 60_000))
                channel.send(gt7Telemetry(bestLapTimeMs = 59_000))
                manualRequests.emit(ManualReadoutRequest(Simulator.Gt7Ps5, "set-1"))
                manualHotkeyPresses.emit(ManualReadoutRequest(Simulator.Gt7Ps5, "set-1"))
                debugRequests.emit(
                    DebugReadoutRequest(Simulator.Gt7Ps5, Gt7Ps5ReadoutItemKey.MyBestLap.Root, "テスト"),
                )
                runCurrent()
                confirmVerified(ttsEngine, telemetryLogRepository)
            } finally {
                viewModel.viewModelScope.cancel()
                channel.close()
            }
        }

    @Test
    fun `手動タイヤ温度は未受信ならデータなしを読む`() =
        runTest(testDispatcher) {
            assertManualReadout(false, selectedTemperature = true, expectedText = "タイヤ温度はデータがありません")
        }

    @Test
    fun `手動タイヤ温度は5秒以内の現在値を保存文言で読む`() =
        runTest(testDispatcher) {
            assertManualReadout(
                true,
                selectedTemperature = true,
                template = "{wheel}温度{celsius}℃",
                telemetry =
                    Gt7Ps5TelemetryData(
                        1,
                        90_000,
                        Gt7Ps5FuelUnit(50f),
                        Gt7Ps5FuelUnit(100f),
                        tyreTemperature =
                            Gt7Ps5TyreTemperatureData(
                                CelsiusReading(Float.NaN),
                                CelsiusReading(88f),
                                CelsiusReading(90.5f),
                                CelsiusReading(80f),
                            ),
                    ),
                ageMs = 5_000L,
                expectedText = "リアレフト温度91℃",
            )
        }

    @Test
    fun `手動タイヤ温度は5秒超でデータなしを読む`() =
        runTest(testDispatcher) {
            assertManualReadout(
                false,
                selectedTemperature = true,
                telemetry = Gt7Ps5TelemetryData(1, 90_000, Gt7Ps5FuelUnit(50f), Gt7Ps5FuelUnit(100f)),
                ageMs = 5_001L,
                expectedText = "タイヤ温度はデータがありません",
            )
        }

    @Test
    fun `手動自己ベストラップは5秒以内のベストラップを保存文言で読む`() =
        runTest(testDispatcher) {
            assertManualReadout(
                true,
                selectedBestLap = true,
                template = "ベスト{laptime}",
                telemetry = Gt7Ps5TelemetryData(1, 83_456, Gt7Ps5FuelUnit(50f), Gt7Ps5FuelUnit(100f)),
                ageMs = 5_000L,
                expectedText = "ベスト1分23秒456",
            )
        }

    @Test
    fun `手動自己ベストラップは未受信ならデータなしを読む`() =
        runTest(testDispatcher) {
            val noData = "自己ベストラップはデータがありません"
            assertManualReadout(false, selectedBestLap = true, expectedText = noData)
        }

    @Test
    fun `手動自己ベストラップは5秒超でデータなしを読む`() =
        runTest(testDispatcher) {
            assertManualReadout(
                false,
                selectedBestLap = true,
                telemetry = Gt7Ps5TelemetryData(1, 83_456, Gt7Ps5FuelUnit(50f), Gt7Ps5FuelUnit(100f)),
                ageMs = 5_001L,
                expectedText = "自己ベストラップはデータがありません",
            )
        }

    @Test
    fun `手動自己ベストラップは0以下をデータなしにする`() =
        runTest(testDispatcher) {
            assertManualReadout(
                false,
                selectedBestLap = true,
                telemetry = Gt7Ps5TelemetryData(1, -1, Gt7Ps5FuelUnit(50f), Gt7Ps5FuelUnit(100f)),
                expectedText = "自己ベストラップはデータがありません",
            )
        }

    @Test
    fun `手動周回数は自動無効でも追跡した現在値を鮮度期限内に読む`() =
        runTest(testDispatcher) {
            assertManualReadout(
                false,
                selectedLaps = true,
                initialTelemetry = Gt7Ps5TelemetryData(1, 90_000, Gt7Ps5FuelUnit(100f), Gt7Ps5FuelUnit(100f)),
                telemetry = Gt7Ps5TelemetryData(3, 90_000, Gt7Ps5FuelUnit(50f), Gt7Ps5FuelUnit(100f)),
                ageMs = 5_000L,
                expectedText = "燃料は残り約2周",
            )
        }

    @Test
    fun `手動周回数は5秒超でデータなしにする`() =
        runTest(testDispatcher) {
            assertManualReadout(
                false,
                selectedLaps = true,
                initialTelemetry = Gt7Ps5TelemetryData(1, 90_000, Gt7Ps5FuelUnit(100f), Gt7Ps5FuelUnit(100f)),
                telemetry = Gt7Ps5TelemetryData(3, 90_000, Gt7Ps5FuelUnit(50f), Gt7Ps5FuelUnit(100f)),
                ageMs = 5_001L,
                expectedText = "燃料残り周回数はデータがありません",
            )
        }

    @Test
    fun `手動周回数は追跡に必要な周回がなければデータなしにする`() =
        runTest(testDispatcher) {
            assertManualReadout(
                true,
                selectedLaps = true,
                telemetry = Gt7Ps5TelemetryData(1, 90_000, Gt7Ps5FuelUnit(50f), Gt7Ps5FuelUnit(100f)),
                expectedText = "燃料残り周回数はデータがありません",
            )
        }

    @Test
    fun `手動燃料は未受信なら項目名付きのデータなしを読む`() =
        runTest(testDispatcher) {
            assertManualReadout(false, selectedFuel = true, expectedText = "燃料残量はデータがありません")
        }

    @Test
    fun `手動燃料は鮮度期限内なら保存文言で整数の現在値を読む`() =
        runTest(testDispatcher) {
            assertManualReadout(
                true,
                selectedFuel = true,
                template = "残り{percent}%",
                telemetry = Gt7Ps5TelemetryData(1, 90_000, Gt7Ps5FuelUnit(21.25f), Gt7Ps5FuelUnit(50f)),
                ageMs = 5_000L,
                expectedText = "残り43%",
            )
        }

    @Test
    fun `手動燃料は鮮度期限を超えると値を読まない`() =
        runTest(testDispatcher) {
            assertManualReadout(
                false,
                selectedFuel = true,
                telemetry = Gt7Ps5TelemetryData(1, 90_000, Gt7Ps5FuelUnit(42f), Gt7Ps5FuelUnit(100f)),
                ageMs = 5_001L,
                expectedText = "燃料残量はデータがありません",
            )
        }

    @Test
    fun `手動燃料は既定文言で燃料ゼロも現在値として読む`() =
        runTest(testDispatcher) {
            assertManualReadout(
                false,
                selectedFuel = true,
                telemetry = Gt7Ps5TelemetryData(1, 90_000, Gt7Ps5FuelUnit(0f), Gt7Ps5FuelUnit(100f)),
                expectedText = "燃料は残り0%",
            )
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

    @Suppress("LongParameterList")
    private suspend fun TestScope.assertManualReadout(
        hotkey: Boolean,
        selectedFuel: Boolean = false,
        selectedLaps: Boolean = false,
        selectedTemperature: Boolean = false,
        selectedBestLap: Boolean = false,
        initialTelemetry: Gt7Ps5TelemetryData? = null,
        template: String? = null,
        telemetry: Gt7Ps5TelemetryData? = null,
        ageMs: Long = 0L,
        expectedText: String = "読み上げる項目がありません",
    ) {
        val key = Gt7Ps5ReadoutItemKey.RemainingFuel.Root
        val itemKey =
            when {
                selectedBestLap -> Gt7Ps5ReadoutItemKey.MyBestLap.Root
                selectedTemperature -> Gt7Ps5ReadoutItemKey.TyreTemperature.Root
                selectedLaps -> Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root
                else -> key
            }
        val selected = selectedBestLap || selectedTemperature || selectedLaps || selectedFuel
        manualSets.update {
            listOf(
                ManualReadoutSet(
                    "set-1",
                    if (selected) listOf(itemKey.value) else emptyList(),
                    template?.let { mapOf(itemKey.value to it) } ?: emptyMap(),
                ),
            )
        }
        val event = Gt7Ps5ManualReadoutText(key, expectedText, expectedText)
        val json = slot<String>()
        stubReadoutDefaults(
            enabledOverrides =
                mapOf(
                    key to false,
                    Gt7Ps5ReadoutItemKey.RemainingFuel.DetailEnabled to false,
                    Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root to false,
                    Gt7Ps5ReadoutItemKey.RemainingFuelLaps.DetailEnabled to false,
                    Gt7Ps5ReadoutItemKey.TyreTemperature.Root to false,
                    Gt7Ps5ReadoutItemKey.TyreTemperature.OverheatWarning to false,
                    Gt7Ps5ReadoutItemKey.MyBestLap.Root to false,
                ),
            queueEnabledOverrides = mapOf(key to false),
        )
        every { ttsEngine.currentReadoutItemKey } returns null
        every { ttsEngine.speak(event, false, true) } just Runs
        val expectedLog =
            NewTelemetryLog(
                createdAt = 100L,
                simulator = Simulator.Gt7Ps5,
                readoutItemKey = key,
                narratedText = event.text,
                narrationOutcome = NarrationOutcome.SPOKEN,
                narrationSource = NarrationSource.MANUAL,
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
            json.captured = firstArg<NewTelemetryLog>().telemetryJson
        }
        val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
        var now = 100L - ageMs
        val viewModel = createViewModel(channel, ttsEngine, currentTimeMs = { now })
        try {
            runCurrent()
            initialTelemetry?.let { channel.send(it) }
            runCurrent()
            telemetry?.let { channel.send(it) }
            runCurrent()
            now = 100L
            val request = ManualReadoutRequest(Simulator.Gt7Ps5, "set-1")
            runCurrent()
            if (hotkey) {
                manualHotkeyPresses.emit(request)
            } else {
                manualRequests.emit(request)
            }
            runCurrent()
            val logged = Json.parseToJsonElement(json.captured).jsonObject
            assertEquals(setOf("state", "settings", "observedAtMs"), logged.keys)
            assertEquals("100", logged.getValue("observedAtMs").jsonPrimitive.content)
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) { ttsEngine.speak(event, false, true) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    expectedLog.copy(telemetryJson = json.captured),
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
        } finally {
            viewModel.viewModelScope.cancel()
            channel.close()
        }
    }

    @Test
    fun `別シミュレーター宛てとセットなしとGT7未選択の依頼は読み上げない`() =
        runTest(testDispatcher) {
            val selected = MutableStateFlow<Simulator>(Simulator.Gt7Ps5)
            stubReadoutDefaults()
            every { simulatorPreferencesRepository.selectedSimulator() } returns selected
            every {
                autoReadoutPreferencesRepository.observeAutoReadoutEnabledStates(Simulator.LmuWindows.id)
            } returns MutableStateFlow(emptyMap())
            every {
                autoReadoutPreferencesRepository.observeAutoReadoutOrder(Simulator.LmuWindows.id)
            } returns MutableStateFlow(emptyList())
            val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
            val viewModel = createViewModel(channel, ttsEngine)
            try {
                runCurrent()
                manualRequests.emit(ManualReadoutRequest(Simulator.LmuWindows, "set-1"))
                manualRequests.emit(ManualReadoutRequest(Simulator.Gt7Ps5, "missing"))
                runCurrent()
                selected.value = Simulator.LmuWindows
                runCurrent()
                manualRequests.emit(ManualReadoutRequest(Simulator.Gt7Ps5, "set-1"))
                manualHotkeyPresses.emit(ManualReadoutRequest(Simulator.LmuWindows, "set-1"))
                manualHotkeyPresses.emit(ManualReadoutRequest(Simulator.Gt7Ps5, "missing"))
                manualHotkeyPresses.emit(ManualReadoutRequest(Simulator.Gt7Ps5, "set-1"))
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
                channel.close()
            }
        }

    @Test
    fun `音声の項目依頼は保存済みセットに関係なく指定項目を既定文言で読む`() =
        runTest(testDispatcher) {
            val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
            val itemKey = Gt7Ps5ReadoutItemKey.MyBestLap.Root
            // 手動読み上げのイベントとログのキーは、選んだ項目に関係なく燃料残量のキーになる。
            val key = Gt7Ps5ReadoutItemKey.RemainingFuel.Root
            val text = gt7Ps5ManualReadoutItemTextDefault(itemKey.value).replace("{laptime}", "1分23秒456")
            val event = Gt7Ps5ManualReadoutText(key, text, text)
            val json = slot<String>()
            manualSets.update { emptyList() }
            stubReadoutDefaults(
                enabledOverrides = mapOf(key to false, Gt7Ps5ReadoutItemKey.RemainingFuel.DetailEnabled to false),
                queueEnabledOverrides = mapOf(key to false),
            )
            every { ttsEngine.currentReadoutItemKey } returns null
            every { ttsEngine.speak(event, false, true) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                100L,
                                Simulator.Gt7Ps5,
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
            val viewModel = createViewModel(channel, ttsEngine, currentTimeMs = { 100L })
            try {
                runCurrent()
                channel.send(gt7Telemetry(bestLapTimeMs = 83_456))
                runCurrent()
                manualItemRequests.emit(ManualReadoutItemRequest(Simulator.Gt7Ps5, itemKey.value))
                runCurrent()
                verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
                verify(exactly = 1) { ttsEngine.speak(event, false, true) }
                coVerify(exactly = 1) {
                    telemetryLogRepository.saveTelemetryLog(
                        NewTelemetryLog(
                            100L,
                            Simulator.Gt7Ps5,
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
                channel.close()
            }
        }

    @Test
    fun `音声の項目依頼が開始音なしの指定なら開始音を鳴らさず読み上げる`() =
        runTest(testDispatcher) {
            val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
            val itemKey = Gt7Ps5ReadoutItemKey.MyBestLap.Root
            // 手動読み上げのイベントとログのキーは、選んだ項目に関係なく燃料残量のキーになる。
            val key = Gt7Ps5ReadoutItemKey.RemainingFuel.Root
            val text = gt7Ps5ManualReadoutItemTextDefault(itemKey.value).replace("{laptime}", "1分23秒456")
            val event = Gt7Ps5ManualReadoutText(key, text, text)
            val json = slot<String>()
            manualSets.update { emptyList() }
            stubReadoutDefaults(
                enabledOverrides = mapOf(key to false, Gt7Ps5ReadoutItemKey.RemainingFuel.DetailEnabled to false),
                queueEnabledOverrides = mapOf(key to false),
            )
            every { ttsEngine.currentReadoutItemKey } returns null
            every { ttsEngine.speak(event, false, true, false) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                100L,
                                Simulator.Gt7Ps5,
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
            val viewModel = createViewModel(channel, ttsEngine, currentTimeMs = { 100L })
            try {
                runCurrent()
                channel.send(gt7Telemetry(bestLapTimeMs = 83_456))
                runCurrent()
                val request =
                    ManualReadoutItemRequest(
                        Simulator.Gt7Ps5,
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
                            Simulator.Gt7Ps5,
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
                channel.close()
            }
        }

    @Test
    fun `音声の項目依頼はGT7以外のシミュレーター宛てなら読まない`() =
        runTest(testDispatcher) {
            val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            stubReadoutDefaults()
            val viewModel = createViewModel(channel, mockTts(spoken))
            try {
                runCurrent()
                channel.send(gt7Telemetry(bestLapTimeMs = 83_456))
                runCurrent()
                manualItemRequests.emit(
                    ManualReadoutItemRequest(Simulator.LmuWindows, Gt7Ps5ReadoutItemKey.MyBestLap.Root.value),
                )
                runCurrent()
                assertEquals(emptyList(), spoken)
                assertEquals(emptyList(), notifiedSpoken)
            } finally {
                viewModel.viewModelScope.cancel()
                channel.close()
            }
        }

    @Test
    fun `音声の項目依頼の読み上げが例外で失敗しても記録して次の依頼を処理する`() =
        runTest(testDispatcher) {
            val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
            val itemKey = Gt7Ps5ReadoutItemKey.MyBestLap.Root
            // 手動読み上げのイベントとログのキーは、選んだ項目に関係なく燃料残量のキーになる。
            val key = Gt7Ps5ReadoutItemKey.RemainingFuel.Root
            val text = gt7Ps5ManualReadoutItemTextDefault(itemKey.value).replace("{laptime}", "1分23秒456")
            val event = Gt7Ps5ManualReadoutText(key, text, text)
            val json = slot<String>()
            stubReadoutDefaults(
                enabledOverrides = mapOf(key to false, Gt7Ps5ReadoutItemKey.RemainingFuel.DetailEnabled to false),
                queueEnabledOverrides = mapOf(key to false),
            )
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
                                Simulator.Gt7Ps5,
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
            val viewModel = createViewModel(channel, ttsEngine, currentTimeMs = { 100L })
            try {
                runCurrent()
                channel.send(gt7Telemetry(bestLapTimeMs = 83_456))
                runCurrent()
                manualItemRequests.emit(ManualReadoutItemRequest(Simulator.Gt7Ps5, itemKey.value))
                runCurrent()
                assertTrue(captured.isCaptured)
                failing = false
                manualItemRequests.emit(ManualReadoutItemRequest(Simulator.Gt7Ps5, itemKey.value))
                runCurrent()
                verify(exactly = 2) { ttsEngine.currentReadoutItemKey }
                verify(exactly = 2) { ttsEngine.speak(event, false, true) }
                verify(exactly = 1) { captureError(captured.captured) }
                coVerify(exactly = 1) {
                    telemetryLogRepository.saveTelemetryLog(
                        NewTelemetryLog(
                            100L,
                            Simulator.Gt7Ps5,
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
                channel.close()
            }
        }

    @Test
    fun `手動燃料はGT7を外した時点で現在値を破棄し再選択後の未受信はデータなしにする`() =
        runTest(testDispatcher) {
            val key = Gt7Ps5ReadoutItemKey.RemainingFuel.Root
            manualSets.update { listOf(ManualReadoutSet("set-1", listOf(key.value))) }
            val selected = MutableStateFlow<Simulator>(Simulator.Gt7Ps5)
            stubReadoutDefaults(
                enabledOverrides = mapOf(key to false, Gt7Ps5ReadoutItemKey.RemainingFuel.DetailEnabled to false),
                queueEnabledOverrides = mapOf(key to false),
            )
            every { simulatorPreferencesRepository.selectedSimulator() } returns selected
            every {
                autoReadoutPreferencesRepository.observeAutoReadoutEnabledStates(Simulator.LmuWindows.id)
            } returns MutableStateFlow(emptyMap())
            every {
                autoReadoutPreferencesRepository.observeAutoReadoutOrder(Simulator.LmuWindows.id)
            } returns MutableStateFlow(emptyList())
            val text = "燃料残量はデータがありません"
            val event = Gt7Ps5ManualReadoutText(key, text, text)
            val json = slot<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            every { ttsEngine.speak(event, false, true) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                100L,
                                Simulator.Gt7Ps5,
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
            val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
            val viewModel = createViewModel(channel, ttsEngine, currentTimeMs = { 100L })
            try {
                runCurrent()
                channel.send(Gt7Ps5TelemetryData(1, 90_000, Gt7Ps5FuelUnit(42f), Gt7Ps5FuelUnit(100f)))
                runCurrent()
                selected.value = Simulator.LmuWindows
                runCurrent()
                selected.value = Simulator.Gt7Ps5
                runCurrent()
                manualRequests.emit(ManualReadoutRequest(Simulator.Gt7Ps5, "set-1"))
                runCurrent()
                verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
                verify(exactly = 1) { ttsEngine.speak(event, false, true) }
                coVerify(exactly = 1) {
                    telemetryLogRepository.saveTelemetryLog(
                        NewTelemetryLog(
                            100L,
                            Simulator.Gt7Ps5,
                            key,
                            event.text,
                            NarrationOutcome.SPOKEN,
                            NarrationSource.MANUAL,
                            json.captured,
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
            } finally {
                viewModel.viewModelScope.cancel()
                channel.close()
            }
        }

    @Test
    fun `自由文言の解決に失敗しても次のテレメトリを収集して読み上げる`() =
        runTest(testDispatcher) {
            val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            val key = Gt7Ps5ReadoutItemKey.MyBestLap.Root
            stubReadoutDefaults()
            val skippedJson = slot<String>()
            val spokenJson = slot<String>()
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                0L,
                                Simulator.Gt7Ps5,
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
                                Simulator.Gt7Ps5,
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
                telemetryChannel = channel,
                ttsEngine = tts,
                readoutText = {
                    if (it is Gt7Ps5MyBestLap && it.lapTimeMs == 59_000) error("preference error")
                    "復旧"
                },
            )

            channel.send(gt7Telemetry(bestLapTimeMs = 60_000))
            channel.send(gt7Telemetry(bestLapTimeMs = 59_000))
            channel.send(gt7Telemetry(bestLapTimeMs = 58_000))

            assertEquals(listOf<SpeechEvent>(Gt7Ps5MyBestLap(58_000, "復旧")), spokenTexts)
            verify(exactly = 1) { tts.currentReadoutItemKey }
            verify(exactly = 1) { tts.speak(Gt7Ps5MyBestLap(58_000, "復旧"), false) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        0L,
                        Simulator.Gt7Ps5,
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
                        Simulator.Gt7Ps5,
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
    fun `起動直後の最初のemitではベストラップが設定済みでもアナウンスしない`() =
        runTest(testDispatcher) {
            val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults()
            createViewModel(telemetryChannel = channel, ttsEngine = ttsEngine)

            channel.send(gt7Telemetry(bestLapTimeMs = 60_000))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `自己ベストラップ更新後のタイムを保持して読み上げる`() =
        runTest(testDispatcher) {
            val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults()
            createViewModel(telemetryChannel = channel, ttsEngine = ttsEngine)

            channel.send(gt7Telemetry(bestLapTimeMs = 60_000))
            channel.send(gt7Telemetry(bestLapTimeMs = 59_000))

            assertEquals(listOf<SpeechEvent>(Gt7Ps5MyBestLap(59_000, "自己ベストラップ更新 59秒000")), spokenTexts)
        }

    @Test
    fun `読み上げが発生したら現在と直前のテレメトリを保存する`() =
        runTest(testDispatcher) {
            val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val telemetryJsons = mutableListOf<String>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults()
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                123_456L,
                                Simulator.Gt7Ps5,
                                Gt7Ps5ReadoutItemKey.MyBestLap.Root,
                                "自己ベストラップ更新 59秒000",
                                NarrationOutcome.SPOKEN,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }
            createViewModel(telemetryChannel = channel, ttsEngine = ttsEngine, currentTimeMs = { 123_456L })

            channel.send(gt7Telemetry(bestLapTimeMs = 60_000))
            channel.send(gt7Telemetry(bestLapTimeMs = 59_000))

            assertEquals(1, telemetryJsons.size)
            assertEquals(true, telemetryJsons.single().startsWith("{\"state\":{\"raw\":"))
            assertEquals(
                true,
                telemetryJsons.single().contains(
                    """"previousTelemetry":{"lapCount":0,"bestLapTimeMs":60000,""" +
                        """"gasLevel":0.0,"gasCapacity":100.0,"carCategory":"",""" +
                        """"tyreTemperature":{"frontLeftCelsius":0.0,"frontRightCelsius":0.0,""" +
                        """"rearLeftCelsius":0.0,"rearRightCelsius":0.0}}""",
                ),
            )
            assertEquals(
                true,
                telemetryJsons.single().contains(
                    """"telemetry":{"lapCount":0,"bestLapTimeMs":59000,""" +
                        """"gasLevel":0.0,"gasCapacity":100.0,"carCategory":"",""" +
                        """"tyreTemperature":{"frontLeftCelsius":0.0,"frontRightCelsius":0.0,""" +
                        """"rearLeftCelsius":0.0,"rearRightCelsius":0.0}}""",
                ),
            )
            assertEquals(true, telemetryJsons.single().contains(""""settings":{"raw":"""))
            assertEquals(true, telemetryJsons.single().contains(""""observedAtMs":123456"""))
            assertEquals(true, telemetryJsons.single().contains(""""finalState":{"raw":"""))
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        123_456L,
                        Simulator.Gt7Ps5,
                        Gt7Ps5ReadoutItemKey.MyBestLap.Root,
                        "自己ベストラップ更新 59秒000",
                        NarrationOutcome.SPOKEN,
                        NarrationSource.AUTO,
                        telemetryJsons.single(),
                    ),
                )
            }
            confirmVerified(telemetryLogRepository)
        }

    @Test
    fun `自己ベストラップが無効のときは読み上げない`() =
        runTest(testDispatcher) {
            val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(enabledOverrides = mapOf(Gt7Ps5ReadoutItemKey.MyBestLap.Root to false))
            createViewModel(telemetryChannel = channel, ttsEngine = ttsEngine)

            channel.send(gt7Telemetry(bestLapTimeMs = 60_000))
            channel.send(gt7Telemetry(bestLapTimeMs = 59_000))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `燃料残り周回数の閾値設定を反映して読み上げる`() =
        runTest(testDispatcher) {
            val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(fuelThreshold = 3)
            createViewModel(telemetryChannel = channel, ttsEngine = ttsEngine)

            channel.send(gt7Telemetry(lapCount = 1, gasLevel = 40f, gasCapacity = 100f))
            channel.send(gt7Telemetry(lapCount = 2, gasLevel = 30f, gasCapacity = 100f))
            channel.send(gt7Telemetry(lapCount = 3, gasLevel = 20f, gasCapacity = 100f))

            assertEquals(
                listOf<SpeechEvent>(Gt7Ps5RemainingFuelLapsWarning(2, resolvedText = "燃料は残り約2周")),
                spokenTexts,
            )
        }

    @Test
    fun `給油やラップ数戻り後は燃料残り周回数を再度読み上げる`() =
        runTest(testDispatcher) {
            suspend fun runRemainingFuelLapsSequence(
                spokenTexts: MutableList<SpeechEvent>,
                telemetry: List<Gt7Ps5TelemetryData>,
            ) {
                val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
                val ttsEngine = mockTts(spokenTexts)
                val currentTimeMsQueue = mutableListOf(0L, 100_000L, 160_000L, 200_000L, 300_000L, 360_000L)
                var currentTimeMsCallCount = 0
                stubReadoutDefaults(fuelThreshold = 3)
                createViewModel(
                    telemetryChannel = channel,
                    ttsEngine = ttsEngine,
                    currentTimeMs = {
                        // myBestLapJob/remainingFuelLapsJob/remainingFuelJob/tyreTemperatureJobがテレメトリ1回につき
                        // それぞれ1回ずつ呼ぶため、4回ごとに1つのタイムスタンプへ進める。
                        currentTimeMsQueue[currentTimeMsCallCount / 4].also { currentTimeMsCallCount++ }
                    },
                )
                runCurrent()

                telemetry.forEach { channel.send(it) }
                runCurrent()
            }

            val refuelSpokenTexts = mutableListOf<SpeechEvent>()
            runRemainingFuelLapsSequence(
                spokenTexts = refuelSpokenTexts,
                telemetry =
                    listOf(
                        gt7Telemetry(lapCount = 1, gasLevel = 100f, gasCapacity = 100f, bestLapTimeMs = 90_000),
                        gt7Telemetry(lapCount = 2, gasLevel = 30f, gasCapacity = 100f, bestLapTimeMs = 90_000),
                        gt7Telemetry(lapCount = 2, gasLevel = 30f, gasCapacity = 100f, bestLapTimeMs = 90_000),
                        gt7Telemetry(lapCount = 3, gasLevel = 80f, gasCapacity = 100f, bestLapTimeMs = 90_000),
                        gt7Telemetry(lapCount = 4, gasLevel = 20f, gasCapacity = 100f, bestLapTimeMs = 90_000),
                        gt7Telemetry(lapCount = 4, gasLevel = 20f, gasCapacity = 100f, bestLapTimeMs = 90_000),
                    ),
            )
            assertEquals(
                listOf<SpeechEvent>(
                    Gt7Ps5RemainingFuelLapsWarning(0, resolvedText = "燃料は残り1周未満"),
                    Gt7Ps5RemainingFuelLapsWarning(0, resolvedText = "燃料は残り1周未満"),
                ),
                refuelSpokenTexts,
            )

            val lapResetSpokenTexts = mutableListOf<SpeechEvent>()
            runRemainingFuelLapsSequence(
                spokenTexts = lapResetSpokenTexts,
                telemetry =
                    listOf(
                        gt7Telemetry(lapCount = 1, gasLevel = 100f, gasCapacity = 100f, bestLapTimeMs = 90_000),
                        gt7Telemetry(lapCount = 2, gasLevel = 30f, gasCapacity = 100f, bestLapTimeMs = 90_000),
                        gt7Telemetry(lapCount = 2, gasLevel = 30f, gasCapacity = 100f, bestLapTimeMs = 90_000),
                        gt7Telemetry(lapCount = 1, gasLevel = 100f, gasCapacity = 100f, bestLapTimeMs = 90_000),
                        gt7Telemetry(lapCount = 2, gasLevel = 30f, gasCapacity = 100f, bestLapTimeMs = 90_000),
                        gt7Telemetry(lapCount = 2, gasLevel = 30f, gasCapacity = 100f, bestLapTimeMs = 90_000),
                    ),
            )
            assertEquals(
                listOf<SpeechEvent>(
                    Gt7Ps5RemainingFuelLapsWarning(0, resolvedText = "燃料は残り1周未満"),
                    Gt7Ps5RemainingFuelLapsWarning(0, resolvedText = "燃料は残り1周未満"),
                ),
                lapResetSpokenTexts,
            )
        }

    @Test
    fun `GT7以外へ切り替えて戻ると燃料追跡の基準を取り直す`() =
        runTest(testDispatcher) {
            val selected = MutableStateFlow<Simulator>(Simulator.Gt7Ps5)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            var nowMs = 0L
            stubReadoutDefaults(fuelThreshold = 3)
            every { simulatorPreferencesRepository.selectedSimulator() } returns selected
            every {
                autoReadoutPreferencesRepository.observeAutoReadoutEnabledStates(Simulator.LmuWindows.id)
            } returns MutableStateFlow(emptyMap())
            every {
                autoReadoutPreferencesRepository.observeAutoReadoutOrder(Simulator.LmuWindows.id)
            } returns MutableStateFlow(emptyList())
            val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
            val viewModel = createViewModel(channel, ttsEngine, currentTimeMs = { nowMs })
            try {
                runCurrent()
                // GT7 選択中に 1 周目から給油なしで消費を追跡し、残り1周未満の警告を読み上げる。
                nowMs = 0L
                channel.send(gt7Telemetry(lapCount = 1, gasLevel = 100f, gasCapacity = 100f, bestLapTimeMs = 90_000))
                runCurrent()
                nowMs = 100_000L
                channel.send(gt7Telemetry(lapCount = 2, gasLevel = 30f, gasCapacity = 100f, bestLapTimeMs = 90_000))
                runCurrent()
                nowMs = 160_000L
                channel.send(gt7Telemetry(lapCount = 2, gasLevel = 30f, gasCapacity = 100f, bestLapTimeMs = 90_000))
                runCurrent()
                assertEquals(
                    listOf<SpeechEvent>(Gt7Ps5RemainingFuelLapsWarning(0, resolvedText = "燃料は残り1周未満")),
                    spokenTexts,
                )

                // LMU を選択して GT7 へ戻る間は追跡を進めず、戻った直後は 2 周目の燃料を新たな基準にする。
                selected.value = Simulator.LmuWindows
                runCurrent()
                selected.value = Simulator.Gt7Ps5
                runCurrent()
                nowMs = 200_000L
                channel.send(gt7Telemetry(lapCount = 2, gasLevel = 30f, gasCapacity = 100f, bestLapTimeMs = 90_000))
                runCurrent()
                nowMs = 300_000L
                channel.send(gt7Telemetry(lapCount = 3, gasLevel = 20f, gasCapacity = 100f, bestLapTimeMs = 90_000))
                runCurrent()
                // 古い基準（1周目の100）が残っていれば残り0周として抑止されるため、新しい基準の残り3周を読む。
                nowMs = 360_000L
                channel.send(gt7Telemetry(lapCount = 3, gasLevel = 20f, gasCapacity = 100f, bestLapTimeMs = 90_000))
                runCurrent()
                assertEquals(
                    listOf<SpeechEvent>(
                        Gt7Ps5RemainingFuelLapsWarning(0, resolvedText = "燃料は残り1周未満"),
                        Gt7Ps5RemainingFuelLapsWarning(3, resolvedText = "燃料は残り約3周"),
                    ),
                    spokenTexts,
                )
            } finally {
                viewModel.viewModelScope.cancel()
                channel.close()
            }
        }

    @Test
    fun `GT7以外へ切り替えて戻るとタイヤ過熱の判定状態を取り直す`() =
        runTest(testDispatcher) {
            val selected = MutableStateFlow<Simulator>(Simulator.Gt7Ps5)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(orderOverride = listOf(Gt7Ps5ReadoutItemKey.TyreTemperature.Root))
            every { simulatorPreferencesRepository.selectedSimulator() } returns selected
            every {
                autoReadoutPreferencesRepository.observeAutoReadoutEnabledStates(Simulator.LmuWindows.id)
            } returns MutableStateFlow(emptyMap())
            every {
                autoReadoutPreferencesRepository.observeAutoReadoutOrder(Simulator.LmuWindows.id)
            } returns MutableStateFlow(emptyList())
            val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
            val viewModel = createViewModel(channel, ttsEngine)
            val hot =
                gt7Telemetry(
                    tyreTemperature =
                        Gt7Ps5TyreTemperatureData(
                            CelsiusReading(0f),
                            CelsiusReading(95f),
                            CelsiusReading(107.5f),
                            CelsiusReading(98f),
                        ),
                )
            try {
                runCurrent()
                channel.send(hot)
                runCurrent()
                selected.value = Simulator.LmuWindows
                runCurrent()
                selected.value = Simulator.Gt7Ps5
                runCurrent()
                channel.send(hot)
                runCurrent()

                val event = Gt7Ps5TyreOverheat(108, WheelIndex.REAR_LEFT, "タイヤ過熱")
                assertEquals(2, spokenTexts.size, spokenTexts.toString())
                assertEquals(event.celsius, (spokenTexts.last() as Gt7Ps5TyreOverheat).celsius)
            } finally {
                viewModel.viewModelScope.cancel()
                channel.close()
            }
        }

    @Test
    fun `燃料残り周回数が無効のときは読み上げない`() =
        runTest(testDispatcher) {
            val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(
                enabledOverrides = mapOf(Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root to false),
                fuelThreshold = 3,
            )
            createViewModel(telemetryChannel = channel, ttsEngine = ttsEngine)

            channel.send(gt7Telemetry(lapCount = 0, gasLevel = 30f, gasCapacity = 100f))
            channel.send(gt7Telemetry(lapCount = 1, gasLevel = 20f, gasCapacity = 100f))
            channel.send(gt7Telemetry(lapCount = 2, gasLevel = 10f, gasCapacity = 100f))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `燃料残量の閾値設定を反映して読み上げる`() =
        runTest(testDispatcher) {
            val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(remainingFuelThresholdPercent = 30)
            createViewModel(telemetryChannel = channel, ttsEngine = ttsEngine)

            channel.send(gt7Telemetry(lapCount = 1, gasLevel = 31f, gasCapacity = 100f))
            channel.send(gt7Telemetry(lapCount = 1, gasLevel = 30f, gasCapacity = 100f))
            channel.send(gt7Telemetry(lapCount = 1, gasLevel = 20f, gasCapacity = 100f))

            assertEquals(
                listOf<SpeechEvent>(Gt7Ps5RemainingFuelWarning(30, resolvedText = "燃料は残り30%")),
                spokenTexts,
            )
        }

    @Test
    fun `手動読み上げ中に燃料残量警告が読まれなかった場合は手動の終了後に再度判定して読み上げる`() =
        runTest(testDispatcher) {
            val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            every { ttsEngine.currentReadoutItemKey } returns Gt7Ps5ReadoutItemKey.MyBestLap.Root
            every { ttsEngine.currentIsManual } returns true
            stubReadoutDefaults(
                remainingFuelThresholdPercent = 30,
                queueEnabledOverrides = mapOf(Gt7Ps5ReadoutItemKey.RemainingFuel.Root to false),
            )
            createViewModel(telemetryChannel = channel, ttsEngine = ttsEngine)

            channel.send(gt7Telemetry(lapCount = 1, gasLevel = 20f, gasCapacity = 100f))
            assertEquals(emptyList<SpeechEvent>(), spokenTexts)

            every { ttsEngine.currentReadoutItemKey } returns null
            every { ttsEngine.currentIsManual } returns false
            channel.send(gt7Telemetry(lapCount = 1, gasLevel = 20f, gasCapacity = 100f))
            channel.send(gt7Telemetry(lapCount = 1, gasLevel = 19f, gasCapacity = 100f))

            assertEquals(
                listOf<SpeechEvent>(Gt7Ps5RemainingFuelWarning(20, resolvedText = "燃料は残り20%")),
                spokenTexts,
            )
        }

    @Test
    fun `燃料残量が無効のときは読み上げない`() =
        runTest(testDispatcher) {
            val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(
                enabledOverrides = mapOf(Gt7Ps5ReadoutItemKey.RemainingFuel.Root to false),
                remainingFuelThresholdPercent = 30,
            )
            createViewModel(telemetryChannel = channel, ttsEngine = ttsEngine)

            channel.send(gt7Telemetry(lapCount = 1, gasLevel = 20f, gasCapacity = 100f))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `燃料残量の読み上げが発生したら現在と直前のテレメトリを保存する`() =
        runTest(testDispatcher) {
            val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val telemetryJsons = mutableListOf<String>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(remainingFuelThresholdPercent = 30)
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                123_456L,
                                Simulator.Gt7Ps5,
                                Gt7Ps5ReadoutItemKey.RemainingFuel.Root,
                                "燃料は残り30%",
                                NarrationOutcome.QUEUED,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }
            createViewModel(telemetryChannel = channel, ttsEngine = ttsEngine, currentTimeMs = { 123_456L })

            channel.send(gt7Telemetry(lapCount = 1, gasLevel = 31f, gasCapacity = 100f))
            channel.send(gt7Telemetry(lapCount = 1, gasLevel = 30f, gasCapacity = 100f))

            assertEquals(
                listOf<SpeechEvent>(Gt7Ps5RemainingFuelWarning(30, resolvedText = "燃料は残り30%")),
                spokenTexts,
            )
            assertEquals(1, telemetryJsons.size)
            assertEquals(true, telemetryJsons.single().contains("remainingFuelWarned=false"))
            assertEquals(true, telemetryJsons.single().contains("remainingFuelWarned=true"))
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        123_456L,
                        Simulator.Gt7Ps5,
                        Gt7Ps5ReadoutItemKey.RemainingFuel.Root,
                        "燃料は残り30%",
                        NarrationOutcome.QUEUED,
                        NarrationSource.AUTO,
                        telemetryJsons.single(),
                    ),
                )
            }
            confirmVerified(telemetryLogRepository)
        }

    @Test
    fun `タイヤ温度の高温閾値設定を反映して読み上げる`() =
        runTest(testDispatcher) {
            val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(tyreTemperatureHighThresholdCelsius = 95)
            createViewModel(telemetryChannel = channel, ttsEngine = ttsEngine)

            channel.send(
                gt7Telemetry(
                    tyreTemperature =
                        Gt7Ps5TyreTemperatureData(
                            CelsiusReading(90f),
                            CelsiusReading(90f),
                            CelsiusReading(90f),
                            CelsiusReading(90f),
                        ),
                ),
            )
            channel.send(
                gt7Telemetry(
                    tyreTemperature =
                        Gt7Ps5TyreTemperatureData(
                            CelsiusReading(95f),
                            CelsiusReading(90f),
                            CelsiusReading(90f),
                            CelsiusReading(90f),
                        ),
                ),
            )

            assertEquals(
                listOf<SpeechEvent>(Gt7Ps5TyreOverheat(95, WheelIndex.FRONT_LEFT, "タイヤ過熱 フロントレフト 95度")),
                spokenTexts,
            )
        }

    @Test
    fun `タイヤ温度が無効のときは読み上げない`() =
        runTest(testDispatcher) {
            val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(
                enabledOverrides = mapOf(Gt7Ps5ReadoutItemKey.TyreTemperature.Root to false),
                tyreTemperatureHighThresholdCelsius = 95,
            )
            createViewModel(telemetryChannel = channel, ttsEngine = ttsEngine)

            channel.send(
                gt7Telemetry(
                    tyreTemperature =
                        Gt7Ps5TyreTemperatureData(
                            CelsiusReading(90f),
                            CelsiusReading(90f),
                            CelsiusReading(90f),
                            CelsiusReading(90f),
                        ),
                ),
            )
            channel.send(
                gt7Telemetry(
                    tyreTemperature =
                        Gt7Ps5TyreTemperatureData(
                            CelsiusReading(95f),
                            CelsiusReading(90f),
                            CelsiusReading(90f),
                            CelsiusReading(90f),
                        ),
                ),
            )

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `過熱警告が無効のときは読み上げない`() =
        runTest(testDispatcher) {
            val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(
                tyreTemperatureEnabledOverrides =
                    mapOf(Gt7Ps5ReadoutItemKey.TyreTemperature.OverheatWarning to false),
                tyreTemperatureHighThresholdCelsius = 95,
            )
            createViewModel(telemetryChannel = channel, ttsEngine = ttsEngine)

            channel.send(
                gt7Telemetry(
                    tyreTemperature =
                        Gt7Ps5TyreTemperatureData(
                            CelsiusReading(90f),
                            CelsiusReading(90f),
                            CelsiusReading(90f),
                            CelsiusReading(90f),
                        ),
                ),
            )
            channel.send(
                gt7Telemetry(
                    tyreTemperature =
                        Gt7Ps5TyreTemperatureData(
                            CelsiusReading(95f),
                            CelsiusReading(90f),
                            CelsiusReading(90f),
                            CelsiusReading(90f),
                        ),
                ),
            )

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `タイヤ温度の読み上げが発生したら現在と直前のテレメトリを保存する`() =
        runTest(testDispatcher) {
            val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val telemetryJsons = mutableListOf<String>()
            val ttsEngine = mockTts(spokenTexts)
            stubReadoutDefaults(tyreTemperatureHighThresholdCelsius = 95)
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                123_456L,
                                Simulator.Gt7Ps5,
                                Gt7Ps5ReadoutItemKey.TyreTemperature.Root,
                                "タイヤ過熱 フロントレフト 95度",
                                NarrationOutcome.QUEUED,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }
            createViewModel(telemetryChannel = channel, ttsEngine = ttsEngine, currentTimeMs = { 123_456L })

            channel.send(
                gt7Telemetry(
                    tyreTemperature =
                        Gt7Ps5TyreTemperatureData(
                            CelsiusReading(90f),
                            CelsiusReading(90f),
                            CelsiusReading(90f),
                            CelsiusReading(90f),
                        ),
                ),
            )
            channel.send(
                gt7Telemetry(
                    tyreTemperature =
                        Gt7Ps5TyreTemperatureData(
                            CelsiusReading(95f),
                            CelsiusReading(90f),
                            CelsiusReading(90f),
                            CelsiusReading(90f),
                        ),
                ),
            )

            assertEquals(
                listOf<SpeechEvent>(Gt7Ps5TyreOverheat(95, WheelIndex.FRONT_LEFT, "タイヤ過熱 フロントレフト 95度")),
                spokenTexts,
            )
            assertEquals(1, telemetryJsons.size)
            assertEquals(true, telemetryJsons.single().contains("tyreOverheating=false"))
            assertEquals(true, telemetryJsons.single().contains("tyreOverheating=true"))
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        123_456L,
                        Simulator.Gt7Ps5,
                        Gt7Ps5ReadoutItemKey.TyreTemperature.Root,
                        "タイヤ過熱 フロントレフト 95度",
                        NarrationOutcome.QUEUED,
                        NarrationSource.AUTO,
                        telemetryJsons.single(),
                    ),
                )
            }
            confirmVerified(telemetryLogRepository)
        }

    @Test
    fun `優先度の高いアイテム読み上げ中にベストラップが来ても読み上げない`() =
        runTest(testDispatcher) {
            val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine =
                mockPriorityAwareTts(
                    spokenTexts = spokenTexts,
                    initialKey = Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root,
                )
            stubReadoutDefaults(
                orderOverride =
                    listOf(Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root, Gt7Ps5ReadoutItemKey.MyBestLap.Root),
            )
            createViewModel(telemetryChannel = channel, ttsEngine = ttsEngine)

            channel.send(gt7Telemetry(bestLapTimeMs = 60_000))
            channel.send(gt7Telemetry(bestLapTimeMs = 59_000))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) { ttsEngine.currentIsManual }
            confirmVerified(ttsEngine)
        }

    @Test
    fun `読み上げ順序が未保存でもデフォルト順序で優先度の高いアイテム読み上げ中のベストラップを読み上げない`() =
        runTest(testDispatcher) {
            val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine =
                mockPriorityAwareTts(
                    spokenTexts = spokenTexts,
                    initialKey = Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root,
                )
            stubReadoutDefaults(orderOverride = emptyList())
            createViewModel(telemetryChannel = channel, ttsEngine = ttsEngine)

            channel.send(gt7Telemetry(bestLapTimeMs = 60_000))
            channel.send(gt7Telemetry(bestLapTimeMs = 59_000))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `優先度制御で読み上げなかったイベントはSKIPPEDとして保存する`() =
        runTest(testDispatcher) {
            val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine =
                mockPriorityAwareTts(
                    spokenTexts = spokenTexts,
                    initialKey = Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root,
                )
            stubReadoutDefaults(
                orderOverride =
                    listOf(Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root, Gt7Ps5ReadoutItemKey.MyBestLap.Root),
            )
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                0L,
                                Simulator.Gt7Ps5,
                                Gt7Ps5ReadoutItemKey.MyBestLap.Root,
                                "自己ベストラップ更新 59秒000",
                                NarrationOutcome.SKIPPED,
                                NarrationSource.AUTO,
                                // 保存される JSON は本文を別テストで検証しているため比較対象から外す
                                it.telemetryJson,
                            )
                    },
                )
            } just Runs
            createViewModel(telemetryChannel = channel, ttsEngine = ttsEngine)

            channel.send(gt7Telemetry(bestLapTimeMs = 60_000))
            channel.send(gt7Telemetry(bestLapTimeMs = 59_000))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                0L,
                                Simulator.Gt7Ps5,
                                Gt7Ps5ReadoutItemKey.MyBestLap.Root,
                                "自己ベストラップ更新 59秒000",
                                NarrationOutcome.SKIPPED,
                                NarrationSource.AUTO,
                                // 保存される JSON は本文を別テストで検証しているため比較対象から外す
                                it.telemetryJson,
                            )
                    },
                )
            }
            confirmVerified(telemetryLogRepository)
        }

    @Test
    fun `優先度の低いアイテム読み上げ中にベストラップが来ると割り込む`() =
        runTest(testDispatcher) {
            val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine =
                mockPriorityAwareTts(
                    spokenTexts = spokenTexts,
                    initialKey = Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root,
                )
            stubReadoutDefaults(
                orderOverride = listOf(Gt7Ps5ReadoutItemKey.MyBestLap.Root, OtherSimulatorReadoutItemKey),
            )
            createViewModel(telemetryChannel = channel, ttsEngine = ttsEngine)

            channel.send(gt7Telemetry(bestLapTimeMs = 60_000))
            channel.send(gt7Telemetry(bestLapTimeMs = 59_000))

            assertEquals(listOf<SpeechEvent>(Gt7Ps5MyBestLap(59_000, "自己ベストラップ更新 59秒000")), spokenTexts)
        }

    @Test
    fun `再生中の項目が優先度リストにないときは新しい読み上げで割り込む`() =
        runTest(testDispatcher) {
            val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine =
                mockPriorityAwareTts(
                    spokenTexts = spokenTexts,
                    initialKey = Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root,
                )
            stubReadoutDefaults(orderOverride = listOf(Gt7Ps5ReadoutItemKey.MyBestLap.Root))
            createViewModel(telemetryChannel = channel, ttsEngine = ttsEngine)

            channel.send(gt7Telemetry(bestLapTimeMs = 60_000))
            channel.send(gt7Telemetry(bestLapTimeMs = 59_000))

            assertEquals(listOf<SpeechEvent>(Gt7Ps5MyBestLap(59_000, "自己ベストラップ更新 59秒000")), spokenTexts)
        }

    @Test
    fun `キュー設定が有効なら優先度で本来無視される項目もキュー再生する`() =
        runTest(testDispatcher) {
            val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine =
                mockPriorityAwareTts(
                    spokenTexts = spokenTexts,
                    initialKey = Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root,
                )
            stubReadoutDefaults(
                orderOverride =
                    listOf(Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root, Gt7Ps5ReadoutItemKey.MyBestLap.Root),
                queueEnabledOverrides = mapOf(Gt7Ps5ReadoutItemKey.MyBestLap.Root to true),
            )
            createViewModel(telemetryChannel = channel, ttsEngine = ttsEngine)

            channel.send(gt7Telemetry(bestLapTimeMs = 60_000))
            channel.send(gt7Telemetry(bestLapTimeMs = 59_000))

            assertEquals(listOf<SpeechEvent>(Gt7Ps5MyBestLap(59_000, "自己ベストラップ更新 59秒000")), spokenTexts)
        }

    @Test
    fun `保存済み順序に新しい項目がなくても末尾に補完され再生中の読み上げを優先する`() =
        runTest(testDispatcher) {
            val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine =
                mockPriorityAwareTts(
                    spokenTexts = spokenTexts,
                    initialKey = Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root,
                )
            stubReadoutDefaults(orderOverride = listOf(Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root))
            createViewModel(telemetryChannel = channel, ttsEngine = ttsEngine)

            channel.send(gt7Telemetry(bestLapTimeMs = 60_000))
            channel.send(gt7Telemetry(bestLapTimeMs = 59_000))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `設定読み込み前にテレメトリが届いても例外にならずデフォルト値で判定する`() =
        runTest(testDispatcher) {
            val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val ttsEngine = mockTts(spokenTexts)
            every { simulatorPreferencesRepository.selectedSimulator() } returns MutableStateFlow(Simulator.Gt7Ps5)
            // enabledStatesはまだ何も流れてこない（DataStoreの初回読み込み中を模す）状態にする。
            every {
                autoReadoutPreferencesRepository.observeAutoReadoutEnabledStates(Simulator.Gt7Ps5.id)
            } returns MutableSharedFlow()
            every {
                autoReadoutPreferencesRepository.observeAutoReadoutOrder(Simulator.Gt7Ps5.id)
            } returns MutableStateFlow(listOf(Gt7Ps5ReadoutItemKey.MyBestLap.Root))
            every { remainingFuelLapsPreferencesRepository.observeThresholdLaps() } returns MutableStateFlow(3)
            every { remainingFuelPreferencesRepository.observeThresholdPercent() } returns MutableStateFlow(0)
            every {
                tyreTemperaturePreferencesRepository.observeHighThresholdCelsius()
            } returns MutableStateFlow(Celsius(95))
            every { tyreTemperaturePreferencesRepository.observeEnabledStates() } returns MutableStateFlow(emptyMap())
            every { queuePreferencesRepository.observeQueueEnabledStates() } returns MutableStateFlow(emptyMap())
            val telemetryJsons = mutableListOf<String>()
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                0L,
                                Simulator.Gt7Ps5,
                                Gt7Ps5ReadoutItemKey.MyBestLap.Root,
                                "自己ベストラップ更新 59秒000",
                                NarrationOutcome.SPOKEN,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }
            createViewModel(telemetryChannel = channel, ttsEngine = ttsEngine)

            channel.send(gt7Telemetry(bestLapTimeMs = 60_000))
            channel.send(gt7Telemetry(bestLapTimeMs = 59_000))

            // Gt7Ps5.MyBestLap.RootのREADOUT_ENABLED_STATE_DEFAULTはtrueのため、未読み込みでも読み上げられる。
            assertEquals(listOf<SpeechEvent>(Gt7Ps5MyBestLap(59_000, "自己ベストラップ更新 59秒000")), spokenTexts)
            verify(exactly = 1) { simulatorPreferencesRepository.selectedSimulator() }
            verify(exactly = 1) {
                autoReadoutPreferencesRepository.observeAutoReadoutEnabledStates(Simulator.Gt7Ps5.id)
            }
            verify(exactly = 1) {
                autoReadoutPreferencesRepository.observeAutoReadoutOrder(Simulator.Gt7Ps5.id)
            }
            verify(exactly = 1) { remainingFuelLapsPreferencesRepository.observeThresholdLaps() }
            verify(exactly = 1) { remainingFuelPreferencesRepository.observeThresholdPercent() }
            verify(exactly = 1) { tyreTemperaturePreferencesRepository.observeHighThresholdCelsius() }
            verify(exactly = 1) { tyreTemperaturePreferencesRepository.observeEnabledStates() }
            verify(exactly = 1) { queuePreferencesRepository.observeQueueEnabledStates() }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        0L,
                        Simulator.Gt7Ps5,
                        Gt7Ps5ReadoutItemKey.MyBestLap.Root,
                        "自己ベストラップ更新 59秒000",
                        NarrationOutcome.SPOKEN,
                        NarrationSource.AUTO,
                        telemetryJsons.single(),
                    ),
                )
            }
            confirmVerified(
                simulatorPreferencesRepository,
                autoReadoutPreferencesRepository,
                remainingFuelLapsPreferencesRepository,
                remainingFuelPreferencesRepository,
                tyreTemperaturePreferencesRepository,
                queuePreferencesRepository,
                telemetryLogRepository,
            )
        }

    /**
     * simulator/enabledStates/autoReadoutOrder/fuelThresholdの標準スタブをまとめて設定する。
     * ViewModelがコンストラクタ内で即座にFlowを購読・combineするため、必ず [createViewModel] の前に呼ぶこと。
     */
    @Suppress("LongParameterList")
    private fun stubReadoutDefaults(
        simulator: Simulator = Simulator.Gt7Ps5,
        enabledOverrides: Map<ReadoutItemKey, Boolean> = emptyMap(),
        orderOverride: List<ReadoutItemKey> = listOf(Gt7Ps5ReadoutItemKey.MyBestLap.Root),
        fuelThreshold: Int = 3,
        remainingFuelThresholdPercent: Int = 0,
        tyreTemperatureHighThresholdCelsius: Int = 95,
        tyreTemperatureEnabledOverrides: Map<ReadoutItemKey, Boolean> = emptyMap(),
        queueEnabledOverrides: Map<ReadoutItemKey, Boolean> = emptyMap(),
    ) {
        every { simulatorPreferencesRepository.selectedSimulator() } returns MutableStateFlow(simulator)
        every {
            autoReadoutPreferencesRepository.observeAutoReadoutEnabledStates(Simulator.Gt7Ps5.id)
        } returns MutableStateFlow(enabledOverrides)
        every {
            autoReadoutPreferencesRepository.observeAutoReadoutOrder(Simulator.Gt7Ps5.id)
        } returns MutableStateFlow(orderOverride)
        every {
            remainingFuelLapsPreferencesRepository.observeThresholdLaps()
        } returns MutableStateFlow(fuelThreshold)
        every {
            remainingFuelPreferencesRepository.observeThresholdPercent()
        } returns MutableStateFlow(remainingFuelThresholdPercent)
        every {
            tyreTemperaturePreferencesRepository.observeHighThresholdCelsius()
        } returns MutableStateFlow(Celsius(tyreTemperatureHighThresholdCelsius))
        every {
            tyreTemperaturePreferencesRepository.observeEnabledStates()
        } returns MutableStateFlow(tyreTemperatureEnabledOverrides)
        every {
            queuePreferencesRepository.observeQueueEnabledStates()
        } returns MutableStateFlow(queueEnabledOverrides)
        val telemetryJsons = mutableListOf<String>()
        val myBestLapNarratedText = "自己ベストラップ更新 59秒000"
        coEvery {
            telemetryLogRepository.saveTelemetryLog(
                match {
                    it ==
                        NewTelemetryLog(
                            // 呼び出し元ごとに currentTimeMs が異なるため比較対象から外す
                            it.createdAt,
                            Simulator.Gt7Ps5,
                            Gt7Ps5ReadoutItemKey.MyBestLap.Root,
                            myBestLapNarratedText,
                            NarrationOutcome.SPOKEN,
                            NarrationSource.AUTO,
                            it.telemetryJson,
                        )
                },
            )
        } answers {
            telemetryJsons.add(firstArg<NewTelemetryLog>().telemetryJson)
        }
        coEvery {
            telemetryLogRepository.saveTelemetryLog(
                match {
                    it ==
                        NewTelemetryLog(
                            // 呼び出し元ごとに currentTimeMs が異なるため比較対象から外す
                            it.createdAt,
                            Simulator.Gt7Ps5,
                            Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root,
                            // fuelThreshold 引数で文言が変わるため比較対象から外す
                            it.narratedText,
                            NarrationOutcome.QUEUED,
                            NarrationSource.AUTO,
                            it.telemetryJson,
                        )
                },
            )
        } answers {
            telemetryJsons.add(firstArg<NewTelemetryLog>().telemetryJson)
        }
        coEvery {
            telemetryLogRepository.saveTelemetryLog(
                match {
                    it ==
                        NewTelemetryLog(
                            // 呼び出し元ごとに currentTimeMs が異なるため比較対象から外す
                            it.createdAt,
                            Simulator.Gt7Ps5,
                            Gt7Ps5ReadoutItemKey.RemainingFuel.Root,
                            "燃料は残り30%",
                            NarrationOutcome.QUEUED,
                            NarrationSource.AUTO,
                            it.telemetryJson,
                        )
                },
            )
        } answers {
            telemetryJsons.add(firstArg<NewTelemetryLog>().telemetryJson)
        }
        coEvery {
            telemetryLogRepository.saveTelemetryLog(
                match {
                    it ==
                        NewTelemetryLog(
                            // 呼び出し元ごとに currentTimeMs が異なるため比較対象から外す
                            it.createdAt,
                            Simulator.Gt7Ps5,
                            Gt7Ps5ReadoutItemKey.TyreTemperature.Root,
                            "タイヤ過熱 フロントレフト 95度",
                            NarrationOutcome.QUEUED,
                            NarrationSource.AUTO,
                            it.telemetryJson,
                        )
                },
            )
        } answers {
            telemetryJsons.add(firstArg<NewTelemetryLog>().telemetryJson)
        }
    }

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

    private fun mockPriorityAwareTts(
        spokenTexts: MutableList<SpeechEvent>,
        initialKey: ReadoutItemKey?,
    ): TextToSpeechEngine {
        val currentKey = initialKey
        every { priorityAwareTts.currentReadoutItemKey } answers { currentKey }
        every { priorityAwareTts.currentIsManual } returns false
        every {
            priorityAwareTts.speak(
                capture(spokenTexts),
                capture(mutableListOf<Boolean>()),
                capture(mutableListOf<Boolean>()),
            )
        } just Runs
        return priorityAwareTts
    }

    @Test
    fun `タイヤ過熱は最高温度と解決文言をイベントとログに渡す`() =
        runTest(testDispatcher) {
            val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
            val key = Gt7Ps5ReadoutItemKey.TyreTemperature.Root
            val jsons = mutableListOf<String>()
            val event = Gt7Ps5TyreOverheat(108, WheelIndex.REAR_LEFT, "温度108度")
            stubReadoutDefaults(orderOverride = listOf(key))
            every { ttsEngine.currentReadoutItemKey } returns null
            every { ttsEngine.speak(event, true) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                10L,
                                Simulator.Gt7Ps5,
                                key,
                                "温度108度",
                                NarrationOutcome.QUEUED,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                jsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }
            val resolvedEvents = mutableListOf<SpeechEvent>()
            createViewModel(channel, ttsEngine, currentTimeMs = { 10L }, readoutText = {
                resolvedEvents += it
                "温度108度"
            })
            channel.send(gt7Telemetry(bestLapTimeMs = 30_000))
            channel.send(
                gt7Telemetry(
                    tyreTemperature =
                        Gt7Ps5TyreTemperatureData(
                            CelsiusReading(0f),
                            CelsiusReading(95f),
                            CelsiusReading(107.5f),
                            CelsiusReading(98f),
                        ),
                ),
            )
            assertEquals(listOf<SpeechEvent>(Gt7Ps5TyreOverheat(108, WheelIndex.REAR_LEFT)), resolvedEvents)
            verify(exactly = 0) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) { ttsEngine.speak(event, true) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        10L,
                        Simulator.Gt7Ps5,
                        key,
                        "温度108度",
                        NarrationOutcome.QUEUED,
                        NarrationSource.AUTO,
                        jsons.single(),
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `タイヤ過熱の文言を取得できなければ発話せずSKIPPEDを記録する`() =
        runTest(testDispatcher) {
            val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
            val key = Gt7Ps5ReadoutItemKey.TyreTemperature.Root
            val jsons = mutableListOf<String>()
            val event = Gt7Ps5TyreOverheat(108, WheelIndex.REAR_LEFT, null)
            stubReadoutDefaults(orderOverride = listOf(key))

            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                10L,
                                Simulator.Gt7Ps5,
                                key,
                                "",
                                NarrationOutcome.SKIPPED,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                jsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }
            val resolvedEvents = mutableListOf<SpeechEvent>()
            createViewModel(channel, ttsEngine, currentTimeMs = { 10L }, readoutText = {
                resolvedEvents += it
                null
            })
            channel.send(gt7Telemetry(bestLapTimeMs = 30_000))
            channel.send(
                gt7Telemetry(
                    tyreTemperature =
                        Gt7Ps5TyreTemperatureData(
                            CelsiusReading(0f),
                            CelsiusReading(95f),
                            CelsiusReading(107.5f),
                            CelsiusReading(98f),
                        ),
                ),
            )
            assertEquals(listOf<SpeechEvent>(Gt7Ps5TyreOverheat(108, WheelIndex.REAR_LEFT)), resolvedEvents)
            verify(exactly = 0) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 0) { ttsEngine.speak(event, true) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        10L,
                        Simulator.Gt7Ps5,
                        key,
                        "",
                        NarrationOutcome.SKIPPED,
                        NarrationSource.AUTO,
                        jsons.single(),
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `自己ベストラップ更新は更新後のタイムと解決文言をイベントとログに渡す`() =
        runTest(testDispatcher) {
            val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
            val key = Gt7Ps5ReadoutItemKey.MyBestLap.Root
            val jsons = mutableListOf<String>()
            val event = Gt7Ps5MyBestLap(83_456, "更新1分23秒456")
            stubReadoutDefaults(
                orderOverride = listOf(key),
                queueEnabledOverrides = mapOf(key to true),
            )
            every { ttsEngine.currentReadoutItemKey } returns null
            every { ttsEngine.speak(event, true) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                10L,
                                Simulator.Gt7Ps5,
                                key,
                                "更新1分23秒456",
                                NarrationOutcome.QUEUED,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                jsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }
            val resolvedEvents = mutableListOf<SpeechEvent>()
            createViewModel(channel, ttsEngine, currentTimeMs = { 10L }, readoutText = {
                resolvedEvents += it
                "更新1分23秒456"
            })
            channel.send(gt7Telemetry(bestLapTimeMs = 90_000))
            channel.send(gt7Telemetry(bestLapTimeMs = 83_456))
            assertEquals(listOf<SpeechEvent>(Gt7Ps5MyBestLap(83_456)), resolvedEvents)
            verify(exactly = 0) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) { ttsEngine.speak(event, true) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        10L,
                        Simulator.Gt7Ps5,
                        key,
                        "更新1分23秒456",
                        NarrationOutcome.QUEUED,
                        NarrationSource.AUTO,
                        jsons.single(),
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `自己ベストラップ更新の文言を取得できなければ発話せずSKIPPEDを記録する`() =
        runTest(testDispatcher) {
            val channel = Channel<Gt7Ps5TelemetryData>(Channel.UNLIMITED)
            val key = Gt7Ps5ReadoutItemKey.MyBestLap.Root
            val jsons = mutableListOf<String>()
            val event = Gt7Ps5MyBestLap(83_456, null)
            stubReadoutDefaults(
                orderOverride = listOf(key),
                queueEnabledOverrides = mapOf(key to true),
            )

            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                10L,
                                Simulator.Gt7Ps5,
                                key,
                                "",
                                NarrationOutcome.SKIPPED,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                jsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }
            val resolvedEvents = mutableListOf<SpeechEvent>()
            createViewModel(channel, ttsEngine, currentTimeMs = { 10L }, readoutText = {
                resolvedEvents += it
                null
            })
            channel.send(gt7Telemetry(bestLapTimeMs = 90_000))
            channel.send(gt7Telemetry(bestLapTimeMs = 83_456))
            assertEquals(listOf<SpeechEvent>(Gt7Ps5MyBestLap(83_456)), resolvedEvents)
            verify(exactly = 0) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 0) { ttsEngine.speak(event, true) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        10L,
                        Simulator.Gt7Ps5,
                        key,
                        "",
                        NarrationOutcome.SKIPPED,
                        NarrationSource.AUTO,
                        jsons.single(),
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `デバッグ要求は未受信かつ項目無効でも読み上げ他シミュレーターと空白は読み上げない`() =
        runTest(testDispatcher) {
            val key = ReadoutItemKey.topLevelEntriesOf(Simulator.Gt7Ps5).first()
            val request = DebugReadoutRequest(Simulator.Gt7Ps5, key, "入力 {laps}")
            val spokenJson = slot<String>()
            val skippedJson = slot<String>()
            stubReadoutDefaults(enabledOverrides = mapOf(key to false))
            every { ttsEngine.currentReadoutItemKey } returns null
            every { ttsEngine.speak(DebugReadoutText(key, request.text), false) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                123L,
                                Simulator.Gt7Ps5,
                                key,
                                request.text,
                                NarrationOutcome.SPOKEN,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                spokenJson.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                123L,
                                Simulator.Gt7Ps5,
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
            val viewModel =
                createViewModel(
                    telemetryChannel = Channel(Channel.UNLIMITED),
                    ttsEngine = ttsEngine,
                    currentTimeMs = { 123L },
                )
            try {
                Simulator.entries.filter { it != Simulator.Gt7Ps5 }.forEach { simulator ->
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
                        NewTelemetryLog(
                            123L,
                            Simulator.Gt7Ps5,
                            key,
                            request.text,
                            NarrationOutcome.SPOKEN,
                            NarrationSource.AUTO,
                            spokenJson.captured,
                        ),
                    )
                }
                coVerify(exactly = 1) {
                    telemetryLogRepository.saveTelemetryLog(
                        NewTelemetryLog(
                            123L,
                            Simulator.Gt7Ps5,
                            key,
                            "",
                            NarrationOutcome.SKIPPED,
                            NarrationSource.AUTO,
                            skippedJson.captured,
                        ),
                    )
                }
                confirmVerified(debugRequestRepository, ttsEngine, telemetryLogRepository)
            } finally {
                viewModel.viewModelScope.cancel()
            }
        }
}

private fun gt7Telemetry(bestLapTimeMs: Int) =
    Gt7Ps5TelemetryData(
        lapCount = 0,
        bestLapTimeMs = bestLapTimeMs,
        gasLevel = Gt7Ps5FuelUnit(0f),
        gasCapacity = Gt7Ps5FuelUnit(100f),
    )

private fun gt7Telemetry(
    lapCount: Int,
    gasLevel: Float,
    gasCapacity: Float,
    bestLapTimeMs: Int = 30_000,
) = Gt7Ps5TelemetryData(
    lapCount = lapCount,
    bestLapTimeMs = bestLapTimeMs,
    gasLevel = Gt7Ps5FuelUnit(gasLevel),
    gasCapacity = Gt7Ps5FuelUnit(gasCapacity),
)

private fun gt7Telemetry(tyreTemperature: Gt7Ps5TyreTemperatureData) =
    Gt7Ps5TelemetryData(
        lapCount = 0,
        bestLapTimeMs = 30_000,
        gasLevel = Gt7Ps5FuelUnit(0f),
        gasCapacity = Gt7Ps5FuelUnit(100f),
        tyreTemperature = tyreTemperature,
    )

/** 他シミュレーターの読み上げキーを表す、このテスト専用のキー。 */
private data object OtherSimulatorReadoutItemKey : ReadoutItemKey.TopLevel {
    override val value = "other_simulator_flag"
    override val autoReadoutEnabledDefault = true
    override val startSoundEnabledDefault = true
    override val queueEnabledDefault: Boolean? = null
}
