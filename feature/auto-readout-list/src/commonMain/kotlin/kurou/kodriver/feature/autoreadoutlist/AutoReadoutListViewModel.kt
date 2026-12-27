package kurou.kodriver.feature.autoreadoutlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutOrderUseCase
import kurou.kodriver.domain.autoreadout.usecase.ResolveAutoReadoutOrderUseCase
import kurou.kodriver.domain.autoreadout.usecase.SaveAutoReadoutEnabledStateUseCase
import kurou.kodriver.domain.autoreadout.usecase.SaveAutoReadoutOrderUseCase
import kurou.kodriver.domain.launchCapturingErrors
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.SELECTED_SIMULATOR_DEFAULT
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.usecase.ObserveQueueEnabledStatesUseCase
import kurou.kodriver.domain.usecase.ObserveReadoutStartSoundEnabledStatesUseCase
import kurou.kodriver.domain.usecase.ObserveSelectedSimulatorUseCase
import kurou.kodriver.domain.usecase.SaveQueueEnabledStateUseCase
import kurou.kodriver.domain.usecase.SaveReadoutStartSoundEnabledStateUseCase

public data class SimulatorUseCases(
    val observeSelectedSimulator: ObserveSelectedSimulatorUseCase,
)

internal data class AutoReadoutOrderUseCases(
    val observeAutoReadoutOrder: ObserveAutoReadoutOrderUseCase,
    val resolveAutoReadoutOrder: ResolveAutoReadoutOrderUseCase,
    val saveAutoReadoutOrder: SaveAutoReadoutOrderUseCase,
)

internal data class AutoReadoutEnabledUseCases(
    val observeAutoReadoutEnabledStates: ObserveAutoReadoutEnabledStatesUseCase,
    val saveAutoReadoutEnabledState: SaveAutoReadoutEnabledStateUseCase,
)

internal data class QueueUseCases(
    val observeQueueEnabledStates: ObserveQueueEnabledStatesUseCase,
    val saveQueueEnabledState: SaveQueueEnabledStateUseCase,
)

internal data class StartSoundUseCases(
    val observeReadoutStartSoundEnabledStates: ObserveReadoutStartSoundEnabledStatesUseCase,
    val saveReadoutStartSoundEnabledState: SaveReadoutStartSoundEnabledStateUseCase,
)

/**
 * AutoReadoutList 画面の状態管理とユーザー操作を扱う ViewModel。
 */
public class AutoReadoutListViewModel internal constructor(
    private val simulatorUseCases: SimulatorUseCases,
    private val autoReadoutOrderUseCases: AutoReadoutOrderUseCases,
    private val autoReadoutEnabledUseCases: AutoReadoutEnabledUseCases,
    private val queueUseCases: QueueUseCases,
    private val startSoundUseCases: StartSoundUseCases,
) : ViewModel() {
    private val _selectedSimulator =
        simulatorUseCases
            .observeSelectedSimulator()
            .stateIn(viewModelScope, SharingStarted.Eagerly, SELECTED_SIMULATOR_DEFAULT)

    private val _localOrder = MutableStateFlow(LocalOrderState.None)

    private val _selectedItem = MutableStateFlow<AutoReadoutListItemType?>(null)
    private val flow =
        AutoReadoutListFlow(
            observeSelectedSimulator = _selectedSimulator,
            autoReadoutOrderUseCases = autoReadoutOrderUseCases,
            autoReadoutEnabledUseCases = autoReadoutEnabledUseCases,
            queueUseCases = queueUseCases,
            startSoundUseCases = startSoundUseCases,
            localOrder = _localOrder,
            selectedItem = _selectedItem,
        )

    public val uiState: StateFlow<AutoReadoutListUiState> =
        flow.uiState.stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            AutoReadoutListUiState(),
        )

    public fun moveItem(
        fromIndex: Int,
        toIndex: Int,
    ) {
        val selected = _selectedSimulator.value
        val newItems =
            uiState.value.items
                .toMutableList()
                .also { it.add(toIndex, it.removeAt(fromIndex)) }
        val localOrder = LocalOrderState(selected, newItems)
        _localOrder.update { localOrder }
        viewModelScope.launchCapturingErrors {
            var isSaved = false
            try {
                autoReadoutOrderUseCases.saveAutoReadoutOrder(selected.id, newItems)
                isSaved = true
            } finally {
                // 後続の並べ替えがある場合は何もしない。失敗時は保存値の表示に戻す
                val next = if (isSaved) LocalOrderState(selected, newItems, isSaved = true) else LocalOrderState.None
                _localOrder.compareAndSet(localOrder, next)
            }
        }
    }

    public fun onItemSelected(item: ReadoutItemKey) {
        val simulator = _selectedSimulator.value
        val type = AutoReadoutListItemType.fromId(simulator, item) ?: return
        _selectedItem.update { if (it == type) null else type }
    }

    public fun clearSelectedItem() {
        _selectedItem.update { null }
    }

    internal fun onReadoutEnabledChanged(
        key: ReadoutItemKey,
        enabled: Boolean,
    ) {
        val simulator = _selectedSimulator.value
        viewModelScope.launchCapturingErrors {
            autoReadoutEnabledUseCases.saveAutoReadoutEnabledState(simulator.id, key, enabled)
        }
    }

    internal fun onQueueEnabledChanged(
        key: ReadoutItemKey,
        enabled: Boolean,
    ) {
        viewModelScope.launchCapturingErrors {
            queueUseCases.saveQueueEnabledState(key, enabled)
        }
    }

    internal fun onStartSoundEnabledChanged(
        key: ReadoutItemKey,
        enabled: Boolean,
    ) {
        viewModelScope.launchCapturingErrors {
            startSoundUseCases.saveReadoutStartSoundEnabledState(key, enabled)
        }
    }
}
