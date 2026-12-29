package kurou.kodriver.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

/**
 * 保存待ちの入力状態を持つ、ラベル付きの読み上げ文言入力欄。
 * 文字列と [maxLength] は呼び出し側で解決して渡す。
 *
 * 入力・試聴・補足文・選択アイコンの挙動は [DetailPaneLabeledTextField] と同じ。
 * 入力時は保存待ちの表示を更新してから [onTextChanged] に通知する。
 * リセット時は [defaultText] を表示してから [onReset] を呼ぶ。
 * [onReset] を省略すると [onTextChanged] に [defaultText] を通知する。
 */
@Suppress("LongParameterList")
@Composable
public fun PendingReadoutTextField(
    label: String,
    savedText: String,
    defaultText: String,
    maxLength: Int,
    isTextToSpeechAvailable: Boolean,
    onTextChanged: (String) -> Unit,
    onPreviewClick: (String) -> Unit,
    unavailableText: String,
    supportingText: String,
    resetContentDescription: String,
    previewContentDescription: String,
    selectedContentDescription: String,
    modifier: Modifier = Modifier,
    onReset: () -> Unit = { onTextChanged(defaultText) },
) {
    val textState = rememberPendingText(savedText, maxLength)
    val currentText = textState.currentText
    DetailPaneLabeledTextField(
        label = label,
        value = currentText,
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

/**
 * TTS 不可なら [unavailableText]、入力があれば null、それ以外は [supportingText] を補足文にする。
 */
internal fun readoutSupportingText(
    isTextToSpeechAvailable: Boolean,
    currentText: String,
    unavailableText: String,
    supportingText: String,
): String? =
    when {
        !isTextToSpeechAvailable -> unavailableText
        currentText.isNotBlank() -> null
        else -> supportingText
    }

@Preview(showBackground = true)
@Composable
private fun PendingReadoutTextFieldPreview() {
    KoDriverTheme {
        PendingReadoutTextField(
            label = "読み上げ文言",
            savedText = "",
            defaultText = "残量を確認してください",
            maxLength = 30,
            isTextToSpeechAvailable = true,
            onTextChanged = {},
            onPreviewClick = {},
            unavailableText = "読み上げを利用できません",
            supportingText = "空欄のままなら読み上げません",
            resetContentDescription = "デフォルトに戻す",
            previewContentDescription = "試聴",
            selectedContentDescription = "選択中",
        )
    }
}
