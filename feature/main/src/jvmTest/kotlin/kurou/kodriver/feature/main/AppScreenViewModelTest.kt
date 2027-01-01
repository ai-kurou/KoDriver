package kurou.kodriver.feature.main

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.acewindows.model.AceWindowsStatusData
import kurou.kodriver.domain.acewindows.model.AceWindowsStatusType
import kurou.kodriver.domain.acewindows.repository.AceWindowsStatusRepository
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsStatusUseCase
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStatusData
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStatusType
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsStatusRepository
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsStatusUseCase
import kurou.kodriver.domain.captureError
import kurou.kodriver.domain.gt7ps5.model.Gt7Ps5FuelUnit
import kurou.kodriver.domain.gt7ps5.model.Gt7Ps5TelemetryData
import kurou.kodriver.domain.gt7ps5.repository.Gt7Ps5Repository
import kurou.kodriver.domain.gt7ps5.usecase.ObserveGt7Ps5UseCase
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsSessionState
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsStatusData
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsStatusRepository
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsStatusUseCase
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsEngineData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFuelData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFuelUnit
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsInputsData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTelemetryData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTimingData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVehicleData
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsRepository
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsUseCase
import kurou.kodriver.domain.model.AppUpdate
import kurou.kodriver.domain.model.HotkeyRegistrationState
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.repository.AppUpdateRepository
import kurou.kodriver.domain.repository.AutoSwitchSimulatorEnabledPreferencesRepository
import kurou.kodriver.domain.repository.DynamicColorEnabledRepository
import kurou.kodriver.domain.repository.HapticFeedbackEnabledRepository
import kurou.kodriver.domain.repository.KeepScreenOnEnabledRepository
import kurou.kodriver.domain.repository.SimulatorPreferencesRepository
import kurou.kodriver.domain.repository.SimulatorProcessRepository
import kurou.kodriver.domain.serverconnection.repository.AccessLocalNetworkPermissionRepository
import kurou.kodriver.domain.serverconnection.usecase.CheckAccessLocalNetworkPermissionGrantedUseCase
import kurou.kodriver.domain.speechrecognition.repository.WakeWordHotkeyRepository
import kurou.kodriver.domain.speechrecognition.usecase.ObserveWakeWordHotkeyRegistrationStateUseCase
import kurou.kodriver.domain.usecase.CheckAppUpdateAvailableUseCase
import kurou.kodriver.domain.usecase.ObserveAutoSwitchSimulatorEnabledUseCase
import kurou.kodriver.domain.usecase.ObserveDynamicColorEnabledUseCase
import kurou.kodriver.domain.usecase.ObserveEffectiveKeepScreenOnUseCase
import kurou.kodriver.domain.usecase.ObserveHapticFeedbackEnabledUseCase
import kurou.kodriver.domain.usecase.ObserveKeepScreenOnEnabledUseCase
import kurou.kodriver.domain.usecase.ObserveLaunchedSimulatorUseCase
import kurou.kodriver.domain.usecase.ObserveSelectedSimulatorUseCase
import kurou.kodriver.domain.usecase.ObserveTelemetryReceivingUseCase
import kurou.kodriver.domain.usecase.SaveSelectedSimulatorUseCase
import java.io.IOException
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
@Suppress("TooManyFunctions")
class AppScreenViewModelTest {
    private val testDispatcher = UnconfinedTestDispatcher()

    private val appUpdateRepository: AppUpdateRepository = mockk()

    private val keepScreenOnRepository: KeepScreenOnEnabledRepository = mockk()

    private val dynamicColorEnabledRepository: DynamicColorEnabledRepository = mockk()

    private val hapticFeedbackEnabledRepository: HapticFeedbackEnabledRepository = mockk()

    private val simulatorRepository: SimulatorPreferencesRepository = mockk()

    private val simulatorProcessRepository: SimulatorProcessRepository = mockk()

