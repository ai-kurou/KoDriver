package kurou.kodriver.feature.otherlist

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import org.junit.Rule
import org.junit.Test

class OtherListPaneConsoleAddressTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `ゲーム機のIPアドレスとポートを表示し、未設定や空のときはポートを表示せず未設定を表示する`() {
        val cases =
            listOf(
                Triple("192.168.1.100", 33740, "192.168.1.100:33740"),
                Triple("192.168.1.100", 33741, "192.168.1.100:33741"),
                Triple(null, 33740, "未設定"),
                Triple("", 33741, "未設定"),
            )
        val caseIndex =
            setPaneCases(
                cases.map { (address, port, _) ->
                    OtherListUiState(
                        items = listOf(OtherListItemType.Voice, OtherListItemType.ConsoleIp),
                        consoleAddress = address,
                        consolePort = port,
                    )
                },
            )
        cases.forEachIndexed { index, (_, _, label) ->
            rule.runOnIdle { caseIndex.value = index }
            withCaseName(label) {
                rule.onAllNodesWithText(label).assertCountEquals(1)
                rule.onNode(hasText("ゲーム機・SimHubへ接続するIPアドレス") and hasText(label)).assertIsDisplayed()
                rule.onNode(hasText("読み上げ音声") and hasText(label)).assertDoesNotExist()
            }
        }
    }

    @Test
    fun `ConsoleIp項目にゲーム名タグを表示する`() {
        assertGameTags(isSelected = false)
    }

    @Test
    fun `選択中のConsoleIp項目にゲーム名タグを表示する`() {
        assertGameTags(isSelected = true)
    }

    private fun assertGameTags(isSelected: Boolean) {
        rule.setContent {
            OtherListPane(
                uiState =
                    OtherListUiState(
                        items = listOf(OtherListItemType.ConsoleIp),
                        selectedItem = if (isSelected) OtherListItemType.ConsoleIp else null,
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

        rule.onAllNodesWithText("GT7").assertCountEquals(1)
        rule.onNode(hasText("ゲーム機・SimHubへ接続するIPアドレス") and hasText("GT7")).assertIsDisplayed()
        rule.onAllNodesWithText("LMU (Win)").assertCountEquals(0)
        rule.onAllNodesWithText("ACE (Win)").assertCountEquals(0)
    }

    /** ケースごとに Pane を作り直し、表示状態を検証できるよう key で区切る */
    private fun setPaneCases(uiStates: List<OtherListUiState>): MutableState<Int> {
        val caseIndex = mutableStateOf(0)
        rule.setContent {
            key(caseIndex.value) {
                OtherListPane(
                    uiState = uiStates[caseIndex.value],
                    onItemClick = {},
                    onOverlayVisibleChange = {},
                    onKeepScreenOnChange = {},
                    onDynamicColorEnabledChange = {},
                    onHapticFeedbackEnabledChange = {},
                    onStartupEnabledChange = {},
                    onAutoSwitchSimulatorEnabledChange = {},
                )
            }
        }
        return caseIndex
    }
}

/** Compose の assert はメッセージを渡せないため、失敗時にどのケースか分かるようケース名を付けて投げ直す */
private inline fun withCaseName(
    name: String,
    block: () -> Unit,
) {
    try {
        block()
    } catch (e: AssertionError) {
        throw AssertionError("ケース $name: ${e.message}", e)
    }
}
