package kurou.kodriver.feature.lmuwindowsautoreadout.braketemperaturedetail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlexBox
import androidx.compose.foundation.layout.FlexBoxConfig
import androidx.compose.foundation.layout.FlexWrap
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kurou.kodriver.core.designsystem.DetailPaneBodyText
import kurou.kodriver.core.designsystem.DetailPaneCard
import kurou.kodriver.core.designsystem.DetailPaneDescription
import kurou.kodriver.core.designsystem.DetailPaneSubtitle
import kurou.kodriver.core.designsystem.HelpIconButton
import kurou.kodriver.core.designsystem.KoDriverScrollableColumn
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.core.designsystem.PlaceholderInsertChip
import kurou.kodriver.core.designsystem.PlaceholderReadoutTextField
import kurou.kodriver.core.designsystem.ThresholdSlider
import kurou.kodriver.core.designsystem.VehicleClassImageOption
import kurou.kodriver.core.designsystem.animateListRowSelectionColor
import kurou.kodriver.core.designsystem.formatSliderLabel
import kurou.kodriver.core.designsystem.generated.resources.class_elms_lmp2
import kurou.kodriver.core.designsystem.generated.resources.class_hypercar
import kurou.kodriver.core.designsystem.generated.resources.class_innovative
import kurou.kodriver.core.designsystem.generated.resources.class_lmgt3
import kurou.kodriver.core.designsystem.generated.resources.class_lmgte
import kurou.kodriver.core.designsystem.generated.resources.class_p2
import kurou.kodriver.core.designsystem.generated.resources.class_p3
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_BRAKE_TEMPERATURE_CELSIUS_PLACEHOLDER
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_BRAKE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_MAX
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_BRAKE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_MIN
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_BRAKE_TEMPERATURE_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_BRAKE_TEMPERATURE_WHEEL_PLACEHOLDER
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVehicleClassData
import kurou.kodriver.domain.lmuwindows.model.findUnknownLmuWindowsBrakeOverheatReadoutPlaceholders
import kurou.kodriver.domain.lmuwindows.model.lmuWindowsVehicleClassBrakeTemperatureHighThresholdCelsiusDefault
import kurou.kodriver.domain.model.READOUT_CUSTOM_TEXT_MAX_LENGTH
import kurou.kodriver.feature.lmuwindowsautoreadout.braketemperaturedetail.generated.resources.Res
import kurou.kodriver.feature.lmuwindowsautoreadout.braketemperaturedetail.generated.resources.brake_temperature_description
import kurou.kodriver.feature.lmuwindowsautoreadout.braketemperaturedetail.generated.resources.brake_temperature_high_threshold_description
import kurou.kodriver.feature.lmuwindowsautoreadout.braketemperaturedetail.generated.resources.brake_temperature_high_threshold_help_description
import kurou.kodriver.feature.lmuwindowsautoreadout.braketemperaturedetail.generated.resources.brake_temperature_high_threshold_help_icon_content_description
import kurou.kodriver.feature.lmuwindowsautoreadout.braketemperaturedetail.generated.resources.brake_temperature_high_threshold_label
import kurou.kodriver.feature.lmuwindowsautoreadout.braketemperaturedetail.generated.resources.brake_temperature_high_threshold_reset
import kurou.kodriver.feature.lmuwindowsautoreadout.braketemperaturedetail.generated.resources.brake_temperature_high_threshold_subtitle
import kurou.kodriver.feature.lmuwindowsautoreadout.braketemperaturedetail.generated.resources.brake_temperature_overheat_celsius_insert
import kurou.kodriver.feature.lmuwindowsautoreadout.braketemperaturedetail.generated.resources.brake_temperature_overheat_celsius_placeholder_hint
import kurou.kodriver.feature.lmuwindowsautoreadout.braketemperaturedetail.generated.resources.brake_temperature_overheat_text_label
import kurou.kodriver.feature.lmuwindowsautoreadout.braketemperaturedetail.generated.resources.brake_temperature_overheat_text_preview
import kurou.kodriver.feature.lmuwindowsautoreadout.braketemperaturedetail.generated.resources.brake_temperature_overheat_text_reset
import kurou.kodriver.feature.lmuwindowsautoreadout.braketemperaturedetail.generated.resources.brake_temperature_overheat_text_selected_icon
import kurou.kodriver.feature.lmuwindowsautoreadout.braketemperaturedetail.generated.resources.brake_temperature_overheat_text_supporting
import kurou.kodriver.feature.lmuwindowsautoreadout.braketemperaturedetail.generated.resources.brake_temperature_overheat_text_unavailable
import kurou.kodriver.feature.lmuwindowsautoreadout.braketemperaturedetail.generated.resources.brake_temperature_overheat_text_unknown_placeholders
import kurou.kodriver.feature.lmuwindowsautoreadout.braketemperaturedetail.generated.resources.brake_temperature_overheat_warning_card_title
import kurou.kodriver.feature.lmuwindowsautoreadout.braketemperaturedetail.generated.resources.brake_temperature_overheat_wheel_insert
import kurou.kodriver.feature.lmuwindowsautoreadout.braketemperaturedetail.generated.resources.brake_temperature_vehicle_class_target_subtitle
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.math.roundToInt
import kurou.kodriver.core.designsystem.generated.resources.Res as DesignSystemRes

