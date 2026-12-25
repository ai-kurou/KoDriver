package kurou.kodriver.feature.iracingwindowsautoreadout.vehicleapproachdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import kurou.kodriver.core.designsystem.DetailPaneLabeledTextField
import kurou.kodriver.core.designsystem.DetailPaneSubtitle
import kurou.kodriver.core.designsystem.HelpIconButton
import kurou.kodriver.core.designsystem.KoDriverScrollableColumn
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.core.designsystem.ThresholdSlider
import kurou.kodriver.core.designsystem.formatSliderLabel
import kurou.kodriver.core.designsystem.rememberPendingText
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_VEHICLE_APPROACH_SUSTAINED_DURATION_SECONDS_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_VEHICLE_APPROACH_SUSTAINED_DURATION_SECONDS_MAX
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_VEHICLE_APPROACH_SUSTAINED_DURATION_SECONDS_MIN
import kurou.kodriver.domain.model.READOUT_CUSTOM_TEXT_MAX_LENGTH
import kurou.kodriver.feature.iracingwindowsautoreadout.vehicleapproachdetail.generated.resources.Res
import kurou.kodriver.feature.iracingwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_description
import kurou.kodriver.feature.iracingwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_duration_reset_to_default
import kurou.kodriver.feature.iracingwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_help_description
import kurou.kodriver.feature.iracingwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_help_icon_content_description
import kurou.kodriver.feature.iracingwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_help_subtitle
import kurou.kodriver.feature.iracingwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_left_label
import kurou.kodriver.feature.iracingwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_left_right_label
import kurou.kodriver.feature.iracingwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_right_label
import kurou.kodriver.feature.iracingwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_start_readout_switch_label
import kurou.kodriver.feature.iracingwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_sustained_duration_label
import kurou.kodriver.feature.iracingwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_sustained_readout_switch_label
import kurou.kodriver.feature.iracingwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_sustained_text_unavailable
import kurou.kodriver.feature.iracingwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_text_preview
import kurou.kodriver.feature.iracingwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_text_reset_to_default
import kurou.kodriver.feature.iracingwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_text_selected_icon
import kurou.kodriver.feature.iracingwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_text_supporting
import kurou.kodriver.feature.iracingwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_text_unavailable
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.math.roundToInt

private const val SUSTAINED_DURATION_MIN =
    IRACING_WINDOWS_VEHICLE_APPROACH_SUSTAINED_DURATION_SECONDS_MIN.toFloat()
private const val SUSTAINED_DURATION_MAX =
    IRACING_WINDOWS_VEHICLE_APPROACH_SUSTAINED_DURATION_SECONDS_MAX.toFloat()

/**
 * IracingWindowsAutoReadoutVehicleApproachDetail の画面を表示する Composable。
 */
@Composable
public fun IracingWindowsAutoReadoutVehicleApproachDetailPane(modifier: Modifier = Modifier) {
    val viewModel: IracingWindowsAutoReadoutVehicleApproachDetailViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    DisposableEffect(viewModel) {
        onDispose { viewModel.onPreviewStopped() }
    }
    IracingWindowsAutoReadoutVehicleApproachDetailPaneContent(
        uiState = uiState,
        onStartReadoutEnabledChanged = viewModel::onStartReadoutEnabledChanged,
        onSustainedReadoutEnabledChanged = viewModel::onSustainedReadoutEnabledChanged,
        onSustainedDurationSecondsChanged = viewModel::onSustainedDurationSecondsChanged,
        onSustainedDurationSecondsReset = viewModel::onSustainedDurationSecondsReset,
        onTextChanged = viewModel::onTextChanged,
        onTextReset = viewModel::onTextReset,
        onPreviewClick = viewModel::onPreviewClicked,
        modifier = modifier,
    )
}

