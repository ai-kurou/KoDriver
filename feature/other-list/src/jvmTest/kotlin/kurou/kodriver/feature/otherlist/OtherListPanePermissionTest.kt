package kurou.kodriver.feature.otherlist

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

class OtherListPanePermissionTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `許可状態の変更に追従して副テキストと設定案内を更新する`() {
        var granted by mutableStateOf(false)
        rule.setContent {
            OtherListPane(
                uiState =
                    OtherListUiState(
                        items = listOf(OtherListItemType.AccessLocalNetworkPermission),
                        accessLocalNetworkPermissionGranted = granted,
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
        rule.onNodeWithText("許可されていません").assertExists()
        rule.onNodeWithText("タップして許可").assertExists()
        rule.onNodeWithText("許可済み").assertDoesNotExist()

        rule.runOnIdle { granted = true }
        rule.onNodeWithText("許可済み").assertExists()
        rule.onNodeWithText("許可されていません").assertDoesNotExist()
        rule.onNodeWithText("タップして許可").assertDoesNotExist()

        rule.runOnIdle { granted = false }
        rule.onNodeWithText("許可されていません").assertExists()
        rule.onNodeWithText("タップして許可").assertExists()
        rule.onNodeWithText("許可済み").assertDoesNotExist()
    }

    @Test
    fun `ローカルネットワークへのアクセス許可項目をクリックすると項目クリックコールバックを呼ぶ`() {
        var clickedItem: OtherListItemType? = null

        rule.setContent {
            OtherListPane(
                uiState =
                    OtherListUiState(
                        items = listOf(OtherListItemType.AccessLocalNetworkPermission),
                    ),
                onItemClick = { clickedItem = it },
                onOverlayVisibleChange = {},
                onKeepScreenOnChange = {},
                onDynamicColorEnabledChange = {},
                onHapticFeedbackEnabledChange = {},
                onStartupEnabledChange = {},
                onAutoSwitchSimulatorEnabledChange = {},
            )
        }

        rule.onNode(hasText("ローカルネットワークへのアクセス許可")).performClick()

        assertEquals(OtherListItemType.AccessLocalNetworkPermission, clickedItem)
    }

    @Test
    fun `マイク権限の項目は許可状態に追従して副テキストを更新する`() {
        var granted by mutableStateOf(false)
        rule.setContent {
            OtherListPane(
                uiState =
                    OtherListUiState(
                        items = listOf(OtherListItemType.RecordAudioPermission),
                        recordAudioPermissionGranted = granted,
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
        rule.onNodeWithText("マイクの権限").assertExists()
        rule.onNodeWithText("許可されていません").assertExists()
        rule.onNodeWithText("タップして許可").assertExists()

        rule.runOnIdle { granted = true }
        rule.onNodeWithText("許可済み").assertExists()
        rule.onNodeWithText("タップして許可").assertDoesNotExist()
    }
}
