package kurou.kodriver.feature.acrwindowsdebugstatedetail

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
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.flow.update
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsStageProgressUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsVehicleUseCase
import kurou.kodriver.domain.debug.usecase.DebugStateCardOrderFlow
import kurou.kodriver.domain.debug.usecase.DebugStateCardOrderUseCases
import kurou.kodriver.domain.launchCapturingErrors

internal class AcrWindowsDebugStateDetailViewModel(
    observeVehicle: ObserveAcrWindowsVehicleUseCase,
    observeStageProgress: ObserveAcrWindowsStageProgressUseCase,
    private val cardOrderUseCases: DebugStateCardOrderUseCases<AcrWindowsDebugStateCardKey>,
) : ViewModel() {
    // ドラッグ操作中はローカルの並び順を即座に UI へ反映し、DataStore への保存は非同期で行う。
    private val _localCardOrder = MutableStateFlow<List<AcrWindowsDebugStateCardKey>?>(null)
    private val _cardOrder: StateFlow<List<AcrWindowsDebugStateCardKey>> =
        DebugStateCardOrderFlow(
            persistedOrder = cardOrderUseCases.observeKeys(),
            localOrder = _localCardOrder,
            defaultOrder = AcrWindowsDebugStateCardKey.entries,
            resolveCardOrder = cardOrderUseCases.resolveCardOrder,
        ).order.stateIn(viewModelScope, SharingStarted.Eagerly, AcrWindowsDebugStateCardKey.entries)

    private val _receptionCount = MutableStateFlow(0L)

    // 受信が一定時間どれも届かなければ、途絶とみなして未取得の表示にする。
    // サーバーは値が変わらない間は再送しない配信があるため、配信ごとではなく全配信をまとめて判定する。
    @OptIn(ExperimentalCoroutinesApi::class)
    private val isReceiving: StateFlow<Boolean> =
        _receptionCount
            .transformLatest { count ->
                if (count == 0L) {
                    emit(false)
                } else {
                    emit(true)
                    delay(STALE_TIMEOUT_MS)
                    emit(false)
                }
            }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val uiState: StateFlow<AcrWindowsDebugStateDetailUiState> =
        combine(
            _cardOrder,
            observeVehicle().countReception().orNullUntilReceived(),
            observeStageProgress().countReception().orNullUntilReceived(),
            isReceiving,
        ) { cardOrder, latestVehicle, latestStageProgress, receiving ->
            val vehicle = latestVehicle.takeIf { receiving }
            val stageProgress = latestStageProgress.takeIf { receiving }
            AcrWindowsDebugStateDetailUiState(
                vehicle = vehicle,
                stageProgress = stageProgress,
                enabledCardKeys =
                    setOfNotNull(
                        AcrWindowsDebugStateCardKey.SIMULATOR,
                        AcrWindowsDebugStateCardKey.VEHICLE.takeIf { vehicle != null },
                        AcrWindowsDebugStateCardKey.BRAKE_TEMPERATURE.takeIf { vehicle != null },
                        AcrWindowsDebugStateCardKey.TYRE_PRESSURE.takeIf { vehicle != null },
                        AcrWindowsDebugStateCardKey.STAGE_PROGRESS.takeIf { stageProgress != null },
                    ),
                cardOrder = cardOrder,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AcrWindowsDebugStateDetailUiState())

    fun moveCard(
        fromIndex: Int,
        toIndex: Int,
    ) {
        val newOrder = _cardOrder.value.toMutableList().apply { add(toIndex, removeAt(fromIndex)) }
        _localCardOrder.update { newOrder }
        viewModelScope.launchCapturingErrors { cardOrderUseCases.saveKeys(newOrder) }
    }

    // 車両の状態やステージ進捗が届かなくても、並び順とシミュレーター情報は表示できるようにする。
    private fun <T> Flow<T>.countReception(): Flow<T> = onEach { _receptionCount.update { it + 1 } }

    private fun <T : Any> Flow<T>.orNullUntilReceived(): Flow<T?> = map<T, T?> { it }.onStart { emit(null) }

    private companion object {
        const val STALE_TIMEOUT_MS = 3_000L
    }
}
