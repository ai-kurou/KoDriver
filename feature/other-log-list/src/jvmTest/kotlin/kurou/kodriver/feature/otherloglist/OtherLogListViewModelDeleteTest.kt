package kurou.kodriver.feature.otherloglist

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.captureError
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
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

/**
 * [OtherLogListViewModel] の削除フロー（onDeleteClick/onDeleteConfirm/onDeleteDismiss/consumeDeleteResult）のテスト。
 * 一覧の更新・選択のテストは [OtherLogListViewModelTest] で扱う。
 */
@OptIn(ExperimentalCoroutinesApi::class)
class OtherLogListViewModelDeleteTest {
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
    fun `onDeleteClickで削除対象のログIDを保持する`() =
        runTest(dispatcher) {
            every { repository.observeTelemetryLogs(Simulator.LmuWindows) } returns logsFlow
            every { simulatorRepository.selectedSimulator() } returns selectedSimulator
            val viewModel = createViewModel()

            viewModel.onDeleteClick(1L)

            assertEquals(1L, viewModel.uiState.first { it.pendingDeleteLogId == 1L }.pendingDeleteLogId)
            verify(exactly = 1) { repository.observeTelemetryLogs(Simulator.LmuWindows) }
            confirmVerified(repository)
        }

    @Test
    fun `onDeleteDismissで削除対象のログIDを解除する`() =
        runTest(dispatcher) {
            every { repository.observeTelemetryLogs(Simulator.LmuWindows) } returns logsFlow
            every { simulatorRepository.selectedSimulator() } returns selectedSimulator
            val viewModel = createViewModel()

            viewModel.onDeleteClick(1L)
            viewModel.uiState.first { it.pendingDeleteLogId == 1L }
            viewModel.onDeleteDismiss()

            assertNull(viewModel.uiState.first { it.pendingDeleteLogId == null }.pendingDeleteLogId)
            verify(exactly = 1) { repository.observeTelemetryLogs(Simulator.LmuWindows) }
            confirmVerified(repository)
        }

    @Test
    fun `onDeleteConfirmで削除対象のログIDを解除してdeleteTelemetryLogを実行する`() =
        runTest(dispatcher) {
            every { repository.observeTelemetryLogs(Simulator.LmuWindows) } returns logsFlow
            every { simulatorRepository.selectedSimulator() } returns selectedSimulator
            coEvery { repository.deleteTelemetryLog(1L) } answers { logsFlow.update { emptyList() } }
            val viewModel = createViewModel()

            logsFlow.update { listOf(telemetryLog(id = 1, createdAt = 100)) }
            viewModel.uiState.first { it.logs.isNotEmpty() }
            viewModel.onDeleteClick(1L)
            viewModel.uiState.first { it.pendingDeleteLogId == 1L }

            viewModel.onDeleteConfirm()

            val state =
                viewModel.uiState.first {
                    it.deleteStatus == TelemetryLogDeleteStatus.Succeeded ||
                        it.deleteStatus == TelemetryLogDeleteStatus.Failed
                }
            assertNull(state.pendingDeleteLogId)
            assertEquals(TelemetryLogDeleteStatus.Succeeded, state.deleteStatus)
            verify(exactly = 1) { repository.observeTelemetryLogs(Simulator.LmuWindows) }
            coVerify(exactly = 1) { repository.deleteTelemetryLog(1L) }
            confirmVerified(repository)
        }

    @Test
    fun `ace_windowsのログもonDeleteConfirmで削除できる`() =
        runTest(dispatcher) {
            every { repository.observeTelemetryLogs(Simulator.AceWindows) } returns logsFlow
            every { simulatorRepository.selectedSimulator() } returns selectedSimulator
            coEvery { repository.deleteTelemetryLog(1L) } answers { logsFlow.update { emptyList() } }
            selectedSimulator.update { Simulator.AceWindows }
            val viewModel = createViewModel()

            logsFlow.update {
                listOf(telemetryLog(id = 1, createdAt = 100, simulator = Simulator.AceWindows))
            }
            viewModel.uiState.first { it.logs.isNotEmpty() }
            viewModel.onDeleteClick(1L)
            viewModel.uiState.first { it.pendingDeleteLogId == 1L }

            viewModel.onDeleteConfirm()

            val state =
                viewModel.uiState.first {
                    it.deleteStatus == TelemetryLogDeleteStatus.Succeeded ||
                        it.deleteStatus == TelemetryLogDeleteStatus.Failed
                }
            assertNull(state.pendingDeleteLogId)
            assertEquals(TelemetryLogDeleteStatus.Succeeded, state.deleteStatus)
            verify(exactly = 1) { repository.observeTelemetryLogs(Simulator.AceWindows) }
            coVerify(exactly = 1) { repository.deleteTelemetryLog(1L) }
            confirmVerified(repository)
        }

