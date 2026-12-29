package kurou.kodriver.feature.iracingwindowsdebugstatedetail

import androidx.compose.runtime.Immutable
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsEngineWarningData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsStatusData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsTelemetryData
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey

@Immutable
internal data class IracingWindowsDebugStateDetailUiState(
    val status: IracingWindowsStatusData? = null,
    val flag: IracingWindowsFlagData? = null,
    val engineWarning: IracingWindowsEngineWarningData? = null,
    val telemetry: IracingWindowsTelemetryData? = null,
    /** 直近の有効な1周の燃料消費量（L）。まだ計測できていなければ null。 */
    val fuelConsumptionLiters: Float? = null,
    val enabledCardKeys: Set<IracingWindowsDebugStateCardKey> = setOf(IracingWindowsDebugStateCardKey.SIMULATOR),
    val cardOrder: List<IracingWindowsDebugStateCardKey> = IracingWindowsDebugStateCardKey.entries,
    val selectedReadoutItemKey: ReadoutItemKey = IracingWindowsReadoutItemKey.Flag.Root,
    val debugReadoutText: String = "",
)
