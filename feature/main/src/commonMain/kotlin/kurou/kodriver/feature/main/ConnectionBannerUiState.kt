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
    /** 選択中のシミュレーターの種別。[Simulator] は sealed のため、追加時は網羅性チェックでここがコンパイルエラーになる。 */
    val simulatorKind: ConnectionBannerSimulatorKind
        get() =
            when (selectedSimulator) {
                Simulator.LmuWindows -> ConnectionBannerSimulatorKind.LMU
                Simulator.Gt7Ps5 -> ConnectionBannerSimulatorKind.GT7
                Simulator.AceWindows -> ConnectionBannerSimulatorKind.ACE
                Simulator.AcrWindows -> ConnectionBannerSimulatorKind.ACR
                Simulator.IracingWindows -> ConnectionBannerSimulatorKind.IRACING
            }
}

/**
 * 接続バナーの表示分岐に使うシミュレーター種別。app:shared が `:core:domain` に依存しないための表示用。
 */
public enum class ConnectionBannerSimulatorKind {
    LMU,
    GT7,
    ACE,
    ACR,
    IRACING,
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
