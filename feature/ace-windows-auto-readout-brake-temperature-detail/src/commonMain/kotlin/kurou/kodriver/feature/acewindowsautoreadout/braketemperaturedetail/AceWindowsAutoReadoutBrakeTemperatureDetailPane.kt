package kurou.kodriver.feature.acewindowsautoreadout.braketemperaturedetail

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
import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_BRAKE_TEMPERATURE_CELSIUS_PLACEHOLDER
import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_BRAKE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_DEFAULT
import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_BRAKE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_MAX
import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_BRAKE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_MIN
import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_BRAKE_TEMPERATURE_OVERHEAT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_BRAKE_TEMPERATURE_WHEEL_PLACEHOLDER
import kurou.kodriver.domain.acewindows.model.findUnknownAceWindowsBrakeOverheatReadoutPlaceholders
import kurou.kodriver.domain.model.READOUT_CUSTOM_TEXT_MAX_LENGTH
import kurou.kodriver.feature.acewindowsautoreadout.braketemperaturedetail.generated.resources.Res
import kurou.kodriver.feature.acewindowsautoreadout.braketemperaturedetail.generated.resources.brake_temperature_description
import kurou.kodriver.feature.acewindowsautoreadout.braketemperaturedetail.generated.resources.brake_temperature_high_threshold_description
import kurou.kodriver.feature.acewindowsautoreadout.braketemperaturedetail.generated.resources.brake_temperature_high_threshold_label
import kurou.kodriver.feature.acewindowsautoreadout.braketemperaturedetail.generated.resources.brake_temperature_high_threshold_reset
import kurou.kodriver.feature.acewindowsautoreadout.braketemperaturedetail.generated.resources.brake_temperature_high_threshold_subtitle
import kurou.kodriver.feature.acewindowsautoreadout.braketemperaturedetail.generated.resources.brake_temperature_overheat_celsius_insert
import kurou.kodriver.feature.acewindowsautoreadout.braketemperaturedetail.generated.resources.brake_temperature_overheat_celsius_placeholder_hint
import kurou.kodriver.feature.acewindowsautoreadout.braketemperaturedetail.generated.resources.brake_temperature_overheat_text_label
import kurou.kodriver.feature.acewindowsautoreadout.braketemperaturedetail.generated.resources.brake_temperature_overheat_text_preview
import kurou.kodriver.feature.acewindowsautoreadout.braketemperaturedetail.generated.resources.brake_temperature_overheat_text_reset
import kurou.kodriver.feature.acewindowsautoreadout.braketemperaturedetail.generated.resources.brake_temperature_overheat_text_selected_icon
import kurou.kodriver.feature.acewindowsautoreadout.braketemperaturedetail.generated.resources.brake_temperature_overheat_text_supporting
import kurou.kodriver.feature.acewindowsautoreadout.braketemperaturedetail.generated.resources.brake_temperature_overheat_text_unavailable
import kurou.kodriver.feature.acewindowsautoreadout.braketemperaturedetail.generated.resources.brake_temperature_overheat_text_unknown_placeholders
import kurou.kodriver.feature.acewindowsautoreadout.braketemperaturedetail.generated.resources.brake_temperature_overheat_warning_card_title
import kurou.kodriver.feature.acewindowsautoreadout.braketemperaturedetail.generated.resources.brake_temperature_overheat_wheel_insert
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.math.roundToInt

/**
 * AceWindowsAutoReadoutBrakeTemperatureDetail の画面を表示する Composable。
 */
@Composable
public fun AceWindowsAutoReadoutBrakeTemperatureDetailPane(modifier: Modifier = Modifier) {
    val viewModel: AceWindowsAutoReadoutBrakeTemperatureDetailViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    DisposableEffect(viewModel) {
        onDispose { viewModel.onPreviewStopped() }
    }
    AceWindowsAutoReadoutBrakeTemperatureDetailPaneContent(
        uiState = uiState,
        onOverheatWarningEnabledChanged = viewModel::onOverheatWarningEnabledChanged,
        onHighThresholdChanged = viewModel::onHighThresholdChanged,
        onHighThresholdReset = viewModel::onHighThresholdReset,
        onOverheatReadoutTextChanged = viewModel::onOverheatReadoutTextChanged,
        onOverheatReadoutTextPreviewClicked = viewModel::onOverheatReadoutTextPreviewClicked,
        modifier = modifier,
    )
}