@Composable
internal fun IracingWindowsAutoReadoutVehicleApproachDetailPaneContent(
    uiState: IracingWindowsAutoReadoutVehicleApproachDetailUiState,
    modifier: Modifier = Modifier,
    onStartReadoutEnabledChanged: (Boolean) -> Unit = {},
    onSustainedReadoutEnabledChanged: (Boolean) -> Unit = {},
    onSustainedDurationSecondsChanged: (Int) -> Unit = {},
    onSustainedDurationSecondsReset: () -> Unit = {},
    onTextChanged: (VehicleApproachReadoutItem, String) -> Unit = { _, _ -> },
    onTextReset: (VehicleApproachReadoutItem) -> Unit = {},
    onPreviewClick: (String) -> Unit = {},
) {
    val durationLabel = stringResource(Res.string.vehicle_approach_sustained_duration_label)
    val startUnavailable = stringResource(Res.string.vehicle_approach_text_unavailable)
    val sustainedUnavailable = stringResource(Res.string.vehicle_approach_sustained_text_unavailable)
    val leftLabel = stringResource(Res.string.vehicle_approach_left_label)
    val rightLabel = stringResource(Res.string.vehicle_approach_right_label)

    @Composable
    fun Field(
        item: VehicleApproachReadoutItem,
        label: String,
        unavailableText: String,
    ) {
        ReadoutTextField(
            label = label,
            text = uiState.texts.getValue(item),
            defaultText = item.defaultText,
            isTextToSpeechAvailable = uiState.isTextToSpeechAvailable,
            unavailableText = unavailableText,
            onTextChanged = { onTextChanged(item, it) },
            onReset = { onTextReset(item) },
            onPreviewClick = onPreviewClick,
        )
    }

    KoDriverScrollableColumn(modifier = modifier) {
        DetailPaneDescription(text = stringResource(Res.string.vehicle_approach_description))
        DetailPaneSubtitle(
            text = stringResource(Res.string.vehicle_approach_help_subtitle),
            modifier = Modifier.padding(horizontal = KoDriverSpacing.large),
            trailingContent = {
                HelpIconButton(
                    contentDescription = stringResource(Res.string.vehicle_approach_help_icon_content_description),
                    sheetContent = { VehicleApproachHelpSheetContent() },
                )
            },
        )
        DetailPaneCard(
            title = stringResource(Res.string.vehicle_approach_start_readout_switch_label),
            checked = uiState.startReadoutEnabled,
            onCheckedChange = onStartReadoutEnabledChanged,
            modifier = Modifier.padding(horizontal = KoDriverSpacing.small, vertical = KoDriverSpacing.extraSmall),
            bottomContent = {
                Column(verticalArrangement = Arrangement.spacedBy(KoDriverSpacing.large)) {
                    Field(VehicleApproachReadoutItem.Left, leftLabel, startUnavailable)
                    Field(VehicleApproachReadoutItem.Right, rightLabel, startUnavailable)
                    Field(
                        VehicleApproachReadoutItem.LeftRight,
                        stringResource(Res.string.vehicle_approach_left_right_label),
                        startUnavailable,
                    )
                }
            },
        )
        DetailPaneCard(
            title = stringResource(Res.string.vehicle_approach_sustained_readout_switch_label),
            checked = uiState.sustainedReadoutEnabled,
            onCheckedChange = onSustainedReadoutEnabledChanged,
            modifier = Modifier.padding(horizontal = KoDriverSpacing.small, vertical = KoDriverSpacing.extraSmall),
            bottomContent = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(KoDriverSpacing.large)) {
                        Field(VehicleApproachReadoutItem.SustainedLeft, leftLabel, sustainedUnavailable)
                        Field(VehicleApproachReadoutItem.SustainedRight, rightLabel, sustainedUnavailable)
                    }
                    HorizontalDivider(
                        modifier =
                            Modifier.padding(
                                horizontal = KoDriverSpacing.small,
                                vertical = KoDriverSpacing.medium,
                            ),
                    )
                    ThresholdSlider(
                        value = uiState.sustainedDurationSeconds.toFloat(),
                        valueRange = SUSTAINED_DURATION_MIN..SUSTAINED_DURATION_MAX,
                        steps = (SUSTAINED_DURATION_MAX - SUSTAINED_DURATION_MIN).toInt() - 1,
                        labelFormatter = { durationLabel.formatSliderLabel(it.roundToInt().toFloat()) },
                        onValueChangeFinished = { onSustainedDurationSecondsChanged(it.roundToInt()) },
                        defaultValue =
                            IRACING_WINDOWS_VEHICLE_APPROACH_SUSTAINED_DURATION_SECONDS_DEFAULT.toFloat(),
                        onResetToDefault = onSustainedDurationSecondsReset,
                        resetContentDescription =
                            stringResource(Res.string.vehicle_approach_duration_reset_to_default),
                    )
                }
            },
        )
    }
}

/** 読み上げる条件と読み上げない条件を説明するヘルプシートの内容。 */
@Composable
internal fun VehicleApproachHelpSheetContent(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth().padding(horizontal = KoDriverSpacing.large)) {
        DetailPaneBodyText(text = stringResource(Res.string.vehicle_approach_help_description))
        Spacer(modifier = Modifier.height(KoDriverSpacing.extraLarge))
    }
}

/** 読み上げ文言の入力と試聴を提供する。空白の場合は読み上げない。 */
@Composable
private fun ReadoutTextField(
    label: String,
    text: String,
    defaultText: String,
    isTextToSpeechAvailable: Boolean,
    unavailableText: String,
    onTextChanged: (String) -> Unit,
    onReset: () -> Unit,
    onPreviewClick: (String) -> Unit,
) {
    val textState = rememberPendingText(text, READOUT_CUSTOM_TEXT_MAX_LENGTH)
    val currentText = textState.currentText
    DetailPaneLabeledTextField(
        label = label,
        value = currentText,
        defaultValue = defaultText,
        onResetToDefault = {
            textState.change(defaultText)
            onReset()
        },
        resetContentDescription = stringResource(Res.string.vehicle_approach_text_reset_to_default),
        maxLength = READOUT_CUSTOM_TEXT_MAX_LENGTH,
        onValueChangeFinished = {
            textState.change(it)
            onTextChanged(it)
        },
        onPreviewClick = onPreviewClick,
        enabled = isTextToSpeechAvailable,
        selected = currentText.isNotBlank(),
        supportingText =
            when {
                !isTextToSpeechAvailable -> unavailableText
                currentText.isNotBlank() -> null
                else -> stringResource(Res.string.vehicle_approach_text_supporting)
            },
        previewContentDescription = stringResource(Res.string.vehicle_approach_text_preview),
        selectedContentDescription = stringResource(Res.string.vehicle_approach_text_selected_icon),
    )
}

@Preview(showBackground = true)
@Composable
private fun IracingWindowsAutoReadoutVehicleApproachDetailPanePreview() {
    KoDriverTheme {
        IracingWindowsAutoReadoutVehicleApproachDetailPaneContent(
            uiState = IracingWindowsAutoReadoutVehicleApproachDetailUiState(),
        )
    }
}
