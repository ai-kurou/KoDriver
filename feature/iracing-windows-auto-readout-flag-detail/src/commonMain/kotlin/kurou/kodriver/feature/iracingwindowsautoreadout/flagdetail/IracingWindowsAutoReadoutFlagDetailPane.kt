package kurou.kodriver.feature.iracingwindowsautoreadout.flagdetail

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kurou.kodriver.core.designsystem.DetailPaneCard
import kurou.kodriver.core.designsystem.DetailPaneDescription
import kurou.kodriver.core.designsystem.KoDriverScrollableColumn
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.core.designsystem.ReadoutCardTextField
import kurou.kodriver.domain.model.READOUT_CUSTOM_TEXT_MAX_LENGTH
import kurou.kodriver.feature.iracingwindowsautoreadout.flagdetail.generated.resources.Res
import kurou.kodriver.feature.iracingwindowsautoreadout.flagdetail.generated.resources.flag_description
import kurou.kodriver.feature.iracingwindowsautoreadout.flagdetail.generated.resources.flag_text_preview
import kurou.kodriver.feature.iracingwindowsautoreadout.flagdetail.generated.resources.flag_text_reset_to_default
import kurou.kodriver.feature.iracingwindowsautoreadout.flagdetail.generated.resources.flag_text_selected_icon
import kurou.kodriver.feature.iracingwindowsautoreadout.flagdetail.generated.resources.flag_text_supporting
import kurou.kodriver.feature.iracingwindowsautoreadout.flagdetail.generated.resources.flag_text_unavailable
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * IracingWindowsAutoReadoutFlagDetail の画面を表示する Composable。
 */
@Composable
public fun IracingWindowsAutoReadoutFlagDetailPane(modifier: Modifier = Modifier) {
    val viewModel: IracingWindowsAutoReadoutFlagDetailViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    DisposableEffect(viewModel) {
        onDispose { viewModel.onPreviewStopped() }
    }
    IracingWindowsAutoReadoutFlagDetailPaneContent(
        uiState = uiState,
        onFlagEnabledChanged = viewModel::onFlagEnabledChanged,
        onFlagTextChanged = viewModel::onFlagTextChanged,
        onFlagTextReset = viewModel::onFlagTextReset,
        onFlagTextPreviewClicked = viewModel::onFlagTextPreviewClicked,
        modifier = modifier,
    )
}

@Composable
internal fun IracingWindowsAutoReadoutFlagDetailPaneContent(
    uiState: IracingWindowsAutoReadoutFlagDetailUiState = IracingWindowsAutoReadoutFlagDetailUiState(),
    onFlagEnabledChanged: (FlagReadoutItem, Boolean) -> Unit = { _, _ -> },
    onFlagTextChanged: (FlagReadoutItem, String) -> Unit = { _, _ -> },
    onFlagTextReset: (FlagReadoutItem) -> Unit = {},
    onFlagTextPreviewClicked: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    KoDriverScrollableColumn(modifier = modifier) {
        DetailPaneDescription(
            text = stringResource(Res.string.flag_description),
        )
        FlagReadoutItem.entries.forEach { item ->
            val text = uiState.flagText(item)
            val chipLabel = stringResource(item.labelRes)
            val checked = uiState.enabledStates[item.key] ?: true
            DetailPaneCard(
                title = chipLabel,
                checked = checked,
                onCheckedChange = { enabled -> onFlagEnabledChanged(item, enabled) },
                modifier = Modifier.padding(horizontal = KoDriverSpacing.small, vertical = KoDriverSpacing.extraSmall),
                bottomContent = {
                    ReadoutCardTextField(
                        savedText = text,
                        defaultText = item.defaultText,
                        placeholder = stringResource(item.labelRes),
                        maxLength = READOUT_CUSTOM_TEXT_MAX_LENGTH,
                        isTextToSpeechAvailable = uiState.isTextToSpeechAvailable,
                        onTextChanged = { onFlagTextChanged(item, it) },
                        onReset = { onFlagTextReset(item) },
                        onPreviewClick = onFlagTextPreviewClicked,
                        unavailableText = stringResource(Res.string.flag_text_unavailable),
                        supportingText = stringResource(Res.string.flag_text_supporting),
                        resetContentDescription = stringResource(Res.string.flag_text_reset_to_default),
                        previewContentDescription = stringResource(Res.string.flag_text_preview),
                        selectedContentDescription = stringResource(Res.string.flag_text_selected_icon),
                    )
                },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun IracingWindowsAutoReadoutFlagDetailPanePreview() {
    KoDriverTheme {
        IracingWindowsAutoReadoutFlagDetailPaneContent(
            uiState =
                IracingWindowsAutoReadoutFlagDetailUiState(
                    enabledStates = FlagReadoutItem.entries.associate { it.key to true },
                    isTextToSpeechAvailable = true,
                ),
        )
    }
}
