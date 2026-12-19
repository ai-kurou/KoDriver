package kurou.kodriver.feature.acrwindowsdebugstatedetail

import androidx.compose.runtime.Immutable
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStageProgressData
import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData

@Immutable
internal data class AcrWindowsDebugStateDetailUiState(
    val vehicle: AcrWindowsVehicleData? = null,
    val stageProgress: AcrWindowsStageProgressData? = null,
    val enabledCardKeys: Set<AcrWindowsDebugStateCardKey> = setOf(AcrWindowsDebugStateCardKey.SIMULATOR),
    val cardOrder: List<AcrWindowsDebugStateCardKey> = AcrWindowsDebugStateCardKey.entries,
)
