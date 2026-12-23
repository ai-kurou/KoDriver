package kurou.kodriver.feature.manualreadoutdetail

import kurou.kodriver.domain.model.ManualReadoutItemDefinition
import kurou.kodriver.domain.model.ReadoutItemKeyRegistry
import kurou.kodriver.domain.model.Simulator

/** 登録済みの手動読み上げ対応シミュレーターごとの項目定義。 */
internal val manualReadoutItemDefinitions: Map<Simulator, Map<String, ManualReadoutItemDefinition>>
    get() =
        ReadoutItemKeyRegistry.manualReadoutSpecs
            .mapNotNull { (id, spec) -> Simulator.fromId(id)?.let { it to spec.itemDefinitions } }
            .toMap()

internal fun manualReadoutItemKeys(simulator: Simulator): List<String> =
    manualReadoutItemDefinitions[simulator]?.keys.orEmpty().toList()

internal fun manualReadoutItemDefinition(
    simulator: Simulator,
    itemKey: String,
): ManualReadoutItemDefinition? = manualReadoutItemDefinitions[simulator]?.get(itemKey)

internal fun manualReadoutItemTextDefault(
    simulator: Simulator,
    itemKey: String,
): String = manualReadoutItemDefinition(simulator, itemKey)?.textDefault.orEmpty()

internal fun manualReadoutItemName(
    simulator: Simulator,
    itemKey: String,
): String = manualReadoutItemDefinition(simulator, itemKey)?.name.orEmpty()
