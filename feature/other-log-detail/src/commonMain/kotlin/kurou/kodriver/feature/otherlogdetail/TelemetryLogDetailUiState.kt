package kurou.kodriver.feature.otherlogdetail

internal data class TelemetryLogDetailUiState(
    val items: List<TelemetryLogDetailItemUiState> = emptyList(),
)

internal data class TelemetryLogDetailItemUiState(
    val kind: TelemetryLogDetailItemKind,
    val telemetryJson: String,
)

internal enum class TelemetryLogDetailItemKind {
    SELECTED,
    PREVIOUS,
}
