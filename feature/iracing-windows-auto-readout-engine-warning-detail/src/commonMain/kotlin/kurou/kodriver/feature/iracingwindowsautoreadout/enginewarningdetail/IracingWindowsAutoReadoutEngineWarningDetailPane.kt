package kurou.kodriver.feature.iracingwindowsautoreadout.enginewarningdetail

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
import kurou.kodriver.feature.iracingwindowsautoreadout.enginewarningdetail.generated.resources.Res
import kurou.kodriver.feature.iracingwindowsautoreadout.enginewarningdetail.generated.resources.engine_warning_description
import kurou.kodriver.feature.iracingwindowsautoreadout.enginewarningdetail.generated.resources.engine_warning_text_preview
import kurou.kodriver.feature.iracingwindowsautoreadout.enginewarningdetail.generated.resources.engine_warning_text_reset_to_default
import kurou.kodriver.feature.iracingwindowsautoreadout.enginewarningdetail.generated.resources.engine_warning_text_selected_icon
import kurou.kodriver.feature.iracingwindowsautoreadout.enginewarningdetail.generated.resources.engine_warning_text_supporting
import kurou.kodriver.feature.iracingwindowsautoreadout.enginewarningdetail.generated.resources.engine_warning_text_unavailable
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * IracingWindowsAutoReadoutEngineWarningDetail の画面を表示する Composable。
 */
@Composable
public fun IracingWindowsAutoReadoutEngineWarningDetailPane(modifier: Modifier = Modifier) {
    val viewModel: IracingWindowsAutoReadoutEngineWarningDetailViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    DisposableEffect(viewModel) {
        onDispose { viewModel.onPreviewStopped() }
    }
    IracingWindowsAutoReadoutEngineWarningDetailPaneContent(
        uiState = uiState,
        onWarningEnabledChanged = viewModel::onWarningEnabledChanged,
        onWarningTextChanged = viewModel::onWarningTextChanged,
        onWarningTextReset = viewModel::onWarningTextReset,
        onWarningTextPreviewClicked = viewModel::onWarningTextPreviewClicked,
        modifier = modifier,
    )
}

@Composable
internal fun IracingWindowsAutoReadoutEngineWarningDetailPaneContent(
    uiState: IracingWindowsAutoReadoutEngineWarningDetailUiState =
        IracingWindowsAutoReadoutEngineWarningDetailUiState(),
    onWarningEnabledChanged: (EngineWarningReadoutItem, Boolean) -> Unit = { _, _ -> },
    onWarningTextChanged: (EngineWarningReadoutItem, String) -> Unit = { _, _ -> },
    onWarningTextReset: (EngineWarningReadoutItem) -> Unit = {},
    onWarningTextPreviewClicked: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    KoDriverScrollableColumn(modifier = modifier) {
        DetailPaneDescription(
            text = stringResource(Res.string.engine_warning_description),
        )
        EngineWarningReadoutItem.entries.forEach { item ->
            val text = uiState.warningText(item)
            val chipLabel = stringResource(item.labelRes)
            val checked = uiState.enabledStates[item.key] ?: true
            DetailPaneCard(
                title = chipLabel,
                checked = checked,
                onCheckedChange = { enabled -> onWarningEnabledChanged(item, enabled) },
                modifier = Modifier.padding(horizontal = KoDriverSpacing.small, vertical = KoDriverSpacing.extraSmall),
                bottomContent = {
                    ReadoutCardTextField(
                        savedText = text,
                        defaultText = item.defaultText,
                        placeholder = stringResource(item.labelRes),
                        maxLength = READOUT_CUSTOM_TEXT_MAX_LENGTH,
                        isTextToSpeechAvailable = uiState.isTextToSpeechAvailable,
                        onTextChanged = { onWarningTextChanged(item, it) },
                        onReset = { onWarningTextReset(item) },
                        onPreviewClick = onWarningTextPreviewClicked,
                        unavailableText = stringResource(Res.string.engine_warning_text_unavailable),
                        supportingText = stringResource(Res.string.engine_warning_text_supporting),
                        resetContentDescription = stringResource(Res.string.engine_warning_text_reset_to_default),
                        previewContentDescription = stringResource(Res.string.engine_warning_text_preview),
                        selectedContentDescription = stringResource(Res.string.engine_warning_text_selected_icon),
                    )
                },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun IracingWindowsAutoReadoutEngineWarningDetailPanePreview() {
    KoDriverTheme {
        IracingWindowsAutoReadoutEngineWarningDetailPaneContent(
            uiState =
                IracingWindowsAutoReadoutEngineWarningDetailUiState(
                    enabledStates = EngineWarningReadoutItem.entries.associate { it.key to true },
                    isTextToSpeechAvailable = true,
                ),
        )
    }
}
