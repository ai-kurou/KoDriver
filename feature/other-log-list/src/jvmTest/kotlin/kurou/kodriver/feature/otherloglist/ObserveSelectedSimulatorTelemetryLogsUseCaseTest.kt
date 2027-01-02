package kurou.kodriver.feature.otherloglist

import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.repository.SimulatorPreferencesRepository
import kurou.kodriver.domain.telemetrylog.model.TelemetryLogSummary
import kurou.kodriver.domain.telemetrylog.repository.TelemetryLogRepository
import kurou.kodriver.domain.telemetrylog.usecase.ObserveTelemetryLogsUseCase
import kurou.kodriver.domain.usecase.ObserveSelectedSimulatorUseCase
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class ObserveSelectedSimulatorTelemetryLogsUseCaseTest {
    private val repository: TelemetryLogRepository = mockk()
    private val simulatorRepository: SimulatorPreferencesRepository = mockk()

    @Test
    fun `選択中のシミュレーターの一覧を観測し切り替えに追従する`() =
        runTest {
            val selectedSimulator = MutableStateFlow<Simulator>(Simulator.LmuWindows)
            val lmuLogs = MutableStateFlow(emptyList<TelemetryLogSummary>())
            val aceLog = createTelemetryLog(id = 2).copy(simulator = Simulator.AceWindows)
            every { simulatorRepository.selectedSimulator() } returns selectedSimulator
            every { repository.observeTelemetryLogs(Simulator.LmuWindows) } returns lmuLogs
            every { repository.observeTelemetryLogs(Simulator.AceWindows) } returns MutableStateFlow(listOf(aceLog))
            val useCase =
                ObserveSelectedSimulatorTelemetryLogsUseCase(
                    ObserveTelemetryLogsUseCase(repository),
                    ObserveSelectedSimulatorUseCase(simulatorRepository),
                )
            val results = mutableListOf<List<TelemetryLogSummary>>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { useCase().toList(results) }

            lmuLogs.update { listOf(createTelemetryLog(id = 1)) }
            selectedSimulator.update { Simulator.AceWindows }
            // 切り替え前の購読が止まっていることを確認する。
            lmuLogs.update { listOf(createTelemetryLog(id = 3)) }

            assertEquals(listOf(emptyList(), listOf(createTelemetryLog(id = 1)), listOf(aceLog)), results)
            verify(exactly = 1) { simulatorRepository.selectedSimulator() }
            verify(exactly = 1) { repository.observeTelemetryLogs(Simulator.LmuWindows) }
            verify(exactly = 1) { repository.observeTelemetryLogs(Simulator.AceWindows) }
            confirmVerified(repository, simulatorRepository)
        }
}
