package kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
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

private const val DESCRIPTION =
    "ステージの残り距離が設定した距離以下になると読み上げます。一度読み上げると、ステージをやり直すまで再び読み上げません。ステージ長が取得できないときは読み上げません。"

class AcrWindowsAutoReadoutRemainingDistanceDetailPaneTest {
    @get:Rule
    val rule = createComposeRule()

    private val calls = mutableListOf<String>()

    @Test
    fun `説明と設定を表示し、距離と区切りの操作をそれぞれのコールバックに通知する`() {
        rule.setContent {
            KoDriverTheme {
                AcrWindowsAutoReadoutRemainingDistanceDetailPaneContent(
                    uiState =
                        AcrWindowsAutoReadoutRemainingDistanceDetailUiState(
                            thresholdMeters = 2000,
                            distanceReadoutText = "距離文言",
                            progressDivisions = 3,
                            progressReadoutText = "区切り文言",
                            isTextToSpeechAvailable = true,
                        ),
                    distanceActions =
                        RemainingDistanceActions(
                            onEnabledChanged = { calls += "distance enabled $it" },
                            onThresholdChanged = { calls += "distance changed $it" },
                            onThresholdReset = { calls += "distance reset" },
                            onTextChanged = { calls += "distance text $it" },
                            onPreviewClicked = { text, meters -> calls += "distance preview $text $meters" },
                        ),
                    progressActions =
                        StageProgressActions(
                            onEnabledChanged = { calls += "progress enabled $it" },
                            onDivisionsChanged = { calls += "progress changed $it" },
                            onDivisionsReset = { calls += "progress reset" },
                            onTextChanged = { calls += "progress text $it" },
                            onPreviewClicked = { text, divisions -> calls += "progress preview $text $divisions" },
                        ),
                )
            }
        }

        rule.onNodeWithText(DESCRIPTION).assertIsDisplayed()
        rule.onNodeWithText("残り距離が2.0 km以下になると読み上げます。").assertIsDisplayed()
        rule.onNodeWithText("読み上げる距離").performClick()
        rule
            .onNode(hasSetTextAction() and hasText("距離文言"))
            .performScrollTo()
            .performTextReplacement("距離新")
        rule.onNodeWithContentDescription("残り距離の文言を再生").performScrollTo().performClick()
        rule
            .onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(2000f, 500f..5000f, 44)))
            .performSemanticsAction(SemanticsActions.SetProgress) { it(500f) }
        rule.onNodeWithContentDescription("読み上げる距離をデフォルトに戻す").performClick()

        rule
            .onNodeWithText("コースを3等分した位置を通過するたびに読み上げます。2等分は半分、3等分は3分の1と3分の2です。")
            .performScrollTo()
            .assertIsDisplayed()
        rule.onNodeWithText("コースの区切り").performScrollTo().performClick()
        rule
            .onNode(hasSetTextAction() and hasText("区切り文言"))
            .performScrollTo()
            .performTextReplacement("区切り新")
        rule.onNodeWithContentDescription("コースの区切りの文言を再生").performScrollTo().performClick()
        rule
            .onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(3f, 2f..5f, 2)))
            .performScrollTo()
            .performSemanticsAction(SemanticsActions.SetProgress) { it(5f) }
        rule.onNodeWithContentDescription("区切りの等分数をデフォルトに戻す").performScrollTo().performClick()

        rule.onAllNodesWithText("{distance}を挿入").assertCountEquals(1)
        rule.onAllNodesWithText("{progress}を挿入").assertCountEquals(1)
        assertEquals(
            listOf(
                "distance enabled false",
                "distance text 距離新",
                "distance preview 距離新 2000",
                "distance changed 500",
                "distance reset",
                "progress enabled false",
                "progress text 区切り新",
                "progress preview 区切り新 3",
                "progress changed 5",
                "progress reset",
            ),
            calls,
        )
    }

    @Test
    fun `未知のプレースホルダーを警告する`() {
        rule.setContent {
            KoDriverTheme {
                AcrWindowsAutoReadoutRemainingDistanceDetailPaneContent(
                    uiState =
                        AcrWindowsAutoReadoutRemainingDistanceDetailUiState(
                            distanceReadoutText = "{x}{distance}",
                            progressReadoutText = "{y}{progress}",
                            isTextToSpeechAvailable = true,
                        ),
                )
            }
        }

        rule.onNodeWithText("未対応のプレースホルダー {x} はそのまま読み上げられます").assertExists()
        rule.onNodeWithText("未対応のプレースホルダー {y} はそのまま読み上げられます").performScrollTo().assertExists()
    }
}
