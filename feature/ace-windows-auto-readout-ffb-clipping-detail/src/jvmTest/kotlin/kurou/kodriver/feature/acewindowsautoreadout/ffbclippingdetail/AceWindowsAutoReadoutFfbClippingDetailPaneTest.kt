package kurou.kodriver.feature.acewindowsautoreadout.ffbclippingdetail

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import kurou.kodriver.core.designsystem.KoDriverTheme
import org.junit.Rule
import org.junit.Test

private const val DESCRIPTION =
    "FFB（フォースフィードバック）クリッピングは、ステアリングに伝える力の出力が上限に達して頭打ちになった状態です。出力が上限を超えた分は切り捨てられるため、力の強弱の差が潰れ、路面やタイヤの情報が手に伝わりにくくなります。"
private const val DETECTION_DESCRIPTION =
    "Assetto Corsa EVO では、共有メモリの FFB 強度（ffb_strength、0〜1）を元に判定します。この値が 1.0 に達している状態をクリッピングとみなします。"
private const val COUNTERMEASURE_DESCRIPTION =
    "クリッピングが続く場合は、ホイール側の FFB 強さの設定や、ACE 側の FFB ゲインを下げると、出力の頭打ちを減らせる目安になります。ホイールの設定を下げすぎると路面情報も弱くなるため、走行しながら調整してください。"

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
        rule.onNodeWithText(DETECTION_DESCRIPTION).assertIsDisplayed()
        rule.onNodeWithText(COUNTERMEASURE_DESCRIPTION).assertIsDisplayed()
    }
}
