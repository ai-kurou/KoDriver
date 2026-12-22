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
import org.junit.Test
import kotlin.test.assertEquals

class ConnectionBannerSnackbarMessageTest {
    @Test
    fun `選択中のシミュレーター種別に応じた接続文言と切断文言を返す`() {
        mapOf(
            ConnectionBannerSimulatorKind.GT7 to (Res.string.gt7_connected to Res.string.gt7_disconnected),
            ConnectionBannerSimulatorKind.ACE to (Res.string.ace_connected to Res.string.ace_disconnected),
            ConnectionBannerSimulatorKind.ACR to (Res.string.acr_connected to Res.string.acr_disconnected),
            ConnectionBannerSimulatorKind.IRACING to (Res.string.iracing_connected to Res.string.iracing_disconnected),
            ConnectionBannerSimulatorKind.LMU to (Res.string.lmu_connected to Res.string.lmu_disconnected),
        ).forEach { (kind, expected) ->
            assertEquals(expected.first, connectionBannerSnackbarConnectedMessageRes(kind), "$kind の接続文言")
            assertEquals(expected.second, connectionBannerSnackbarDisconnectedMessageRes(kind), "$kind の切断文言")
        }
    }

    @Test
    fun `自動切り替え先のシミュレーターIDに応じた文言を返す`() {
        mapOf(
            "gt7_ps5" to Res.string.auto_switched_gt7,
            "ace_windows" to Res.string.auto_switched_ace,
            "acr_windows" to Res.string.auto_switched_acr,
            "iracing_windows" to Res.string.auto_switched_iracing,
            "lmu_windows" to Res.string.auto_switched_lmu,
        ).forEach { (id, expected) ->
            assertEquals(expected, autoSwitchedSnackbarMessageRes(id), id)
        }
    }
}
