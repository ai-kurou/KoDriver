package kurou.kodriver.feature.acewindowsdebugstatedetail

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
import kurou.kodriver.domain.model.ACE_WINDOWS_READOUT_ITEM_KEYS
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator

internal class AceWindowsDebugStateDetailViewModel(
    aceWindowsUseCases: AceWindowsDebugStateUseCases,
    cardOrderUseCases: DebugStateCardOrderUseCases<AceWindowsDebugStateCardKey>,
    private val requestDebugReadout: RequestDebugReadoutUseCase,
) : ViewModel() {
    private val _selectedReadoutItemKey =
        MutableStateFlow<ReadoutItemKey>(
            ACE_WINDOWS_READOUT_ITEM_KEYS.filterIsInstance<ReadoutItemKey.TopLevel>().first(),
        )
    private val _debugReadoutText = MutableStateFlow("")

    private val saveCardOrder = cardOrderUseCases::saveKeys
    private val _receivedCardKeys = MutableStateFlow(setOf(AceWindowsDebugStateCardKey.SIMULATOR))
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

    private val aceWindowsSource =
        AceWindowsDebugStateSource(
            scope = viewModelScope,
            useCases = aceWindowsUseCases,
            markCardsReceived = ::markCardsReceived,
        )

    // ドラッグ操作中はローカルの並び順を即座に UI へ反映し、DataStore への保存は非同期で行う。
    private val _localCardOrder = MutableStateFlow<List<AceWindowsDebugStateCardKey>?>(null)
    private val _cardOrder: StateFlow<List<AceWindowsDebugStateCardKey>> =
        DebugStateCardOrderFlow(
            persistedOrder = cardOrderUseCases.observeKeys(),
            localOrder = _localCardOrder,
            defaultOrder = defaultDebugStateCardOrder,
            resolveCardOrder = cardOrderUseCases.resolveCardOrder,
        ).order.stateIn(viewModelScope, SharingStarted.Eagerly, defaultDebugStateCardOrder)

    private val detailFlow =
        AceWindowsDebugStateDetailFlow(
            cardOrder = _cardOrder,
            receivedCardKeys =
                combine(_receivedCardKeys, isReceiving) { keys, receiving ->
                    if (receiving) keys else setOf(AceWindowsDebugStateCardKey.SIMULATOR)
                },
            aceWindows =
                combine(aceWindowsSource.state, isReceiving) { state, receiving ->
                    if (receiving) state else AceWindowsDebugState()
                },
            selectedReadoutItemKey = _selectedReadoutItemKey,
            debugReadoutText = _debugReadoutText,
        )

    private val _header: StateFlow<AceWindowsDebugStateDetailUiState> =
        detailFlow.header.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            AceWindowsDebugStateDetailUiState(),
        )

    val uiState: StateFlow<AceWindowsDebugStateDetailUiState> =
        detailFlow.uiState(_header).stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            AceWindowsDebugStateDetailUiState(),
        )

    fun selectReadoutItem(value: String) {
        val key =
            ACE_WINDOWS_READOUT_ITEM_KEYS.filterIsInstance<ReadoutItemKey.TopLevel>().find { it.value == value }
                ?: return
        _selectedReadoutItemKey.update { key }
    }

    fun updateDebugReadoutText(text: String) {
        _debugReadoutText.update { text }
    }

    fun requestReadout() {
        val text = _debugReadoutText.value
        if (text.isBlank()) return
        val request = DebugReadoutRequest(Simulator.AceWindows, _selectedReadoutItemKey.value, text)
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

    private fun markCardsReceived(cardKeys: Set<AceWindowsDebugStateCardKey>) {
        _receivedCardKeys.update { receivedCardKeys ->
            receivedCardKeys + cardKeys
        }
        _receptionCount.update { it + 1 }
    }

    private companion object {
        const val STALE_TIMEOUT_MS = 3_000L
    }
}
