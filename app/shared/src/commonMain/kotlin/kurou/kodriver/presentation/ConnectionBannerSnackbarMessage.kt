package kurou.kodriver.presentation

import kurou.kodriver.app.shared.generated.resources.Res
import kurou.kodriver.app.shared.generated.resources.ace_connected
import kurou.kodriver.app.shared.generated.resources.ace_disconnected
import kurou.kodriver.app.shared.generated.resources.acr_connected
import kurou.kodriver.app.shared.generated.resources.acr_disconnected
import kurou.kodriver.app.shared.generated.resources.auto_switched_ace
import kurou.kodriver.app.shared.generated.resources.auto_switched_acr
import kurou.kodriver.app.shared.generated.resources.auto_switched_gt7
import kurou.kodriver.app.shared.generated.resources.auto_switched_iracing
import kurou.kodriver.app.shared.generated.resources.auto_switched_lmu
import kurou.kodriver.app.shared.generated.resources.gt7_connected
import kurou.kodriver.app.shared.generated.resources.gt7_disconnected
import kurou.kodriver.app.shared.generated.resources.iracing_connected
import kurou.kodriver.app.shared.generated.resources.iracing_disconnected
import kurou.kodriver.app.shared.generated.resources.lmu_connected
import kurou.kodriver.app.shared.generated.resources.lmu_disconnected
import kurou.kodriver.feature.main.ConnectionBannerSimulatorKind
import org.jetbrains.compose.resources.StringResource

internal fun connectionBannerSnackbarConnectedMessageRes(kind: ConnectionBannerSimulatorKind): StringResource =
    when (kind) {
        ConnectionBannerSimulatorKind.GT7 -> Res.string.gt7_connected
        ConnectionBannerSimulatorKind.ACE -> Res.string.ace_connected
        ConnectionBannerSimulatorKind.ACR -> Res.string.acr_connected
        ConnectionBannerSimulatorKind.IRACING -> Res.string.iracing_connected
        ConnectionBannerSimulatorKind.LMU -> Res.string.lmu_connected
    }

internal fun connectionBannerSnackbarDisconnectedMessageRes(kind: ConnectionBannerSimulatorKind): StringResource =
    when (kind) {
        ConnectionBannerSimulatorKind.GT7 -> Res.string.gt7_disconnected
        ConnectionBannerSimulatorKind.ACE -> Res.string.ace_disconnected
        ConnectionBannerSimulatorKind.ACR -> Res.string.acr_disconnected
        ConnectionBannerSimulatorKind.IRACING -> Res.string.iracing_disconnected
        ConnectionBannerSimulatorKind.LMU -> Res.string.lmu_disconnected
    }

/** 自動切り替え先のシミュレーター ID に対応する、スナックバーの文言。 */
internal fun autoSwitchedSnackbarMessageRes(simulatorId: String): StringResource =
    when (AppSimulator.fromId(simulatorId)) {
        AppSimulator.Gt7Ps5 -> Res.string.auto_switched_gt7
        AppSimulator.AceWindows -> Res.string.auto_switched_ace
        AppSimulator.AcrWindows -> Res.string.auto_switched_acr
        AppSimulator.IracingWindows -> Res.string.auto_switched_iracing
        AppSimulator.LmuWindows, null -> Res.string.auto_switched_lmu
    }
