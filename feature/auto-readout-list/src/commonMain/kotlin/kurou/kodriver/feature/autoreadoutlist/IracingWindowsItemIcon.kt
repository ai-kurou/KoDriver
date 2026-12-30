package kurou.kodriver.feature.autoreadoutlist

import dev.vicart.compose.material.symbols.MaterialSymbols
import dev.vicart.compose.material.symbols.SymbolIcon
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey

internal fun iracingWindowsItemIcon(itemId: IracingWindowsReadoutItemKey): SymbolIcon =
    when (itemId) {
        is IracingWindowsReadoutItemKey.VehicleApproach -> MaterialSymbols.DIRECTIONS_CAR
        is IracingWindowsReadoutItemKey.Flag -> MaterialSymbols.FLAG
        is IracingWindowsReadoutItemKey.MyBestLap -> MaterialSymbols.TIMER
        is IracingWindowsReadoutItemKey.RemainingFuel -> MaterialSymbols.LOCAL_GAS_STATION
        is IracingWindowsReadoutItemKey.RemainingFuelLaps -> MaterialSymbols.LOCAL_GAS_STATION
        is IracingWindowsReadoutItemKey.EngineWarning -> MaterialSymbols.CAR_REPAIR
        is IracingWindowsReadoutItemKey.IncidentPoint -> MaterialSymbols.REPORT
        is IracingWindowsReadoutItemKey.FfbClipping -> MaterialSymbols.VIBRATION
        is IracingWindowsReadoutItemKey.PitLimiter -> MaterialSymbols.SPEED
    }
