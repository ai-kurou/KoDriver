package kurou.kodriver.feature.acewindowsautoreadout.ffbclippingdetail

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import kurou.kodriver.core.designsystem.KoDriverTheme
import org.junit.Rule
import org.junit.Test

private const val DESCRIPTION =
    "FFB（フォースフィードバック）の出力が上限に達して頭打ち（クリッピング）になったときに、音声でお知らせします。"

class AceWindowsAutoReadoutFfbClippingDetailPaneTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `説明文を表示する`() {
        rule.setContent {
            KoDriverTheme {
                AceWindowsAutoReadoutFfbClippingDetailPane()
            }
        }
        rule.onNodeWithText(DESCRIPTION).assertIsDisplayed()
    }
}
