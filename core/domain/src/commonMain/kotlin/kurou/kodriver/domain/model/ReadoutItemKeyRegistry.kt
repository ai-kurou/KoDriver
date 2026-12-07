package kurou.kodriver.domain.model

import kotlin.concurrent.Volatile

/**
 * 手動読み上げに対応するシミュレーターの項目定義と表示上の挙動。
 *
 * [showSimHubGuideLink] は手動読み上げのホットキー案内に SimHub の導入リンクを出すかどうか。
 * [itemPhrases] は音声認識の発話から項目を選ぶ語句で、キーは [itemDefinitions] と同じ項目キー。語句を持たない項目は音声で読み上げられない。
 * [migrateLegacySet] は保存済みセットに残る廃止済みの項目キーを現行のキーへ置き換える。移行不要なら何もしない。
 */
public class ManualReadoutSimulatorSpec(
    public val itemDefinitions: Map<String, ManualReadoutItemDefinition>,
    public val showSimHubGuideLink: Boolean = true,
    public val itemPhrases: Map<String, List<String>> = emptyMap(),
    public val migrateLegacySet: (ManualReadoutSet) -> ManualReadoutSet = { it },
)

/** A simulator's complete readout key catalog and defaults. [manualReadout] は手動読み上げ非対応なら null。 */
public class SimulatorReadoutSpec(
    public val simulator: Simulator,
    public val keys: List<ReadoutItemKey>,
    public val defaultAutoReadoutOrder: List<ReadoutItemKey>,
    public val manualReadout: ManualReadoutSimulatorSpec? = null,
) {
    private val topLevelKeys: List<ReadoutItemKey.TopLevel>
        get() = keys.filterIsInstance<ReadoutItemKey.TopLevel>()

    public val autoReadoutEnabledStateDefault: Map<ReadoutItemKey, Boolean>
        get() = topLevelKeys.associate { it to it.autoReadoutEnabledDefault }

    public val startSoundEnabledStateDefault: Map<ReadoutItemKey, Boolean>
        get() = topLevelKeys.associate { it to it.startSoundEnabledDefault }

    public val queueEnabledStateDefault: Map<ReadoutItemKey, Boolean>
        get() =
            topLevelKeys
                .mapNotNull { key -> key.queueEnabledDefault?.let { key to it } }
                .toMap()
}

/** Thread-safe registry; updates replace an immutable snapshot. */
public object ReadoutItemKeyRegistry {
    private val registryState = ReadoutItemKeyRegistryState()

    public fun register(spec: SimulatorReadoutSpec): Unit = registryState.register(spec)

    public fun specOf(simulator: Simulator): SimulatorReadoutSpec = registryState.specOf(simulator)

    /** 登録済みの spec を [Simulator.entries] の順で返す。未登録のシミュレーターは含まれない。 */
    public val registeredSpecs: List<SimulatorReadoutSpec> get() = registryState.registeredSpecs

    public val entries: List<ReadoutItemKey> get() = registryState.entries

    /** 手動読み上げに対応する登録済みシミュレーターの ID と spec を [Simulator.entries] の順で返す。 */
    public val manualReadoutSpecs: List<Pair<String, ManualReadoutSimulatorSpec>>
        get() = registeredSpecs.mapNotNull { spec -> spec.manualReadout?.let { spec.simulator.id to it } }

    /** [simulatorId] の手動読み上げ spec。未登録・非対応なら null。 */
    public fun manualReadoutSpecOf(simulatorId: String): ManualReadoutSimulatorSpec? =
        manualReadoutSpecs.firstOrNull { it.first == simulatorId }?.second

    /** [simulatorId] の手動読み上げ画面で SimHub の導入リンクを出すか。未登録・非対応は既定の true。 */
    public fun showsManualReadoutSimHubGuideLink(simulatorId: String): Boolean =
        manualReadoutSpecOf(simulatorId)?.showSimHubGuideLink ?: true

    public fun fromValue(value: String): ReadoutItemKey? = registryState.fromValue(value)

    public fun topLevelEntriesOf(simulator: Simulator): List<ReadoutItemKey.TopLevel> =
        registryState.topLevelEntriesOf(simulator)

    public fun autoReadoutEnabledDefault(key: ReadoutItemKey): Boolean? = registryState.autoReadoutEnabledDefault(key)
}

internal class ReadoutItemKeyRegistryState {
    @Volatile
    private var specs: Map<Simulator, SimulatorReadoutSpec> = emptyMap()

    fun register(spec: SimulatorReadoutSpec) {
        synchronized(this) {
            specs = specs + (spec.simulator to spec.copySnapshot())
        }
    }

    fun specOf(simulator: Simulator): SimulatorReadoutSpec {
        val snapshot = specs
        return snapshot[simulator] ?: error("ReadoutItemKeyRegistry: ${simulator.id} is not registered")
    }

    val registeredSpecs: List<SimulatorReadoutSpec>
        get() {
            val snapshot = specs
            return Simulator.entries.mapNotNull { snapshot[it] }
        }

    val entries: List<ReadoutItemKey>
        get() {
            val snapshot = specs
            return Simulator.entries.flatMap { simulator -> snapshot[simulator]?.keys.orEmpty() }
        }

    fun fromValue(value: String): ReadoutItemKey? = entries.find { it.value == value }

    fun topLevelEntriesOf(simulator: Simulator): List<ReadoutItemKey.TopLevel> =
        specOf(simulator).keys.filterIsInstance<ReadoutItemKey.TopLevel>()

    fun autoReadoutEnabledDefault(key: ReadoutItemKey): Boolean? {
        val snapshot = specs
        return snapshot.values.firstNotNullOfOrNull { spec -> spec.autoReadoutEnabledStateDefault[key] }
    }

    private fun SimulatorReadoutSpec.copySnapshot() =
        SimulatorReadoutSpec(
            simulator = simulator,
            keys = keys.toList(),
            defaultAutoReadoutOrder = defaultAutoReadoutOrder.toList(),
            manualReadout =
                manualReadout?.let {
                    ManualReadoutSimulatorSpec(
                        it.itemDefinitions.toMap(),
                        it.showSimHubGuideLink,
                        it.itemPhrases.mapValues { (_, phrases) -> phrases.toList() },
                        it.migrateLegacySet,
                    )
                },
        )
}
