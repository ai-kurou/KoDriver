package kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail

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
import kurou.kodriver.core.designsystem.PlaceholderReadoutTextField
import kurou.kodriver.core.designsystem.ThresholdSlider
import kurou.kodriver.core.designsystem.formatSliderLabel
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_REMAINING_DISTANCE_METERS_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_REMAINING_DISTANCE_METERS_MAX
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_REMAINING_DISTANCE_METERS_MIN
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_REMAINING_DISTANCE_METERS_STEP
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_REMAINING_DISTANCE_PLACEHOLDER
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_REMAINING_DISTANCE_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_STAGE_PROGRESS_DIVISIONS_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_STAGE_PROGRESS_DIVISIONS_MAX
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_STAGE_PROGRESS_DIVISIONS_MIN
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_STAGE_PROGRESS_PLACEHOLDER
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_STAGE_PROGRESS_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.acrwindows.model.findUnknownAcrWindowsRemainingDistanceReadoutPlaceholders
import kurou.kodriver.domain.acrwindows.model.findUnknownAcrWindowsStageProgressReadoutPlaceholders
import kurou.kodriver.domain.model.READOUT_CUSTOM_TEXT_MAX_LENGTH
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.Res
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.readout_text_preview_unavailable
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.readout_text_selected_icon
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.readout_text_supporting
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.readout_text_unknown_placeholders
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.remaining_distance_card_title
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.remaining_distance_description
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.remaining_distance_distance_insert
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.remaining_distance_distance_placeholder_hint
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.remaining_distance_text_label
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.remaining_distance_text_preview
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.remaining_distance_text_reset
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.remaining_distance_threshold_description
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.remaining_distance_threshold_label
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.remaining_distance_threshold_reset
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.remaining_distance_threshold_subtitle
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.stage_progress_card_title
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.stage_progress_description
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.stage_progress_divisions_label
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.stage_progress_divisions_reset
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.stage_progress_divisions_subtitle
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.stage_progress_progress_insert
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.stage_progress_progress_placeholder_hint
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.stage_progress_text_label
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.stage_progress_text_preview
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.stage_progress_text_reset
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.math.roundToInt

private const val METERS_PER_KILOMETER = 1000f

/** 読み上げる距離カードの操作。 */
internal data class RemainingDistanceActions(
    val onEnabledChanged: (Boolean) -> Unit = {},
    val onThresholdChanged: (Int) -> Unit = {},
    val onThresholdReset: () -> Unit = {},
    val onTextChanged: (String) -> Unit = {},
    val onPreviewClicked: (String, Int) -> Unit = { _, _ -> },
)

/** コースの区切りカードの操作。 */
internal data class StageProgressActions(
    val onEnabledChanged: (Boolean) -> Unit = {},
    val onDivisionsChanged: (Int) -> Unit = {},
    val onDivisionsReset: () -> Unit = {},
    val onTextChanged: (String) -> Unit = {},
    val onPreviewClicked: (String, Int) -> Unit = { _, _ -> },
)

/** 読み上げ文言の編集欄で、カードごとに異なる文字列とプレースホルダー。 */
private data class ReadoutTextSpec(
    val label: String,
    val savedText: String,
    val defaultText: String,
    val placeholder: String,
    val insertLabel: String,
    val placeholderHint: String,
    val resetDescription: String,
    val previewDescription: String,
    val findUnknown: (String) -> List<String>,
)

/**
 * ACR のステージ残り距離アナウンスの詳細ペイン。読み上げる距離と、コースを等分した位置の読み上げを設定する。
 */
@Composable
public fun AcrWindowsAutoReadoutRemainingDistanceDetailPane(modifier: Modifier = Modifier) {
    val viewModel: AcrWindowsAutoReadoutRemainingDistanceDetailViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    DisposableEffect(viewModel) {
        onDispose { viewModel.onPreviewStopped() }
    }
    AcrWindowsAutoReadoutRemainingDistanceDetailPaneContent(
        uiState = uiState,
        distanceActions =
            RemainingDistanceActions(
                onEnabledChanged = viewModel::onEnabledChanged,
                onThresholdChanged = viewModel::onThresholdChanged,
                onThresholdReset = viewModel::onThresholdReset,
                onTextChanged = viewModel::onDistanceReadoutTextChanged,
                onPreviewClicked = viewModel::onDistancePreviewClicked,
            ),
        progressActions =
            StageProgressActions(
                onEnabledChanged = viewModel::onProgressEnabledChanged,
                onDivisionsChanged = viewModel::onProgressDivisionsChanged,
                onDivisionsReset = viewModel::onProgressDivisionsReset,
                onTextChanged = viewModel::onProgressReadoutTextChanged,
                onPreviewClicked = viewModel::onProgressPreviewClicked,
            ),
        modifier = modifier,
    )
}