    private val autoSwitchSimulatorEnabledRepository: AutoSwitchSimulatorEnabledPreferencesRepository = mockk()

    private val lmuWindowsRepository: LmuWindowsRepository = mockk()

    private val gt7Ps5Repository: Gt7Ps5Repository = mockk()

    private val aceWindowsStatusRepository: AceWindowsStatusRepository = mockk()
    private val acrWindowsStatusRepository: AcrWindowsStatusRepository = mockk()
    private val iracingWindowsStatusRepository: IracingWindowsStatusRepository = mockk()

    private val accessLocalNetworkPermissionRepository: AccessLocalNetworkPermissionRepository = mockk()

    private val wakeWordHotkeyRepository: WakeWordHotkeyRepository = mockk()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Suppress("LongParameterList")
    private fun createViewModel(
        tagName: String? = null,
        version: String = "1.0.0",
        keepScreenOnEnabled: Boolean = false,
        isTelemetryReceiving: Boolean = false,
        dynamicColorEnabled: Boolean = false,
        hapticFeedbackEnabled: Boolean = true,
        selectedSimulator: Simulator = Simulator.LmuWindows,
        launchedSimulators: Flow<Simulator> = emptyFlow(),
        autoSwitchSimulatorEnabled: Flow<Boolean> = flowOf(true),
        accessLocalNetworkPermissionGranted: Boolean = true,
        wakeWordHotkeyState: HotkeyRegistrationState = HotkeyRegistrationState.Registered,
    ): AppScreenViewModel {
        every { wakeWordHotkeyRepository.registrationStateStream() } returns flowOf(wakeWordHotkeyState)
        coEvery { appUpdateRepository.getLatestRelease() } returns tagName?.let { AppUpdate(it) }
        every { keepScreenOnRepository.keepScreenOn() } returns flowOf(keepScreenOnEnabled)
        every { dynamicColorEnabledRepository.dynamicColorEnabled() } returns flowOf(dynamicColorEnabled)
        every { hapticFeedbackEnabledRepository.hapticFeedbackEnabled() } returns flowOf(hapticFeedbackEnabled)
        every { simulatorRepository.selectedSimulator() } returns MutableStateFlow(selectedSimulator)
        every { simulatorProcessRepository.observeLaunchedSimulators() } returns launchedSimulators
        every { autoSwitchSimulatorEnabledRepository.observeAutoSwitchSimulatorEnabled() } returns
            autoSwitchSimulatorEnabled
        every {
            accessLocalNetworkPermissionRepository.isGranted()
        } returns accessLocalNetworkPermissionGranted
        stubTelemetryStreams(selectedSimulator, isTelemetryReceiving)

        return AppScreenViewModel(
            checkAppUpdateAvailable = CheckAppUpdateAvailableUseCase(appUpdateRepository),
            currentVersion = version,
            settingsUseCases =
                AppScreenSettingsUseCases(
                    observeDynamicColorEnabled = ObserveDynamicColorEnabledUseCase(dynamicColorEnabledRepository),
                    observeHapticFeedbackEnabled = ObserveHapticFeedbackEnabledUseCase(hapticFeedbackEnabledRepository),
                    observeSelectedSimulator = ObserveSelectedSimulatorUseCase(simulatorRepository),
                    observeEffectiveKeepScreenOn =
                        ObserveEffectiveKeepScreenOnUseCase(
                            observeKeepScreenOnEnabled = ObserveKeepScreenOnEnabledUseCase(keepScreenOnRepository),
                            observeTelemetryReceiving =
                                ObserveTelemetryReceivingUseCase(
                                    observeSelectedSimulator = ObserveSelectedSimulatorUseCase(simulatorRepository),
                                    telemetryStream = { simulator ->
                                        selectTelemetryStream(
                                            simulator,
                                            ObserveLmuWindowsUseCase(lmuWindowsRepository),
                                            ObserveGt7Ps5UseCase(gt7Ps5Repository),
                                            ObserveAceWindowsStatusUseCase(aceWindowsStatusRepository),
                                            ObserveAcrWindowsStatusUseCase(acrWindowsStatusRepository),
                                            ObserveIracingWindowsStatusUseCase(iracingWindowsStatusRepository),
                                        )
                                    },
                                ),
                        ),
                    saveSelectedSimulator = SaveSelectedSimulatorUseCase(simulatorRepository),
                    observeLaunchedSimulator = ObserveLaunchedSimulatorUseCase(simulatorProcessRepository),
                    observeAutoSwitchSimulatorEnabled =
                        ObserveAutoSwitchSimulatorEnabledUseCase(autoSwitchSimulatorEnabledRepository),
                ),
            checkAccessLocalNetworkPermissionGranted =
                CheckAccessLocalNetworkPermissionGrantedUseCase(accessLocalNetworkPermissionRepository),
            manualReadoutHotkeyProblemFlow =
                ManualReadoutHotkeyProblemFlow(
                    simulators = emptyList(),
                    sets = { flowOf(emptyList()) },
                    registrationState = { _, _ -> flowOf(HotkeyRegistrationState.Registered) },
                ),
            observeWakeWordHotkeyRegistrationState =
                ObserveWakeWordHotkeyRegistrationStateUseCase(
                    wakeWordHotkeyRepository,
                ),
        )
    }

