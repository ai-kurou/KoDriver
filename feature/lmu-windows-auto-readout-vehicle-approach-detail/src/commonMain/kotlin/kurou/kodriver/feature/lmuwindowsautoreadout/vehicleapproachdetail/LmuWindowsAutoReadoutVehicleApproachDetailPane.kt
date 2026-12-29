package kurou.kodriver.feature.lmuwindowsautoreadout.vehicleapproachdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kurou.kodriver.core.designsystem.DetailPaneCard
import kurou.kodriver.core.designsystem.DetailPaneDescription
import kurou.kodriver.core.designsystem.DetailPaneSubtitle
import kurou.kodriver.core.designsystem.HelpIconButton
import kurou.kodriver.core.designsystem.KoDriverHelpSheetImageContent
import kurou.kodriver.core.designsystem.KoDriverScrollableColumn
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverSwitch
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.core.designsystem.PendingReadoutTextField
import kurou.kodriver.core.designsystem.ThresholdSlider
import kurou.kodriver.core.designsystem.formatSliderLabel
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_APPROACH_LATERAL_THRESHOLD_METERS_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_APPROACH_LATERAL_THRESHOLD_METERS_MAX
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_APPROACH_LATERAL_THRESHOLD_METERS_MIN
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_APPROACH_LONGITUDINAL_THRESHOLD_METERS_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_APPROACH_LONGITUDINAL_THRESHOLD_METERS_MAX
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_APPROACH_LONGITUDINAL_THRESHOLD_METERS_MIN
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_APPROACH_START_LEFT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_APPROACH_START_RIGHT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_APPROACH_SUSTAINED_DURATION_SECONDS_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_APPROACH_SUSTAINED_DURATION_SECONDS_MAX
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_APPROACH_SUSTAINED_DURATION_SECONDS_MIN
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_APPROACH_SUSTAINED_LEFT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_APPROACH_SUSTAINED_RIGHT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_APPROACH_THREE_WIDE_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.model.READOUT_CUSTOM_TEXT_MAX_LENGTH
import kurou.kodriver.feature.lmuwindowsautoreadout.vehicleapproachdetail.generated.resources.Res
import kurou.kodriver.feature.lmuwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach
import kurou.kodriver.feature.lmuwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_description
import kurou.kodriver.feature.lmuwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_first_lap_subtitle
import kurou.kodriver.feature.lmuwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_help_description
import kurou.kodriver.feature.lmuwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_help_icon_content_description
import kurou.kodriver.feature.lmuwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_lateral_label
import kurou.kodriver.feature.lmuwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_longitudinal_label
import kurou.kodriver.feature.lmuwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_skip_first_lap_subtitle
import kurou.kodriver.feature.lmuwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_skip_first_lap_switch_content_description
import kurou.kodriver.feature.lmuwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_start_left_label
import kurou.kodriver.feature.lmuwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_start_readout_switch_label
import kurou.kodriver.feature.lmuwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_start_right_label
import kurou.kodriver.feature.lmuwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_sustained_duration_label
import kurou.kodriver.feature.lmuwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_sustained_readout_switch_label
import kurou.kodriver.feature.lmuwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_sustained_text_unavailable
import kurou.kodriver.feature.lmuwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_text_preview
import kurou.kodriver.feature.lmuwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_text_reset_to_default
import kurou.kodriver.feature.lmuwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_text_selected_icon
import kurou.kodriver.feature.lmuwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_text_supporting
import kurou.kodriver.feature.lmuwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_text_unavailable
import kurou.kodriver.feature.lmuwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_three_wide_label
import kurou.kodriver.feature.lmuwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_threshold_reset_to_default
import kurou.kodriver.feature.lmuwindowsautoreadout.vehicleapproachdetail.generated.resources.vehicle_approach_threshold_subtitle
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.math.roundToInt

