package kurou.kodriver.feature.autoreadoutlist

import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.model.defaultAutoReadoutOrder

public sealed class AutoReadoutListItemType(
    public val id: ReadoutItemKey,
    private val simulator: Simulator,
) {
    internal fun belongsTo(simulator: Simulator): Boolean = this.simulator == simulator

    public companion object {
        public fun fromId(
            simulator: Simulator,
            id: ReadoutItemKey,
        ): AutoReadoutListItemType? =
            when (simulator) {
                Simulator.LmuWindows -> LmuWindowsAutoReadoutListItemType.fromId(id)

                Simulator.Gt7Ps5 -> Gt7Ps5AutoReadoutListItemType.fromId(id)

                Simulator.AceWindows -> AceWindowsAutoReadoutListItemType.fromId(id)

                Simulator.AcrWindows -> AcrWindowsAutoReadoutListItemType.fromId(id)

                // iRacing の自動読み上げ項目は未対応。
                Simulator.IracingWindows -> null
            }

        public fun defaultOrder(simulator: Simulator): List<ReadoutItemKey> = defaultAutoReadoutOrder(simulator)
    }
}
