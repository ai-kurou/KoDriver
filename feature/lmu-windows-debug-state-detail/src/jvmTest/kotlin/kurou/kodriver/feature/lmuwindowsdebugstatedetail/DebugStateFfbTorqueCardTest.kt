package kurou.kodriver.feature.lmuwindowsdebugstatedetail

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFfbData
import org.junit.Rule
import org.junit.Test

class DebugStateFfbTorqueCardTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `正規化値とNmの2通りと生値とシャフトトルクを表示する`() {
        showFfbTorqueCard(LmuWindowsFfbData(ffbTorque = 0.5f, steeringShaftTorque = -12.3456))

        rule.onNodeWithText("FFBTorque 生値 0.5").assertIsDisplayed()
        rule.onNodeWithText("正規化値（-1〜1）とみなす場合 0.5（クリッピング: なし）").assertIsDisplayed()
        rule.onNodeWithText("Nmとみなす場合 0.5 N·m（クリッピング判定にはホイールベースの定格トルクが必要）").assertIsDisplayed()
        rule.onNodeWithText("ステアリングシャフトトルク -12.346 N·m").assertIsDisplayed()
    }

    @Test
    fun `絶対値が1以上なら正規化値としてクリッピングありと表示する`() {
        showFfbTorqueCard(LmuWindowsFfbData(ffbTorque = -1.0f, steeringShaftTorque = Double.NaN))

        rule.onNodeWithText("正規化値（-1〜1）とみなす場合 -1.0（クリッピング: あり）").assertIsDisplayed()
        rule.onNodeWithText("ステアリングシャフトトルク -- N·m").assertIsDisplayed()
    }

    @Test
    fun `FFBTorqueが非有限値ならクリッピングの有無も欠損表示にする`() {
        showFfbTorqueCard(LmuWindowsFfbData(ffbTorque = Float.NaN, steeringShaftTorque = 1.0))

        rule.onNodeWithText("正規化値（-1〜1）とみなす場合 --（クリッピング: --）").assertIsDisplayed()
    }

    @Test
    fun `未受信の場合は未取得を表示する`() {
        showFfbTorqueCard(null)

        rule.onNodeWithText("未取得").assertIsDisplayed()
    }

    private fun showFfbTorqueCard(ffb: LmuWindowsFfbData?) {
        rule.setContent {
            MaterialTheme {
                FfbTorqueContent(ffb)
            }
        }
    }
}
