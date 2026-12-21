package kurou.kodriver.feature.manualreadoutdetail

import kurou.kodriver.domain.model.Simulator

internal sealed interface ManualReadoutHotkeyConflict {
    data object WakeWord : ManualReadoutHotkeyConflict

    data class OtherSet(
        val simulator: Simulator,
        val setNumber: Int,
        val name: String = "",
    ) : ManualReadoutHotkeyConflict
}
