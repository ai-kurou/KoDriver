package kurou.kodriver.feature.autoreadoutlist

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator

private data class SimulatorReadoutState(
    val simulator: Simulator,
    val persistedOrder: List<ReadoutItemKey>,
    val autoReadoutEnabledStates: Map<ReadoutItemKey, Boolean>,
)

/**
 * ドラッグ操作直後の並び順（DataStore 反映前の即時 UI 更新用）。
 *
 * 同じ並びを繰り返し操作しても別の操作として区別できるよう、data class にしない。
 */
internal class LocalOrderState(
    val simulator: Simulator?,
    val items: List<ReadoutItemKey>,
    val isSaved: Boolean = false,
) {
    companion object {
        val None = LocalOrderState(null, emptyList())
    }
}

/** AutoReadoutList の設定を観測し、表示状態を合成する冷たい Flow。 */
internal class AutoReadoutListFlow(
    observeSelectedSimulator: Flow<Simulator>,
    private val autoReadoutOrderUseCases: AutoReadoutOrderUseCases,
    autoReadoutEnabledUseCases: AutoReadoutEnabledUseCases,
    queueUseCases: QueueUseCases,
    startSoundUseCases: StartSoundUseCases,
    localOrder: MutableStateFlow<LocalOrderState>,
    selectedItem: Flow<AutoReadoutListItemType?>,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    private val simulatorReadoutState =
        observeSelectedSimulator.flatMapLatest { simulator ->
            combine(
                autoReadoutOrderUseCases.observeAutoReadoutOrder(simulator.id),
                autoReadoutEnabledUseCases.observeAutoReadoutEnabledStates(simulator.id),
            ) { persistedOrder, enabledStates ->
                SimulatorReadoutState(simulator, persistedOrder, enabledStates)
            }
        }

    private val queueEnabledStates = queueUseCases.observeQueueEnabledStates()
    private val startSoundEnabledStates = startSoundUseCases.observeReadoutStartSoundEnabledStates()
    private val settings =
        combine(queueEnabledStates, startSoundEnabledStates) { queue, sound ->
            queue to sound
        }

    val uiState: Flow<AutoReadoutListUiState> =
        combine(
            simulatorReadoutState,
            localOrder,
            settings,
            selectedItem,
        ) { simulatorState, local, settings, selected ->
            val simulator = simulatorState.simulator
            val persistedItems =
                autoReadoutOrderUseCases.resolveAutoReadoutOrder(
                    persistedOrder = simulatorState.persistedOrder,
                    defaultOrder = AutoReadoutListItemType.defaultOrder(simulator),
                )
            val items =
                if (local.simulator == simulator) {
                    // 保存値が追いついた後は保存値に従う（設定のリセットを反映するため）
                    if (local.isSaved && local.items == persistedItems) {
                        localOrder.compareAndSet(local, LocalOrderState.None)
                    }
                    local.items
                } else {
                    persistedItems
                }
            AutoReadoutListUiState(
                selectedSimulator = simulator,
                items = items,
                autoReadoutEnabledStates = simulatorState.autoReadoutEnabledStates,
                queueEnabledStates = settings.first,
                startSoundEnabledStates = settings.second,
                selectedItem = selected?.takeIf { it.belongsTo(simulator) },
            )
        }
}