    private fun stubTelemetryStreams(
        selectedSimulator: Simulator,
        isTelemetryReceiving: Boolean,
    ) {
        when (selectedSimulator) {
            Simulator.LmuWindows -> {
                every { lmuWindowsRepository.telemetryStream() } returns
                    receivingFlow(isTelemetryReceiving, FAKE_LMU_WINDOWS_TELEMETRY_DATA)
            }

            Simulator.Gt7Ps5 -> {
                every { gt7Ps5Repository.telemetryStream() } returns
                    receivingFlow(isTelemetryReceiving, FAKE_GT7_PS5_TELEMETRY_DATA)
            }

            Simulator.AceWindows -> {
                every { aceWindowsStatusRepository.statusStream() } returns
                    receivingFlow(isTelemetryReceiving, FAKE_ACE_WINDOWS_STATUS_DATA)
            }

            Simulator.AcrWindows -> {
                every { acrWindowsStatusRepository.statusStream() } returns
                    receivingFlow(isTelemetryReceiving, AcrWindowsStatusData(AcrWindowsStatusType.LIVE))
            }

            Simulator.IracingWindows -> {
                every { iracingWindowsStatusRepository.statusStream() } returns
                    receivingFlow(isTelemetryReceiving, FAKE_IRACING_WINDOWS_STATUS_DATA)
            }
        }
    }

    private fun <T> receivingFlow(
        isReceiving: Boolean,
        data: T,
    ): Flow<T> = if (isReceiving) flowOf(data) else emptyFlow()

    @Test
    fun `checkUpdateを完了後に再度呼んでも更新確認は一度だけ実行される`() =
        runTest {
            val viewModel = createViewModel(tagName = "v9.9.9")
            coEvery { appUpdateRepository.getLatestRelease() } returns AppUpdate("v9.9.9")

            viewModel.checkUpdate()
            advanceUntilIdle()
            viewModel.checkUpdate()
            advanceUntilIdle()

            assertTrue(viewModel.uiState.first().hasAppUpdate)
            coVerify(exactly = 1) { appUpdateRepository.getLatestRelease() }
            confirmVerified(appUpdateRepository)
        }

    @Test
    fun `checkUpdateを実行中に再度呼んでも更新確認は一度だけ実行される`() =
        runTest {
            val viewModel = createViewModel()
            val release = CompletableDeferred<AppUpdate?>()
            coEvery { appUpdateRepository.getLatestRelease() } coAnswers { release.await() }

            viewModel.checkUpdate()
            viewModel.checkUpdate()
            release.complete(AppUpdate("v9.9.9"))
            advanceUntilIdle()

            assertTrue(viewModel.uiState.first().hasAppUpdate)
            coVerify(exactly = 1) { appUpdateRepository.getLatestRelease() }
            confirmVerified(appUpdateRepository)
        }

