package kurou.kodriver.feature.iracingwindowsautoreadout.ffbclippingdetail

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kurou.kodriver.core.designsystem.DetailPaneCard
import kurou.kodriver.core.designsystem.DetailPaneCardTextField
import kurou.kodriver.core.designsystem.DetailPaneDescription
import kurou.kodriver.core.designsystem.KoDriverScrollableColumn
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.core.designsystem.rememberPendingText
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.model.READOUT_CUSTOM_TEXT_MAX_LENGTH
import kurou.kodriver.feature.iracingwindowsautoreadout.ffbclippingdetail.generated.resources.Res
import kurou.kodriver.feature.iracingwindowsautoreadout.ffbclippingdetail.generated.resources.ffb_clipping_countermeasure_description
import kurou.kodriver.feature.iracingwindowsautoreadout.ffbclippingdetail.generated.resources.ffb_clipping_description
import kurou.kodriver.feature.iracingwindowsautoreadout.ffbclippingdetail.generated.resources.ffb_clipping_detection_description
import kurou.kodriver.feature.iracingwindowsautoreadout.ffbclippingdetail.generated.resources.ffb_clipping_enabled
import kurou.kodriver.feature.iracingwindowsautoreadout.ffbclippingdetail.generated.resources.ffb_clipping_text_preview
import kurou.kodriver.feature.iracingwindowsautoreadout.ffbclippingdetail.generated.resources.ffb_clipping_text_reset_to_default
import kurou.kodriver.feature.iracingwindowsautoreadout.ffbclippingdetail.generated.resources.ffb_clipping_text_selected_icon
import kurou.kodriver.feature.iracingwindowsautoreadout.ffbclippingdetail.generated.resources.ffb_clipping_text_supporting
import kurou.kodriver.feature.iracingwindowsautoreadout.ffbclippingdetail.generated.resources.ffb_clipping_text_unavailable
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * iRacing の FFB クリッピングアナウンスの詳細ペイン。説明文と、有効スイッチ付きの読み上げ文言の編集欄を縦に並べて表示する。
 */
@Composable
public fun IracingWindowsAutoReadoutFfbClippingDetailPane(modifier: Modifier = Modifier) {
    val viewModel: IracingWindowsAutoReadoutFfbClippingDetailViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    DisposableEffect(viewModel) {
        onDispose { viewModel.onPreviewStopped() }
    }
    IracingWindowsAutoReadoutFfbClippingDetailPaneContent(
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
internal fun IracingWindowsAutoReadoutFfbClippingDetailPaneContent(
    uiState: IracingWindowsAutoReadoutFfbClippingDetailUiState = IracingWindowsAutoReadoutFfbClippingDetailUiState(),
    onEnabledChanged: (Boolean) -> Unit = {},
    onReadoutTextChanged: (String) -> Unit = {},
    onReadoutTextReset: () -> Unit = {},
    onPreviewClicked: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    KoDriverScrollableColumn(modifier = modifier) {
        DetailPaneDescription(text = stringResource(Res.string.ffb_clipping_description))
        DetailPaneDescription(text = stringResource(Res.string.ffb_clipping_detection_description))
        DetailPaneDescription(text = stringResource(Res.string.ffb_clipping_countermeasure_description))
        val textState = rememberPendingText(uiState.readoutText, READOUT_CUSTOM_TEXT_MAX_LENGTH)
        val currentText = textState.currentText
        DetailPaneCard(
            title = stringResource(Res.string.ffb_clipping_enabled),
            checked = uiState.enabled,
            onCheckedChange = onEnabledChanged,
            modifier = Modifier.padding(horizontal = KoDriverSpacing.small, vertical = KoDriverSpacing.extraSmall),
            bottomContent = {
                DetailPaneCardTextField(
                    value = currentText,
                    defaultValue = IRACING_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT,
                    onResetToDefault = {
                        textState.change(IRACING_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT)
                        onReadoutTextReset()
                    },
                    resetContentDescription = stringResource(Res.string.ffb_clipping_text_reset_to_default),
                    placeholder = IRACING_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT,
                    maxLength = READOUT_CUSTOM_TEXT_MAX_LENGTH,
                    onValueChangeFinished = {
                        textState.change(it)
                        onReadoutTextChanged(it)
                    },
                    onPreviewClick = onPreviewClicked,
                    enabled = uiState.isTextToSpeechAvailable,
                    selected = currentText.isNotBlank(),
                    supportingText =
                        when {
                            !uiState.isTextToSpeechAvailable -> {
                                stringResource(Res.string.ffb_clipping_text_unavailable)
                            }

                            currentText.isNotBlank() -> {
                                null
                            }

                            else -> {
                                stringResource(Res.string.ffb_clipping_text_supporting)
                            }
                        },
                    previewContentDescription = stringResource(Res.string.ffb_clipping_text_preview),
                    selectedContentDescription = stringResource(Res.string.ffb_clipping_text_selected_icon),
                )
            },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun IracingWindowsAutoReadoutFfbClippingDetailPanePreview() {
    KoDriverTheme {
        IracingWindowsAutoReadoutFfbClippingDetailPaneContent(
            uiState = IracingWindowsAutoReadoutFfbClippingDetailUiState(isTextToSpeechAvailable = true),
        )
    }
}
