package kurou.kodriver.presentation

import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import kotlinx.coroutines.flow.MutableSharedFlow
import org.junit.Rule
import org.junit.Test

class ConnectionSnackbarEffectTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `初回チェック結果はスナックバーを表示しない`() {
        var simulatorId by mutableStateOf("lmu_windows")
        var isConnectionChecked by mutableStateOf(false)

        composeRule.setContent {
            val snackbarHostState = remember { SnackbarHostState() }
            ConnectionSnackbarEffect(
                selectedSimulatorId = simulatorId,
                isConnectionChecked = isConnectionChecked,
                isConnected = false,
                snackbarHostState = snackbarHostState,
                connectedMessage = CONNECTED_MESSAGE,
                disconnectedMessage = DISCONNECTED_MESSAGE,
            )
            SnackbarHost(hostState = snackbarHostState)
        }

        isConnectionChecked = true
        composeRule.waitForIdle()

        composeRule.onAllNodesWithText(DISCONNECTED_MESSAGE).assertCountEquals(0)
    }

    @Test
    fun `接続中に切断されると接続断メッセージを表示する`() {
        var simulatorId by mutableStateOf("lmu_windows")
        var isConnected by mutableStateOf(false)
        var isConnectionChecked by mutableStateOf(false)

        composeRule.setContent {
            val snackbarHostState = remember { SnackbarHostState() }
            ConnectionSnackbarEffect(
                selectedSimulatorId = simulatorId,
                isConnectionChecked = isConnectionChecked,
                isConnected = isConnected,
                snackbarHostState = snackbarHostState,
                connectedMessage = CONNECTED_MESSAGE,
                disconnectedMessage = DISCONNECTED_MESSAGE,
            )
            SnackbarHost(hostState = snackbarHostState)
        }

        isConnectionChecked = true
        composeRule.waitForIdle()
        isConnected = true
        composeRule.waitForIdle()

        composeRule.onAllNodesWithText(DISCONNECTED_MESSAGE).assertCountEquals(0)

        isConnected = false
        composeRule.waitForIdle()

        composeRule.onNodeWithText(DISCONNECTED_MESSAGE).assertIsDisplayed()
    }

    @Test
    fun `切断後に接続されると接続メッセージを表示する`() {
        var simulatorId by mutableStateOf("lmu_windows")
        var isConnected by mutableStateOf(false)

        composeRule.setContent {
            val snackbarHostState = remember { SnackbarHostState() }
            ConnectionSnackbarEffect(
                selectedSimulatorId = simulatorId,
                isConnectionChecked = true,
                isConnected = isConnected,
                snackbarHostState = snackbarHostState,
                connectedMessage = CONNECTED_MESSAGE,
                disconnectedMessage = DISCONNECTED_MESSAGE,
            )
            SnackbarHost(hostState = snackbarHostState)
        }

        composeRule.waitForIdle()
        composeRule.onAllNodesWithText(CONNECTED_MESSAGE).assertCountEquals(0)

        isConnected = true
        composeRule.waitForIdle()

        composeRule.onNodeWithText(CONNECTED_MESSAGE).assertIsDisplayed()
    }

    @Test
    fun `シミュレーターが切り替わって接続状態が変わってもスナックバーを表示しない`() {
        var simulatorId by mutableStateOf("lmu_windows")
        var isConnected by mutableStateOf(true)

        composeRule.setContent {
            val snackbarHostState = remember { SnackbarHostState() }
            ConnectionSnackbarEffect(
                selectedSimulatorId = simulatorId,
                isConnectionChecked = true,
                isConnected = isConnected,
                snackbarHostState = snackbarHostState,
                connectedMessage = CONNECTED_MESSAGE,
                disconnectedMessage = DISCONNECTED_MESSAGE,
            )
            SnackbarHost(hostState = snackbarHostState)
        }

        composeRule.waitForIdle()
        simulatorId = "ace_windows"
        isConnected = false
        composeRule.waitForIdle()

        composeRule.onAllNodesWithText(DISCONNECTED_MESSAGE).assertCountEquals(0)

        isConnected = true
        composeRule.waitForIdle()

        composeRule.onNodeWithText(CONNECTED_MESSAGE).assertIsDisplayed()
    }

    @Test
    fun `自動切り替えを通知するとスナックバーを表示する`() {
        val flow = MutableSharedFlow<String>(extraBufferCapacity = 1)

        composeRule.setContent {
            val snackbarHostState = remember { SnackbarHostState() }
            AutoSwitchedSnackbarEffect(autoSwitchedSimulatorId = flow, snackbarHostState = snackbarHostState)
            SnackbarHost(hostState = snackbarHostState)
        }

        composeRule.waitForIdle()
        flow.tryEmit("ace_windows")
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("ACE (Win)に切り替えました").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("ACE (Win)に切り替えました").assertIsDisplayed()
    }

    private companion object {
        const val CONNECTED_MESSAGE = "LMU (Win)に接続しました"
        const val DISCONNECTED_MESSAGE = "LMU (Win)との接続を待機しています"
    }
}