    @Test
    fun `現在が最新バージョンの場合hasAppUpdateがfalseになる`() =
        runTest {
            val viewModel = createViewModel(tagName = "v1.0.0")

            viewModel.checkUpdate()
            advanceUntilIdle()

            assertFalse(viewModel.uiState.first().hasAppUpdate)
            coVerify(exactly = 1) { appUpdateRepository.getLatestRelease() }
            confirmVerified(appUpdateRepository)
        }

    @Test
    fun `checkUpdateを呼ぶ前はhasAppUpdateがfalse`() =
        runTest {
            val viewModel = createViewModel(tagName = "v9.9.9")

            assertFalse(viewModel.uiState.first().hasAppUpdate)
            coVerify(exactly = 0) { appUpdateRepository.getLatestRelease() }
            confirmVerified(appUpdateRepository)
        }

    @Test
    fun `currentVersionが空文字の場合hasAppUpdateがfalseのまま`() =
        runTest {
            val viewModel = createViewModel(tagName = "v9.9.9", version = "")

            viewModel.checkUpdate()
            advanceUntilIdle()

            assertFalse(viewModel.uiState.first().hasAppUpdate)
            coVerify(exactly = 0) { appUpdateRepository.getLatestRelease() }
            confirmVerified(appUpdateRepository)
        }

    @Test
    fun `リリース情報が取得できない場合hasAppUpdateがfalseになり再試行しない`() =
        runTest {
            val viewModel = createViewModel(tagName = null)
            coEvery { appUpdateRepository.getLatestRelease() } returns null

            viewModel.checkUpdate()
            advanceUntilIdle()
            viewModel.checkUpdate()
            advanceUntilIdle()

            assertFalse(viewModel.uiState.first().hasAppUpdate)
            coVerify(exactly = 1) { appUpdateRepository.getLatestRelease() }
            confirmVerified(appUpdateRepository)
        }

    @Test
    fun `Dynamic Colorの設定がdynamicColorEnabledに反映される`() =
        runTest {
            listOf(true, false).forEach { enabled ->
                val viewModel = createViewModel(dynamicColorEnabled = enabled)

                assertEquals(enabled, viewModel.uiState.first().dynamicColorEnabled, "dynamicColorEnabled=$enabled")
            }
        }

    @Test
    fun `ハプティックフィードバックの設定がhapticFeedbackEnabledに反映される`() =
        runTest {
            listOf(true, false).forEach { enabled ->
                val viewModel = createViewModel(hapticFeedbackEnabled = enabled)

                assertEquals(enabled, viewModel.uiState.first().hapticFeedbackEnabled, "hapticFeedbackEnabled=$enabled")
            }
        }

    @Test
    fun `選択済みシミュレーターがuiStateに反映される`() =
        runTest {
            val viewModel = createViewModel(selectedSimulator = Simulator.LmuWindows)
            val uiState = viewModel.uiState.first()

            assertEquals(Simulator.LmuWindows, uiState.selectedSimulator)
            assertEquals("lmu_windows", uiState.selectedSimulatorId)
        }

    @Test
    fun `selectSimulatorを呼ぶとsaveSelectedSimulatorが実行される`() =
        runTest {
            val viewModel = createViewModel()
            coEvery { simulatorRepository.saveSelectedSimulator(Simulator.Gt7Ps5) } returns Unit

            viewModel.selectSimulator("gt7_ps5")
            advanceUntilIdle()

            coVerify(exactly = 1) { simulatorRepository.saveSelectedSimulator(Simulator.Gt7Ps5) }
            verify(exactly = 2) { simulatorRepository.selectedSimulator() }
            confirmVerified(simulatorRepository)
        }

