package kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import kurou.kodriver.core.designsystem.KoDriverTheme
import org.junit.Rule
import org.junit.Test

private const val DESCRIPTION =
    "ステージの残り距離が設定した距離以下になると読み上げます。一度読み上げると、ステージをやり直すまで再び読み上げません。ステージ長が取得できないときは読み上げません。"

class AcrWindowsAutoReadoutRemainingDistanceDetailPaneTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `説明文を表示する`() {
        rule.setContent {
            KoDriverTheme {
                AcrWindowsAutoReadoutRemainingDistanceDetailPane()
            }
        }

        rule.onNodeWithText(DESCRIPTION).assertIsDisplayed()
    }
}
