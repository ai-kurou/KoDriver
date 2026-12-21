package kurou.kodriver.feature.otherserveripdetail

import kurou.kodriver.domain.serverconnection.model.DiscoveredServer

/**
 * OtherServerIpDetail 画面の表示状態。
 */
public data class OtherServerIpDetailUiState(
    val inputIp: String = "",
    val isInputValid: Boolean = true,
    val saveStatus: ServerIpSaveStatus = ServerIpSaveStatus.Idle,
    val discoveredServers: List<DiscoveredServer> = emptyList(),
    val isDiscoveryDialogVisible: Boolean = false,
    val selectedDiscoveredServer: DiscoveredServer? = null,
    val accessLocalNetworkPermissionGranted: Boolean = true,
) {
    val saveFailed: Boolean get() = saveStatus == ServerIpSaveStatus.Failed
    val isCheckingConnectivity: Boolean get() = saveStatus == ServerIpSaveStatus.Checking
    val connectivityWarning: Boolean get() = saveStatus == ServerIpSaveStatus.Unreachable
    val isSaved: Boolean get() = saveStatus == ServerIpSaveStatus.Saved
}

/** サーバーIPの保存操作の進行状態。同時に成り立たない状態を1つの型で排他的に表す。 */
public sealed interface ServerIpSaveStatus {
    /** 保存操作をしていない。 */
    public data object Idle : ServerIpSaveStatus

    /** 疎通確認中。 */
    public data object Checking : ServerIpSaveStatus

    /** 疎通確認でサーバーに届かなかった。確認のうえ、そのまま保存できる。 */
    public data object Unreachable : ServerIpSaveStatus

    /** 保存に失敗した。 */
    public data object Failed : ServerIpSaveStatus

    /** 保存が完了した。 */
    public data object Saved : ServerIpSaveStatus
}
