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
import kurou.kodriver.domain.telemetrylog.usecase.ResetTelemetryLogDatabaseUseCase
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
    Simulator.entries.forEach { simulator ->
        coEvery { repository.deleteTelemetryLogsBySimulator(simulator) } answers {
            logs.update { current -> current.filterNot { it.simulator == simulator } }
        }
    }
    return repository
}

class ResetTelemetryLogDatabaseUseCaseTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerReadoutItemKeys()
    }

    private val repository: TelemetryLogRepository = mockk()

    @Test
    fun `全シミュレーターのログを削除する`() =
        runTest {
            val otherLog =
                TelemetryLog(
                    id = 2L,
                    createdAt = 2000L,
                    simulator = Simulator.LmuWindows,
                    readoutItemKey = LmuWindowsReadoutItemKey.Flag.Root,
                    narratedText = "イエローフラッグ",
                    narrationOutcome = NarrationOutcome.QUEUED,
                    narrationSource = NarrationSource.AUTO,
                    telemetryJson = "{}",
                )
            val repository =
                createTelemetryLogRepository(
                    repository,
                    initialLogs =
                        listOf(
                            TelemetryLog(
                                id = 1L,
                                createdAt = 1000L,
                                simulator = Simulator.Gt7Ps5,
                                readoutItemKey = Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root,
                                narratedText = "燃料は残り約1周",
                                narrationOutcome = NarrationOutcome.QUEUED,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = """{"lapCount":1}""",
                            ),
                            otherLog,
                        ),
                )
            val resetUseCase = ResetTelemetryLogDatabaseUseCase(repository)
            val observeUseCase = ObserveTelemetryLogsUseCase(repository)

            resetUseCase()

            assertEquals(emptyList(), observeUseCase(Simulator.LmuWindows).first())
            Simulator.entries.forEach { simulator ->
                coVerify(exactly = 1) { repository.deleteTelemetryLogsBySimulator(simulator) }
            }
            verify(exactly = 1) { repository.observeTelemetryLogs(Simulator.LmuWindows) }
            confirmVerified(repository)
        }
}
