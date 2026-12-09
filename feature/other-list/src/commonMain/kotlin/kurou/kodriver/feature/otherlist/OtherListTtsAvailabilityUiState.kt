package kurou.kodriver.feature.otherlist

internal data class OtherListTtsAvailabilityUiState(
    val guidanceItems: List<OtherListItemType> = emptyList(),
    val ttsUnavailableGuidance: TtsUnavailableGuidance? = null,
)
