package kurou.kodriver.core.telemetrylogdata

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.telemetrylog.model.NarrationOutcome
import kurou.kodriver.domain.telemetrylog.model.NarrationSource
import kurou.kodriver.domain.telemetrylog.model.TelemetryLog
import kurou.kodriver.domain.telemetrylog.model.TelemetryLogSummary

@Entity(
    tableName = "telemetry_logs",
    indices = [Index("createdAt"), Index("simulatorId", "createdAt")],
)
internal data class TelemetryLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val createdAt: Long,
    val simulatorId: String,
    val readoutItemKey: String,
    val narratedText: String,
    val narrationOutcome: String,
    val narrationSource: String,
    val telemetryJson: String,
)

internal fun TelemetryLogEntity.toDomain(): TelemetryLog? {
    val simulator = Simulator.fromId(simulatorId) ?: return null
    val readoutItemKey = ReadoutItemKey.fromValue(readoutItemKey) ?: return null
    val narrationOutcome = NarrationOutcome.fromId(narrationOutcome) ?: return null
    val narrationSource = NarrationSource.fromId(narrationSource) ?: return null
    return TelemetryLog(
        id = id,
        createdAt = createdAt,
        simulator = simulator,
        readoutItemKey = readoutItemKey,
        narratedText = narratedText,
        narrationOutcome = narrationOutcome,
        narrationSource = narrationSource,
        telemetryJson = telemetryJson,
    )
}

/** 一覧表示用の行。サイズの大きい `telemetryJson` は読み込まない。 */
internal data class TelemetryLogSummaryRow(
    val id: Long,
    val createdAt: Long,
    val simulatorId: String,
    val readoutItemKey: String,
    val narratedText: String,
    val narrationOutcome: String,
    val narrationSource: String,
)

internal fun TelemetryLogSummaryRow.toDomain(): TelemetryLogSummary? {
    val simulator = Simulator.fromId(simulatorId) ?: return null
    val readoutItemKey = ReadoutItemKey.fromValue(readoutItemKey) ?: return null
    val narrationOutcome = NarrationOutcome.fromId(narrationOutcome) ?: return null
    val narrationSource = NarrationSource.fromId(narrationSource) ?: return null
    return TelemetryLogSummary(
        id = id,
        createdAt = createdAt,
        simulator = simulator,
        readoutItemKey = readoutItemKey,
        narratedText = narratedText,
        narrationOutcome = narrationOutcome,
        narrationSource = narrationSource,
    )
}
