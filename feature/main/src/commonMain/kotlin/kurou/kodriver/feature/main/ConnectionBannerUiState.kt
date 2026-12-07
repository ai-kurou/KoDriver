package kurou.kodriver.feature.main

import kurou.kodriver.domain.model.SELECTED_SIMULATOR_DEFAULT
import kurou.kodriver.domain.model.Simulator

/**
 * ConnectionBannerVm 画面の表示状態。
 */
public data class ConnectionBannerVmUiState(
    val connectionStatus: ConnectionBannerVmStatus = ConnectionBannerVmStatus.UNCHECKED,
    val selectedSimulator: Simulator = SELECTED_SIMULATOR_DEFAULT,
) {
    val isGt7Ps5: Boolean get() = selectedSimulator is Simulator.Gt7Ps5
    val isAceWindows: Boolean get() = selectedSimulator is Simulator.AceWindows
    val isAcrWindows: Boolean get() = selectedSimulator is Simulator.AcrWindows
}

/**
 * ConnectionBannerVm の接続状態を表す表示用ステータス。
 */
public enum class ConnectionBannerVmStatus {
    UNCHECKED,
    CONNECTED,
    DISCONNECTED,
    IP_NOT_CONFIGURED,
}
