package kurou.kodriver.feature.serverconnection

import kurou.kodriver.domain.model.SELECTED_SIMULATOR_DEFAULT
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.serverconnection.usecase.KoDriverServerConnectionStatus

/**
 * ServerConnection 画面の表示状態。
 */
public data class ServerConnectionUiState(
    val connectionStatus: KoDriverServerConnectionStatus = KoDriverServerConnectionStatus.NOT_CONFIGURED,
    val selectedSimulator: Simulator = SELECTED_SIMULATOR_DEFAULT,
    val serverVersion: String? = null,
    val showVersionMismatchBottomSheet: Boolean = false,
    val appVersion: String = "",
) {
    val requiresKoDriverServer: Boolean get() = selectedSimulator.requiresKoDriverServer
    val isConnected: Boolean get() = connectionStatus == KoDriverServerConnectionStatus.CONNECTED
    val isConnectionChecked: Boolean
        get() =
            connectionStatus != KoDriverServerConnectionStatus.NOT_CONFIGURED &&
                connectionStatus != KoDriverServerConnectionStatus.CHECKING
}
