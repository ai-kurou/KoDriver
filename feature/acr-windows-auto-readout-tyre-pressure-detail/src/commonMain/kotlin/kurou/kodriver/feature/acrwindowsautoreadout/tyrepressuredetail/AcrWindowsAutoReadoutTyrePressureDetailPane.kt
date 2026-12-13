package kurou.kodriver.feature.acrwindowsautoreadout.tyrepressuredetail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kurou.kodriver.core.designsystem.DetailPaneBodyText
import kurou.kodriver.core.designsystem.DetailPaneCard
import kurou.kodriver.core.designsystem.DetailPaneDescription
import kurou.kodriver.core.designsystem.DetailPaneSubtitle
import kurou.kodriver.core.designsystem.KoDriverScrollableColumn
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.core.designsystem.PlaceholderInsertChip
import kurou.kodriver.core.designsystem.PlaceholderReadoutTextField
import kurou.kodriver.core.designsystem.ThresholdSlider
import kurou.kodriver.core.designsystem.formatSliderLabel
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_TYRE_PRESSURE_HIGH_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_TYRE_PRESSURE_HIGH_THRESHOLD_KPA_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_TYRE_PRESSURE_HIGH_THRESHOLD_KPA_MAX
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_TYRE_PRESSURE_HIGH_THRESHOLD_KPA_MIN
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_TYRE_PRESSURE_KPA_PLACEHOLDER
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_TYRE_PRESSURE_LOW_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_TYRE_PRESSURE_LOW_THRESHOLD_KPA_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_TYRE_PRESSURE_LOW_THRESHOLD_KPA_MAX
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_TYRE_PRESSURE_LOW_THRESHOLD_KPA_MIN
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_TYRE_PRESSURE_WHEEL_PLACEHOLDER
import kurou.kodriver.domain.acrwindows.model.findUnknownAcrWindowsTyrePressureWarningReadoutPlaceholders
import kurou.kodriver.domain.model.READOUT_CUSTOM_TEXT_MAX_LENGTH
import kurou.kodriver.feature.acrwindowsautoreadout.tyrepressuredetail.generated.resources.Res
import kurou.kodriver.feature.acrwindowsautoreadout.tyrepressuredetail.generated.resources.tyre_pressure_description
import kurou.kodriver.feature.acrwindowsautoreadout.tyrepressuredetail.generated.resources.tyre_pressure_high_card_title
import kurou.kodriver.feature.acrwindowsautoreadout.tyrepressuredetail.generated.resources.tyre_pressure_high_text_label
import kurou.kodriver.feature.acrwindowsautoreadout.tyrepressuredetail.generated.resources.tyre_pressure_high_text_preview
import kurou.kodriver.feature.acrwindowsautoreadout.tyrepressuredetail.generated.resources.tyre_pressure_high_text_reset
import kurou.kodriver.feature.acrwindowsautoreadout.tyrepressuredetail.generated.resources.tyre_pressure_high_threshold_description
import kurou.kodriver.feature.acrwindowsautoreadout.tyrepressuredetail.generated.resources.tyre_pressure_high_threshold_reset
import kurou.kodriver.feature.acrwindowsautoreadout.tyrepressuredetail.generated.resources.tyre_pressure_high_threshold_subtitle
import kurou.kodriver.feature.acrwindowsautoreadout.tyrepressuredetail.generated.resources.tyre_pressure_kpa_insert
import kurou.kodriver.feature.acrwindowsautoreadout.tyrepressuredetail.generated.resources.tyre_pressure_kpa_placeholder_hint
import kurou.kodriver.feature.acrwindowsautoreadout.tyrepressuredetail.generated.resources.tyre_pressure_low_card_title
import kurou.kodriver.feature.acrwindowsautoreadout.tyrepressuredetail.generated.resources.tyre_pressure_low_text_label
import kurou.kodriver.feature.acrwindowsautoreadout.tyrepressuredetail.generated.resources.tyre_pressure_low_text_preview
import kurou.kodriver.feature.acrwindowsautoreadout.tyrepressuredetail.generated.resources.tyre_pressure_low_text_reset
import kurou.kodriver.feature.acrwindowsautoreadout.tyrepressuredetail.generated.resources.tyre_pressure_low_threshold_description
import kurou.kodriver.feature.acrwindowsautoreadout.tyrepressuredetail.generated.resources.tyre_pressure_low_threshold_reset
import kurou.kodriver.feature.acrwindowsautoreadout.tyrepressuredetail.generated.resources.tyre_pressure_low_threshold_subtitle
import kurou.kodriver.feature.acrwindowsautoreadout.tyrepressuredetail.generated.resources.tyre_pressure_text_preview_unavailable
import kurou.kodriver.feature.acrwindowsautoreadout.tyrepressuredetail.generated.resources.tyre_pressure_text_selected_icon
import kurou.kodriver.feature.acrwindowsautoreadout.tyrepressuredetail.generated.resources.tyre_pressure_text_supporting
import kurou.kodriver.feature.acrwindowsautoreadout.tyrepressuredetail.generated.resources.tyre_pressure_text_unknown_placeholders
import kurou.kodriver.feature.acrwindowsautoreadout.tyrepressuredetail.generated.resources.tyre_pressure_threshold_label
import kurou.kodriver.feature.acrwindowsautoreadout.tyrepressuredetail.generated.resources.tyre_pressure_wheel_insert
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.math.roundToInt

