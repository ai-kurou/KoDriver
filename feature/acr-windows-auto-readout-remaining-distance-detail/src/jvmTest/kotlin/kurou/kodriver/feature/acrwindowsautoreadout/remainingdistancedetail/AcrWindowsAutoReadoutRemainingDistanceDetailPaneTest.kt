package kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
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
                            progressDivisions = 3,
                        ),
                    distanceActions =
                        RemainingDistanceActions(
                            onEnabledChanged = { calls += "distance enabled $it" },
                            onThresholdChanged = { calls += "distance changed $it" },
                            onThresholdReset = { calls += "distance reset" },
                        ),
                    progressActions =
                        StageProgressActions(
                            onEnabledChanged = { calls += "progress enabled $it" },
                            onDivisionsChanged = { calls += "progress changed $it" },
                            onDivisionsReset = { calls += "progress reset" },
                        ),
                )
            }
        }

        rule.onNodeWithText(DESCRIPTION).assertIsDisplayed()
        rule.onNodeWithText("残り距離が2.0 km以下になると読み上げます。").assertIsDisplayed()
        rule.onNodeWithText("読み上げる距離").performClick()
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
            .onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(3f, 2f..5f, 2)))
            .performScrollTo()
            .performSemanticsAction(SemanticsActions.SetProgress) { it(5f) }
        rule.onNodeWithContentDescription("区切りの等分数をデフォルトに戻す").performScrollTo().performClick()

        assertEquals(
            listOf(
                "distance enabled false",
                "distance changed 500",
                "distance reset",
                "progress enabled false",
                "progress changed 5",
                "progress reset",
            ),
            calls,
        )
    }
}
