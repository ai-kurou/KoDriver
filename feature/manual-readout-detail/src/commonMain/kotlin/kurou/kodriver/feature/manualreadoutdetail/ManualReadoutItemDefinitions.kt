package kurou.kodriver.feature.manualreadoutdetail

import kurou.kodriver.domain.model.ManualReadoutItemDefinition
import kurou.kodriver.domain.model.ReadoutItemKeyRegistry
import kurou.kodriver.domain.model.Simulator

/** 登録済みの手動読み上げ対応シミュレーターごとの項目定義。 */
internal val manualReadoutItemDefinitions: Map<String, Map<String, ManualReadoutItemDefinition>>
    get() = ReadoutItemKeyRegistry.manualReadoutSpecs.associate { (id, spec) -> id to spec.itemDefinitions }

internal fun manualReadoutItemKeys(simulator: Simulator): List<String> =
    manualReadoutItemDefinitions[simulator.id]?.keys.orEmpty().toList()

internal fun manualReadoutItemDefinition(
    simulator: Simulator,
    itemKey: String,
): ManualReadoutItemDefinition? = manualReadoutItemDefinitions[simulator.id]?.get(itemKey)

internal fun manualReadoutItemTextDefault(
    simulator: Simulator,
    itemKey: String,
): String = manualReadoutItemDefinition(simulator, itemKey)?.textDefault.orEmpty()

internal fun manualReadoutItemName(
    simulator: Simulator,
    itemKey: String,
): String = manualReadoutItemDefinition(simulator, itemKey)?.name.orEmpty()
