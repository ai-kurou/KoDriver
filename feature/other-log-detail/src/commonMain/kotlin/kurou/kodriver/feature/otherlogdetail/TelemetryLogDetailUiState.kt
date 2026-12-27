package kurou.kodriver.feature.otherlogdetail

internal data class TelemetryLogDetailUiState(
    val items: List<TelemetryLogDetailItemUiState> = emptyList(),
    /** 選択したログで読み上げた文言。文言がないログでは null。 */
    val narratedText: String? = null,
)

internal data class TelemetryLogDetailItemUiState(
    val kind: TelemetryLogDetailItemKind,
    val telemetryJson: String,
)

internal enum class TelemetryLogDetailItemKind {
    SELECTED,
    PREVIOUS,
}
