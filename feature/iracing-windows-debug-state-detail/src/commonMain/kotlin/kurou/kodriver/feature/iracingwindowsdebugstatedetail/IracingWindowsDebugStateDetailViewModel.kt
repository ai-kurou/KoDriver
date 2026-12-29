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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.flow.update
import kurou.kodriver.domain.debug.model.DebugReadoutRequest
import kurou.kodriver.domain.debug.usecase.DebugStateCardOrderFlow
import kurou.kodriver.domain.debug.usecase.DebugStateCardOrderUseCases
import kurou.kodriver.domain.debug.usecase.RequestDebugReadoutUseCase
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsEngineWarningData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsRemainingFuelLapsState
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsStatusData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsTelemetryData
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsRemainingFuelLapsReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsStatusUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsTelemetryUseCase
import kurou.kodriver.domain.launchCapturingErrors
import kurou.kodriver.domain.model.IRACING_WINDOWS_READOUT_ITEM_KEYS
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kotlin.time.Clock

internal class IracingWindowsDebugStateDetailViewModel(
    observeStatus: ObserveIracingWindowsStatusUseCase,
    observeTelemetry: ObserveIracingWindowsTelemetryUseCase,
    private val cardOrderUseCases: DebugStateCardOrderUseCases<IracingWindowsDebugStateCardKey>,
    private val requestDebugReadout: RequestDebugReadoutUseCase,
    private val determineRemainingFuelLaps: DetermineIracingWindowsRemainingFuelLapsReadoutUseCase,
    private val currentTimeMs: () -> Long = { Clock.System.now().toEpochMilliseconds() },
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

    // 消費量は Narrator の読み上げと同じ UseCase で求める。画面を開いている間の観測だけを使う。
    // 受信時刻はテレメトリの到着時に記録する。状態だけの更新で取り直すと、テレメトリの途絶を見逃す。
    private val readings =
        combine(
            observeStatus().orNullUnlessFresh(),
            observeTelemetry().map { it to currentTimeMs() }.orNullUnlessFresh(),
            ::Pair,
        ).scan(Readings()) { previous, (status, received) ->
            Readings(status, received?.first, nextFuelState(previous.fuelState, status, received))
        }

    private val receivedState =
        combine(_cardOrder, readings) { cardOrder, (status, telemetry, fuelState) ->
            IracingWindowsDebugStateDetailUiState(
                status = status,
                flag = status?.let { IracingWindowsFlagData.fromSessionFlags(it.sessionFlags) },
                engineWarning = status?.let { IracingWindowsEngineWarningData.fromEngineWarnings(it.engineWarnings) },
                telemetry = telemetry,
                fuelConsumptionLiters = fuelState.consumptionLiters,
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
                        IracingWindowsDebugStateCardKey.FFB_CLIPPING.takeIf { telemetry != null },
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

    // 閾値と有効状態は読み上げだけに関わるため、消費量の計算には渡さない。
    private fun nextFuelState(
        state: IracingWindowsRemainingFuelLapsState,
        status: IracingWindowsStatusData?,
        received: Pair<IracingWindowsTelemetryData, Long>?,
    ): IracingWindowsRemainingFuelLapsState {
        val (telemetry, receivedAtMs) = received ?: return state
        return determineRemainingFuelLaps
            .determineRemainingFuelLaps(state, telemetry, status, 0, emptyMap(), receivedAtMs)
            .state
    }

    private data class Readings(
        val status: IracingWindowsStatusData? = null,
        val telemetry: IracingWindowsTelemetryData? = null,
        val fuelState: IracingWindowsRemainingFuelLapsState = IracingWindowsRemainingFuelLapsState(),
    )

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
