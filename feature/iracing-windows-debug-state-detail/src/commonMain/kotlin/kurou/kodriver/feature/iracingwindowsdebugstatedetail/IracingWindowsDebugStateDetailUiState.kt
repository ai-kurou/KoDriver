package kurou.kodriver.feature.iracingwindowsdebugstatedetail

import androidx.compose.runtime.Immutable
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsStatusData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsTelemetryData

@Immutable
internal data class IracingWindowsDebugStateDetailUiState(
    val status: IracingWindowsStatusData? = null,
    val flag: IracingWindowsFlagData? = null,
    val telemetry: IracingWindowsTelemetryData? = null,
    val enabledCardKeys: Set<IracingWindowsDebugStateCardKey> = setOf(IracingWindowsDebugStateCardKey.SIMULATOR),
    val cardOrder: List<IracingWindowsDebugStateCardKey> = IracingWindowsDebugStateCardKey.entries,
)