    @Test
    fun `selectSimulatorに未対応のIDを渡した場合saveSelectedSimulatorは実行されない`() =
        runTest {
            val viewModel = createViewModel()

            viewModel.selectSimulator("unknown_simulator")
            advanceUntilIdle()

            coVerify(exactly = 0) { simulatorRepository.saveSelectedSimulator(Simulator.Gt7Ps5) }
            verify(exactly = 2) { simulatorRepository.selectedSimulator() }
            confirmVerified(simulatorRepository)
        }

    @Test
    fun `スリープさせない設定とテレメトリ受信状態の組み合わせでkeepScreenOnが決まる`() =
        runTest {
            listOf(
                Triple(true, true, true),
                Triple(true, false, false),
                Triple(false, true, false),
            ).forEach { (keepScreenOnEnabled, isTelemetryReceiving, expected) ->
                val viewModel =
                    createViewModel(
                        keepScreenOnEnabled = keepScreenOnEnabled,
                        isTelemetryReceiving = isTelemetryReceiving,
                        selectedSimulator = Simulator.Gt7Ps5,
                    )

                assertEquals(
                    expected,
                    viewModel.uiState.first().keepScreenOn,
                    "keepScreenOnEnabled=$keepScreenOnEnabled, isTelemetryReceiving=$isTelemetryReceiving",
                )
            }
        }

    @Test
    fun `初期状態の権限状態がaccessLocalNetworkPermissionGrantedに反映される`() =
        runTest {
            listOf(true, false).forEach { granted ->
                val viewModel = createViewModel(accessLocalNetworkPermissionGranted = granted)

                assertEquals(
                    granted,
                    viewModel.uiState.first().accessLocalNetworkPermissionGranted,
                    "accessLocalNetworkPermissionGranted=$granted",
                )
            }
        }

    @Test
    fun `ウェイクワードホットキーの登録状態がwakeWordHotkeyProblemに反映される`() =
        runTest {
            mapOf(
                HotkeyRegistrationState.Registered to false,
                HotkeyRegistrationState.Conflict to true,
            ).forEach { (state, expected) ->
                val viewModel = createViewModel(wakeWordHotkeyState = state)

                assertEquals(expected, viewModel.uiState.first().wakeWordHotkeyProblem, "state=$state")
            }
        }

    @Test
    fun `checkAccessLocalNetworkPermissionで権限状態を再取得できる`() =
        runTest {
            val viewModel = createViewModel(accessLocalNetworkPermissionGranted = false)
            every { accessLocalNetworkPermissionRepository.isGranted() } returns true

            viewModel.checkAccessLocalNetworkPermission()

            assertTrue(viewModel.uiState.first().accessLocalNetworkPermissionGranted)
        }

    @Test
    fun `更新確認が失敗しても記録して例外を伝播させない`() =
        runTest {
            val error = IOException("fail")
            val errorCapture = Class.forName("kurou.kodriver.domain.ErrorCaptureKt").kotlin
            mockkStatic(errorCapture)
            every { captureError(error) } returns Unit
            try {
                val viewModel = createViewModel(tagName = null)
                coEvery { appUpdateRepository.getLatestRelease() } throws error

                viewModel.checkUpdate()
                advanceUntilIdle()

                assertFalse(viewModel.uiState.first().hasAppUpdate)
                coVerify(exactly = 1) { appUpdateRepository.getLatestRelease() }
                verify(exactly = 1) { captureError(error) }
                confirmVerified(errorCapture, appUpdateRepository)
            } finally {
                unmockkStatic(errorCapture)
            }
        }