private const val THRESHOLD_MIN = LMU_WINDOWS_BRAKE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_MIN.toFloat()
private const val THRESHOLD_MAX = LMU_WINDOWS_BRAKE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_MAX.toFloat()

/**
 * LmuWindowsAutoReadoutBrakeTemperatureDetail の画面を表示する Composable。
 */
@Composable
public fun LmuWindowsAutoReadoutBrakeTemperatureDetailPane(modifier: Modifier = Modifier) {
    val viewModel: LmuWindowsAutoReadoutBrakeTemperatureDetailViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    DisposableEffect(viewModel) {
        onDispose { viewModel.onPreviewStopped() }
    }
    LmuWindowsAutoReadoutBrakeTemperatureDetailPaneContent(
        uiState = uiState,
        onEnabledChanged = viewModel::onEnabledChanged,
        onReadoutTextChanged = viewModel::onReadoutTextChanged,
        onReadoutTextPreviewClicked = viewModel::onReadoutTextPreviewClicked,
        onVehicleClassSelected = viewModel::onVehicleClassSelected,
        onThresholdChanged = viewModel::onVehicleClassHighThresholdChanged,
        onThresholdReset = viewModel::onVehicleClassHighThresholdReset,
        modifier = modifier,
    )
}

@Suppress("LongParameterList")
@Composable
internal fun LmuWindowsAutoReadoutBrakeTemperatureDetailPaneContent(
    uiState: LmuWindowsAutoReadoutBrakeTemperatureDetailUiState = LmuWindowsAutoReadoutBrakeTemperatureDetailUiState(),
    onEnabledChanged: (Boolean) -> Unit = {},
    onReadoutTextChanged: (String) -> Unit = {},
    onReadoutTextPreviewClicked: (String) -> Unit = {},
    onVehicleClassSelected: (LmuWindowsVehicleClassData) -> Unit = {},
    onThresholdChanged: (LmuWindowsVehicleClassData, Int) -> Unit = { _, _ -> },
    onThresholdReset: (LmuWindowsVehicleClassData) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    KoDriverScrollableColumn(modifier = modifier) {
        DetailPaneDescription(
            text = stringResource(Res.string.brake_temperature_description),
        )
        val thresholdLabelTemplate = stringResource(Res.string.brake_temperature_high_threshold_label)
        val helpIconContentDescription =
            stringResource(Res.string.brake_temperature_high_threshold_help_icon_content_description)
        DetailPaneCard(
            title = stringResource(Res.string.brake_temperature_overheat_warning_card_title),
            checked = uiState.enabled,
            onCheckedChange = onEnabledChanged,
            modifier = Modifier.padding(horizontal = KoDriverSpacing.small, vertical = KoDriverSpacing.extraSmall),
            bottomContent = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    PlaceholderReadoutTextField(
                        label = stringResource(Res.string.brake_temperature_overheat_text_label),
                        savedText = uiState.readoutText,
                        defaultText = LMU_WINDOWS_BRAKE_TEMPERATURE_READOUT_TEXT_DEFAULT,
                        maxLength = READOUT_CUSTOM_TEXT_MAX_LENGTH,
                        isTextToSpeechAvailable = uiState.isTextToSpeechAvailable,
                        onTextChanged = onReadoutTextChanged,
                        onPreviewClick = onReadoutTextPreviewClicked,
                        placeholder = LMU_WINDOWS_BRAKE_TEMPERATURE_CELSIUS_PLACEHOLDER,
                        insertLabel = stringResource(Res.string.brake_temperature_overheat_celsius_insert),
                        placeholderHint =
                            stringResource(Res.string.brake_temperature_overheat_celsius_placeholder_hint),
                        resetContentDescription = stringResource(Res.string.brake_temperature_overheat_text_reset),
                        previewContentDescription = stringResource(Res.string.brake_temperature_overheat_text_preview),
                        selectedContentDescription =
                            stringResource(Res.string.brake_temperature_overheat_text_selected_icon),
                        unavailableText = stringResource(Res.string.brake_temperature_overheat_text_unavailable),
                        supportingText = stringResource(Res.string.brake_temperature_overheat_text_supporting),
                        leadingChips =
                            listOf(
                                PlaceholderInsertChip(
                                    placeholder = LMU_WINDOWS_BRAKE_TEMPERATURE_WHEEL_PLACEHOLDER,
                                    label = stringResource(Res.string.brake_temperature_overheat_wheel_insert),
                                ),
                            ),
                        unknownPlaceholdersText = { currentText ->
                            findUnknownLmuWindowsBrakeOverheatReadoutPlaceholders(currentText)
                                .joinToString("、")
                                .takeIf { it.isNotEmpty() }
                                ?.let {
                                    stringResource(
                                        Res.string.brake_temperature_overheat_text_unknown_placeholders,
                                        it,
                                    )
                                }
                        },
                    )
                    HorizontalDivider(
                        modifier =
                            Modifier.padding(
                                horizontal = KoDriverSpacing.small,
                                vertical = KoDriverSpacing.small,
                            ),
                    )
                    DetailPaneSubtitle(
                        text = stringResource(Res.string.brake_temperature_vehicle_class_target_subtitle),
                    )
                    FlexBox(
                        modifier =
                            Modifier.fillMaxWidth().padding(
                                horizontal = KoDriverSpacing.extraSmall,
                                vertical = KoDriverSpacing.extraSmall,
                            ),
                        config =
                            FlexBoxConfig {
                                wrap(FlexWrap.Wrap)
                                gap(KoDriverSpacing.extraSmall)
                            },
                    ) {
                        listOf(
                            Triple(
                                LmuWindowsVehicleClassData.Hypercar,
                                DesignSystemRes.drawable.class_hypercar,
                                "Hypercar",
                            ),
                            Triple(LmuWindowsVehicleClassData.P2, DesignSystemRes.drawable.class_p2, "LMP2"),
                            Triple(
                                LmuWindowsVehicleClassData.P2Elms,
                                DesignSystemRes.drawable.class_elms_lmp2,
                                "ELMS LMP2",
                            ),
                            Triple(LmuWindowsVehicleClassData.P3, DesignSystemRes.drawable.class_p3, "LMP3"),
                            Triple(LmuWindowsVehicleClassData.Gte, DesignSystemRes.drawable.class_lmgte, "LMGTE"),
                            Triple(LmuWindowsVehicleClassData.Gt3, DesignSystemRes.drawable.class_lmgt3, "LMGT3"),
                            Triple(
                                LmuWindowsVehicleClassData.Innovative,
                                DesignSystemRes.drawable.class_innovative,
                                "Innovative",
                            ),
                        ).forEach { (vehicleClass, image, accessibleName) ->
                            val celsius = uiState.vehicleClassHighThresholdCelsius[vehicleClass]
                            if (celsius != null) {
                                VehicleClassImageOption(
                                    image = image,
                                    accessibleName = "$accessibleName、$celsius℃",
                                    label = "$celsius℃",
                                    selected = uiState.selectedVehicleClass == vehicleClass,
                                    enabled = uiState.enabled,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                        onVehicleClassSelected(vehicleClass)
                                    },
                                    modifier = Modifier.width(VEHICLE_CLASS_OPTION_WIDTH),
                                )
                            }
                        }
                    }
                    HorizontalDivider(
                        modifier =
                            Modifier.padding(
                                horizontal = KoDriverSpacing.small,
                                vertical = KoDriverSpacing.small,
                            ),
                    )
                    DetailPaneSubtitle(
                        text = stringResource(Res.string.brake_temperature_high_threshold_subtitle),
                        trailingContent = {
                            HelpIconButton(
                                contentDescription = helpIconContentDescription,
                                sheetContent = { BrakeTemperatureThresholdHelpSheetContent() },
                            )
                        },
                    )
                    val selectedVehicleClassHighThresholdCelsius =
                        uiState.vehicleClassHighThresholdCelsius[uiState.selectedVehicleClass]
                            ?: lmuWindowsVehicleClassBrakeTemperatureHighThresholdCelsiusDefault(
                                uiState.selectedVehicleClass,
                            )
                    DetailPaneBodyText(
                        text =
                            stringResource(Res.string.brake_temperature_high_threshold_description)
                                .formatSliderLabel(selectedVehicleClassHighThresholdCelsius),
                    )
                    ThresholdSlider(
                        value = selectedVehicleClassHighThresholdCelsius.toFloat(),
                        valueRange = THRESHOLD_MIN..THRESHOLD_MAX,
                        steps = (THRESHOLD_MAX - THRESHOLD_MIN).toInt() - 1,
                        labelFormatter = { thresholdLabelTemplate.formatSliderLabel(it.roundToInt()) },
                        onValueChangeFinished = {
                            onThresholdChanged(uiState.selectedVehicleClass, it.roundToInt())
                        },
                        defaultValue =
                            lmuWindowsVehicleClassBrakeTemperatureHighThresholdCelsiusDefault(
                                uiState.selectedVehicleClass,
                            ).toFloat(),
                        onResetToDefault = { onThresholdReset(uiState.selectedVehicleClass) },
                        resetContentDescription = stringResource(Res.string.brake_temperature_high_threshold_reset),
                    )
                }
            },
        )
    }
}

private val VEHICLE_CLASS_OPTION_WIDTH = 104.dp

@Composable
internal fun BrakeTemperatureThresholdHelpSheetContent(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(Res.string.brake_temperature_high_threshold_help_description),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.fillMaxWidth().padding(horizontal = KoDriverSpacing.large),
    )
    Spacer(modifier = Modifier.height(KoDriverSpacing.extraLarge))
}

@Preview(showBackground = true)
@Composable
private fun LmuWindowsAutoReadoutBrakeTemperatureDetailPanePreview() {
    KoDriverTheme {
        LmuWindowsAutoReadoutBrakeTemperatureDetailPaneContent()
    }
}
