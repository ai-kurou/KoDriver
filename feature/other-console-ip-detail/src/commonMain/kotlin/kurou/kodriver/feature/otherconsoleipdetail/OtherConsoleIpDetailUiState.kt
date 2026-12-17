package kurou.kodriver.feature.otherconsoleipdetail

import kurou.kodriver.domain.gt7ps5.model.GT7_PS5_UDP_PORT_DEFAULT
import kurou.kodriver.domain.serverconnection.model.DiscoveredConsole

/**
 * OtherConsoleIpDetail 画面の表示状態。
 */
public data class OtherConsoleIpDetailUiState(
    val inputAddress: String = "",
    val isInputValid: Boolean = true,
    val saveFailed: Boolean = false,
    val isSaved: Boolean = false,
    val selectedPort: Int = GT7_PS5_UDP_PORT_DEFAULT,
    val ps5SearchState: Ps5SearchState = Ps5SearchState.Hidden,
    val discoveredConsoles: List<DiscoveredConsole> = emptyList(),
    val isDiscoveryDialogVisible: Boolean = false,
    val selectedDiscoveredConsole: DiscoveredConsole? = null,
)

/** LAN 内の PS5 検索の状態。ゲーム機に直接接続するポートを選んでいるときだけ検索する。 */
public enum class Ps5SearchState {
    /** 検索しない（SimHub 経由のポートを選んでいる）。 */
    Hidden,

    /** ローカルネットワークの許可がなく、検索できない。 */
    PermissionRequired,

    /** 検索中で、まだ見つかっていない。 */
    Searching,

    /** 1台以上見つかった。 */
    Found,

    /** 検索を終えたが、見つからなかった。 */
    NotFound,
}