    @Test
    fun `selectSimulatorの保存が失敗しても記録して例外を伝播させない`() =
        runTest {
            val error = IOException("fail")
            val errorCapture = Class.forName("kurou.kodriver.domain.ErrorCaptureKt").kotlin
            mockkStatic(errorCapture)
            every { captureError(error) } returns Unit
            try {
                val viewModel = createViewModel()
                coEvery { simulatorRepository.saveSelectedSimulator(Simulator.Gt7Ps5) } throws error

                viewModel.selectSimulator("gt7_ps5")
                advanceUntilIdle()

                coVerify(exactly = 1) { simulatorRepository.saveSelectedSimulator(Simulator.Gt7Ps5) }
                verify(exactly = 2) { simulatorRepository.selectedSimulator() }
                verify(exactly = 1) { captureError(error) }
                confirmVerified(errorCapture, simulatorRepository)
            } finally {
                unmockkStatic(errorCapture)
            }
        }

    @Test
    fun `シミュレーターの起動を検出すると、そのシミュレーターへ自動で切り替わる`() =
        runTest {
            coEvery { simulatorRepository.saveSelectedSimulator(Simulator.AceWindows) } returns Unit
            coEvery { simulatorRepository.saveSelectedSimulator(Simulator.LmuWindows) } returns Unit
            val viewModel = createViewModel(launchedSimulators = flowOf(Simulator.AceWindows, Simulator.LmuWindows))
            val switched = mutableListOf<String>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.autoSwitchedSimulatorId.toList(switched)
            }
            advanceUntilIdle()

            // 選択中（LMU）と異なるACEへの切り替えだけを通知し、すでに選択中のLMUの起動は通知しない
            assertEquals(listOf("ace_windows"), switched)

