package kurou.kodriver.domain.telemetrylog.model

import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator

/** 保存するテレメトリログ1件分。IDは保存時に採番される。 */
public data class NewTelemetryLog(
    val createdAt: Long,
    val simulator: Simulator,
    val readoutItemKey: ReadoutItemKey,
    val narratedText: String,
    val narrationOutcome: NarrationOutcome,
    val narrationSource: NarrationSource,
    val telemetryJson: String,
)
