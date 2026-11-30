package kurou.kodriver.feature.otherwakewordhotkeydetail

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import kurou.kodriver.core.designsystem.KoDriverTheme
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class OtherWakeWordHotkeyDetailPaneTest {
    @get:Rule
    val rule = createComposeRule()

    private var backCount = 0

    private fun setPane() {
        rule.setContent {
            MaterialTheme {
                OtherWakeWordHotkeyDetailPane(canNavigateBack = true, onBack = { backCount++ }, showHotkey = false)
            }
        }
    }

    @Test
    fun `タイトルと説明を表示する`() {
        setPane()

        rule.onNodeWithText("ウェイクワードホットキー").assertIsDisplayed()
        rule
            .onNodeWithText("ホットキーを押すことで、ウェイクワードを話したときと同じようにコマンドの受付を始める機能の設定です。")
            .assertIsDisplayed()
    }

    @Test
    fun `ホットキー非対応ではホットキーカードを表示しない`() {
        setPane()

        rule.onNodeWithTag("wake_word_hotkey_card").assertDoesNotExist()
    }

    @Test
    fun `戻るボタンをタップすると戻る操作を通知する`() {
        setPane()

        rule.onNodeWithContentDescription("戻る").performClick()

        assertEquals(1, backCount)
    }

    @Test
    fun `音声認識OFFの案内は現れる時と消える時に展開しながら出入りする`() {
        val uiState =
            mutableStateOf(
                OtherWakeWordHotkeyDetailUiState(hotkeyVirtualKeyCode = 0x41, speechRecognitionEnabled = true),
            )
        rule.setContent {
            KoDriverTheme {
                OtherWakeWordHotkeyDetailContent(uiState = uiState.value, canNavigateBack = true, onBack = {})
            }
        }
        rule.waitForIdle()
        rule.onNodeWithText(NOTICE_TEXT).assertDoesNotExist()

        rule.mainClock.autoAdvance = false
        uiState.value = uiState.value.copy(speechRecognitionEnabled = false)
        rule.mainClock.advanceTimeBy(100)
        rule.onNodeWithText(NOTICE_TEXT).assertExists()
        val enteringHeight =
            rule
                .onNodeWithText(NOTICE_TEXT)
                .fetchSemanticsNode()
                .boundsInRoot.height
        rule.mainClock.advanceTimeBy(400)
        rule.onNodeWithText(NOTICE_TEXT).assertIsDisplayed()
        val settledHeight =
            rule
                .onNodeWithText(NOTICE_TEXT)
                .fetchSemanticsNode()
                .boundsInRoot.height
        assertTrue(enteringHeight < settledHeight)

        uiState.value = uiState.value.copy(speechRecognitionEnabled = true)
        rule.mainClock.advanceTimeBy(100)
        rule.onNodeWithText(NOTICE_TEXT).assertExists()
        rule.mainClock.advanceTimeBy(400)
        rule.onNodeWithText(NOTICE_TEXT).assertDoesNotExist()
    }

    private companion object {
        const val NOTICE_TEXT = "音声認識がOFFです。押すと音声認識がONになります"
    }
}
