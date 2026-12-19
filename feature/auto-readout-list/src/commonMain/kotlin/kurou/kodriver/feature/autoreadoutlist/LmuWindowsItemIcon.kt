package kurou.kodriver.feature.autoreadoutlist

import dev.vicart.compose.material.symbols.MaterialSymbols
import dev.vicart.compose.material.symbols.SymbolIcon
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey

internal fun lmuWindowsItemIcon(itemId: LmuWindowsReadoutItemKey): SymbolIcon =
    when (itemId) {
        is LmuWindowsReadoutItemKey.VehicleApproach -> MaterialSymbols.DIRECTIONS_CAR
        is LmuWindowsReadoutItemKey.Flag -> MaterialSymbols.FLAG
        is LmuWindowsReadoutItemKey.VehicleDamage -> MaterialSymbols.BUILD
        is LmuWindowsReadoutItemKey.TyreTemperature -> MaterialSymbols.DEVICE_THERMOSTAT
        is LmuWindowsReadoutItemKey.PitTiming -> MaterialSymbols.ACCESS_TIME
        is LmuWindowsReadoutItemKey.RemainingVirtualEnergy -> MaterialSymbols.BOLT
        is LmuWindowsReadoutItemKey.RemainingFuel -> MaterialSymbols.LOCAL_GAS_STATION
        is LmuWindowsReadoutItemKey.TyreWear -> MaterialSymbols.DONUT_LARGE
        is LmuWindowsReadoutItemKey.BrakeTemperature -> MaterialSymbols.DEVICE_THERMOSTAT
        is LmuWindowsReadoutItemKey.BrakeWear -> MaterialSymbols.ALBUM
        is LmuWindowsReadoutItemKey.MyBestLap -> MaterialSymbols.TIMER
        is LmuWindowsReadoutItemKey.FfbClipping -> MaterialSymbols.VIBRATION
        is LmuWindowsReadoutItemKey.ClassCarGap -> MaterialSymbols.STRAIGHTEN
    }
