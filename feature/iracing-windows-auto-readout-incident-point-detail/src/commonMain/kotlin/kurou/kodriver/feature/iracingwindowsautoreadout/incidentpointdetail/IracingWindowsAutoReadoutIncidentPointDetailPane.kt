package kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail

import androidx.compose.foundation.layout.fillMaxWidth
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
import kurou.kodriver.core.designsystem.PlaceholderReadoutTextField
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_INCIDENT_POINT_POINTS_PLACEHOLDER
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_INCIDENT_POINT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.findUnknownIracingWindowsIncidentPointReadoutPlaceholders
import kurou.kodriver.domain.model.READOUT_CUSTOM_TEXT_MAX_LENGTH
import kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail.generated.resources.Res
import kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail.generated.resources.incident_point_description
import kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail.generated.resources.incident_point_enabled
import kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail.generated.resources.incident_point_points_insert
import kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail.generated.resources.incident_point_points_placeholder_hint
import kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail.generated.resources.incident_point_text_label
import kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail.generated.resources.incident_point_text_preview
import kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail.generated.resources.incident_point_text_reset_to_default
import kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail.generated.resources.incident_point_text_selected_icon
import kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail.generated.resources.incident_point_text_supporting
import kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail.generated.resources.incident_point_text_unavailable
import kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail.generated.resources.incident_point_text_unknown_placeholders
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

@Preview(showBackground = true)
@Composable
private fun IracingWindowsAutoReadoutIncidentPointDetailPanePreview() {
    KoDriverTheme {
        IracingWindowsAutoReadoutIncidentPointDetailPaneContent()
    }
}
