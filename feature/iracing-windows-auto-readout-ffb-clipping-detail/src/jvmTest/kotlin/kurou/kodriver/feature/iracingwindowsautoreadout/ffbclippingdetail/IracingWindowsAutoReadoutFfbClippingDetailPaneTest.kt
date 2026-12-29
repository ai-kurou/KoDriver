package kurou.kodriver.feature.iracingwindowsautoreadout.ffbclippingdetail

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import kurou.kodriver.core.designsystem.KoDriverTheme
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

private const val DESCRIPTION =
    "FFB（フォースフィードバック）クリッピングは、ステアリングに伝える力の出力が上限に達して頭打ちになった状態です。出力が上限を超えた分は切り捨てられるため、力の強弱の差が潰れ、路面やタイヤの情報が手に伝わりにくくなります。"
private const val DETECTION_DESCRIPTION =
    "iRacing の FFB の出力が上限に達している状態をクリッピングとみなします。検出と読み上げは今後の対応予定のため、現在はまだ読み上げません。"
private const val COUNTERMEASURE_DESCRIPTION =
    "クリッピングが続く場合は、ホイール側の FFB 強さの設定や、iRacing 側の FFB の強さを下げると、出力の頭打ちを減らせる目安になります。ホイールの設定を下げすぎると路面情報も弱くなるため、走行しながら調整してください。"

class IracingWindowsAutoReadoutFfbClippingDetailPaneTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `説明文と読み上げ文言の欄を表示する`() {
        rule.setContent {
            KoDriverTheme {
                IracingWindowsAutoReadoutFfbClippingDetailPaneContent()
            }
        }
        rule.onNodeWithText(DESCRIPTION).assertIsDisplayed()
        rule.onNodeWithText(DETECTION_DESCRIPTION).assertIsDisplayed()
        rule.onNodeWithText(COUNTERMEASURE_DESCRIPTION).assertIsDisplayed()
        rule.onAllNodesWithText("FFBクリッピング")[0].assertIsDisplayed()
        rule.onAllNodesWithText("FFBクリッピング")[1].assertExists()
    }

    @Test
    fun `スイッチをタップするとonEnabledChangedが呼ばれる`() {
        var changedEnabled: Boolean? = null
        rule.setContent {
            KoDriverTheme {
                IracingWindowsAutoReadoutFfbClippingDetailPaneContent(
                    uiState = IracingWindowsAutoReadoutFfbClippingDetailUiState(enabled = true),
                    onEnabledChanged = { changedEnabled = it },
                )
            }
        }
        rule.onAllNodesWithText("FFBクリッピング")[0].performClick()
        assertEquals(false, changedEnabled)
    }

    @Test
    fun `TTS利用不可なら入力と試聴を無効にして案内する`() {
        rule.setContent {
            KoDriverTheme {
                IracingWindowsAutoReadoutFfbClippingDetailPaneContent()
            }
        }
        rule.onNode(hasText("FFBクリッピング") and isNotEnabled()).assertExists()
        rule.onNodeWithContentDescription("入力した文言を再生").assertIsNotEnabled()
        rule.onNodeWithText("この端末では音声合成を利用できないため、読み上げません").assertIsDisplayed()
    }

    @Test
    fun `試聴ボタンをタップすると入力文言が渡される`() {
        var previewText: String? = null
        rule.setContent {
            KoDriverTheme {
                IracingWindowsAutoReadoutFfbClippingDetailPaneContent(
                    uiState = IracingWindowsAutoReadoutFfbClippingDetailUiState(isTextToSpeechAvailable = true),
                    onPreviewClicked = { previewText = it },
                )
            }
        }
        rule.onNodeWithContentDescription("入力した文言を再生").assertIsEnabled().performClick()
        assertEquals("FFBクリッピング", previewText)
    }

    @Test
    fun `入力を保存し空白では案内を表示してリセットできる`() {
        var savedState by mutableStateOf(
            IracingWindowsAutoReadoutFfbClippingDetailUiState(isTextToSpeechAvailable = true),
        )
        val changes = mutableListOf<String>()
        var resetCount = 0
        rule.setContent {
            KoDriverTheme {
                IracingWindowsAutoReadoutFfbClippingDetailPaneContent(
                    uiState = savedState,
                    onReadoutTextChanged = {
                        changes += it
                        savedState = savedState.copy(readoutText = it.trim())
                    },
                    onReadoutTextReset = { resetCount++ },
                )
            }
        }
        rule.onNode(hasSetTextAction()).performTextReplacement("ステアリング限界")
        rule.onNode(hasSetTextAction() and hasText("ステアリング限界")).assertExists()
        rule.onNode(hasSetTextAction()).performTextReplacement(" ")
        rule.onNodeWithText("空欄のままなら読み上げません").assertIsDisplayed()
        rule.onNodeWithContentDescription("デフォルトに戻す").performClick()
        rule.onNode(hasSetTextAction() and hasText("FFBクリッピング")).assertExists()
        assertEquals(listOf("ステアリング限界", " "), changes)
        assertEquals(1, resetCount)
    }
}