            coVerify(exactly = 1) { simulatorRepository.saveSelectedSimulator(Simulator.AceWindows) }
            coVerify(exactly = 1) { simulatorRepository.saveSelectedSimulator(Simulator.LmuWindows) }
            verify(exactly = 4) { simulatorRepository.selectedSimulator() }
            verify(exactly = 1) { simulatorProcessRepository.observeLaunchedSimulators() }
            confirmVerified(simulatorProcessRepository, simulatorRepository)
        }

    @Test
    fun `自動切り替えの保存が失敗しても記録し、以降の起動検出を処理し続ける`() =
        runTest {
            val error = IOException("fail")
            val errorCapture = Class.forName("kurou.kodriver.domain.ErrorCaptureKt").kotlin
            mockkStatic(errorCapture)
            every { captureError(error) } returns Unit
            try {
                coEvery { simulatorRepository.saveSelectedSimulator(Simulator.AceWindows) } throws error
                coEvery { simulatorRepository.saveSelectedSimulator(Simulator.LmuWindows) } returns Unit
                val viewModel = createViewModel(launchedSimulators = flowOf(Simulator.AceWindows, Simulator.LmuWindows))
                val switched = mutableListOf<String>()
                backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                    viewModel.autoSwitchedSimulatorId.toList(switched)
                }
                advanceUntilIdle()

                // 保存に失敗したACEは通知しない
                assertEquals(emptyList(), switched)

                coVerify(exactly = 1) { simulatorRepository.saveSelectedSimulator(Simulator.AceWindows) }
                coVerify(exactly = 1) { simulatorRepository.saveSelectedSimulator(Simulator.LmuWindows) }
                verify(exactly = 4) { simulatorRepository.selectedSimulator() }
                verify(exactly = 1) { captureError(error) }
                confirmVerified(errorCapture, simulatorRepository)
            } finally {
                unmockkStatic(errorCapture)
            }
        }

    @Test
    fun `自動切り替えが有効な間だけ起動検知を購読する`() =
        runTest {
            coEvery { simulatorRepository.saveSelectedSimulator(Simulator.AceWindows) } returns Unit
            val enabled = MutableStateFlow(false)
            val launched = MutableSharedFlow<Simulator>()
            createViewModel(launchedSimulators = launched, autoSwitchSimulatorEnabled = enabled)
            advanceUntilIdle()
            assertEquals(0, launched.subscriptionCount.value)

            enabled.update { true }
            advanceUntilIdle()
            assertEquals(1, launched.subscriptionCount.value)
            launched.emit(Simulator.AceWindows)
            advanceUntilIdle()

            enabled.update { false }
            advanceUntilIdle()
            assertEquals(0, launched.subscriptionCount.value)

            coVerify(exactly = 1) { simulatorRepository.saveSelectedSimulator(Simulator.AceWindows) }
            verify(exactly = 3) { simulatorRepository.selectedSimulator() }
            verify(exactly = 1) { simulatorProcessRepository.observeLaunchedSimulators() }
            verify(exactly = 2) { autoSwitchSimulatorEnabledRepository.observeAutoSwitchSimulatorEnabled() }
            confirmVerified(simulatorRepository, simulatorProcessRepository, autoSwitchSimulatorEnabledRepository)
        }

    @Test
    fun `保存を待つ間に届いた起動は、自動切り替えをOFFにした後は切り替えない`() =
        runTest {
            val saved = CompletableDeferred<Unit>()
            coEvery { simulatorRepository.saveSelectedSimulator(Simulator.AceWindows) } coAnswers { saved.await() }
            val enabled = MutableStateFlow(true)
            val launched = MutableSharedFlow<Simulator>()
            createViewModel(launchedSimulators = launched, autoSwitchSimulatorEnabled = enabled)
            advanceUntilIdle()
            launched.emit(Simulator.AceWindows)
            launched.emit(Simulator.AcrWindows)

            enabled.update { false }
            advanceUntilIdle()
            saved.complete(Unit)
            advanceUntilIdle()

            coVerify(exactly = 1) { simulatorRepository.saveSelectedSimulator(Simulator.AceWindows) }
            verify(exactly = 3) { simulatorRepository.selectedSimulator() }
            confirmVerified(simulatorRepository)
        }

    private companion object {
        val FAKE_LMU_WINDOWS_TELEMETRY_DATA =
            LmuWindowsTelemetryData(
                timestampMs = 0L,
                engine = LmuWindowsEngineData(rpm = 0.0, maxRpm = 0.0, gear = 0),
                inputs = LmuWindowsInputsData(throttle = 0.0, brake = 0.0, clutch = 0.0, steering = 0.0),
                tyres = LmuWindowsTyreData(wheels = emptyMap()),
                fuel =
                    LmuWindowsFuelData(
                        currentLiters = LmuWindowsFuelUnit(0.0),
                        capacityLiters = LmuWindowsFuelUnit(0.0),
                    ),
                timing =
                    LmuWindowsTimingData(
                        currentLapTimeMs = 0L,
                        lastLapTimeMs = 0L,
                        bestLapTimeMs = 0L,
                        sector1Ms = 0L,
                        sector1And2Ms = 0L,
                        currentLap = 0,
                        maxLaps = 0,
                    ),
                vehicle =
                    LmuWindowsVehicleData(
                        localVelocityX = 0.0,
                        localVelocityY = 0.0,
                        localVelocityZ = 0.0,
                        positionX = 0.0,
                        positionY = 0.0,
                        positionZ = 0.0,
                    ),
            )
        val FAKE_GT7_PS5_TELEMETRY_DATA =
            Gt7Ps5TelemetryData(
                lapCount = 0,
                bestLapTimeMs = -1,
                gasLevel = Gt7Ps5FuelUnit(0f),
                gasCapacity = Gt7Ps5FuelUnit(100f),
            )
        val FAKE_ACE_WINDOWS_STATUS_DATA = AceWindowsStatusData(status = AceWindowsStatusType.LIVE)
        val FAKE_IRACING_WINDOWS_STATUS_DATA =
            IracingWindowsStatusData(
                isConnected = true,
                tickCount = 1,
                sessionState = IracingWindowsSessionState.RACING,
                isOnTrack = true,
                isInGarage = false,
                onPitRoad = false,
                sessionFlags = 0,
            )
    }
}
