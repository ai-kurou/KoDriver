package kurou.kodriver.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

/**
 * DetailPaneCard の bottomContent で使う、保存待ちの入力状態を持つ読み上げ文言入力欄。
 * 文字列と [maxLength] は呼び出し側で解決して渡す。
 *
 * 入力・試聴・選択アイコン・補足文の挙動は [DetailPaneCardTextField] と同じ。
 * 入力時は保存待ちの表示を更新してから [onTextChanged] に通知する。
 * リセット時は [defaultText] を表示してから [onReset] を呼ぶ。
 */
@Suppress("LongParameterList")
@Composable
public fun ReadoutCardTextField(
    savedText: String,
    defaultText: String,
    placeholder: String,
    maxLength: Int,
    isTextToSpeechAvailable: Boolean,
    onTextChanged: (String) -> Unit,
    onReset: () -> Unit,
    onPreviewClick: (String) -> Unit,
    unavailableText: String,
    supportingText: String,
    resetContentDescription: String,
    previewContentDescription: String,
    selectedContentDescription: String,
    modifier: Modifier = Modifier,
) {
    val textState = rememberPendingText(savedText, maxLength)
    val currentText = textState.currentText
    DetailPaneCardTextField(
        value = currentText,
        placeholder = placeholder,
        maxLength = maxLength,
        onValueChangeFinished = {
            textState.change(it)
            onTextChanged(it)
        },
        onPreviewClick = onPreviewClick,
        modifier = modifier,
        enabled = isTextToSpeechAvailable,
        selected = currentText.isNotBlank(),
        supportingText = readoutSupportingText(isTextToSpeechAvailable, currentText, unavailableText, supportingText),
        previewContentDescription = previewContentDescription,
        selectedContentDescription = selectedContentDescription,
        defaultValue = defaultText,
        onResetToDefault = {
            textState.change(defaultText)
            onReset()
        },
        resetContentDescription = resetContentDescription,
    )
}

@Preview(showBackground = true)
@Composable
private fun ReadoutCardTextFieldPreview() {
    KoDriverTheme {
        ReadoutCardTextField(
            savedText = "",
            defaultText = "イエローフラッグ",
            placeholder = "イエローフラッグ",
            maxLength = 30,
            isTextToSpeechAvailable = true,
            onTextChanged = {},
            onReset = {},
            onPreviewClick = {},
            unavailableText = "読み上げを利用できません",
            supportingText = "空欄のままなら収録音声で読み上げます",
            resetContentDescription = "デフォルトに戻す",
            previewContentDescription = "試聴",
            selectedContentDescription = "選択中",
        )
    }
}
