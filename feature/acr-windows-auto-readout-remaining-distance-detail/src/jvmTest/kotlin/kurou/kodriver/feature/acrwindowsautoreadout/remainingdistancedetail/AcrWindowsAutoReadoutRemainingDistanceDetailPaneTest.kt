package kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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
    fun `説明と設定距離を表示し、スライダー操作とリセットをコールバックに通知する`() {
        rule.setContent {
            KoDriverTheme {
                AcrWindowsAutoReadoutRemainingDistanceDetailPaneContent(
                    uiState = AcrWindowsAutoReadoutRemainingDistanceDetailUiState(thresholdMeters = 2000),
                    onEnabledChanged = { calls += "enabled $it" },
                    onThresholdChanged = { calls += "changed $it" },
                    onThresholdReset = { calls += "reset" },
                )
            }
        }

        rule.onNodeWithText(DESCRIPTION).assertIsDisplayed()
        rule.onNodeWithText("読み上げる距離").assertIsDisplayed().performClick()
        rule.onNodeWithText("残り距離が2.0 km以下になると読み上げます。").assertIsDisplayed()
        rule
            .onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(2000f, 500f..5000f, 44)))
            .performSemanticsAction(SemanticsActions.SetProgress) { it(500f) }
        rule.onNodeWithContentDescription("読み上げる距離をデフォルトに戻す").performClick()

        assertEquals(listOf("enabled false", "changed 500", "reset"), calls)
    }
}