private const val LONGITUDINAL_THRESHOLD_MIN = LMU_WINDOWS_VEHICLE_APPROACH_LONGITUDINAL_THRESHOLD_METERS_MIN.toFloat()
private const val LONGITUDINAL_THRESHOLD_MAX = LMU_WINDOWS_VEHICLE_APPROACH_LONGITUDINAL_THRESHOLD_METERS_MAX.toFloat()
private const val LATERAL_THRESHOLD_MIN = LMU_WINDOWS_VEHICLE_APPROACH_LATERAL_THRESHOLD_METERS_MIN.toFloat()
private const val LATERAL_THRESHOLD_MAX = LMU_WINDOWS_VEHICLE_APPROACH_LATERAL_THRESHOLD_METERS_MAX.toFloat()
private const val SUSTAINED_DURATION_MIN = LMU_WINDOWS_VEHICLE_APPROACH_SUSTAINED_DURATION_SECONDS_MIN.toFloat()
private const val SUSTAINED_DURATION_MAX = LMU_WINDOWS_VEHICLE_APPROACH_SUSTAINED_DURATION_SECONDS_MAX.toFloat()

/**
 * LmuWindowsAutoReadoutVehicleApproachDetail の画面を表示する Composable。
 */
@Composable
public fun LmuWindowsAutoReadoutVehicleApproachDetailPane(modifier: Modifier = Modifier) {
    val viewModel: LmuWindowsAutoReadoutVehicleApproachDetailViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val readoutTextSettings = viewModel.readoutTextSettings
    DisposableEffect(viewModel) {
        onDispose { readoutTextSettings.onPreviewStopped() }
    }
    LmuWindowsAutoReadoutVehicleApproachDetailPaneContent(
        uiState = uiState,
        onLongitudinalThresholdChanged = viewModel::onLongitudinalThresholdChanged,
        onLateralThresholdChanged = viewModel::onLateralThresholdChanged,
        onResetLongitudinalThreshold = viewModel::onResetLongitudinalThreshold,
        onResetLateralThreshold = viewModel::onResetLateralThreshold,
        onSustainedApproachDurationSecondsChanged = viewModel::onSustainedApproachDurationSecondsChanged,
        onResetSustainedApproachDurationSeconds = viewModel::onResetSustainedApproachDurationSeconds,
        onSkipFirstLapChanged = viewModel::onSkipFirstLapChanged,
        onStartReadoutEnabledChanged = viewModel::onStartReadoutEnabledChanged,
        onSustainedReadoutEnabledChanged = viewModel::onSustainedReadoutEnabledChanged,
        onStartLeftTextChanged = { readoutTextSettings.onTextChanged(VehicleApproachReadoutTextSlot.StartLeft, it) },
        onStartLeftTextReset = { readoutTextSettings.onTextReset(VehicleApproachReadoutTextSlot.StartLeft) },
        onStartRightTextChanged = { readoutTextSettings.onTextChanged(VehicleApproachReadoutTextSlot.StartRight, it) },
        onStartRightTextReset = { readoutTextSettings.onTextReset(VehicleApproachReadoutTextSlot.StartRight) },
        onThreeWideTextChanged = { readoutTextSettings.onTextChanged(VehicleApproachReadoutTextSlot.ThreeWide, it) },
        onThreeWideTextReset = { readoutTextSettings.onTextReset(VehicleApproachReadoutTextSlot.ThreeWide) },
        onThreeWideTextPreviewClicked = {
            readoutTextSettings.onPreviewClicked(it)
        },
        onStartLeftTextPreviewClicked = {
            readoutTextSettings.onPreviewClicked(it)
        },
        onStartRightTextPreviewClicked = {
            readoutTextSettings.onPreviewClicked(it)
        },
        onSustainedLeftTextChanged = {
            readoutTextSettings.onTextChanged(VehicleApproachReadoutTextSlot.SustainedLeft, it)
        },
        onSustainedLeftTextReset = { readoutTextSettings.onTextReset(VehicleApproachReadoutTextSlot.SustainedLeft) },
        onSustainedRightTextChanged = {
            readoutTextSettings.onTextChanged(VehicleApproachReadoutTextSlot.SustainedRight, it)
        },
        onSustainedRightTextReset = { readoutTextSettings.onTextReset(VehicleApproachReadoutTextSlot.SustainedRight) },
        onSustainedLeftTextPreviewClicked = {
            readoutTextSettings.onPreviewClicked(it)
        },
        onSustainedRightTextPreviewClicked = {
            readoutTextSettings.onPreviewClicked(it)
        },
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LmuWindowsAutoReadoutVehicleApproachDetailPaneContent(
    uiState: LmuWindowsAutoReadoutVehicleApproachDetailUiState,
    modifier: Modifier = Modifier,
    onLongitudinalThresholdChanged: (Double) -> Unit = {},
    onLateralThresholdChanged: (Double) -> Unit = {},
    onResetLongitudinalThreshold: () -> Unit = {},
    onResetLateralThreshold: () -> Unit = {},
    onSustainedApproachDurationSecondsChanged: (Int) -> Unit = {},
    onResetSustainedApproachDurationSeconds: () -> Unit = {},
    onSkipFirstLapChanged: (Boolean) -> Unit = {},
    onStartReadoutEnabledChanged: (Boolean) -> Unit = {},
    onSustainedReadoutEnabledChanged: (Boolean) -> Unit = {},
    onStartLeftTextChanged: (String) -> Unit = {},
    onStartLeftTextReset: () -> Unit = {},
    onStartRightTextChanged: (String) -> Unit = {},
    onStartRightTextReset: () -> Unit = {},
    onStartLeftTextPreviewClicked: (String) -> Unit = {},
    onStartRightTextPreviewClicked: (String) -> Unit = {},
    onThreeWideTextChanged: (String) -> Unit = {},
    onThreeWideTextReset: () -> Unit = {},
    onThreeWideTextPreviewClicked: (String) -> Unit = {},
    onSustainedLeftTextChanged: (String) -> Unit = {},
    onSustainedLeftTextReset: () -> Unit = {},
    onSustainedRightTextChanged: (String) -> Unit = {},
    onSustainedRightTextReset: () -> Unit = {},
    onSustainedLeftTextPreviewClicked: (String) -> Unit = {},
    onSustainedRightTextPreviewClicked: (String) -> Unit = {},
) {
    val longitudinalLabel = stringResource(Res.string.vehicle_approach_longitudinal_label)
    val lateralLabel = stringResource(Res.string.vehicle_approach_lateral_label)
    val sustainedDurationLabel = stringResource(Res.string.vehicle_approach_sustained_duration_label)

    KoDriverScrollableColumn(modifier = modifier) {
        DetailPaneDescription(
            text = stringResource(Res.string.vehicle_approach_description),
        )
        DetailPaneSubtitle(
            text = stringResource(Res.string.vehicle_approach_threshold_subtitle),
            modifier = Modifier.padding(horizontal = KoDriverSpacing.large),
            trailingContent = {
                HelpIconButton(
                    contentDescription = stringResource(Res.string.vehicle_approach_help_icon_content_description),
                    sheetContent = { VehicleApproachHelpSheetContent() },
                )
            },
        )
        val defaultLongitudinal =
            LMU_WINDOWS_VEHICLE_APPROACH_LONGITUDINAL_THRESHOLD_METERS_DEFAULT.toFloat()
        val defaultLateral = LMU_WINDOWS_VEHICLE_APPROACH_LATERAL_THRESHOLD_METERS_DEFAULT.toFloat()
        val defaultSustainedDuration =
            LMU_WINDOWS_VEHICLE_APPROACH_SUSTAINED_DURATION_SECONDS_DEFAULT.toFloat()
        val resetToDefaultLabel = stringResource(Res.string.vehicle_approach_threshold_reset_to_default)
        ThresholdSlider(
            value = uiState.longitudinalThresholdMeters.toFloat(),
            valueRange = LONGITUDINAL_THRESHOLD_MIN..LONGITUDINAL_THRESHOLD_MAX,
            labelFormatter = { longitudinalLabel.formatSliderLabel(it) },
            onValueChangeFinished = { onLongitudinalThresholdChanged(it.toDouble()) },
            modifier = Modifier.padding(horizontal = KoDriverSpacing.large),
            defaultValue = defaultLongitudinal,
            onResetToDefault = onResetLongitudinalThreshold,
            resetContentDescription = resetToDefaultLabel,
        )
        ThresholdSlider(
            value = uiState.lateralThresholdMeters.toFloat(),
            valueRange = LATERAL_THRESHOLD_MIN..LATERAL_THRESHOLD_MAX,
            labelFormatter = { lateralLabel.formatSliderLabel(it) },
            onValueChangeFinished = { onLateralThresholdChanged(it.toDouble()) },
            modifier = Modifier.padding(horizontal = KoDriverSpacing.large),
            defaultValue = defaultLateral,
            onResetToDefault = onResetLateralThreshold,
            resetContentDescription = resetToDefaultLabel,
        )
        DetailPaneSubtitle(
            text = stringResource(Res.string.vehicle_approach_first_lap_subtitle),
            modifier = Modifier.padding(horizontal = KoDriverSpacing.large),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier =
                Modifier.fillMaxWidth().padding(
                    horizontal = KoDriverSpacing.large,
                    vertical = KoDriverSpacing.extraSmall,
                ),
        ) {
            Text(
                text = stringResource(Res.string.vehicle_approach_skip_first_lap_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(KoDriverSpacing.large))
            val skipFirstLapSwitchDescription =
                stringResource(Res.string.vehicle_approach_skip_first_lap_switch_content_description)
            KoDriverSwitch(
                checked = uiState.skipFirstLap,
                onCheckedChange = onSkipFirstLapChanged,
                modifier = Modifier.semantics { contentDescription = skipFirstLapSwitchDescription },
            )
        }
        DetailPaneCard(
            title = stringResource(Res.string.vehicle_approach_start_readout_switch_label),
            checked = uiState.startReadoutEnabled,
            onCheckedChange = onStartReadoutEnabledChanged,
            modifier = Modifier.padding(horizontal = KoDriverSpacing.small, vertical = KoDriverSpacing.extraSmall),
            bottomContent = {
                Column(verticalArrangement = Arrangement.spacedBy(KoDriverSpacing.large)) {
                    PendingReadoutTextField(
                        label = stringResource(Res.string.vehicle_approach_start_left_label),
                        savedText = uiState.startLeftText,
                        isTextToSpeechAvailable = uiState.isTextToSpeechAvailable,
                        unavailableText = stringResource(Res.string.vehicle_approach_text_unavailable),
                        onTextChanged = onStartLeftTextChanged,
                        defaultText = LMU_WINDOWS_VEHICLE_APPROACH_START_LEFT_READOUT_TEXT_DEFAULT,
                        onReset = onStartLeftTextReset,
                        onPreviewClick = onStartLeftTextPreviewClicked,
                        maxLength = READOUT_CUSTOM_TEXT_MAX_LENGTH,
                        supportingText = stringResource(Res.string.vehicle_approach_text_supporting),
                        resetContentDescription = stringResource(Res.string.vehicle_approach_text_reset_to_default),
                        previewContentDescription = stringResource(Res.string.vehicle_approach_text_preview),
                        selectedContentDescription = stringResource(Res.string.vehicle_approach_text_selected_icon),
                    )
                    PendingReadoutTextField(
                        label = stringResource(Res.string.vehicle_approach_start_right_label),
                        savedText = uiState.startRightText,
                        isTextToSpeechAvailable = uiState.isTextToSpeechAvailable,
                        unavailableText = stringResource(Res.string.vehicle_approach_text_unavailable),
                        onTextChanged = onStartRightTextChanged,
                        defaultText = LMU_WINDOWS_VEHICLE_APPROACH_START_RIGHT_READOUT_TEXT_DEFAULT,
                        onReset = onStartRightTextReset,
                        onPreviewClick = onStartRightTextPreviewClicked,
                        maxLength = READOUT_CUSTOM_TEXT_MAX_LENGTH,
                        supportingText = stringResource(Res.string.vehicle_approach_text_supporting),
                        resetContentDescription = stringResource(Res.string.vehicle_approach_text_reset_to_default),
                        previewContentDescription = stringResource(Res.string.vehicle_approach_text_preview),
                        selectedContentDescription = stringResource(Res.string.vehicle_approach_text_selected_icon),
                    )
                    PendingReadoutTextField(
                        label = stringResource(Res.string.vehicle_approach_three_wide_label),
                        savedText = uiState.threeWideText,
                        isTextToSpeechAvailable = uiState.isTextToSpeechAvailable,
                        unavailableText = stringResource(Res.string.vehicle_approach_text_unavailable),
                        onTextChanged = onThreeWideTextChanged,
                        defaultText = LMU_WINDOWS_VEHICLE_APPROACH_THREE_WIDE_READOUT_TEXT_DEFAULT,
                        onReset = onThreeWideTextReset,
                        onPreviewClick = onThreeWideTextPreviewClicked,
                        maxLength = READOUT_CUSTOM_TEXT_MAX_LENGTH,
                        supportingText = stringResource(Res.string.vehicle_approach_text_supporting),
                        resetContentDescription = stringResource(Res.string.vehicle_approach_text_reset_to_default),
                        previewContentDescription = stringResource(Res.string.vehicle_approach_text_preview),
                        selectedContentDescription = stringResource(Res.string.vehicle_approach_text_selected_icon),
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
                        PendingReadoutTextField(
                            label = stringResource(Res.string.vehicle_approach_start_left_label),
                            savedText = uiState.sustainedLeftText,
                            isTextToSpeechAvailable = uiState.isTextToSpeechAvailable,
                            unavailableText = stringResource(Res.string.vehicle_approach_sustained_text_unavailable),
                            onTextChanged = onSustainedLeftTextChanged,
                            defaultText = LMU_WINDOWS_VEHICLE_APPROACH_SUSTAINED_LEFT_READOUT_TEXT_DEFAULT,
                            onReset = onSustainedLeftTextReset,
                            onPreviewClick = onSustainedLeftTextPreviewClicked,
                            maxLength = READOUT_CUSTOM_TEXT_MAX_LENGTH,
                            supportingText = stringResource(Res.string.vehicle_approach_text_supporting),
                            resetContentDescription = stringResource(Res.string.vehicle_approach_text_reset_to_default),
                            previewContentDescription = stringResource(Res.string.vehicle_approach_text_preview),
                            selectedContentDescription = stringResource(Res.string.vehicle_approach_text_selected_icon),
                        )
                        PendingReadoutTextField(
                            label = stringResource(Res.string.vehicle_approach_start_right_label),
                            savedText = uiState.sustainedRightText,
                            isTextToSpeechAvailable = uiState.isTextToSpeechAvailable,
                            unavailableText = stringResource(Res.string.vehicle_approach_sustained_text_unavailable),
                            onTextChanged = onSustainedRightTextChanged,
                            defaultText = LMU_WINDOWS_VEHICLE_APPROACH_SUSTAINED_RIGHT_READOUT_TEXT_DEFAULT,
                            onReset = onSustainedRightTextReset,
                            onPreviewClick = onSustainedRightTextPreviewClicked,
                            maxLength = READOUT_CUSTOM_TEXT_MAX_LENGTH,
                            supportingText = stringResource(Res.string.vehicle_approach_text_supporting),
                            resetContentDescription = stringResource(Res.string.vehicle_approach_text_reset_to_default),
                            previewContentDescription = stringResource(Res.string.vehicle_approach_text_preview),
                            selectedContentDescription = stringResource(Res.string.vehicle_approach_text_selected_icon),
                        )
                    }
                    HorizontalDivider(
                        modifier =
                            Modifier.padding(
                                horizontal = KoDriverSpacing.small,
                                vertical = KoDriverSpacing.medium,
                            ),
                    )
                    ThresholdSlider(
                        value = uiState.sustainedApproachDurationSeconds.toFloat(),
                        valueRange = SUSTAINED_DURATION_MIN..SUSTAINED_DURATION_MAX,
                        steps = (SUSTAINED_DURATION_MAX - SUSTAINED_DURATION_MIN).toInt() - 1,
                        labelFormatter = { sustainedDurationLabel.formatSliderLabel(it.roundToInt().toFloat()) },
                        onValueChangeFinished = { onSustainedApproachDurationSecondsChanged(it.roundToInt()) },
                        defaultValue = defaultSustainedDuration,
                        onResetToDefault = onResetSustainedApproachDurationSeconds,
                        resetContentDescription = resetToDefaultLabel,
                    )
                }
            },
        )
    }
}

@Composable
internal fun VehicleApproachHelpSheetContent(modifier: Modifier = Modifier) {
    KoDriverHelpSheetImageContent(
        description = stringResource(Res.string.vehicle_approach_help_description),
        painter = painterResource(Res.drawable.vehicle_approach),
        modifier = modifier,
    )
}

@Preview(showBackground = true)
@Composable
private fun LmuWindowsAutoReadoutVehicleApproachDetailPanePreview() {
    KoDriverTheme {
        LmuWindowsAutoReadoutVehicleApproachDetailPaneContent(
            uiState = LmuWindowsAutoReadoutVehicleApproachDetailUiState(),
        )
    }
}
