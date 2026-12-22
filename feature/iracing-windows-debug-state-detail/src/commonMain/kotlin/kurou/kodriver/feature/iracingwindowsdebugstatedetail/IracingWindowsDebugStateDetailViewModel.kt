package kurou.kodriver.feature.iracingwindowsdebugstatedetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kurou.kodriver.domain.debug.usecase.DebugStateCardOrderFlow
import kurou.kodriver.domain.debug.usecase.DebugStateCardOrderUseCases
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsStatusUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsTelemetryUseCase
import kurou.kodriver.domain.launchCapturingErrors

internal class IracingWindowsDebugStateDetailViewModel(
    observeStatus: ObserveIracingWindowsStatusUseCase,
    observeTelemetry: ObserveIracingWindowsTelemetryUseCase,
    private val cardOrderUseCases: DebugStateCardOrderUseCases<IracingWindowsDebugStateCardKey>,
) : ViewModel() {
    // ドラッグ操作中はローカルの並び順を即座に UI へ反映し、DataStore への保存は非同期で行う。
    private val _localCardOrder = MutableStateFlow<List<IracingWindowsDebugStateCardKey>?>(null)
    private val _cardOrder: StateFlow<List<IracingWindowsDebugStateCardKey>> =
        DebugStateCardOrderFlow(
            persistedOrder = cardOrderUseCases.observeKeys(),
            localOrder = _localCardOrder,
            defaultOrder = IracingWindowsDebugStateCardKey.entries,
            resolveCardOrder = cardOrderUseCases.resolveCardOrder,
        ).order.stateIn(viewModelScope, SharingStarted.Eagerly, IracingWindowsDebugStateCardKey.entries)

    val uiState: StateFlow<IracingWindowsDebugStateDetailUiState> =
        combine(
            _cardOrder,
            observeStatus().orNullUntilReceived(),
            observeTelemetry().orNullUntilReceived(),
        ) { cardOrder, status, telemetry ->
            IracingWindowsDebugStateDetailUiState(
                status = status,
                telemetry = telemetry,
                enabledCardKeys =
                    setOfNotNull(
                        IracingWindowsDebugStateCardKey.SIMULATOR,
                        IracingWindowsDebugStateCardKey.CONNECTION_SESSION.takeIf { status != null },
                        IracingWindowsDebugStateCardKey.VEHICLE.takeIf { telemetry != null },
                        IracingWindowsDebugStateCardKey.LAP.takeIf { telemetry != null },
                        IracingWindowsDebugStateCardKey.FUEL.takeIf { telemetry != null },
                        IracingWindowsDebugStateCardKey.TRACK_STATE.takeIf { status != null },
                    ),
                cardOrder = cardOrder,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), IracingWindowsDebugStateDetailUiState())

    fun moveCard(
        fromIndex: Int,
        toIndex: Int,
    ) {
        val newOrder = _cardOrder.value.toMutableList().apply { add(toIndex, removeAt(fromIndex)) }
        _localCardOrder.update { newOrder }
        viewModelScope.launchCapturingErrors { cardOrderUseCases.saveKeys(newOrder) }
    }

    // 状態やテレメトリが届かなくても、並び順とシミュレーター情報は表示できるようにする。
    private fun <T : Any> Flow<T>.orNullUntilReceived(): Flow<T?> = map<T, T?> { it }.onStart { emit(null) }
}
