package kurou.kodriver.feature.otherconsoleipdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kurou.kodriver.domain.gt7ps5.model.GT7_PS5_UDP_PORT_DEFAULT
import kurou.kodriver.domain.gt7ps5.usecase.ObserveGt7Ps5UdpPortUseCase
import kurou.kodriver.domain.gt7ps5.usecase.SaveGt7Ps5UdpPortUseCase
import kurou.kodriver.domain.runCapturingErrorsOrNull
import kurou.kodriver.domain.serverconnection.model.DiscoveredConsole
import kurou.kodriver.domain.serverconnection.usecase.CheckAccessLocalNetworkPermissionGrantedUseCase
import kurou.kodriver.domain.serverconnection.usecase.DiscoverPs5ConsolesUseCase
import kurou.kodriver.domain.serverconnection.usecase.ObserveConsoleAddressUseCase
import kurou.kodriver.domain.serverconnection.usecase.SaveConsoleAddressUseCase

@OptIn(ExperimentalCoroutinesApi::class)
internal class OtherConsoleIpDetailViewModel(
    observeConsoleAddress: ObserveConsoleAddressUseCase,
    private val saveConsoleAddress: SaveConsoleAddressUseCase,
    observeGt7Ps5UdpPort: ObserveGt7Ps5UdpPortUseCase,
    private val saveGt7Ps5UdpPort: SaveGt7Ps5UdpPortUseCase,
    private val discoverPs5Consoles: DiscoverPs5ConsolesUseCase,
    private val checkAccessLocalNetworkPermissionGranted: CheckAccessLocalNetworkPermissionGrantedUseCase,
) : ViewModel() {
    private val savedAddress: StateFlow<String?> =
        observeConsoleAddress()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

    // 保存済みポートの読み込み前は null。読み込み前の既定値で PS5 検索を始めないために区別する
    private val loadedSavedPort: StateFlow<Int?> =
        observeGt7Ps5UdpPort()
            .map<Int, Int?> { it }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val savedPort: Flow<Int> = loadedSavedPort.map { it ?: GT7_PS5_UDP_PORT_DEFAULT }

    private val _mutable: MutableStateFlow<OtherConsoleIpDetailMutableState> =
        MutableStateFlow(OtherConsoleIpDetailMutableState())

    private val accessLocalNetworkPermissionGranted = MutableStateFlow(checkAccessLocalNetworkPermissionGranted())

    // pane が画面に表示されている間だけ購読され、PS5 の検索が開始・停止する。
    // ゲーム機に直接接続するポートを選んでいて、ローカルネットワークの許可がある間だけ検索する。
    // ポートの選び直しや「もう一度検索」で検索をやり直す
    private val discovery: StateFlow<Ps5Discovery> =
        combine(
            loadedSavedPort,
            _mutable,
            accessLocalNetworkPermissionGranted,
        ) { saved, m, granted ->
            val port = m.userSelectedPort ?: saved
            val shouldSearch = granted && port == GT7_PS5_UDP_PORT_DEFAULT
            shouldSearch to m.searchRequestCount
        }.distinctUntilChanged()
            .flatMapLatest { (shouldSearch, _) -> if (shouldSearch) searchPs5() else flowOf(Ps5Discovery()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Ps5Discovery(isSearching = true))

    private fun searchPs5(): Flow<Ps5Discovery> =
        flow {
            emit(Ps5Discovery(isSearching = true))
            var found = emptyList<DiscoveredConsole>()
            discoverPs5Consoles().collect {
                found = it
                emit(Ps5Discovery(consoles = it, isSearching = true))
            }
            emit(Ps5Discovery(consoles = found, isSearching = false))
        }

    private val detailFlow =
        OtherConsoleIpDetailFlow(
            savedAddress = savedAddress,
            savedPort = savedPort,
            mutableState = _mutable,
            discovery = discovery,
            accessLocalNetworkPermissionGranted = accessLocalNetworkPermissionGranted,
        )

    val uiState: StateFlow<OtherConsoleIpDetailUiState> =
        detailFlow.uiState.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), detailFlow.initialUiState)

    fun onAddressChanged(address: String) {
        // 数字入力向けキーボードは、IME や地域設定によって区切りが `,` になるため `.` として扱う
        _mutable.update { it.copy(userInput = address.replace(',', '.')) }
    }

    fun onPortSelected(port: Int) {
        _mutable.update { it.copy(userSelectedPort = port, isDiscoveryDialogDismissed = false) }
    }

    /** 画面が前面に戻るたびに権限を確認し直す。権限の要求ダイアログや設定画面から戻った直後に検索を始めるため。 */
    fun onResumed() {
        accessLocalNetworkPermissionGranted.value = checkAccessLocalNetworkPermissionGranted()
    }

    fun onDiscoveredConsoleSelected(console: DiscoveredConsole) {
        _mutable.update { it.copy(selectedDiscoveredConsole = console) }
    }

    fun onDiscoveryDialogConfirm() {
        val console = discovery.value.consoles.selected(_mutable.value.selectedDiscoveredConsole) ?: return
        _mutable.update { it.copy(userInput = console.ipAddress, isDiscoveryDialogDismissed = true) }
    }

    fun onDiscoveryDialogDismiss() {
        _mutable.update { it.copy(isDiscoveryDialogDismissed = true) }
    }

    fun onShowDiscoveredConsoles() {
        _mutable.update { it.copy(isDiscoveryDialogDismissed = false) }
    }

    /** 見つからなかったときに、もう一度 PS5 を検索する。 */
    fun onRetrySearch() {
        _mutable.update { it.copy(searchRequestCount = it.searchRequestCount + 1, isDiscoveryDialogDismissed = false) }
    }

    fun onSave() {
        val address = _mutable.value.userInput ?: savedAddress.value.orEmpty()
        if (!isValidConsoleIpAddress(address)) return
        if (_mutable.value.saveStatus == ConsoleIpSaveStatus.Saved) return
        val port = _mutable.value.userSelectedPort ?: loadedSavedPort.value ?: GT7_PS5_UDP_PORT_DEFAULT
        viewModelScope.launch {
            val result =
                runCapturingErrorsOrNull {
                    saveConsoleAddress(address)
                    saveGt7Ps5UdpPort(port)
                    true
                }
            _mutable.update {
                // 保存済みの結果は、重なって走った別の保存の失敗で上書きしない
                if (it.saveStatus == ConsoleIpSaveStatus.Saved) {
                    it
                } else {
                    it.copy(saveStatus = if (result != null) ConsoleIpSaveStatus.Saved else ConsoleIpSaveStatus.Failed)
                }
            }
        }
    }

    fun onDismiss() {
        _mutable.update { OtherConsoleIpDetailMutableState() }
    }
}

internal data class OtherConsoleIpDetailMutableState(
    val userInput: String? = null,
    val saveStatus: ConsoleIpSaveStatus = ConsoleIpSaveStatus.Idle,
    val userSelectedPort: Int? = null,
    val isDiscoveryDialogDismissed: Boolean = false,
    val selectedDiscoveredConsole: DiscoveredConsole? = null,
    val searchRequestCount: Int = 0,
)
