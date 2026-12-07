package kurou.kodriver.presentation

import kurou.kodriver.app.shared.generated.resources.Res
import kurou.kodriver.app.shared.generated.resources.ace_connected
import kurou.kodriver.app.shared.generated.resources.ace_disconnected
import kurou.kodriver.app.shared.generated.resources.acr_connected
import kurou.kodriver.app.shared.generated.resources.acr_disconnected
import kurou.kodriver.app.shared.generated.resources.gt7_connected
import kurou.kodriver.app.shared.generated.resources.gt7_disconnected
import kurou.kodriver.app.shared.generated.resources.lmu_connected
import kurou.kodriver.app.shared.generated.resources.lmu_disconnected
import org.junit.Test
import kotlin.test.assertEquals

class ConnectionBannerSnackbarMessageTest {
    @Test
    fun `選択中のシミュレーターに応じた接続文言と切断文言を返す`() {
        listOf(
            Triple("GT7", Triple(true, false, false), Res.string.gt7_connected to Res.string.gt7_disconnected),
            Triple("ACE", Triple(false, true, false), Res.string.ace_connected to Res.string.ace_disconnected),
            Triple("ACR", Triple(false, false, true), Res.string.acr_connected to Res.string.acr_disconnected),
            Triple("LMU", Triple(false, false, false), Res.string.lmu_connected to Res.string.lmu_disconnected),
        ).forEach { (name, flags, expected) ->
            val (isGt7, isAceWindows, isAcrWindows) = flags
            assertEquals(
                expected.first,
                connectionBannerSnackbarConnectedMessageRes(isGt7, isAceWindows, isAcrWindows),
                "$name の接続文言",
            )
            assertEquals(
                expected.second,
                connectionBannerSnackbarDisconnectedMessageRes(isGt7, isAceWindows, isAcrWindows),
                "$name の切断文言",
            )
        }
    }
}
