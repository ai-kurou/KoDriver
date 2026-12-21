package kurou.kodriver.feature.otherconsoleipdetail

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kurou.kodriver.domain.gt7ps5.model.GT7_PS5_UDP_PORT_DEFAULT
import kurou.kodriver.domain.serverconnection.model.DiscoveredConsole
import kurou.kodriver.domain.serverconnection.model.parseIpv4Octets

/** PS5 検索の進行状況。[isSearching] が false なら、検索を終えている（見つかった一覧は [consoles]）。 */
internal data class Ps5Discovery(
    val consoles: List<DiscoveredConsole> = emptyList(),
    val isSearching: Boolean = false,
)

/** 保存済みIPとUDPポート、操作状態、PS5 の検索結果から画面状態を合成する冷たい Flow。 */
internal class OtherConsoleIpDetailFlow(
    savedAddress: Flow<String?>,
    savedPort: Flow<Int>,
    mutableState: Flow<OtherConsoleIpDetailMutableState>,
    discovery: Flow<Ps5Discovery>,
    accessLocalNetworkPermissionGranted: Flow<Boolean>,
) {
    val initialUiState = OtherConsoleIpDetailUiState()

    val uiState: Flow<OtherConsoleIpDetailUiState> =
        combine(
            savedAddress,
            savedPort,
            mutableState,
            discovery,
            accessLocalNetworkPermissionGranted,
        ) { saved, port, m, found, permissionGranted ->
            val current = (m.userInput ?: saved).orEmpty()
            val selectedPort = m.userSelectedPort ?: port
            val searchState = ps5SearchState(selectedPort, permissionGranted, found)
            val isSaved = m.saveStatus == ConsoleIpSaveStatus.Saved
            OtherConsoleIpDetailUiState(
                inputAddress = current,
                isInputValid = current.isEmpty() || isValidConsoleIpAddress(current),
                saveStatus = m.saveStatus,
                selectedPort = selectedPort,
                ps5SearchState = searchState,
                discoveredConsoles = found.consoles,
                isDiscoveryDialogVisible =
                    searchState == Ps5SearchState.Found && !isSaved && !m.isDiscoveryDialogDismissed,
                selectedDiscoveredConsole = found.consoles.selected(m.selectedDiscoveredConsole),
            )
        }

    private fun ps5SearchState(
        selectedPort: Int,
        permissionGranted: Boolean,
        found: Ps5Discovery,
    ): Ps5SearchState =
        when {
            selectedPort != GT7_PS5_UDP_PORT_DEFAULT -> Ps5SearchState.Hidden
            !permissionGranted -> Ps5SearchState.PermissionRequired
            found.consoles.isNotEmpty() -> Ps5SearchState.Found
            found.isSearching -> Ps5SearchState.Searching
            else -> Ps5SearchState.NotFound
        }
}

/** 画面状態と保存操作で共通のIP形式判定。空入力は保存不可とする。 */
internal fun isValidConsoleIpAddress(ip: String): Boolean = parseIpv4Octets(ip) != null

/**
 * 選択中の PS5 を、今回の一覧にある同じ IPアドレスの PS5 として返す。一覧になければ先頭の PS5。
 * GT7 の確認結果などで一覧の中身が更新されても、選択を保てるよう IPアドレスで照合する。
 */
internal fun List<DiscoveredConsole>.selected(selected: DiscoveredConsole?): DiscoveredConsole? =
    firstOrNull { it.ipAddress == selected?.ipAddress } ?: firstOrNull()
