package kurou.kodriver.feature.otherconsoleipdetail

import kurou.kodriver.domain.gt7ps5.model.GT7_PS5_UDP_PORT_DEFAULT
import kurou.kodriver.domain.serverconnection.model.DiscoveredConsole

/**
 * OtherConsoleIpDetail 画面の表示状態。
 */
public data class OtherConsoleIpDetailUiState(
    val inputAddress: String = "",
    val isInputValid: Boolean = true,
    val saveStatus: ConsoleIpSaveStatus = ConsoleIpSaveStatus.Idle,
    val selectedPort: Int = GT7_PS5_UDP_PORT_DEFAULT,
    val ps5SearchState: Ps5SearchState = Ps5SearchState.Hidden,
    val discoveredConsoles: List<DiscoveredConsole> = emptyList(),
    val isDiscoveryDialogVisible: Boolean = false,
    val selectedDiscoveredConsole: DiscoveredConsole? = null,
) {
    val saveFailed: Boolean get() = saveStatus == ConsoleIpSaveStatus.Failed
    val isSaved: Boolean get() = saveStatus == ConsoleIpSaveStatus.Saved
}

/** 保存操作の状態。同時に成り立たない組み合わせ（保存済みかつ失敗など）を作れないよう1つにまとめる。 */
public enum class ConsoleIpSaveStatus {
    /** 未保存、または保存の結果をまだ得ていない。 */
    Idle,

    /** 保存に失敗した。 */
    Failed,

    /** 保存に成功した。 */
    Saved,
}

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
