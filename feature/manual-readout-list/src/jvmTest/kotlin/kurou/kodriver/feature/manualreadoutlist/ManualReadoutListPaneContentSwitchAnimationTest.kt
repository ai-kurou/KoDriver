package kurou.kodriver.feature.manualreadoutlist

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.Simulator
import org.junit.Rule
import org.junit.Test

class ManualReadoutListPaneContentSwitchAnimationTest {
    @get:Rule
    val rule = createComposeRule()

    private val emptyTitle = "LMUの手動読み上げセットはまだありません"

    @Test
    fun `空の表示から最初のセットが追加されても空の表示は退場するまで残る`() {
        val uiState = mutableStateOf(ManualReadoutListUiState(sets = emptyList()))
        showPane(uiState)
        rule.waitForIdle()
        rule.onNodeWithText(emptyTitle).assertIsDisplayed()

        rule.mainClock.autoAdvance = false
        uiState.value = uiState.value.copy(sets = listOf(ManualReadoutSet("existing", name = "既存セット")))
        rule.mainClock.advanceTimeBy(100)
        rule.onNodeWithText(emptyTitle).assertExists()
        rule.onNodeWithText("既存セット").assertExists()
        rule.mainClock.advanceTimeBy(400)
        rule.onNodeWithText(emptyTitle).assertDoesNotExist()
        rule.onNodeWithText("既存セット").assertIsDisplayed()
    }

    @Test
    fun `最後のセットを削除しても一覧は退場中も空にならず空の表示へ切り替わる`() {
        val uiState =
            mutableStateOf(ManualReadoutListUiState(sets = listOf(ManualReadoutSet("existing", name = "既存セット"))))
        showPane(uiState)
        rule.waitForIdle()
        rule.onNodeWithText("既存セット").assertIsDisplayed()

        rule.mainClock.autoAdvance = false
        uiState.value = uiState.value.copy(sets = emptyList())
        rule.mainClock.advanceTimeBy(100)
        rule.onNodeWithText("既存セット").assertExists()
        rule.onNodeWithText(emptyTitle).assertExists()
        rule.mainClock.advanceTimeBy(400)
        rule.onNodeWithText("既存セット").assertDoesNotExist()
        rule.onNodeWithText(emptyTitle).assertIsDisplayed()
    }

    @Test
    fun `シミュレーターが変わると前のシミュレーターの一覧は退場中も残らない`() {
        val uiState =
            mutableStateOf(ManualReadoutListUiState(sets = listOf(ManualReadoutSet("existing", name = "既存セット"))))
        val simulator = mutableStateOf<Simulator>(Simulator.LmuWindows)
        rule.setContent {
            KoDriverTheme {
                ManualReadoutListPaneContent(
                    uiState = uiState.value,
                    simulator = simulator.value,
                    simulatorName = "ACE",
                    onAddSet = {},
                    onReadSet = {},
                    showHotkeyChip = false,
                    modifier = Modifier,
                )
            }
        }
        rule.waitForIdle()
        rule.onNodeWithText("既存セット").assertIsDisplayed()

        rule.mainClock.autoAdvance = false
        rule.runOnIdle {
            simulator.value = Simulator.AceWindows
            uiState.value = uiState.value.copy(sets = emptyList())
        }
        rule.mainClock.advanceTimeBy(100)
        rule.onNodeWithText("既存セット").assertDoesNotExist()
        rule.onNodeWithText("ACEの手動読み上げセットはまだありません").assertExists()
    }

    private fun showPane(uiState: MutableState<ManualReadoutListUiState>) {
        rule.setContent {
            KoDriverTheme {
                ManualReadoutListPaneContent(
                    uiState = uiState.value,
                    simulator = Simulator.LmuWindows,
                    simulatorName = "LMU",
                    onAddSet = {},
                    onReadSet = {},
                    showHotkeyChip = false,
                )
            }
        }
    }
}
