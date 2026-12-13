package kurou.kodriver.domain.model

// listPane（AutoReadoutListViewModel）・Narrator（LmuWindowsNarratorViewModel / Gt7Ps5NarratorViewModel）が
// 同じデフォルト値を参照するための、シミュレーターごとのデフォルト有効状態。
// 具体的な値は各シミュレーターのReadoutItemKeys specに定義する。
public val READOUT_ENABLED_STATE_DEFAULT: Map<Simulator, Map<ReadoutItemKey, Boolean>>
    get() = ReadoutItemKeyRegistry.registeredSpecs.associate { it.simulator to it.autoReadoutEnabledStateDefault }