/** 低下警告・上昇警告の片方の操作。 */
internal data class TyrePressureWarningActions(
    val onEnabledChanged: (Boolean) -> Unit = {},
    val onThresholdChanged: (Int) -> Unit = {},
    val onThresholdReset: () -> Unit = {},
    val onTextChanged: (String) -> Unit = {},
    val onPreviewClicked: (String, Int) -> Unit = { _, _ -> },
)

/** 低下警告・上昇警告で異なる表示内容と閾値の範囲。 */
private data class TyrePressureWarningSpec(
    val cardTitle: String,
    val textLabel: String,
    val textPreview: String,
    val textReset: String,
    val defaultText: String,
    val thresholdSubtitle: String,
    val thresholdDescription: String,
    val thresholdReset: String,
    val thresholdMin: Float,
    val thresholdMax: Float,
    val thresholdDefault: Float,
)

/**
 * AcrWindowsAutoReadoutTyrePressureDetail の画面を表示する Composable。
 */
@Composable
public fun AcrWindowsAutoReadoutTyrePressureDetailPane(modifier: Modifier = Modifier) {
    val viewModel: AcrWindowsAutoReadoutTyrePressureDetailViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    DisposableEffect(viewModel) {
        onDispose { viewModel.onPreviewStopped() }
    }
    AcrWindowsAutoReadoutTyrePressureDetailPaneContent(
        uiState = uiState,
        lowActions =
            TyrePressureWarningActions(
                onEnabledChanged = viewModel::onLowWarningEnabledChanged,
                onThresholdChanged = viewModel::onLowThresholdChanged,
                onThresholdReset = viewModel::onLowThresholdReset,
                onTextChanged = viewModel::onLowReadoutTextChanged,
                onPreviewClicked = viewModel::onPreviewClicked,
            ),
        highActions =
            TyrePressureWarningActions(
                onEnabledChanged = viewModel::onHighWarningEnabledChanged,
                onThresholdChanged = viewModel::onHighThresholdChanged,
                onThresholdReset = viewModel::onHighThresholdReset,
                onTextChanged = viewModel::onHighReadoutTextChanged,
                onPreviewClicked = viewModel::onPreviewClicked,
            ),
        modifier = modifier,
    )
}

@Composable
internal fun AcrWindowsAutoReadoutTyrePressureDetailPaneContent(
    uiState: AcrWindowsAutoReadoutTyrePressureDetailUiState = AcrWindowsAutoReadoutTyrePressureDetailUiState(),
    lowActions: TyrePressureWarningActions = TyrePressureWarningActions(),
    highActions: TyrePressureWarningActions = TyrePressureWarningActions(),
    modifier: Modifier = Modifier,
) {
    KoDriverScrollableColumn(modifier = modifier) {
        DetailPaneDescription(text = stringResource(Res.string.tyre_pressure_description))
        TyrePressureWarningCard(
            state = uiState.low,
            spec =
                TyrePressureWarningSpec(
                    cardTitle = stringResource(Res.string.tyre_pressure_low_card_title),
                    textLabel = stringResource(Res.string.tyre_pressure_low_text_label),
                    textPreview = stringResource(Res.string.tyre_pressure_low_text_preview),
                    textReset = stringResource(Res.string.tyre_pressure_low_text_reset),
                    defaultText = ACR_WINDOWS_TYRE_PRESSURE_LOW_READOUT_TEXT_DEFAULT,
                    thresholdSubtitle = stringResource(Res.string.tyre_pressure_low_threshold_subtitle),
                    thresholdDescription = stringResource(Res.string.tyre_pressure_low_threshold_description),
                    thresholdReset = stringResource(Res.string.tyre_pressure_low_threshold_reset),
                    thresholdMin = ACR_WINDOWS_TYRE_PRESSURE_LOW_THRESHOLD_KPA_MIN.value.toFloat(),
                    thresholdMax = ACR_WINDOWS_TYRE_PRESSURE_LOW_THRESHOLD_KPA_MAX.value.toFloat(),
                    thresholdDefault = ACR_WINDOWS_TYRE_PRESSURE_LOW_THRESHOLD_KPA_DEFAULT.value.toFloat(),
                ),
            isTextToSpeechAvailable = uiState.isTextToSpeechAvailable,
            actions = lowActions,
        )
        TyrePressureWarningCard(
            state = uiState.high,
            spec =
                TyrePressureWarningSpec(
                    cardTitle = stringResource(Res.string.tyre_pressure_high_card_title),
                    textLabel = stringResource(Res.string.tyre_pressure_high_text_label),
                    textPreview = stringResource(Res.string.tyre_pressure_high_text_preview),
                    textReset = stringResource(Res.string.tyre_pressure_high_text_reset),
                    defaultText = ACR_WINDOWS_TYRE_PRESSURE_HIGH_READOUT_TEXT_DEFAULT,
                    thresholdSubtitle = stringResource(Res.string.tyre_pressure_high_threshold_subtitle),
                    thresholdDescription = stringResource(Res.string.tyre_pressure_high_threshold_description),
                    thresholdReset = stringResource(Res.string.tyre_pressure_high_threshold_reset),
                    thresholdMin = ACR_WINDOWS_TYRE_PRESSURE_HIGH_THRESHOLD_KPA_MIN.value.toFloat(),
                    thresholdMax = ACR_WINDOWS_TYRE_PRESSURE_HIGH_THRESHOLD_KPA_MAX.value.toFloat(),
                    thresholdDefault = ACR_WINDOWS_TYRE_PRESSURE_HIGH_THRESHOLD_KPA_DEFAULT.value.toFloat(),
                ),
            isTextToSpeechAvailable = uiState.isTextToSpeechAvailable,
            actions = highActions,
        )
    }
}

