package kurou.kodriver.core.telemetrylogdata

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.telemetrylog.model.NarrationOutcome
import kurou.kodriver.domain.telemetrylog.model.NewTelemetryLog
import kurou.kodriver.domain.telemetrylog.model.TelemetryLog
import kurou.kodriver.domain.telemetrylog.model.TelemetryLogDetail
import kurou.kodriver.domain.telemetrylog.model.TelemetryLogSummary
import kurou.kodriver.domain.telemetrylog.repository.TelemetryLogRepository

internal class TelemetryLogRepositoryImpl(
    private val dao: TelemetryLogDao,
) : TelemetryLogRepository {
    override fun observeTelemetryLogs(simulator: Simulator): Flow<List<TelemetryLogSummary>> =
        dao.observeTelemetryLogs(simulator.id).map { logs -> logs.mapNotNull { it.toDomain() } }

    override fun observeLatestNarratedTelemetryLog(): Flow<TelemetryLog?> =
        dao.observeLatestNarratedTelemetryLog(NarrationOutcome.SKIPPED.id).map { it?.toDomain() }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeTelemetryLogDetail(id: Long): Flow<TelemetryLogDetail?> =
        dao.observeTelemetryLog(id).flatMapLatest { current ->
            if (current == null) {
                flowOf(null)
            } else {
                dao
                    .observePreviousTelemetryLog(
                        simulatorId = current.simulatorId,
                        createdAt = current.createdAt,
                        id = current.id,
                    ).map { previous ->
                        current.toDomain()?.let { currentLog ->
                            TelemetryLogDetail(
                                current = currentLog,
                                previous = previous?.toDomain(),
                            )
                        }
                    }
            }
        }

    override suspend fun saveTelemetryLog(log: NewTelemetryLog) {
        dao.insert(
            TelemetryLogEntity(
                createdAt = log.createdAt,
                simulatorId = log.simulator.id,
                readoutItemKey = log.readoutItemKey.value,
                narratedText = log.narratedText,
                narrationOutcome = log.narrationOutcome.id,
                narrationSource = log.narrationSource.id,
                telemetryJson = log.telemetryJson,
            ),
        )
    }

    override suspend fun deleteTelemetryLogsBySimulator(simulator: Simulator) {
        dao.deleteBySimulator(simulator.id)
    }

    override suspend fun deleteTelemetryLog(id: Long) {
        dao.delete(id)
    }
}
