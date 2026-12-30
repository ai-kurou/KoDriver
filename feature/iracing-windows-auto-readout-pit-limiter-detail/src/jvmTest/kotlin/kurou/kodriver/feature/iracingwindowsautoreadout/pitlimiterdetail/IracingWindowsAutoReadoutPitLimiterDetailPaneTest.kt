package kurou.kodriver.feature.iracingwindowsautoreadout.pitlimiterdetail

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
    "ピットリミッターは、ピットロードで車の速度を制限速度以下に抑える装置です。入れ忘れたままピットロードを走ると、速度違反のペナルティを受けることがあります。"
private const val DETECTION_DESCRIPTION =
    "ピットロードをリミッターなしで走り出すと1回だけ読み上げます。走行中に一度でもリミッターが入れば、その後は読み上げません。停車すると判定が戻るため、ピット作業後の発進でも改めて確認します。"
private const val COUNTERMEASURE_DESCRIPTION =
    "ピットリミッターがない車では発進のたびに読み上げるため、下のスイッチをOFFにしてください。"

class IracingWindowsAutoReadoutPitLimiterDetailPaneTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `説明文と読み上げ文言の欄を表示する`() {
        rule.setContent {
            KoDriverTheme {
                IracingWindowsAutoReadoutPitLimiterDetailPaneContent()
            }
        }
        rule.onNodeWithText(DESCRIPTION).assertIsDisplayed()
        rule.onNodeWithText(DETECTION_DESCRIPTION).assertIsDisplayed()
        rule.onNodeWithText(COUNTERMEASURE_DESCRIPTION).assertIsDisplayed()
        rule.onAllNodesWithText("ピットリミッター")[0].assertIsDisplayed()
        rule.onAllNodesWithText("ピットリミッター")[1].assertExists()
    }

    @Test
    fun `スイッチをタップするとonEnabledChangedが呼ばれる`() {
        var changedEnabled: Boolean? = null
        rule.setContent {
            KoDriverTheme {
                IracingWindowsAutoReadoutPitLimiterDetailPaneContent(
                    uiState = IracingWindowsAutoReadoutPitLimiterDetailUiState(enabled = true),
                    onEnabledChanged = { changedEnabled = it },
                )
            }
        }
        rule.onAllNodesWithText("ピットリミッター")[0].performClick()
        assertEquals(false, changedEnabled)
    }

    @Test
    fun `TTS利用不可なら入力と試聴を無効にして案内する`() {
        rule.setContent {
            KoDriverTheme {
                IracingWindowsAutoReadoutPitLimiterDetailPaneContent()
            }
        }
        rule.onNode(hasText("ピットリミッター") and isNotEnabled()).assertExists()
        rule.onNodeWithContentDescription("入力した文言を再生").assertIsNotEnabled()
        rule.onNodeWithText("この端末では音声合成を利用できないため、読み上げません").assertIsDisplayed()
    }

    @Test
    fun `試聴ボタンをタップすると入力文言が渡される`() {
        var previewText: String? = null
        rule.setContent {
            KoDriverTheme {
                IracingWindowsAutoReadoutPitLimiterDetailPaneContent(
                    uiState = IracingWindowsAutoReadoutPitLimiterDetailUiState(isTextToSpeechAvailable = true),
                    onPreviewClicked = { previewText = it },
                )
            }
        }
        rule.onNodeWithContentDescription("入力した文言を再生").assertIsEnabled().performClick()
        assertEquals("ピットリミッター", previewText)
    }

    @Test
    fun `入力を保存し空白では案内を表示してリセットできる`() {
        var savedState by mutableStateOf(
            IracingWindowsAutoReadoutPitLimiterDetailUiState(isTextToSpeechAvailable = true),
        )
        val changes = mutableListOf<String>()
        var resetCount = 0
        rule.setContent {
            KoDriverTheme {
                IracingWindowsAutoReadoutPitLimiterDetailPaneContent(
                    uiState = savedState,
                    onReadoutTextChanged = {
                        changes += it
                        savedState = savedState.copy(readoutText = it.trim())
                    },
                    onReadoutTextReset = { resetCount++ },
                )
            }
        }
        rule.onNode(hasSetTextAction()).performTextReplacement("リミッター確認")
        rule.onNode(hasSetTextAction() and hasText("リミッター確認")).assertExists()
        rule.onNode(hasSetTextAction()).performTextReplacement(" ")
        rule.onNodeWithText("空欄のままなら読み上げません").assertIsDisplayed()
        rule.onNodeWithContentDescription("デフォルトに戻す").performClick()
        rule.onNode(hasSetTextAction() and hasText("ピットリミッター")).assertExists()
        assertEquals(listOf("リミッター確認", " "), changes)
        assertEquals(1, resetCount)
    }
}
