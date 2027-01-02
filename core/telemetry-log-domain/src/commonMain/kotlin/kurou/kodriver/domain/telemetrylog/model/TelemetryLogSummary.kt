package kurou.kodriver.domain.telemetrylog.model

import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator

/** 一覧表示に使うテレメトリログ1件分。判定時の JSON は持たない。 */
public data class TelemetryLogSummary(
    val id: Long,
    val createdAt: Long,
    val simulator: Simulator,
    val readoutItemKey: ReadoutItemKey,
    val narratedText: String,
    val narrationOutcome: NarrationOutcome,
    val narrationSource: NarrationSource,
)
