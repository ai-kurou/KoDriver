package kurou.kodriver.feature.otherlist

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import kurou.kodriver.domain.model.ThemeMode
import org.junit.Rule
import org.junit.Test

class OtherListPaneThemeTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `テーマ項目に選択中のテーマ名を表示する`() {
        val cases =
            listOf(
                ThemeMode.SYSTEM to "システムに従う",
                ThemeMode.LIGHT to "ライト",
                ThemeMode.DARK to "ダーク",
            )
        val caseIndex =
            setPaneCases(
                cases.map { (themeMode, _) ->
                    OtherListUiState(
                        items = listOf(OtherListItemType.Voice, OtherListItemType.Theme),
                        themeMode = themeMode,
                    )
                },
            )
        cases.forEachIndexed { index, (_, label) ->
            rule.runOnIdle { caseIndex.value = index }
            rule.onAllNodesWithText(label).assertCountEquals(1)
            rule.onNode(hasText("テーマ") and hasText(label)).assertIsDisplayed()
            rule.onNode(hasText("読み上げ音声") and hasText(label)).assertDoesNotExist()
        }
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
                )
            }
        }
        return caseIndex
    }
}
