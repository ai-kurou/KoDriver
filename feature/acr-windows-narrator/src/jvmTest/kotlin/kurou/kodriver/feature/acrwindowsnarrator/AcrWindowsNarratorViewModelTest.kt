package kurou.kodriver.feature.acrwindowsnarrator

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsBrakeTemperaturePreferencesRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsVehicleRepository
import kurou.kodriver.domain.acrwindows.usecase.DetermineAcrWindowsBrakeReadoutUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsBrakeTemperatureEnabledStatesUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsBrakeTemperatureHighThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsVehicleUseCase
import kurou.kodriver.domain.autoreadout.repository.AutoReadoutPreferencesRepository
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutOrderUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveResolvedAutoReadoutOrderUseCase
import kurou.kodriver.domain.autoreadout.usecase.ResolveAutoReadoutOrderUseCase
import kurou.kodriver.domain.engine.AcrWindowsBrakeOverheat
import kurou.kodriver.domain.engine.TextToSpeechEngine
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.Celsius
import kurou.kodriver.domain.model.CelsiusReading
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.model.registerAcrWindowsReadoutItemKeys
import kurou.kodriver.domain.repository.QueuePreferencesRepository
import kurou.kodriver.domain.repository.SimulatorPreferencesRepository
import kurou.kodriver.domain.telemetrylog.model.NarrationOutcome
import kurou.kodriver.domain.telemetrylog.model.NarrationSource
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
    private val simulatorRepository: SimulatorPreferencesRepository = mockk()
    private val autoReadoutRepository: AutoReadoutPreferencesRepository = mockk()
    private val queueRepository: QueuePreferencesRepository = mockk()
    private val vehicleRepository: AcrWindowsVehicleRepository = mockk()
    private val brakeRepository: AcrWindowsBrakeTemperaturePreferencesRepository = mockk()
    private val ttsEngine: TextToSpeechEngine = mockk()
    private val telemetryLogRepository: TelemetryLogRepository = mockk()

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
    fun `ACR選択中の過熱を読み上げてログに保存し本文を解決できなければスキップする`() =
        runTest {
            val root = AcrWindowsReadoutItemKey.BrakeTemperature.Root
            val event = AcrWindowsBrakeOverheat(600, resolvedText = "過熱")
            val acrId = Simulator.AcrWindows.id
            val lmuId = Simulator.LmuWindows.id
            val queuedJsons = mutableListOf<String>()
            val skippedJsons = mutableListOf<String>()
            stubPreferences()
            every { ttsEngine.speak(event, true, false, true) } returns Unit
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    createdAt = 1000L,
                    simulator = Simulator.AcrWindows,
                    readoutItemKey = root,
                    narratedText = "過熱",
                    narrationOutcome = NarrationOutcome.QUEUED,
                    narrationSource = NarrationSource.AUTO,
                    telemetryJson = capture(queuedJsons),
                )
            } returns Unit
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    createdAt = 1000L,
                    simulator = Simulator.AcrWindows,
                    readoutItemKey = root,
                    narratedText = "",
                    narrationOutcome = NarrationOutcome.SKIPPED,
                    narrationSource = NarrationSource.AUTO,
                    telemetryJson = capture(skippedJsons),
                )
            } returns Unit
            createViewModel()

            // ACR 以外を選択中は車両データを購読しない。
            assertEquals(0, vehicles.subscriptionCount.value)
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
            verify(exactly = 1) { brakeRepository.observeHighThresholdCelsius() }
            verify(exactly = 1) { brakeRepository.observeEnabledStates() }
            verify(exactly = 1) { ttsEngine.speak(event, true, false, true) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    createdAt = 1000L,
                    simulator = Simulator.AcrWindows,
                    readoutItemKey = root,
                    narratedText = "過熱",
                    narrationOutcome = NarrationOutcome.QUEUED,
                    narrationSource = NarrationSource.AUTO,
                    telemetryJson = queuedJsons.single(),
                )
            }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    createdAt = 1000L,
                    simulator = Simulator.AcrWindows,
                    readoutItemKey = root,
                    narratedText = "",
                    narrationOutcome = NarrationOutcome.SKIPPED,
                    narrationSource = NarrationSource.AUTO,
                    telemetryJson = skippedJsons.single(),
                )
            }
            confirmVerified(
                simulatorRepository,
                autoReadoutRepository,
                queueRepository,
                vehicleRepository,
                brakeRepository,
                ttsEngine,
                telemetryLogRepository,
            )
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
        every { brakeRepository.observeHighThresholdCelsius() } returns flowOf(Celsius(600))
        every { brakeRepository.observeEnabledStates() } returns flowOf(emptyMap())
    }

    /** 本文の解決は1回目だけ成功する。 */
    private fun createViewModel() {
        var resolveCount = 0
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
            brakeTemperatureUseCases =
                BrakeTemperatureUseCases(
                    ObserveAcrWindowsVehicleUseCase(vehicleRepository),
                    ObserveAcrWindowsBrakeTemperatureHighThresholdUseCase(brakeRepository),
                    ObserveAcrWindowsBrakeTemperatureEnabledStatesUseCase(brakeRepository),
                    DetermineAcrWindowsBrakeReadoutUseCase(),
                ),
            eventProcessor =
                AcrWindowsNarratorEventProcessor(ttsEngine, SaveTelemetryLogUseCase(telemetryLogRepository)) {
                    if (resolveCount++ == 0) "過熱" else error("文言を取得できない")
                },
            currentTimeMs = { 1000L },
        )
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
