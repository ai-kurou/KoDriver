package kurou.kodriver.feature.otherserveripdetail

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kurou.kodriver.domain.serverconnection.model.DiscoveredServer

/** 保存済みIP、操作状態、検出結果から画面状態を合成する冷たい Flow。 */
internal class OtherServerIpDetailFlow(
    savedIp: Flow<String?>,
    mutableState: Flow<OtherServerIpDetailMutableState>,
    discoveredServers: Flow<List<DiscoveredServer>>,
    accessLocalNetworkPermissionGranted: Flow<Boolean>,
    validateServerIpAddress: ValidateServerIpAddressUseCase,
) {
    val initialUiState = OtherServerIpDetailUiState()

    val uiState: Flow<OtherServerIpDetailUiState> =
        combine(
            savedIp,
            mutableState,
            discoveredServers,
            accessLocalNetworkPermissionGranted,
        ) { saved, m, discovered, permissionGranted ->
            val current = (m.userInput ?: saved).orEmpty()
            OtherServerIpDetailUiState(
                inputIp = current,
                isInputValid = current.isEmpty() || validateServerIpAddress(current),
                saveFailed = m.saveFailed,
                isCheckingConnectivity = m.isCheckingConnectivity,
                connectivityWarning = m.connectivityWarning,
                isSaved = m.isSaved,
                discoveredServers = discovered,
                accessLocalNetworkPermissionGranted = permissionGranted,
                isDiscoveryDialogVisible = !m.isSaved && discovered.isNotEmpty() && !m.isDiscoveryDialogDismissed,
                selectedDiscoveredServer = m.selectedDiscoveredServer ?: discovered.firstOrNull(),
            )
        }
}
