package kurou.kodriver.domain.telemetrylog.repository

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.telemetrylog.model.NewTelemetryLog
import kurou.kodriver.domain.telemetrylog.model.TelemetryLog
import kurou.kodriver.domain.telemetrylog.model.TelemetryLogDetail
import kurou.kodriver.domain.telemetrylog.model.TelemetryLogSummary

public interface TelemetryLogRepository {
    /** [simulator] のログを、作成時刻の降順（同時刻は id の降順）で観測する。 */
    public fun observeTelemetryLogs(simulator: Simulator): Flow<List<TelemetryLogSummary>>

    public fun observeTelemetryLogDetail(id: Long): Flow<TelemetryLogDetail?>

    /** 実際に読み上げられた最新のログを観測する。読み上げされなかったログは含まない。 */
    public fun observeLatestNarratedTelemetryLog(): Flow<TelemetryLog?>

    public suspend fun saveTelemetryLog(log: NewTelemetryLog)

    public suspend fun deleteTelemetryLogsBySimulator(simulator: Simulator)

    public suspend fun deleteTelemetryLog(id: Long)
}
