package kurou.kodriver.feature.autoreadoutlist

import dev.vicart.compose.material.symbols.MaterialSymbols
import dev.vicart.compose.material.symbols.SymbolIcon
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey

internal fun aceWindowsItemIcon(itemId: AceWindowsReadoutItemKey): SymbolIcon =
    when (itemId) {
        is AceWindowsReadoutItemKey.VehicleApproach -> MaterialSymbols.DIRECTIONS_CAR
        is AceWindowsReadoutItemKey.Flag -> MaterialSymbols.FLAG
        is AceWindowsReadoutItemKey.RemainingFuel -> MaterialSymbols.LOCAL_GAS_STATION
        is AceWindowsReadoutItemKey.RemainingFuelLaps -> MaterialSymbols.LOCAL_GAS_STATION
        is AceWindowsReadoutItemKey.TyreTemperature -> MaterialSymbols.DEVICE_THERMOSTAT
        is AceWindowsReadoutItemKey.BrakeTemperature -> MaterialSymbols.DEVICE_THERMOSTAT
        is AceWindowsReadoutItemKey.MyBestLap -> MaterialSymbols.TIMER
        is AceWindowsReadoutItemKey.FfbClipping -> MaterialSymbols.VIBRATION
        is AceWindowsReadoutItemKey.CarGap -> MaterialSymbols.STRAIGHTEN
    }