@Composable
internal fun AceWindowsAutoReadoutBrakeTemperatureDetailPaneContent(
    uiState: AceWindowsAutoReadoutBrakeTemperatureDetailUiState = AceWindowsAutoReadoutBrakeTemperatureDetailUiState(),
    onOverheatWarningEnabledChanged: (Boolean) -> Unit = {},
    onHighThresholdChanged: (Int) -> Unit = {},
    onHighThresholdReset: () -> Unit = {},
    onOverheatReadoutTextChanged: (String) -> Unit = {},
    onOverheatReadoutTextPreviewClicked: (String, Int) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    val labelTemplate = stringResource(Res.string.brake_temperature_high_threshold_label)
    val highThresholdMin = ACE_WINDOWS_BRAKE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_MIN.value.toFloat()
    val highThresholdMax = ACE_WINDOWS_BRAKE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_MAX.value.toFloat()

    KoDriverScrollableColumn(modifier = modifier) {
        DetailPaneDescription(
            text = stringResource(Res.string.brake_temperature_description),
        )
        DetailPaneCard(
            title = stringResource(Res.string.brake_temperature_overheat_warning_card_title),
            checked = uiState.overheatWarningEnabled,
            onCheckedChange = onOverheatWarningEnabledChanged,
            modifier = Modifier.padding(horizontal = KoDriverSpacing.small, vertical = KoDriverSpacing.extraSmall),
            bottomContent = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    PlaceholderReadoutTextField(
                        label = stringResource(Res.string.brake_temperature_overheat_text_label),
                        savedText = uiState.overheatReadoutText,
                        defaultText = ACE_WINDOWS_BRAKE_TEMPERATURE_OVERHEAT_READOUT_TEXT_DEFAULT,
                        maxLength = READOUT_CUSTOM_TEXT_MAX_LENGTH,
                        isTextToSpeechAvailable = uiState.isTextToSpeechAvailable,
                        onTextChanged = onOverheatReadoutTextChanged,
                        onPreviewClick = { onOverheatReadoutTextPreviewClicked(it, uiState.highThresholdCelsius) },
                        placeholder = ACE_WINDOWS_BRAKE_TEMPERATURE_CELSIUS_PLACEHOLDER,
                        insertLabel = stringResource(Res.string.brake_temperature_overheat_celsius_insert),
                        placeholderHint =
                            stringResource(
                                Res.string.brake_temperature_overheat_celsius_placeholder_hint,
                            ),
                        resetContentDescription = stringResource(Res.string.brake_temperature_overheat_text_reset),
                        previewContentDescription = stringResource(Res.string.brake_temperature_overheat_text_preview),
                        selectedContentDescription =
                            stringResource(Res.string.brake_temperature_overheat_text_selected_icon),
                        unavailableText = stringResource(Res.string.brake_temperature_overheat_text_unavailable),
                        supportingText = stringResource(Res.string.brake_temperature_overheat_text_supporting),
                        leadingChips =
                            listOf(
                                PlaceholderInsertChip(
                                    placeholder = ACE_WINDOWS_BRAKE_TEMPERATURE_WHEEL_PLACEHOLDER,
                                    label = stringResource(Res.string.brake_temperature_overheat_wheel_insert),
                                ),
                            ),
                        unknownPlaceholdersText = { currentText ->
                            findUnknownAceWindowsBrakeOverheatReadoutPlaceholders(currentText)
                                .joinToString("、")
                                .takeIf { it.isNotEmpty() }
                                ?.let {
                                    stringResource(Res.string.brake_temperature_overheat_text_unknown_placeholders, it)
                                }
                        },
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(KoDriverSpacing.small),
                    )
                    DetailPaneSubtitle(text = stringResource(Res.string.brake_temperature_high_threshold_subtitle))
                    DetailPaneBodyText(
                        text =
                            stringResource(Res.string.brake_temperature_high_threshold_description)
                                .formatSliderLabel(uiState.highThresholdCelsius),
                    )
                    ThresholdSlider(
                        value = uiState.highThresholdCelsius.toFloat(),
                        valueRange = highThresholdMin..highThresholdMax,
                        steps = (highThresholdMax - highThresholdMin).toInt() - 1,
                        labelFormatter = { labelTemplate.formatSliderLabel(it.roundToInt()) },
                        onValueChangeFinished = { onHighThresholdChanged(it.roundToInt()) },
                        defaultValue = ACE_WINDOWS_BRAKE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_DEFAULT.value.toFloat(),
                        onResetToDefault = onHighThresholdReset,
                        resetContentDescription = stringResource(Res.string.brake_temperature_high_threshold_reset),
                    )
                }
            },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AceWindowsAutoReadoutBrakeTemperatureDetailPanePreview() {
    KoDriverTheme {
        AceWindowsAutoReadoutBrakeTemperatureDetailPaneContent(
            uiState = AceWindowsAutoReadoutBrakeTemperatureDetailUiState(isTextToSpeechAvailable = true),
        )
    }
}
