package kurou.kodriver.core.designsystem

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.text.AnnotatedString
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

class ReadoutCardTextFieldTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `入力は保存反映前の文言を一度通知し選択状態と補足文を切り替える`() {
        val changedTexts = mutableListOf<String>()
        setContent(onTextChanged = { changedTexts.add(it) })

        rule.onNodeWithText("空欄の説明").assertIsDisplayed()
        rule.onNodeWithContentDescription("選択中").assertDoesNotExist()
        rule.onNode(editableTextField).performTextReplacement("編集した文言")

        rule.onNode(editableTextField).assertEditableText("編集した文言")
        rule.onNodeWithContentDescription("選択中").assertIsDisplayed()
        rule.onNodeWithText("空欄の説明").assertDoesNotExist()
        assertEquals(listOf("編集した文言"), changedTexts)
    }

    @Test
    fun `リセットは既定文言を表示してonResetを通知しonTextChangedには通知しない`() {
        val changedTexts = mutableListOf<String>()
        var resetCount = 0
        setContent(
            savedText = "編集済み文言",
            onTextChanged = { changedTexts.add(it) },
            onReset = { resetCount++ },
        )

        rule.onNodeWithContentDescription("デフォルトに戻す").performClick()

        rule.onNode(editableTextField).assertEditableText("既定の文言")
        assertEquals(1, resetCount)
        assertEquals(emptyList(), changedTexts)
    }

    @Test
    fun `TTS不可では入力できず読み上げ不可の補足文を表示する`() {
        setContent(isTextToSpeechAvailable = false)

        rule.onNode(editableTextField).assertIsNotEnabled()
        rule.onNodeWithText("読み上げ不可").assertIsDisplayed()
    }

    private val editableTextField = SemanticsMatcher.keyIsDefined(SemanticsProperties.EditableText)

    private fun SemanticsNodeInteraction.assertEditableText(expected: String) {
        assert(SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString(expected)))
    }

    @Suppress("LongParameterList")
    private fun setContent(
        savedText: String = "",
        isTextToSpeechAvailable: Boolean = true,
        onTextChanged: (String) -> Unit = {},
        onReset: () -> Unit = {},
    ) {
        rule.setContent {
            KoDriverTheme {
                ReadoutCardTextField(
                    savedText = savedText,
                    defaultText = "既定の文言",
                    placeholder = "イエローフラッグ",
                    maxLength = 30,
                    isTextToSpeechAvailable = isTextToSpeechAvailable,
                    onTextChanged = onTextChanged,
                    onReset = onReset,
                    onPreviewClick = {},
                    unavailableText = "読み上げ不可",
                    supportingText = "空欄の説明",
                    resetContentDescription = "デフォルトに戻す",
                    previewContentDescription = "試聴",
                    selectedContentDescription = "選択中",
                )
            }
        }
    }
}