@Composable
internal fun AcrWindowsAutoReadoutRemainingDistanceDetailPaneContent(
    uiState: AcrWindowsAutoReadoutRemainingDistanceDetailUiState =
        AcrWindowsAutoReadoutRemainingDistanceDetailUiState(),
    distanceActions: RemainingDistanceActions = RemainingDistanceActions(),
    progressActions: StageProgressActions = StageProgressActions(),
    modifier: Modifier = Modifier,
) {
    KoDriverScrollableColumn(modifier = modifier) {
        DetailPaneDescription(text = stringResource(Res.string.remaining_distance_description))
        RemainingDistanceCard(uiState, distanceActions)
        StageProgressCard(uiState, progressActions)
    }
}

@Composable
private fun RemainingDistanceCard(
    uiState: AcrWindowsAutoReadoutRemainingDistanceDetailUiState,
    actions: RemainingDistanceActions,
) {
    val labelTemplate = stringResource(Res.string.remaining_distance_threshold_label)
    val descriptionTemplate = stringResource(Res.string.remaining_distance_threshold_description)
    val min = ACR_WINDOWS_REMAINING_DISTANCE_METERS_MIN.toFloat()
    val max = ACR_WINDOWS_REMAINING_DISTANCE_METERS_MAX.toFloat()
    DetailPaneCard(
        title = stringResource(Res.string.remaining_distance_card_title),
        checked = uiState.enabled,
        onCheckedChange = actions.onEnabledChanged,
        modifier = Modifier.padding(horizontal = KoDriverSpacing.small, vertical = KoDriverSpacing.extraSmall),
        bottomContent = {
            Column(modifier = Modifier.fillMaxWidth()) {
                ReadoutTextField(
                    spec =
                        ReadoutTextSpec(
                            label = stringResource(Res.string.remaining_distance_text_label),
                            savedText = uiState.distanceReadoutText,
                            defaultText = ACR_WINDOWS_REMAINING_DISTANCE_READOUT_TEXT_DEFAULT,
                            placeholder = ACR_WINDOWS_REMAINING_DISTANCE_PLACEHOLDER,
                            insertLabel = stringResource(Res.string.remaining_distance_distance_insert),
                            placeholderHint = stringResource(Res.string.remaining_distance_distance_placeholder_hint),
                            resetDescription = stringResource(Res.string.remaining_distance_text_reset),
                            previewDescription = stringResource(Res.string.remaining_distance_text_preview),
                            findUnknown = ::findUnknownAcrWindowsRemainingDistanceReadoutPlaceholders,
                        ),
                    isTextToSpeechAvailable = uiState.isTextToSpeechAvailable,
                    onTextChanged = actions.onTextChanged,
                    onPreviewClick = { actions.onPreviewClicked(it, uiState.thresholdMeters) },
                )
                HorizontalDivider(modifier = Modifier.padding(KoDriverSpacing.small))
                DetailPaneSubtitle(text = stringResource(Res.string.remaining_distance_threshold_subtitle))
                DetailPaneBodyText(
                    text = descriptionTemplate.formatSliderLabel(uiState.thresholdMeters / METERS_PER_KILOMETER),
                )
                RemainingDistanceBar(
                    thresholdMeters = uiState.thresholdMeters,
                    modifier = Modifier.padding(vertical = KoDriverSpacing.small),
                )
                ThresholdSlider(
                    value = uiState.thresholdMeters.toFloat(),
                    valueRange = min..max,
                    steps = ((max - min) / ACR_WINDOWS_REMAINING_DISTANCE_METERS_STEP).roundToInt() - 1,
                    labelFormatter = { labelTemplate.formatSliderLabel(it / METERS_PER_KILOMETER) },
                    onValueChangeFinished = { actions.onThresholdChanged(it.roundToInt()) },
                    defaultValue = ACR_WINDOWS_REMAINING_DISTANCE_METERS_DEFAULT.toFloat(),
                    onResetToDefault = actions.onThresholdReset,
                    resetContentDescription = stringResource(Res.string.remaining_distance_threshold_reset),
                )
            }
        },
    )
}

