package kurou.kodriver.feature.autoreadoutlist

import dev.vicart.compose.material.symbols.MaterialSymbols
import dev.vicart.compose.material.symbols.SymbolIcon
import kurou.kodriver.domain.model.Gt7Ps5ReadoutItemKey

internal fun gt7Ps5ItemIcon(itemId: Gt7Ps5ReadoutItemKey): SymbolIcon =
    when (itemId) {
        is Gt7Ps5ReadoutItemKey.MyBestLap -> MaterialSymbols.TIMER
        is Gt7Ps5ReadoutItemKey.RemainingFuelLaps -> MaterialSymbols.LOCAL_GAS_STATION
        is Gt7Ps5ReadoutItemKey.RemainingFuel -> MaterialSymbols.LOCAL_GAS_STATION
        is Gt7Ps5ReadoutItemKey.TyreTemperature -> MaterialSymbols.DEVICE_THERMOSTAT
    }
