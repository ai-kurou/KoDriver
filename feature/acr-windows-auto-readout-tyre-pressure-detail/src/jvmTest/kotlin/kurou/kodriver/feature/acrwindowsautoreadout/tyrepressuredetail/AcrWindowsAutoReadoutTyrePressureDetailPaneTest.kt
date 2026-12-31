package kurou.kodriver.feature.acrwindowsautoreadout.tyrepressuredetail

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import kurou.kodriver.core.designsystem.KoDriverTheme
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

class AcrWindowsAutoReadoutTyrePressureDetailPaneTest {
    @get:Rule
    val rule = createComposeRule()

    private val calls = mutableListOf<String>()

    private fun actions(side: String) =
        TyrePressureWarningActions(
            onEnabledChanged = { calls += "$side enabled $it" },
            onThresholdChanged = { calls += "$side threshold $it" },
            onThresholdReset = { calls += "$side reset" },
            onTextChanged = { calls += "$side text $it" },
            onPreviewClicked = { text, kpa -> calls += "$side preview $text $kpa" },
        )

    @Test
    fun `低下と上昇の操作はそれぞれのコールバックに通知する`() {
        rule.setContent {
            KoDriverTheme {
                AcrWindowsAutoReadoutTyrePressureDetailPaneContent(
                    uiState =
                        AcrWindowsAutoReadoutTyrePressureDetailUiState(
                            low = TyrePressureWarningUiState(true, 22f, "低下文言"),
                            high = TyrePressureWarningUiState(true, 40f, "上昇文言"),
                            isTextToSpeechAvailable = true,
                        ),
                    lowActions = actions("low"),
                    highActions = actions("high"),
                )
            }
        }

        listOf(
            Triple("低下", "low", ProgressBarRangeInfo(22f, 15f..29f, 139)),
            Triple("上昇", "high", ProgressBarRangeInfo(40f, 30f..44f, 139)),
        ).forEach { (label, side, range) ->
            rule.onNodeWithText("${label}警告").performScrollTo().performClick()
            rule
                .onNode(
                    hasSetTextAction() and hasText("${label}文言"),
                ).performScrollTo()
                .performTextReplacement("$side 新")
            rule.onNodeWithContentDescription("${label}警告の文言を再生").performScrollTo().performClick()
            rule
                .onNode(hasProgressBarRangeInfo(range))
                .performScrollTo()
                .performSemanticsAction(SemanticsActions.SetProgress) { it(range.range.start) }
            rule.onNodeWithContentDescription("${label}の閾値をデフォルトに戻す").performScrollTo().performClick()
        }

        assertEquals(
            listOf(
                "low enabled false",
                "low text low 新",
                "low preview low 新 22.0",
                "low threshold 15.0",
                "low reset",
                "high enabled false",
                "high text high 新",
                "high preview high 新 40.0",
                "high threshold 30.0",
                "high reset",
            ),
            calls,
        )
    }

    @Test
    fun `未知のプレースホルダーを警告し閾値の説明を表示する`() {
        rule.setContent {
            KoDriverTheme {
                AcrWindowsAutoReadoutTyrePressureDetailPaneContent(
                    uiState =
                        AcrWindowsAutoReadoutTyrePressureDetailUiState(
                            low = TyrePressureWarningUiState(true, 26f, "{psi}{wheel}{x}"),
                            isTextToSpeechAvailable = true,
                        ),
                )
            }
        }

        rule.onNodeWithText("未対応のプレースホルダー {x} はそのまま読み上げられます").assertExists()
        rule.onNodeWithText("空気圧が26.0 psi以下になると読み上げます。").assertExists()
        rule.onNodeWithText("空気圧が35.0 psi以上になると読み上げます。").assertExists()
        rule.onAllNodesWithText("{psi}を挿入").assertCountEquals(2)
        rule.onAllNodesWithText("{wheel}を挿入").assertCountEquals(2)
    }
}
