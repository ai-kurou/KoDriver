package kurou.kodriver.presentation

import kurou.kodriver.app.shared.generated.resources.Res
import kurou.kodriver.app.shared.generated.resources.ace_connected
import kurou.kodriver.app.shared.generated.resources.ace_disconnected
import kurou.kodriver.app.shared.generated.resources.acr_connected
import kurou.kodriver.app.shared.generated.resources.acr_disconnected
import kurou.kodriver.app.shared.generated.resources.auto_switched_ace
import kurou.kodriver.app.shared.generated.resources.auto_switched_acr
import kurou.kodriver.app.shared.generated.resources.auto_switched_gt7
import kurou.kodriver.app.shared.generated.resources.auto_switched_lmu
import kurou.kodriver.app.shared.generated.resources.gt7_connected
import kurou.kodriver.app.shared.generated.resources.gt7_disconnected
import kurou.kodriver.app.shared.generated.resources.lmu_connected
import kurou.kodriver.app.shared.generated.resources.lmu_disconnected
import org.jetbrains.compose.resources.StringResource

internal fun connectionBannerSnackbarConnectedMessageRes(
    isGt7: Boolean,
    isAceWindows: Boolean,
    isAcrWindows: Boolean,
): StringResource =
    when {
        isGt7 -> Res.string.gt7_connected
        isAceWindows -> Res.string.ace_connected
        isAcrWindows -> Res.string.acr_connected
        else -> Res.string.lmu_connected
    }

internal fun connectionBannerSnackbarDisconnectedMessageRes(
    isGt7: Boolean,
    isAceWindows: Boolean,
    isAcrWindows: Boolean,
): StringResource =
    when {
        isGt7 -> Res.string.gt7_disconnected
        isAceWindows -> Res.string.ace_disconnected
        isAcrWindows -> Res.string.acr_disconnected
        else -> Res.string.lmu_disconnected
    }

/** 自動切り替え先のシミュレーター ID に対応する、スナックバーの文言。 */
internal fun autoSwitchedSnackbarMessageRes(simulatorId: String): StringResource =
    when (simulatorId) {
        "gt7_ps5" -> Res.string.auto_switched_gt7
        "ace_windows" -> Res.string.auto_switched_ace
        "acr_windows" -> Res.string.auto_switched_acr
        else -> Res.string.auto_switched_lmu
    }
