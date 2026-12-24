package kurou.kodriver.feature.autoreadoutlist

import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator

public sealed class IracingWindowsAutoReadoutListItemType(
    id: ReadoutItemKey,
) : AutoReadoutListItemType(id, Simulator.IracingWindows) {
    public data object Flag : IracingWindowsAutoReadoutListItemType(IracingWindowsReadoutItemKey.Flag.Root)

    public companion object {
        public fun fromId(id: ReadoutItemKey): IracingWindowsAutoReadoutListItemType? =
            if (id is IracingWindowsReadoutItemKey.TopLevel) fromTopLevel(id) else null

        private fun fromTopLevel(id: IracingWindowsReadoutItemKey.TopLevel): IracingWindowsAutoReadoutListItemType? =
            when (id) {
                IracingWindowsReadoutItemKey.Flag.Root -> Flag

                // 一覧への公開は、詳細ペインと Narrator がそろってから行う。
                IracingWindowsReadoutItemKey.VehicleApproach.Root -> null
            }
    }
}