    @Test
    fun `deleteTelemetryLogが失敗するとdeleteStatusがfalseになりcaptureErrorへ記録される`() =
        runTest(dispatcher) {
            val errorCapture = Class.forName("kurou.kodriver.domain.ErrorCaptureKt").kotlin
            val error = IllegalStateException("削除に失敗しました")
            mockkStatic(errorCapture)
            every { captureError(error) } returns Unit
            try {
                every { repository.observeTelemetryLogs(Simulator.LmuWindows) } returns logsFlow
                every { simulatorRepository.selectedSimulator() } returns selectedSimulator
                coEvery { repository.deleteTelemetryLog(1L) } throws error
                val viewModel = createViewModel()

                viewModel.onDeleteClick(1L)
                viewModel.uiState.first { it.pendingDeleteLogId == 1L }
                viewModel.onDeleteConfirm()

                val state =
                    viewModel.uiState.first {
                        it.deleteStatus == TelemetryLogDeleteStatus.Succeeded ||
                            it.deleteStatus == TelemetryLogDeleteStatus.Failed
                    }
                assertEquals(TelemetryLogDeleteStatus.Failed, state.deleteStatus)
                assertNotEquals(TelemetryLogDeleteStatus.Deleting, state.deleteStatus)
                verify(exactly = 1) { captureError(error) }
                confirmVerified(errorCapture)
            } finally {
                unmockkStatic(errorCapture)
            }
            verify(exactly = 1) { repository.observeTelemetryLogs(Simulator.LmuWindows) }
            coVerify(exactly = 1) { repository.deleteTelemetryLog(1L) }
            confirmVerified(repository)
        }

    @Test
    fun `deleteTelemetryLogがCancellationExceptionを投げるとキャンセルを再スローしcaptureErrorへ記録しない`() =
        runTest(dispatcher) {
            val errorCapture = Class.forName("kurou.kodriver.domain.ErrorCaptureKt").kotlin
            val cancellation = CancellationException("キャンセル")
            mockkStatic(errorCapture)
            try {
                every { repository.observeTelemetryLogs(Simulator.LmuWindows) } returns logsFlow
                every { simulatorRepository.selectedSimulator() } returns selectedSimulator
                coEvery { repository.deleteTelemetryLog(1L) } throws cancellation
                val viewModel = createViewModel()

                viewModel.onDeleteClick(1L)
                viewModel.uiState.first { it.pendingDeleteLogId == 1L }
                viewModel.onDeleteConfirm()
                advanceUntilIdle()

                val state = viewModel.uiState.first()
                assertEquals(TelemetryLogDeleteStatus.Deleting, state.deleteStatus)
                verify(exactly = 0) { captureError(cancellation) }
                confirmVerified(errorCapture)
            } finally {
                unmockkStatic(errorCapture)
            }
            verify(exactly = 1) { repository.observeTelemetryLogs(Simulator.LmuWindows) }
            coVerify(exactly = 1) { repository.deleteTelemetryLog(1L) }
            confirmVerified(repository)
        }

    @Test
    fun `pendingDeleteLogIdがnullの状態でonDeleteConfirmを呼んでもdeleteTelemetryLogは実行されない`() =
        runTest(dispatcher) {
            every { repository.observeTelemetryLogs(Simulator.LmuWindows) } returns logsFlow
            every { simulatorRepository.selectedSimulator() } returns selectedSimulator
            val viewModel = createViewModel()

            viewModel.onDeleteConfirm()

            assertNull(viewModel.uiState.first { it.selectedSimulator != null }.pendingDeleteLogId)
            verify(exactly = 1) { repository.observeTelemetryLogs(Simulator.LmuWindows) }
            confirmVerified(repository)
        }

    @Test
    fun `consumeDeleteResultでdeleteStatusをnullに戻す`() =
        runTest(dispatcher) {
            every { repository.observeTelemetryLogs(Simulator.LmuWindows) } returns logsFlow
            every { simulatorRepository.selectedSimulator() } returns selectedSimulator
            coEvery { repository.deleteTelemetryLog(1L) } answers { logsFlow.update { emptyList() } }
            val viewModel = createViewModel()

            viewModel.onDeleteClick(1L)
            viewModel.onDeleteConfirm()
            viewModel.uiState.first {
                it.deleteStatus == TelemetryLogDeleteStatus.Succeeded ||
                    it.deleteStatus == TelemetryLogDeleteStatus.Failed
            }

            viewModel.consumeDeleteResult()

            assertEquals(
                TelemetryLogDeleteStatus.Idle,
                viewModel.uiState
                    .first {
                        it.deleteStatus ==
                            TelemetryLogDeleteStatus.Idle
                    }.deleteStatus,
            )
            verify(exactly = 1) { repository.observeTelemetryLogs(Simulator.LmuWindows) }
            coVerify(exactly = 1) { repository.deleteTelemetryLog(1L) }
            confirmVerified(repository)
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
