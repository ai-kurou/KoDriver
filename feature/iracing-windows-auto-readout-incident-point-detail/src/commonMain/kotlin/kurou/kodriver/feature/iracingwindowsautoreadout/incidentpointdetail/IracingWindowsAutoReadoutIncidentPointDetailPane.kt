package kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kurou.kodriver.core.designsystem.DetailPaneCard
import kurou.kodriver.core.designsystem.DetailPaneDescription
import kurou.kodriver.core.designsystem.KoDriverScrollableColumn
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.core.designsystem.PlaceholderReadoutTextField
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_INCIDENT_POINT_POINTS_PLACEHOLDER
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_INCIDENT_POINT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsIncidentPointTarget
import kurou.kodriver.domain.iracingwindows.model.findUnknownIracingWindowsIncidentPointReadoutPlaceholders
import kurou.kodriver.domain.model.READOUT_CUSTOM_TEXT_MAX_LENGTH
import kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail.generated.resources.Res
import kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail.generated.resources.incident_point_description
import kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail.generated.resources.incident_point_enabled
import kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail.generated.resources.incident_point_points_insert
import kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail.generated.resources.incident_point_points_placeholder_hint
import kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail.generated.resources.incident_point_target_driver
import kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail.generated.resources.incident_point_target_driver_description
import kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail.generated.resources.incident_point_target_label
import kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail.generated.resources.incident_point_target_my
import kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail.generated.resources.incident_point_target_my_description
import kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail.generated.resources.incident_point_target_team
import kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail.generated.resources.incident_point_target_team_description
import kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail.generated.resources.incident_point_text_label
import kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail.generated.resources.incident_point_text_preview
import kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail.generated.resources.incident_point_text_reset_to_default
import kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail.generated.resources.incident_point_text_selected_icon
import kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail.generated.resources.incident_point_text_supporting
import kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail.generated.resources.incident_point_text_unavailable
import kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail.generated.resources.incident_point_text_unknown_placeholders
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * IracingWindowsAutoReadoutIncidentPointDetail の画面を表示する Composable。
 */
@Composable
public fun IracingWindowsAutoReadoutIncidentPointDetailPane(modifier: Modifier = Modifier) {
    val viewModel: IracingWindowsAutoReadoutIncidentPointDetailViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    DisposableEffect(viewModel) {
        onDispose { viewModel.onPreviewStopped() }
    }
    IracingWindowsAutoReadoutIncidentPointDetailPaneContent(
        uiState = uiState,
        onEnabledChanged = viewModel::onEnabledChanged,
        onReadoutTextChanged = viewModel::onReadoutTextChanged,
        onReadoutTextPreviewClicked = viewModel::onReadoutTextPreviewClicked,
        onTargetSelected = viewModel::onTargetSelected,
        modifier = modifier,
    )
}

@Suppress("LongParameterList")
@Composable
internal fun IracingWindowsAutoReadoutIncidentPointDetailPaneContent(
    uiState: IracingWindowsAutoReadoutIncidentPointDetailUiState =
        IracingWindowsAutoReadoutIncidentPointDetailUiState(),
    onEnabledChanged: (Boolean) -> Unit = {},
    onReadoutTextChanged: (String) -> Unit = {},
    onReadoutTextPreviewClicked: (String) -> Unit = {},
    onTargetSelected: (IracingWindowsIncidentPointTarget) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    KoDriverScrollableColumn(modifier = modifier) {
        DetailPaneDescription(
            text = stringResource(Res.string.incident_point_description),
        )
        DetailPaneCard(
            title = stringResource(Res.string.incident_point_enabled),
            checked = uiState.enabled,
            onCheckedChange = onEnabledChanged,
            modifier = Modifier.padding(horizontal = KoDriverSpacing.small, vertical = KoDriverSpacing.extraSmall),
            bottomContent = {
                IncidentPointTargetSelector(
                    selected = uiState.target,
                    onSelected = onTargetSelected,
                )
                PlaceholderReadoutTextField(
                    label = stringResource(Res.string.incident_point_text_label),
                    savedText = uiState.readoutText,
                    defaultText = IRACING_WINDOWS_INCIDENT_POINT_READOUT_TEXT_DEFAULT,
                    maxLength = READOUT_CUSTOM_TEXT_MAX_LENGTH,
                    isTextToSpeechAvailable = uiState.isTextToSpeechAvailable,
                    onTextChanged = onReadoutTextChanged,
                    onPreviewClick = onReadoutTextPreviewClicked,
                    placeholder = IRACING_WINDOWS_INCIDENT_POINT_POINTS_PLACEHOLDER,
                    insertLabel = stringResource(Res.string.incident_point_points_insert),
                    placeholderHint = stringResource(Res.string.incident_point_points_placeholder_hint),
                    resetContentDescription = stringResource(Res.string.incident_point_text_reset_to_default),
                    previewContentDescription = stringResource(Res.string.incident_point_text_preview),
                    selectedContentDescription = stringResource(Res.string.incident_point_text_selected_icon),
                    unavailableText = stringResource(Res.string.incident_point_text_unavailable),
                    supportingText = stringResource(Res.string.incident_point_text_supporting),
                    modifier = Modifier.fillMaxWidth(),
                    unknownPlaceholdersText = { currentText ->
                        findUnknownIracingWindowsIncidentPointReadoutPlaceholders(currentText)
                            .joinToString("、")
                            .takeIf { it.isNotEmpty() }
                            ?.let { stringResource(Res.string.incident_point_text_unknown_placeholders, it) }
                    },
                )
            },
        )
    }
}

@Composable
private fun IncidentPointTargetSelector(
    selected: IracingWindowsIncidentPointTarget,
    onSelected: (IracingWindowsIncidentPointTarget) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    Column(Modifier.fillMaxWidth().selectableGroup().padding(bottom = KoDriverSpacing.medium)) {
        Text(
            text = stringResource(Res.string.incident_point_target_label),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        IracingWindowsIncidentPointTarget.entries.forEach { target ->
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = target == selected,
                            role = Role.RadioButton,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                onSelected(target)
                            },
                        ).padding(vertical = KoDriverSpacing.small),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(selected = target == selected, onClick = null)
                Column(Modifier.padding(start = KoDriverSpacing.medium)) {
                    Text(stringResource(targetLabel(target)), style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = stringResource(targetDescription(target)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

private fun targetLabel(target: IracingWindowsIncidentPointTarget): StringResource =
    when (target) {
        IracingWindowsIncidentPointTarget.MY -> Res.string.incident_point_target_my
        IracingWindowsIncidentPointTarget.CURRENT_DRIVER -> Res.string.incident_point_target_driver
        IracingWindowsIncidentPointTarget.TEAM -> Res.string.incident_point_target_team
    }

private fun targetDescription(target: IracingWindowsIncidentPointTarget): StringResource =
    when (target) {
        IracingWindowsIncidentPointTarget.MY -> Res.string.incident_point_target_my_description
        IracingWindowsIncidentPointTarget.CURRENT_DRIVER -> Res.string.incident_point_target_driver_description
        IracingWindowsIncidentPointTarget.TEAM -> Res.string.incident_point_target_team_description
    }

@Preview(showBackground = true)
@Composable
private fun IracingWindowsAutoReadoutIncidentPointDetailPanePreview() {
    KoDriverTheme {
        IracingWindowsAutoReadoutIncidentPointDetailPaneContent()
    }
}
