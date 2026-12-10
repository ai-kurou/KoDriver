package kurou.kodriver.feature.autoreadoutlist

import dev.vicart.compose.material.symbols.MaterialSymbols
import dev.vicart.compose.material.symbols.SymbolIcon
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey

internal fun acrWindowsItemIcon(itemId: AcrWindowsReadoutItemKey): SymbolIcon =
    when (itemId) {
        is AcrWindowsReadoutItemKey.BrakeTemperature -> MaterialSymbols.DEVICE_THERMOSTAT
        is AcrWindowsReadoutItemKey.TyrePressure -> MaterialSymbols.TIRE_REPAIR
        is AcrWindowsReadoutItemKey.RemainingDistance -> MaterialSymbols.STRAIGHTEN
    }