@Composable
private fun StageProgressCard(
    uiState: AcrWindowsAutoReadoutRemainingDistanceDetailUiState,
    actions: StageProgressActions,
) {
    val labelTemplate = stringResource(Res.string.stage_progress_divisions_label)
    val descriptionTemplate = stringResource(Res.string.stage_progress_description)
    val min = ACR_WINDOWS_STAGE_PROGRESS_DIVISIONS_MIN.toFloat()
    val max = ACR_WINDOWS_STAGE_PROGRESS_DIVISIONS_MAX.toFloat()
    DetailPaneCard(
        title = stringResource(Res.string.stage_progress_card_title),
        checked = uiState.progressEnabled,
        onCheckedChange = actions.onEnabledChanged,
        modifier = Modifier.padding(horizontal = KoDriverSpacing.small, vertical = KoDriverSpacing.extraSmall),
        bottomContent = {
            Column(modifier = Modifier.fillMaxWidth()) {
                ReadoutTextField(
                    spec =
                        ReadoutTextSpec(
                            label = stringResource(Res.string.stage_progress_text_label),
                            savedText = uiState.progressReadoutText,
                            defaultText = ACR_WINDOWS_STAGE_PROGRESS_READOUT_TEXT_DEFAULT,
                            placeholder = ACR_WINDOWS_STAGE_PROGRESS_PLACEHOLDER,
                            insertLabel = stringResource(Res.string.stage_progress_progress_insert),
                            placeholderHint = stringResource(Res.string.stage_progress_progress_placeholder_hint),
                            resetDescription = stringResource(Res.string.stage_progress_text_reset),
                            previewDescription = stringResource(Res.string.stage_progress_text_preview),
                            findUnknown = ::findUnknownAcrWindowsStageProgressReadoutPlaceholders,
                        ),
                    isTextToSpeechAvailable = uiState.isTextToSpeechAvailable,
                    onTextChanged = actions.onTextChanged,
                    onPreviewClick = { actions.onPreviewClicked(it, uiState.progressDivisions) },
                )
                HorizontalDivider(modifier = Modifier.padding(KoDriverSpacing.small))
                DetailPaneSubtitle(text = stringResource(Res.string.stage_progress_divisions_subtitle))
                DetailPaneBodyText(text = descriptionTemplate.formatSliderLabel(uiState.progressDivisions))
                StageDivisionBar(
                    divisions = uiState.progressDivisions,
                    modifier = Modifier.padding(vertical = KoDriverSpacing.small),
                )
                ThresholdSlider(
                    value = uiState.progressDivisions.toFloat(),
                    valueRange = min..max,
                    steps = (max - min).roundToInt() - 1,
                    labelFormatter = { labelTemplate.formatSliderLabel(it.roundToInt()) },
                    onValueChangeFinished = { actions.onDivisionsChanged(it.roundToInt()) },
                    defaultValue = ACR_WINDOWS_STAGE_PROGRESS_DIVISIONS_DEFAULT.toFloat(),
                    onResetToDefault = actions.onDivisionsReset,
                    resetContentDescription = stringResource(Res.string.stage_progress_divisions_reset),
                )
            }
        },
    )
}

@Composable
private fun ReadoutTextField(
    spec: ReadoutTextSpec,
    isTextToSpeechAvailable: Boolean,
    onTextChanged: (String) -> Unit,
    onPreviewClick: (String) -> Unit,
) {
    PlaceholderReadoutTextField(
        label = spec.label,
        savedText = spec.savedText,
        defaultText = spec.defaultText,
        maxLength = READOUT_CUSTOM_TEXT_MAX_LENGTH,
        isTextToSpeechAvailable = isTextToSpeechAvailable,
        onTextChanged = onTextChanged,
        onPreviewClick = onPreviewClick,
        placeholder = spec.placeholder,
        insertLabel = spec.insertLabel,
        placeholderHint = spec.placeholderHint,
        resetContentDescription = spec.resetDescription,
        previewContentDescription = spec.previewDescription,
        selectedContentDescription = stringResource(Res.string.readout_text_selected_icon),
        unavailableText = stringResource(Res.string.readout_text_preview_unavailable),
        supportingText = stringResource(Res.string.readout_text_supporting),
        unknownPlaceholdersText = { currentText ->
            spec
                .findUnknown(currentText)
                .joinToString("、")
                .takeIf { it.isNotEmpty() }
                ?.let { stringResource(Res.string.readout_text_unknown_placeholders, it) }
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun AcrWindowsAutoReadoutRemainingDistanceDetailPanePreview() {
    KoDriverTheme {
        AcrWindowsAutoReadoutRemainingDistanceDetailPaneContent()
    }
}
