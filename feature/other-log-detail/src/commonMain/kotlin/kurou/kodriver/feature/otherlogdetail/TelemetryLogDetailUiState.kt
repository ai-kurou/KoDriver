package kurou.kodriver.feature.otherlogdetail

internal data class TelemetryLogDetailUiState(
    val items: List<TelemetryLogDetailItemUiState> = emptyList(),
    /** 選択したログの読み上げ文言（読み上げなしのログでも保持する）。文言がないログでは null。 */
    val narratedText: String? = null,
    /** 選択したログが読み上げなしになった理由。読み上げたログでは null。 */
    val skipReason: TelemetryLogDetailSkipReason? = null,
)

internal data class TelemetryLogDetailItemUiState(
    val kind: TelemetryLogDetailItemKind,
    val telemetryJson: String,
)

internal enum class TelemetryLogDetailItemKind {
    SELECTED,
    PREVIOUS,
}

/** 読み上げなし（`NarrationOutcome.SKIPPED`）になった理由。 */
internal enum class TelemetryLogDetailSkipReason {
    /** より優先する読み上げがあった。 */
    PRIORITY,

    /** 読み上げる文言がなかった。 */
    NO_TEXT,
}
