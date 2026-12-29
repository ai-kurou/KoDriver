package kurou.kodriver.feature.otherlist

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class OtherListPaneServerIpTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `保存済みIPアドレスを表示する`() {
        assertServerIpLabel("192.168.1.100", "192.168.1.100")
    }

    @Test
    fun `IPアドレスがない場合は未設定を表示する`() {
        assertServerIpLabel(null, "未設定")
    }

    @Test
    fun `ServerIp項目にゲーム名タグを表示する`() {
        assertGameTags(isSelected = false)
    }

    @Test
    fun `選択中のServerIp項目にゲーム名タグを表示する`() {
        assertGameTags(isSelected = true)
    }

    private fun assertGameTags(isSelected: Boolean) {
        rule.setContent {
            OtherListPane(
                uiState =
                    OtherListUiState(
                        items = listOf(OtherListItemType.ServerIp),
                        selectedItem = if (isSelected) OtherListItemType.ServerIp else null,
                    ),
                onItemClick = {},
                onOverlayVisibleChange = {},
                onKeepScreenOnChange = {},
                onDynamicColorEnabledChange = {},
                onHapticFeedbackEnabledChange = {},
                onStartupEnabledChange = {},
                onAutoSwitchSimulatorEnabledChange = {},
            )
        }

        rule.onAllNodesWithText("LMU (Win)").assertCountEquals(1)
        rule.onNode(hasText("Windows版KoDriverへ接続するIPアドレス") and hasText("LMU (Win)")).assertIsDisplayed()
        rule.onAllNodesWithText("ACE (Win)").assertCountEquals(1)
        rule.onNode(hasText("Windows版KoDriverへ接続するIPアドレス") and hasText("ACE (Win)")).assertIsDisplayed()
        rule.onAllNodesWithText("ACR (Win)").assertCountEquals(1)
        rule.onNode(hasText("Windows版KoDriverへ接続するIPアドレス") and hasText("ACR (Win)")).assertIsDisplayed()
        rule.onAllNodesWithText("GT7").assertCountEquals(0)

        val lmu = tagBounds("LMU (Win)")
        val ace = tagBounds("ACE (Win)")
        val acr = tagBounds("ACR (Win)")
        assertEquals(lmu.top, ace.top)
        assertEquals(lmu.top, acr.top)
        assertTrue(lmu.right < ace.left)
        assertTrue(ace.right < acr.left)
    }

    @Test
    fun `AutoSwitchSimulator項目にゲーム名タグを説明文の下に横並びで表示する`() {
        rule.setContent {
            OtherListPane(
                uiState = OtherListUiState(items = listOf(OtherListItemType.AutoSwitchSimulator)),
                onItemClick = {},
                onOverlayVisibleChange = {},
                onKeepScreenOnChange = {},
                onDynamicColorEnabledChange = {},
                onHapticFeedbackEnabledChange = {},
                onStartupEnabledChange = {},
                onAutoSwitchSimulatorEnabledChange = {},
            )
        }

        rule.onAllNodesWithText("LMU (Win)").assertCountEquals(1)
        rule.onAllNodesWithText("ACE (Win)").assertCountEquals(1)
        rule.onAllNodesWithText("ACR (Win)").assertCountEquals(1)
        rule.onAllNodesWithText("GT7").assertCountEquals(0)
        assertTrue(tagBounds("LMU (Win)").right < tagBounds("ACE (Win)").left)
    }

    @Test
    fun `SharedMemoryPollingInterval項目に保存中の間隔とゲーム名タグを表示する`() {
        rule.setContent {
            OtherListPane(
                uiState =
                    OtherListUiState(
                        items = listOf(OtherListItemType.SharedMemoryPollingInterval),
                        sharedMemoryPollingIntervalMs = 50L,
                    ),
                onItemClick = {},
                onOverlayVisibleChange = {},
                onKeepScreenOnChange = {},
                onDynamicColorEnabledChange = {},
                onHapticFeedbackEnabledChange = {},
                onStartupEnabledChange = {},
                onAutoSwitchSimulatorEnabledChange = {},
            )
        }

        rule.onNodeWithText("共有メモリの読み出し間隔").assertExists()
        rule.onNodeWithText("50ms").assertExists()
        rule.onAllNodesWithText("LMU (Win)").assertCountEquals(1)
    }

    private fun tagBounds(text: String) = rule.onNodeWithText(text, useUnmergedTree = true).getBoundsInRoot()

    private fun assertServerIpLabel(
        serverIp: String?,
        label: String,
    ) {
        rule.setContent {
            OtherListPane(
                uiState =
                    OtherListUiState(
                        items = listOf(OtherListItemType.Voice, OtherListItemType.ServerIp),
                        serverIp = serverIp,
                    ),
                onItemClick = {},
                onOverlayVisibleChange = {},
                onKeepScreenOnChange = {},
                onDynamicColorEnabledChange = {},
                onHapticFeedbackEnabledChange = {},
                onStartupEnabledChange = {},
                onAutoSwitchSimulatorEnabledChange = {},
            )
        }

        rule.onAllNodesWithText(label).assertCountEquals(1)
        rule.onNode(hasText("Windows版KoDriverへ接続するIPアドレス") and hasText(label)).assertIsDisplayed()
        rule.onNode(hasText("読み上げ音声") and hasText(label)).assertDoesNotExist()
    }
}
