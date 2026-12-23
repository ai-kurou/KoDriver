package kurou.kodriver.feature.iracingwindowsautoreadout.flagdetail

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

class IracingWindowsAutoReadoutFlagDetailCommonFlagPaneTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `各フラッグ共通の入力は即時保存通知して入力中の文言を試聴する`() {
        var uiState by mutableStateOf(
            IracingWindowsAutoReadoutFlagDetailUiState(
                flagTexts = mapOf(FlagReadoutItem.WhiteFlag to ""),
                isTextToSpeechAvailable = true,
            ),
        )
        val changes = mutableListOf<Pair<FlagReadoutItem, String>>()
        val previews = mutableListOf<String>()
        rule.setContent {
            MaterialTheme {
                IracingWindowsAutoReadoutFlagDetailPaneContent(
                    uiState = uiState,
                    onFlagTextChanged = { item, text ->
                        changes += item to text
                        uiState = uiState.copy(flagTexts = mapOf(item to text))
                    },
                    onFlagTextPreviewClicked = { previews += it },
                )
            }
        }
        rule.onAllNodesWithText("ホワイトフラッグ")[1].performScrollTo().performTextInput("完走")
        assertEquals(listOf(FlagReadoutItem.WhiteFlag to "完走"), changes)
        rule.onAllNodesWithContentDescription("この文言を読み上げます")[0].assertIsDisplayed()
        rule.onAllNodesWithContentDescription("入力した文言を再生")[0].performScrollTo().performClick()
        assertEquals(listOf("完走"), previews)
    }

    @Test
    fun `編集済みフラッグのリセットは対応項目を通知して既定値を表示する`() {
        var uiState by mutableStateOf(
            IracingWindowsAutoReadoutFlagDetailUiState(
                flagTexts = mapOf(FlagReadoutItem.WhiteFlag to "編集済み"),
                isTextToSpeechAvailable = true,
            ),
        )
        val resets = mutableListOf<FlagReadoutItem>()
        rule.setContent {
            MaterialTheme {
                IracingWindowsAutoReadoutFlagDetailPaneContent(
                    uiState = uiState,
                    onFlagTextReset = {
                        resets += it
                        uiState = uiState.copy(flagTexts = mapOf(it to it.defaultText))
                    },
                )
            }
        }
        rule
            .onAllNodesWithContentDescription("デフォルトに戻す")[0]
            .performScrollTo()
            .assertIsEnabled()
            .performClick()
        assertEquals(listOf(FlagReadoutItem.WhiteFlag), resets)
        rule.onAllNodesWithText("ホワイトフラッグ").assertCountEquals(2)
        rule.onAllNodesWithContentDescription("デフォルトに戻す")[0].assertIsNotEnabled()
    }
}
