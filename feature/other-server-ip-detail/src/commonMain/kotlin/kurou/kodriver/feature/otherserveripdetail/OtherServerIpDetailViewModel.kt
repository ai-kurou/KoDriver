package kurou.kodriver.feature.otherserveripdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kurou.kodriver.domain.launchCapturingErrors
import kurou.kodriver.domain.serverconnection.model.DiscoveredServer
import kurou.kodriver.domain.serverconnection.usecase.CheckAccessLocalNetworkPermissionGrantedUseCase
import kurou.kodriver.domain.serverconnection.usecase.DiscoverWindowsServersUseCase
import kurou.kodriver.domain.serverconnection.usecase.ObserveServerIpUseCase

@OptIn(ExperimentalCoroutinesApi::class)
internal class OtherServerIpDetailViewModel(
    observeServerIp: ObserveServerIpUseCase,
    validateServerIpAddress: ValidateServerIpAddressUseCase,
    private val saveServerIpWithConnectivityCheck: SaveServerIpWithConnectivityCheckUseCase,
    private val discoverWindowsServers: DiscoverWindowsServersUseCase,
    private val checkAccessLocalNetworkPermissionGranted: CheckAccessLocalNetworkPermissionGrantedUseCase,
) : ViewModel() {
    private val savedIp: StateFlow<String?> =
        observeServerIp()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

    private val accessLocalNetworkPermissionGranted = MutableStateFlow(checkAccessLocalNetworkPermissionGranted())

    // pane が画面に表示されている間だけ購読され、mDNS 検出が開始・停止する
    // （アプリ起動時ではなく WhileSubscribed により uiState の収集タイミングに連動する）。
    // ローカルネットワークの権限がない間は検出を始めず、許可されたときに検出を始める
    private val discoveredServers: StateFlow<List<DiscoveredServer>> =
        accessLocalNetworkPermissionGranted
            .flatMapLatest { granted -> if (granted) discoverWindowsServers() else flowOf(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _mutable: MutableStateFlow<OtherServerIpDetailMutableState> =
        MutableStateFlow(OtherServerIpDetailMutableState())

    private val detailFlow =
        OtherServerIpDetailFlow(
            savedIp = savedIp,
            mutableState = _mutable,
            discoveredServers = discoveredServers,
            accessLocalNetworkPermissionGranted = accessLocalNetworkPermissionGranted,
            validateServerIpAddress = validateServerIpAddress,
        )

    val uiState: StateFlow<OtherServerIpDetailUiState> =
        detailFlow.uiState.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), detailFlow.initialUiState)

    /** 画面が前面に戻るたびに権限を確認し直す。権限の要求ダイアログや設定画面から戻った直後に検出を始めるため。 */
    fun onResumed() {
        accessLocalNetworkPermissionGranted.value = checkAccessLocalNetworkPermissionGranted()
    }

    fun onIpChanged(ip: String) {
        // 数字入力向けキーボードは、IME や地域設定によって区切りが `,` になるため `.` として扱う
        _mutable.update { it.copy(userInput = ip.replace(',', '.'), saveStatus = it.saveStatus.resetWarning()) }
    }

    fun onDiscoveredServerSelected(server: DiscoveredServer) {
        _mutable.update { it.copy(selectedDiscoveredServer = server) }
    }

    fun onDiscoveryDialogConfirm() {
        val server = _mutable.value.selectedDiscoveredServer ?: discoveredServers.value.firstOrNull() ?: return
        _mutable.update {
            it.copy(
                userInput = server.ipAddress,
                isDiscoveryDialogDismissed = true,
                saveStatus = it.saveStatus.resetWarning(),
            )
        }
    }

    fun onDiscoveryDialogDismiss() {
        _mutable.update { it.copy(isDiscoveryDialogDismissed = true) }
    }

    fun onShowDiscoveredServers() {
        _mutable.update { it.copy(isDiscoveryDialogDismissed = false) }
    }

    fun onSave() {
        save(checkConnectivity = true)
    }

    fun onSaveAnyway() {
        save(checkConnectivity = false)
    }

    private fun save(checkConnectivity: Boolean) {
        // 確認中は二重実行を避ける。保存済みは画面遷移待ちなので、再保存で結果を上書きさせない
        val current = _mutable.value.saveStatus
        if (current == ServerIpSaveStatus.Checking || current == ServerIpSaveStatus.Saved) return
        val ip = (_mutable.value.userInput ?: savedIp.value).orEmpty()
        // 接続警告を承知で保存した場合に失敗しても、警告（このまま保存）の選択肢を残す
        val failureStatus = if (checkConnectivity) ServerIpSaveStatus.Failed else ServerIpSaveStatus.Unreachable
        viewModelScope.launchCapturingErrors {
            _mutable.update { it.copy(saveStatus = ServerIpSaveStatus.Checking) }
            try {
                applySaveResult(saveServerIpWithConnectivityCheck(ip, checkConnectivity), failureStatus)
            } finally {
                _mutable.update { it.copy(saveStatus = it.saveStatus.finishChecking()) }
            }
        }
    }

    fun onDismiss() {
        _mutable.update { OtherServerIpDetailMutableState() }
    }

    private fun applySaveResult(
        result: SaveServerIpResult,
        failureStatus: ServerIpSaveStatus,
    ) {
        when (result) {
            SaveServerIpResult.Saved -> _mutable.update { it.copy(saveStatus = ServerIpSaveStatus.Saved) }
            SaveServerIpResult.Unreachable -> _mutable.update { it.copy(saveStatus = ServerIpSaveStatus.Unreachable) }
            SaveServerIpResult.SaveFailed -> _mutable.update { it.copy(saveStatus = failureStatus) }
            SaveServerIpResult.InvalidIp -> Unit
        }
    }
}

internal data class OtherServerIpDetailMutableState(
    val userInput: String? = null,
    val saveStatus: ServerIpSaveStatus = ServerIpSaveStatus.Idle,
    val isDiscoveryDialogDismissed: Boolean = false,
    val selectedDiscoveredServer: DiscoveredServer? = null,
)

/** 入力が変わったら、未保存のまま残る警告・失敗の表示だけを消す。確認中・保存済みは維持する。 */
private fun ServerIpSaveStatus.resetWarning(): ServerIpSaveStatus =
    when (this) {
        ServerIpSaveStatus.Unreachable, ServerIpSaveStatus.Failed -> ServerIpSaveStatus.Idle
        else -> this
    }

/** 確認中のまま終わった場合（結果が反映されなかった場合）だけ待機状態へ戻す。 */
private fun ServerIpSaveStatus.finishChecking(): ServerIpSaveStatus =
    if (this == ServerIpSaveStatus.Checking) ServerIpSaveStatus.Idle else this
