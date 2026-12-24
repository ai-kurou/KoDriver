package kurou.kodriver.feature.lmuwindowsdebugstatedetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.flow.update
import kurou.kodriver.domain.debug.model.DebugReadoutRequest
import kurou.kodriver.domain.debug.usecase.DebugStateCardOrderFlow
import kurou.kodriver.domain.debug.usecase.DebugStateCardOrderUseCases
import kurou.kodriver.domain.debug.usecase.RequestDebugReadoutUseCase
import kurou.kodriver.domain.launchCapturingErrors
import kurou.kodriver.domain.model.LMU_WINDOWS_READOUT_ITEM_KEYS
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kotlin.time.Clock

private const val SIDE_BY_SIDE_TICK_INTERVAL_MS = 100L

/** [LmuWindowsDebugStateDetailViewModel] の時間まわりの設定。テストで差し替えるため引数にまとめている。 */
internal data class LmuWindowsDebugStateDetailTimings(
    val currentTimeMs: () -> Long = { Clock.System.now().toEpochMilliseconds() },
    val sideBySideTickIntervalMs: Long = SIDE_BY_SIDE_TICK_INTERVAL_MS,
)

internal class LmuWindowsDebugStateDetailViewModel(
    lmuWindowsUseCases: LmuWindowsDebugStateUseCases,
    cardOrderUseCases: DebugStateCardOrderUseCases<LmuWindowsDebugStateCardKey>,
    private val requestDebugReadout: RequestDebugReadoutUseCase,
    private val timings: LmuWindowsDebugStateDetailTimings = LmuWindowsDebugStateDetailTimings(),
) : ViewModel() {
    private val _selectedReadoutItemKey =
        MutableStateFlow<ReadoutItemKey>(
            LMU_WINDOWS_READOUT_ITEM_KEYS.filterIsInstance<ReadoutItemKey.TopLevel>().first(),
        )
    private val _debugReadoutText = MutableStateFlow("")
    private val saveCardOrder = cardOrderUseCases::saveKeys
    private val _receivedCardKeys = MutableStateFlow(setOf(LmuWindowsDebugStateCardKey.SIMULATOR))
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

    private val lmuWindowsSource =
        LmuWindowsDebugStateSource(
            scope = viewModelScope,
            useCases = lmuWindowsUseCases,
            markCardsReceived = ::markCardsReceived,
            markPolledCardsReceived = ::addReceivedCards,
            currentTimeMs = timings.currentTimeMs,
            sideBySideTickIntervalMs = timings.sideBySideTickIntervalMs,
        )

    // ドラッグ操作中はローカルの並び順を即座に UI へ反映し、DataStore への保存は非同期で行う。
    private val _localCardOrder = MutableStateFlow<List<LmuWindowsDebugStateCardKey>?>(null)
    private val _cardOrder: StateFlow<List<LmuWindowsDebugStateCardKey>> =
        DebugStateCardOrderFlow(
            persistedOrder = cardOrderUseCases.observeKeys(),
            localOrder = _localCardOrder,
            defaultOrder = defaultDebugStateCardOrder,
            resolveCardOrder = cardOrderUseCases.resolveCardOrder,
        ).order.stateIn(viewModelScope, SharingStarted.Eagerly, defaultDebugStateCardOrder)

    private val detailFlow =
        LmuWindowsDebugStateDetailFlow(
            cardOrder = _cardOrder,
            receivedCardKeys =
                combine(_receivedCardKeys, isReceiving) { keys, receiving ->
                    if (receiving) keys else setOf(LmuWindowsDebugStateCardKey.SIMULATOR)
                },
            lmuWindows =
                combine(lmuWindowsSource.state, isReceiving) { state, receiving ->
                    if (receiving) state else LmuWindowsDebugState()
                },
            selectedReadoutItemKey = _selectedReadoutItemKey,
            debugReadoutText = _debugReadoutText,
        )
    private val _header: StateFlow<LmuWindowsDebugStateDetailUiState> =
        detailFlow.header.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            LmuWindowsDebugStateDetailUiState(),
        )
    val uiState: StateFlow<LmuWindowsDebugStateDetailUiState> =
        detailFlow.detail(_header).stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            LmuWindowsDebugStateDetailUiState(),
        )

    fun selectReadoutItem(value: String) {
        val key =
            LMU_WINDOWS_READOUT_ITEM_KEYS.filterIsInstance<ReadoutItemKey.TopLevel>().find { it.value == value }
                ?: return
        _selectedReadoutItemKey.update { key }
    }

    fun updateDebugReadoutText(text: String) {
        _debugReadoutText.update { text }
    }

    fun requestReadout() {
        val text = _debugReadoutText.value
        if (text.isBlank()) return
        val request = DebugReadoutRequest(Simulator.LmuWindows, _selectedReadoutItemKey.value, text)
        viewModelScope.launchCapturingErrors { requestDebugReadout(request) }
    }

    fun moveCard(
        fromIndex: Int,
        toIndex: Int,
    ) {
        val newOrder = _cardOrder.value.toMutableList().apply { add(toIndex, removeAt(fromIndex)) }
        _localCardOrder.update { newOrder }
        viewModelScope.launchCapturingErrors { saveCardOrder(newOrder) }
    }

    private fun markCardsReceived(cardKeys: Set<LmuWindowsDebugStateCardKey>) {
        addReceivedCards(cardKeys)
        _receptionCount.update { it + 1 }
    }

    private fun addReceivedCards(cardKeys: Set<LmuWindowsDebugStateCardKey>) {
        _receivedCardKeys.update { receivedCardKeys ->
            receivedCardKeys + cardKeys
        }
    }

    private companion object {
        const val STALE_TIMEOUT_MS = 3_000L
    }
}
