package kurou.kodriver.domain.usecase

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import kurou.kodriver.data.registerReadoutItemKeys
import kurou.kodriver.domain.model.Gt7Ps5ReadoutItemKey
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.telemetrylog.model.NarrationOutcome
import kurou.kodriver.domain.telemetrylog.model.NarrationSource
import kurou.kodriver.domain.telemetrylog.model.NewTelemetryLog
import kurou.kodriver.domain.telemetrylog.model.TelemetryLog
import kurou.kodriver.domain.telemetrylog.model.TelemetryLogSummary
import kurou.kodriver.domain.telemetrylog.repository.TelemetryLogRepository
import kurou.kodriver.domain.telemetrylog.usecase.ObserveTelemetryLogsUseCase
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

private fun TelemetryLog.toSummary() =
    TelemetryLogSummary(id, createdAt, simulator, readoutItemKey, narratedText, narrationOutcome, narrationSource)

private fun createTelemetryLogRepository(
    repository: TelemetryLogRepository,
    initialLogs: List<TelemetryLog> = emptyList(),
): TelemetryLogRepository {
    val logs = MutableStateFlow(initialLogs)
    Simulator.entries.forEach { simulator ->
        every { repository.observeTelemetryLogs(simulator) } returns
            logs.map { current -> current.filter { it.simulator == simulator }.map { it.toSummary() } }
    }
    listOf(
        TelemetryLog(
            id = 0L,
            createdAt = 1000L,
            simulator = Simulator.Gt7Ps5,
            readoutItemKey = Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root,
            narratedText = "燃料は残り約1周",
            narrationOutcome = NarrationOutcome.QUEUED,
            narrationSource = NarrationSource.AUTO,
            telemetryJson = """{"lapCount":1}""",
        ),
        TelemetryLog(
            id = 0L,
            createdAt = 2000L,
            simulator = Simulator.LmuWindows,
            readoutItemKey = LmuWindowsReadoutItemKey.Flag.Root,
            narratedText = "イエローフラッグ",
            narrationOutcome = NarrationOutcome.QUEUED,
            narrationSource = NarrationSource.AUTO,
            telemetryJson = """{"currentLap":2}""",
        ),
    ).forEach { log ->
        coEvery {
            repository.saveTelemetryLog(
                NewTelemetryLog(
                    log.createdAt,
                    log.simulator,
                    log.readoutItemKey,
                    log.narratedText,
                    log.narrationOutcome,
                    log.narrationSource,
                    log.telemetryJson,
                ),
            )
        } answers {
            val nextId = (logs.value.maxOfOrNull { it.id } ?: 0) + 1
            logs.update { it + log.copy(id = nextId) }
        }
    }
    listOf(Simulator.Gt7Ps5, Simulator.LmuWindows).forEach { simulator ->
        coEvery { repository.deleteTelemetryLogsBySimulator(simulator) } answers {
            logs.update { current -> current.filterNot { it.simulator == simulator } }
        }
    }
    return repository
}

class ObserveTelemetryLogsUseCaseTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerReadoutItemKeys()
    }

    private val repository: TelemetryLogRepository = mockk()

    @Test
    fun `初期値が空のとき空リストを返し・保存済みのログをそのまま返す`() =
        runTest {
            val repository = createTelemetryLogRepository(repository)
            val useCase = ObserveTelemetryLogsUseCase(repository)

            assertEquals(emptyList(), useCase(Simulator.LmuWindows).first())

            repository.saveTelemetryLog(
                NewTelemetryLog(
                    createdAt = 2000L,
                    simulator = Simulator.LmuWindows,
                    readoutItemKey = LmuWindowsReadoutItemKey.Flag.Root,
                    narratedText = "イエローフラッグ",
                    narrationOutcome = NarrationOutcome.QUEUED,
                    narrationSource = NarrationSource.AUTO,
                    telemetryJson = """{"currentLap":2}""",
                ),
            )
            assertEquals(
                listOf(
                    TelemetryLogSummary(
                        id = 1L,
                        createdAt = 2000L,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = LmuWindowsReadoutItemKey.Flag.Root,
                        narratedText = "イエローフラッグ",
                        narrationOutcome = NarrationOutcome.QUEUED,
                        narrationSource = NarrationSource.AUTO,
                    ),
                ),
                useCase(Simulator.LmuWindows).first(),
            )
            verify(exactly = 2) { repository.observeTelemetryLogs(Simulator.LmuWindows) }
            coVerify(exactly = 1) {
                repository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 2000L,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = LmuWindowsReadoutItemKey.Flag.Root,
                        narratedText = "イエローフラッグ",
                        narrationOutcome = NarrationOutcome.QUEUED,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = """{"currentLap":2}""",
                    ),
                )
            }
            confirmVerified(repository)
        }
}
