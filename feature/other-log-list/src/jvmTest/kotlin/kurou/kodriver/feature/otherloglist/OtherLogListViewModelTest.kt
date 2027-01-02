package kurou.kodriver.feature.otherloglist

import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.repository.SimulatorPreferencesRepository
import kurou.kodriver.domain.telemetrylog.model.NarrationOutcome
import kurou.kodriver.domain.telemetrylog.model.NarrationSource
import kurou.kodriver.domain.telemetrylog.model.TelemetryLogSummary
import kurou.kodriver.domain.telemetrylog.repository.TelemetryLogRepository
import kurou.kodriver.domain.telemetrylog.usecase.DeleteTelemetryLogUseCase
import kurou.kodriver.domain.telemetrylog.usecase.ObserveTelemetryLogsUseCase
import kurou.kodriver.domain.usecase.ObserveSelectedSimulatorUseCase
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class OtherLogListViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    private val repository: TelemetryLogRepository = mockk()
    private val simulatorRepository: SimulatorPreferencesRepository = mockk()
    private val selectedSimulator = MutableStateFlow<Simulator>(Simulator.LmuWindows)

    private val logsFlow = MutableStateFlow(emptyList<TelemetryLogSummary>())

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() =
        OtherLogListViewModel(
            observeSelectedSimulatorTelemetryLogs =
                ObserveSelectedSimulatorTelemetryLogsUseCase(
                    ObserveTelemetryLogsUseCase(repository),
                    ObserveSelectedSimulatorUseCase(simulatorRepository),
                ),
            observeSelectedSimulator = ObserveSelectedSimulatorUseCase(simulatorRepository),
            deleteTelemetryLog = DeleteTelemetryLogUseCase(repository),
        )

    @Test
    fun `ログの更新を観測する`() =
        runTest(dispatcher) {
            every { repository.observeTelemetryLogs(Simulator.LmuWindows) } returns logsFlow
            every { simulatorRepository.selectedSimulator() } returns selectedSimulator
            val viewModel = createViewModel()

            logsFlow.update { listOf(telemetryLog(id = 1, createdAt = 100)) }
            assertEquals(
                listOf(1L),
                viewModel.uiState
                    .first { it.logs.isNotEmpty() }
                    .logs
                    .map { it.id },
            )

            logsFlow.update {
                listOf(
                    telemetryLog(id = 2, createdAt = 300),
                    telemetryLog(id = 1, createdAt = 100),
                )
            }
            assertEquals(
                listOf(2L, 1L),
                viewModel.uiState
                    .first { it.logs.firstOrNull()?.id == 2L }
                    .logs
                    .map { it.id },
            )
            verify(exactly = 1) { repository.observeTelemetryLogs(Simulator.LmuWindows) }
            confirmVerified(repository)
        }

    @Test
    fun `選択中のace_windowsとそのログを観測する`() =
        runTest(dispatcher) {
            every { repository.observeTelemetryLogs(Simulator.AceWindows) } returns logsFlow
            every { simulatorRepository.selectedSimulator() } returns selectedSimulator
            selectedSimulator.update { Simulator.AceWindows }
            val viewModel = createViewModel()

            logsFlow.update {
                listOf(telemetryLog(id = 1, createdAt = 100, simulator = Simulator.AceWindows))
            }

            assertEquals(
                listOf(Simulator.AceWindows),
                viewModel.uiState
                    .first { it.logs.isNotEmpty() }
                    .logs
                    .map { it.simulator },
            )
            assertEquals(Simulator.AceWindows, viewModel.uiState.first().selectedSimulator)
            verify(exactly = 1) { repository.observeTelemetryLogs(Simulator.AceWindows) }
            confirmVerified(repository)
        }

    @Test
    fun `selectLogで未選択のログIDを選択する`() =
        runTest(dispatcher) {
            every { repository.observeTelemetryLogs(Simulator.LmuWindows) } returns logsFlow
            every { simulatorRepository.selectedSimulator() } returns selectedSimulator
            val viewModel = createViewModel()

            logsFlow.update { listOf(telemetryLog(id = 1, createdAt = 100)) }
            viewModel.selectLog(1)

            assertEquals(1L, viewModel.uiState.first { it.selectedLogId == 1L }.selectedLogId)
            verify(exactly = 1) { repository.observeTelemetryLogs(Simulator.LmuWindows) }
            confirmVerified(repository)
        }

    @Test
    fun `selectLogで選択済みのログIDを再選択すると選択状態を解除する`() =
        runTest(dispatcher) {
            every { repository.observeTelemetryLogs(Simulator.LmuWindows) } returns logsFlow
            every { simulatorRepository.selectedSimulator() } returns selectedSimulator
            val viewModel = createViewModel()

            logsFlow.update { listOf(telemetryLog(id = 1, createdAt = 100)) }
            viewModel.selectLog(1)
            viewModel.uiState.first { it.selectedLogId == 1L }
            viewModel.selectLog(1)

            assertNull(viewModel.uiState.first { it.selectedLogId == null }.selectedLogId)
            verify(exactly = 1) { repository.observeTelemetryLogs(Simulator.LmuWindows) }
            confirmVerified(repository)
        }

    @Test
    fun `clearSelectedLogで選択状態を解除する`() =
        runTest(dispatcher) {
            every { repository.observeTelemetryLogs(Simulator.LmuWindows) } returns logsFlow
            every { simulatorRepository.selectedSimulator() } returns selectedSimulator
            val viewModel = createViewModel()

            logsFlow.update { listOf(telemetryLog(id = 1, createdAt = 100)) }
            viewModel.selectLog(1)
            viewModel.uiState.first { it.selectedLogId == 1L }
            viewModel.clearSelectedLog()

            assertNull(viewModel.uiState.first { it.selectedLogId == null }.selectedLogId)
            verify(exactly = 1) { repository.observeTelemetryLogs(Simulator.LmuWindows) }
            confirmVerified(repository)
        }

    @Test
    fun `選択中のログが一覧から消えた場合は選択状態を解除する`() =
        runTest(dispatcher) {
            every { repository.observeTelemetryLogs(Simulator.LmuWindows) } returns logsFlow
            every { simulatorRepository.selectedSimulator() } returns selectedSimulator
            val viewModel = createViewModel()

            logsFlow.update { listOf(telemetryLog(id = 1, createdAt = 100)) }
            viewModel.selectLog(1)
            viewModel.uiState.first { it.selectedLogId == 1L }
            logsFlow.update { emptyList() }

            assertNull(viewModel.uiState.first { it.logs.isEmpty() }.selectedLogId)
            verify(exactly = 1) { repository.observeTelemetryLogs(Simulator.LmuWindows) }
            confirmVerified(repository)
        }

    @Test
    fun `シミュレーターを切り替えると一覧と選択中シミュレーターが更新されログ選択を解除する`() =
        runTest(dispatcher) {
            every { repository.observeTelemetryLogs(Simulator.LmuWindows) } returns logsFlow
            every { simulatorRepository.selectedSimulator() } returns selectedSimulator
            every { repository.observeTelemetryLogs(Simulator.AceWindows) } returns
                MutableStateFlow(listOf(telemetryLog(id = 2, createdAt = 300, simulator = Simulator.AceWindows)))
            logsFlow.update { listOf(telemetryLog(id = 1, createdAt = 100)) }
            val viewModel = createViewModel()
            viewModel.selectLog(1)
            val initial = viewModel.uiState.first { it.selectedLogId == 1L }
            assertEquals(Simulator.LmuWindows, initial.selectedSimulator)
            assertEquals(listOf(1L), initial.logs.map { it.id })

            selectedSimulator.update { Simulator.AceWindows }

            val state =
                viewModel.uiState.first {
                    it.selectedSimulator == Simulator.AceWindows && it.logs.firstOrNull()?.id == 2L
                }
            assertEquals(listOf(2L), state.logs.map { it.id })
            assertNull(state.selectedLogId)

            selectedSimulator.update { Simulator.LmuWindows }
            runCurrent()

            val restored =
                viewModel.uiState.first {
                    it.selectedSimulator == Simulator.LmuWindows && it.logs.firstOrNull()?.id == 1L
                }
            assertNull(restored.selectedLogId)
            verify(exactly = 2) { repository.observeTelemetryLogs(Simulator.LmuWindows) }
            verify(exactly = 1) { repository.observeTelemetryLogs(Simulator.AceWindows) }
            verify(exactly = 2) { simulatorRepository.selectedSimulator() }
            confirmVerified(repository, simulatorRepository)
        }

    @Test
    fun `初回購読と同じシミュレーターでの再購読ではログ選択を維持する`() =
        runTest(dispatcher) {
            every { repository.observeTelemetryLogs(Simulator.LmuWindows) } returns logsFlow
            every { simulatorRepository.selectedSimulator() } returns selectedSimulator
            logsFlow.update { listOf(telemetryLog(id = 1, createdAt = 100)) }
            val viewModel = createViewModel()
            viewModel.selectLog(1)

            assertEquals(1L, viewModel.uiState.first { it.logs.isNotEmpty() }.selectedLogId)
            advanceTimeBy(5_001)
            runCurrent()

            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
            runCurrent()

            assertEquals(1L, viewModel.uiState.first().selectedLogId)
            verify(exactly = 2) { repository.observeTelemetryLogs(Simulator.LmuWindows) }
            verify(exactly = 2) { simulatorRepository.selectedSimulator() }
            confirmVerified(repository, simulatorRepository)
        }
}

private fun telemetryLog(
    id: Long,
    createdAt: Long,
    simulator: Simulator = Simulator.LmuWindows,
) = TelemetryLogSummary(
    id = id,
    createdAt = createdAt,
    simulator = simulator,
    readoutItemKey =
        if (simulator == Simulator.AceWindows) {
            AceWindowsReadoutItemKey.Flag.Root
        } else {
            LmuWindowsReadoutItemKey.Flag.Root
        },
    narratedText = "イエローフラッグ",
    narrationOutcome = NarrationOutcome.INTERRUPTED,
    narrationSource = NarrationSource.AUTO,
)