@Composable
private fun TyrePressureWarningCard(
    state: TyrePressureWarningUiState,
    spec: TyrePressureWarningSpec,
    isTextToSpeechAvailable: Boolean,
    actions: TyrePressureWarningActions,
) {
    val labelTemplate = stringResource(Res.string.tyre_pressure_threshold_label)
    DetailPaneCard(
        title = spec.cardTitle,
        checked = state.enabled,
        onCheckedChange = actions.onEnabledChanged,
        modifier = Modifier.padding(horizontal = KoDriverSpacing.small, vertical = KoDriverSpacing.extraSmall),
        bottomContent = {
            Column(modifier = Modifier.fillMaxWidth()) {
                PlaceholderReadoutTextField(
                    label = spec.textLabel,
                    savedText = state.readoutText,
                    defaultText = spec.defaultText,
                    maxLength = READOUT_CUSTOM_TEXT_MAX_LENGTH,
                    isTextToSpeechAvailable = isTextToSpeechAvailable,
                    onTextChanged = actions.onTextChanged,
                    onPreviewClick = { actions.onPreviewClicked(it, state.thresholdKpa) },
                    placeholder = ACR_WINDOWS_TYRE_PRESSURE_KPA_PLACEHOLDER,
                    insertLabel = stringResource(Res.string.tyre_pressure_kpa_insert),
                    placeholderHint = stringResource(Res.string.tyre_pressure_kpa_placeholder_hint),
                    resetContentDescription = spec.textReset,
                    previewContentDescription = spec.textPreview,
                    selectedContentDescription = stringResource(Res.string.tyre_pressure_text_selected_icon),
                    unavailableText = stringResource(Res.string.tyre_pressure_text_preview_unavailable),
                    supportingText = stringResource(Res.string.tyre_pressure_text_supporting),
                    leadingChips =
                        listOf(
                            PlaceholderInsertChip(
                                placeholder = ACR_WINDOWS_TYRE_PRESSURE_WHEEL_PLACEHOLDER,
                                label = stringResource(Res.string.tyre_pressure_wheel_insert),
                            ),
                        ),
                    unknownPlaceholdersText = { currentText ->
                        findUnknownAcrWindowsTyrePressureWarningReadoutPlaceholders(currentText)
                            .joinToString("、")
                            .takeIf { it.isNotEmpty() }
                            ?.let { stringResource(Res.string.tyre_pressure_text_unknown_placeholders, it) }
                    },
                )
                HorizontalDivider(modifier = Modifier.padding(KoDriverSpacing.small))
                DetailPaneSubtitle(text = spec.thresholdSubtitle)
                DetailPaneBodyText(text = spec.thresholdDescription.formatSliderLabel(state.thresholdKpa))
                ThresholdSlider(
                    value = state.thresholdKpa.toFloat(),
                    valueRange = spec.thresholdMin..spec.thresholdMax,
                    steps = (spec.thresholdMax - spec.thresholdMin).toInt() - 1,
                    labelFormatter = { labelTemplate.formatSliderLabel(it.roundToInt()) },
                    onValueChangeFinished = { actions.onThresholdChanged(it.roundToInt()) },
                    defaultValue = spec.thresholdDefault,
                    onResetToDefault = actions.onThresholdReset,
                    resetContentDescription = spec.thresholdReset,
                )
            }
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun AcrWindowsAutoReadoutTyrePressureDetailPanePreview() {
    KoDriverTheme {
        AcrWindowsAutoReadoutTyrePressureDetailPaneContent(
            uiState = AcrWindowsAutoReadoutTyrePressureDetailUiState(isTextToSpeechAvailable = true),
        )
    }
}
