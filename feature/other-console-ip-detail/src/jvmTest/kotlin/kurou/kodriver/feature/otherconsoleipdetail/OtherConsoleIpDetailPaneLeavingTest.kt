package kurou.kodriver.feature.otherconsoleipdetail

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.mockk.mockk
import kurou.kodriver.domain.serverconnection.model.DiscoveredConsole
import kurou.kodriver.domain.serverconnection.model.DiscoveredConsoleStatus
import org.junit.Rule
import org.junit.Test

/** 画面を離れる間に、PS5 の選択ダイアログが一瞬出ないことを確かめる。 */
class OtherConsoleIpDetailPaneLeavingTest {
    @get:Rule
    val rule = createComposeRule()

    private val haptic: HapticFeedback = mockk(relaxUnitFun = true)

    @Test
    fun `戻るボタンで離れた後は、選択ダイアログの表示条件が戻っても出さない`() {
        assertDialogStaysClosedWhileLeaving(isSaved = false) {
            rule.onNode(hasContentDescription("戻る")).performClick()
        }
    }

    @Test
    fun `保存して離れた後は、選択ダイアログの表示条件が戻っても出さない`() {
        assertDialogStaysClosedWhileLeaving(isSaved = true) {}
    }

    /** 離れる操作で onDismiss が状態を初期化し、ダイアログの表示条件が戻っても、ダイアログを出さないことを確かめる。 */
    private fun assertDialogStaysClosedWhileLeaving(
        isSaved: Boolean,
        leave: () -> Unit,
    ) {
        val consoles = listOf(DiscoveredConsole("PS5-001", "192.168.1.20", DiscoveredConsoleStatus.Ready))
        val closed =
            OtherConsoleIpDetailUiState(
                inputAddress = "192.168.1.20",
                isInputValid = true,
                ps5SearchState = Ps5SearchState.Found,
                discoveredConsoles = consoles,
                selectedDiscoveredConsole = consoles.first(),
            )
        val uiState =
            mutableStateOf(
                closed.copy(saveStatus = if (isSaved) ConsoleIpSaveStatus.Saved else ConsoleIpSaveStatus.Idle),
            )
        rule.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides haptic) {
                OtherConsoleIpDetailPaneContent(
                    uiState = uiState.value,
                    onDismiss = { uiState.value = closed.copy(isDiscoveryDialogVisible = true) },
                )
            }
        }
        leave()
        rule.waitForIdle()

        rule.onNodeWithText("PS5を選択").assertDoesNotExist()
    }
}
