package kurou.kodriver.feature.iracingwindowsdebugstatedetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.flow.update
import kurou.kodriver.domain.debug.model.DebugReadoutRequest
import kurou.kodriver.domain.debug.usecase.DebugStateCardOrderFlow
import kurou.kodriver.domain.debug.usecase.DebugStateCardOrderUseCases
import kurou.kodriver.domain.debug.usecase.RequestDebugReadoutUseCase
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsEngineWarningData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagData
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsStatusUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsTelemetryUseCase
import kurou.kodriver.domain.launchCapturingErrors
import kurou.kodriver.domain.model.IRACING_WINDOWS_READOUT_ITEM_KEYS
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator

internal class IracingWindowsDebugStateDetailViewModel(
    observeStatus: ObserveIracingWindowsStatusUseCase,
    observeTelemetry: ObserveIracingWindowsTelemetryUseCase,
    private val cardOrderUseCases: DebugStateCardOrderUseCases<IracingWindowsDebugStateCardKey>,
    private val requestDebugReadout: RequestDebugReadoutUseCase,
) : ViewModel() {
    private val readoutItemKeys = IRACING_WINDOWS_READOUT_ITEM_KEYS.filterIsInstance<ReadoutItemKey.TopLevel>()
    private val _selectedReadoutItemKey = MutableStateFlow(readoutItemKeys.first())
    private val _debugReadoutText = MutableStateFlow("")

    // ドラッグ操作中はローカルの並び順を即座に UI へ反映し、DataStore への保存は非同期で行う。
    private val cardOrderFlow =
        DebugStateCardOrderFlow(
            persistedOrder = cardOrderUseCases.observeKeys(),
            defaultOrder = IracingWindowsDebugStateCardKey.entries,
            resolveCardOrder = cardOrderUseCases.resolveCardOrder,
        )
    private val _cardOrder: StateFlow<List<IracingWindowsDebugStateCardKey>> =
        cardOrderFlow.order.stateIn(viewModelScope, SharingStarted.Eagerly, IracingWindowsDebugStateCardKey.entries)

    private val receivedState =
        combine(
            _cardOrder,
            observeStatus().orNullUnlessFresh(),
            observeTelemetry().orNullUnlessFresh(),
        ) { cardOrder, status, telemetry ->
            IracingWindowsDebugStateDetailUiState(
                status = status,
                flag = status?.let { IracingWindowsFlagData.fromSessionFlags(it.sessionFlags) },
                engineWarning = status?.let { IracingWindowsEngineWarningData.fromEngineWarnings(it.engineWarnings) },
                telemetry = telemetry,
                enabledCardKeys =
                    setOfNotNull(
                        IracingWindowsDebugStateCardKey.SIMULATOR,
                        IracingWindowsDebugStateCardKey.CONNECTION_SESSION.takeIf { status != null },
                        IracingWindowsDebugStateCardKey.FLAG.takeIf { status != null },
                        IracingWindowsDebugStateCardKey.VEHICLE.takeIf { telemetry != null },
                        IracingWindowsDebugStateCardKey.LAP.takeIf { telemetry != null },
                        IracingWindowsDebugStateCardKey.FUEL.takeIf { telemetry != null },
                        IracingWindowsDebugStateCardKey.TRACK_STATE.takeIf { status != null },
                        IracingWindowsDebugStateCardKey.CAR_LEFT_RIGHT.takeIf { status != null },
                        IracingWindowsDebugStateCardKey.ENGINE_WARNING.takeIf { status != null },
                        IracingWindowsDebugStateCardKey.INCIDENT.takeIf { status != null },
                    ),
                cardOrder = cardOrder,
            )
        }

    val uiState: StateFlow<IracingWindowsDebugStateDetailUiState> =
        combine(receivedState, _selectedReadoutItemKey, _debugReadoutText) { state, key, text ->
            state.copy(selectedReadoutItemKey = key, debugReadoutText = text)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), IracingWindowsDebugStateDetailUiState())

    fun selectReadoutItem(value: String) {
        val key = readoutItemKeys.find { it.value == value } ?: return
        _selectedReadoutItemKey.update { key }
    }

    fun updateDebugReadoutText(text: String) {
        _debugReadoutText.update { text }
    }

    fun requestReadout() {
        val text = _debugReadoutText.value
        if (text.isBlank()) return
        val request = DebugReadoutRequest(Simulator.IracingWindows, _selectedReadoutItemKey.value, text)
        viewModelScope.launchCapturingErrors { requestDebugReadout(request) }
    }

    fun moveCard(
        fromIndex: Int,
        toIndex: Int,
    ) {
        val newOrder = _cardOrder.value.toMutableList().apply { add(toIndex, removeAt(fromIndex)) }
        val save = cardOrderFlow.reorder(newOrder, cardOrderUseCases::saveKeys)
        viewModelScope.launchCapturingErrors { save() }
    }

    // 状態やテレメトリが届かなくても、並び順とシミュレーター情報は表示できるようにする。
    // 共有メモリの読み取りは 100ms 間隔で、iRacing が終了するか配信が止まると値が届かなくなる。
    // 最後に届いた値を表示し続けないよう、一定時間届かなければ未取得（null）へ戻す。
    @OptIn(ExperimentalCoroutinesApi::class)
    private fun <T : Any> Flow<T>.orNullUnlessFresh(): Flow<T?> =
        transformLatest<T, T?> { value ->
            emit(value)
            delay(STALE_TIMEOUT_MS)
            emit(null)
        }.onStart { emit(null) }

    private companion object {
        const val STALE_TIMEOUT_MS = 3_000L
    }
}
