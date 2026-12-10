package kurou.kodriver.feature.autoreadoutlist

import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator

public sealed class AcrWindowsAutoReadoutListItemType(
    id: ReadoutItemKey,
) : AutoReadoutListItemType(id, Simulator.AcrWindows) {
    public data object BrakeTemperature :
        AcrWindowsAutoReadoutListItemType(AcrWindowsReadoutItemKey.BrakeTemperature.Root)

    public data object TyrePressure :
        AcrWindowsAutoReadoutListItemType(AcrWindowsReadoutItemKey.TyrePressure.Root)

    public data object RemainingDistance :
        AcrWindowsAutoReadoutListItemType(AcrWindowsReadoutItemKey.RemainingDistance.Root)

    public companion object {
        public fun fromId(id: ReadoutItemKey): AcrWindowsAutoReadoutListItemType? =
            if (id is AcrWindowsReadoutItemKey.TopLevel) fromTopLevel(id) else null

        private fun fromTopLevel(id: AcrWindowsReadoutItemKey.TopLevel): AcrWindowsAutoReadoutListItemType =
            when (id) {
                AcrWindowsReadoutItemKey.BrakeTemperature.Root -> BrakeTemperature
                AcrWindowsReadoutItemKey.TyrePressure.Root -> TyrePressure
                AcrWindowsReadoutItemKey.RemainingDistance.Root -> RemainingDistance
            }
    }
}
