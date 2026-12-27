package kurou.kodriver.feature.otherlogdetail

internal data class TelemetryLogDetailUiState(
    val items: List<TelemetryLogDetailItemUiState> = emptyList(),
    /** 選択したログの読み上げ文言（読み上げなしのログでも保持する）。文言がないログでは null。 */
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
