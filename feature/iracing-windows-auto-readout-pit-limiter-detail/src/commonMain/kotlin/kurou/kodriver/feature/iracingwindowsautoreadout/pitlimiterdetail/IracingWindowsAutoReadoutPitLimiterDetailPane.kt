package kurou.kodriver.feature.iracingwindowsautoreadout.pitlimiterdetail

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
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_PIT_LIMITER_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.model.READOUT_CUSTOM_TEXT_MAX_LENGTH
import kurou.kodriver.feature.iracingwindowsautoreadout.pitlimiterdetail.generated.resources.Res
import kurou.kodriver.feature.iracingwindowsautoreadout.pitlimiterdetail.generated.resources.pit_limiter_countermeasure_description
import kurou.kodriver.feature.iracingwindowsautoreadout.pitlimiterdetail.generated.resources.pit_limiter_description
import kurou.kodriver.feature.iracingwindowsautoreadout.pitlimiterdetail.generated.resources.pit_limiter_detection_description
import kurou.kodriver.feature.iracingwindowsautoreadout.pitlimiterdetail.generated.resources.pit_limiter_enabled
import kurou.kodriver.feature.iracingwindowsautoreadout.pitlimiterdetail.generated.resources.pit_limiter_text_preview
import kurou.kodriver.feature.iracingwindowsautoreadout.pitlimiterdetail.generated.resources.pit_limiter_text_reset_to_default
import kurou.kodriver.feature.iracingwindowsautoreadout.pitlimiterdetail.generated.resources.pit_limiter_text_selected_icon
import kurou.kodriver.feature.iracingwindowsautoreadout.pitlimiterdetail.generated.resources.pit_limiter_text_supporting
import kurou.kodriver.feature.iracingwindowsautoreadout.pitlimiterdetail.generated.resources.pit_limiter_text_unavailable
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * iRacing の ピットリミッターアナウンスの詳細ペイン。説明文と、有効スイッチ付きの読み上げ文言の編集欄を縦に並べて表示する。
 */
@Composable
public fun IracingWindowsAutoReadoutPitLimiterDetailPane(modifier: Modifier = Modifier) {
    val viewModel: IracingWindowsAutoReadoutPitLimiterDetailViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    DisposableEffect(viewModel) {
        onDispose { viewModel.onPreviewStopped() }
    }
    IracingWindowsAutoReadoutPitLimiterDetailPaneContent(
        uiState = uiState,
        onEnabledChanged = viewModel::onEnabledChanged,
        onReadoutTextChanged = viewModel::onReadoutTextChanged,
        onReadoutTextReset = viewModel::onReadoutTextReset,
        onPreviewClicked = viewModel::onPreviewClicked,
        modifier = modifier,
    )
}

@Suppress("LongParameterList")
@Composable
internal fun IracingWindowsAutoReadoutPitLimiterDetailPaneContent(
    uiState: IracingWindowsAutoReadoutPitLimiterDetailUiState = IracingWindowsAutoReadoutPitLimiterDetailUiState(),
    onEnabledChanged: (Boolean) -> Unit = {},
    onReadoutTextChanged: (String) -> Unit = {},
    onReadoutTextReset: () -> Unit = {},
    onPreviewClicked: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    KoDriverScrollableColumn(modifier = modifier) {
        DetailPaneDescription(text = stringResource(Res.string.pit_limiter_description))
        DetailPaneDescription(text = stringResource(Res.string.pit_limiter_detection_description))
        DetailPaneDescription(text = stringResource(Res.string.pit_limiter_countermeasure_description))
        DetailPaneCard(
            title = stringResource(Res.string.pit_limiter_enabled),
            checked = uiState.enabled,
            onCheckedChange = onEnabledChanged,
            modifier = Modifier.padding(horizontal = KoDriverSpacing.small, vertical = KoDriverSpacing.extraSmall),
            bottomContent = {
                ReadoutCardTextField(
                    savedText = uiState.readoutText,
                    defaultText = IRACING_WINDOWS_PIT_LIMITER_READOUT_TEXT_DEFAULT,
                    placeholder = IRACING_WINDOWS_PIT_LIMITER_READOUT_TEXT_DEFAULT,
                    maxLength = READOUT_CUSTOM_TEXT_MAX_LENGTH,
                    isTextToSpeechAvailable = uiState.isTextToSpeechAvailable,
                    onTextChanged = onReadoutTextChanged,
                    onReset = onReadoutTextReset,
                    onPreviewClick = onPreviewClicked,
                    unavailableText = stringResource(Res.string.pit_limiter_text_unavailable),
                    supportingText = stringResource(Res.string.pit_limiter_text_supporting),
                    resetContentDescription = stringResource(Res.string.pit_limiter_text_reset_to_default),
                    previewContentDescription = stringResource(Res.string.pit_limiter_text_preview),
                    selectedContentDescription = stringResource(Res.string.pit_limiter_text_selected_icon),
                )
            },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun IracingWindowsAutoReadoutPitLimiterDetailPanePreview() {
    KoDriverTheme {
        IracingWindowsAutoReadoutPitLimiterDetailPaneContent(
            uiState = IracingWindowsAutoReadoutPitLimiterDetailUiState(isTextToSpeechAvailable = true),
        )
    }
}
