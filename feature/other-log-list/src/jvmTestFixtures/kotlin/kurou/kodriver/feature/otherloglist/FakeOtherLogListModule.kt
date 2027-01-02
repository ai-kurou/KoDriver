package kurou.kodriver.feature.otherloglist

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.telemetrylog.model.NarrationOutcome
import kurou.kodriver.domain.telemetrylog.model.NewTelemetryLog
import kurou.kodriver.domain.telemetrylog.model.TelemetryLog
import kurou.kodriver.domain.telemetrylog.model.TelemetryLogDetail
import kurou.kodriver.domain.telemetrylog.model.TelemetryLogSummary
import kurou.kodriver.domain.telemetrylog.repository.TelemetryLogRepository
import org.koin.dsl.module

/**
 * テスト用の Fake Koin モジュール（testFixtures）。:core:data の TelemetryLogRepository を
 * インメモリの Fake 実装に差し替える。
 */
val fakeOtherLogListModule =
    module {
        single<TelemetryLogRepository> { fakeTelemetryLogRepository }
    }

val fakeTelemetryLogRepository = FakeTelemetryLogRepository()

private fun TelemetryLog.toSummary() =
    TelemetryLogSummary(
        id = id,
        createdAt = createdAt,
        simulator = simulator,
        readoutItemKey = readoutItemKey,
        narratedText = narratedText,
        narrationOutcome = narrationOutcome,
        narrationSource = narrationSource,
    )

class FakeTelemetryLogRepository : TelemetryLogRepository {
    private val logs = MutableStateFlow(emptyList<TelemetryLog>())

    override fun observeTelemetryLogs(simulator: Simulator) =
        logs.map { logs ->
            logs
                .filter { it.simulator == simulator }
                .sortedWith(compareByDescending<TelemetryLog> { it.createdAt }.thenByDescending { it.id })
                .map { it.toSummary() }
        }

    override fun observeLatestNarratedTelemetryLog() =
        logs.map { logs ->
            logs
                .filterNot { it.narrationOutcome == NarrationOutcome.SKIPPED }
                .maxWithOrNull(compareBy<TelemetryLog> { it.createdAt }.thenBy { it.id })
        }

    override fun observeTelemetryLogDetail(id: Long) =
        logs.map { logs ->
            val current = logs.firstOrNull { it.id == id } ?: return@map null
            val previous =
                logs
                    .filter {
                        it.createdAt < current.createdAt ||
                            (it.createdAt == current.createdAt && it.id < current.id)
                    }.maxWithOrNull(compareBy<TelemetryLog> { it.createdAt }.thenBy { it.id })
            TelemetryLogDetail(current = current, previous = previous)
        }

    override suspend fun saveTelemetryLog(log: NewTelemetryLog) {
        val nextId = (logs.value.maxOfOrNull { it.id } ?: 0) + 1
        emit(
            logs.value +
                TelemetryLog(
                    id = nextId,
                    createdAt = log.createdAt,
                    simulator = log.simulator,
                    readoutItemKey = log.readoutItemKey,
                    narratedText = log.narratedText,
                    narrationOutcome = log.narrationOutcome,
                    narrationSource = log.narrationSource,
                    telemetryJson = log.telemetryJson,
                ),
        )
    }

    override suspend fun deleteTelemetryLogsBySimulator(simulator: Simulator) {
        logs.update { logs -> logs.filterNot { it.simulator == simulator } }
    }

    override suspend fun deleteTelemetryLog(id: Long) {
        logs.update { logs -> logs.filterNot { log -> log.id == id } }
    }

    fun emit(value: List<TelemetryLog>) {
        logs.update { value }
    }

    fun clear() {
        emit(emptyList())
    }
}
