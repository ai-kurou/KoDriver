package kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kurou.kodriver.core.designsystem.DetailPaneBodyText
import kurou.kodriver.core.designsystem.DetailPaneCard
import kurou.kodriver.core.designsystem.DetailPaneDescription
import kurou.kodriver.core.designsystem.KoDriverScrollableColumn
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.core.designsystem.ThresholdSlider
import kurou.kodriver.core.designsystem.formatSliderLabel
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_REMAINING_DISTANCE_METERS_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_REMAINING_DISTANCE_METERS_MAX
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_REMAINING_DISTANCE_METERS_MIN
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_REMAINING_DISTANCE_METERS_STEP
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_STAGE_PROGRESS_DIVISIONS_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_STAGE_PROGRESS_DIVISIONS_MAX
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_STAGE_PROGRESS_DIVISIONS_MIN
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.Res
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.remaining_distance_card_title
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.remaining_distance_description
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.remaining_distance_threshold_description
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.remaining_distance_threshold_label
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.remaining_distance_threshold_reset
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.stage_progress_card_title
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.stage_progress_description
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.stage_progress_divisions_label
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.stage_progress_divisions_reset
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.math.roundToInt

private const val METERS_PER_KILOMETER = 1000f

/** 読み上げる距離カードの操作。 */
internal data class RemainingDistanceActions(
    val onEnabledChanged: (Boolean) -> Unit = {},
    val onThresholdChanged: (Int) -> Unit = {},
    val onThresholdReset: () -> Unit = {},
)

/** コースの区切りカードの操作。 */
internal data class StageProgressActions(
    val onEnabledChanged: (Boolean) -> Unit = {},
    val onDivisionsChanged: (Int) -> Unit = {},
    val onDivisionsReset: () -> Unit = {},
)

/**
 * ACR のステージ残り距離アナウンスの詳細ペイン。読み上げる距離と、コースを等分した位置の読み上げを設定する。
 */
@Composable
public fun AcrWindowsAutoReadoutRemainingDistanceDetailPane(modifier: Modifier = Modifier) {
    val viewModel: AcrWindowsAutoReadoutRemainingDistanceDetailViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    AcrWindowsAutoReadoutRemainingDistanceDetailPaneContent(
        uiState = uiState,
        distanceActions =
            RemainingDistanceActions(
                onEnabledChanged = viewModel::onEnabledChanged,
                onThresholdChanged = viewModel::onThresholdChanged,
                onThresholdReset = viewModel::onThresholdReset,
            ),
        progressActions =
            StageProgressActions(
                onEnabledChanged = viewModel::onProgressEnabledChanged,
                onDivisionsChanged = viewModel::onProgressDivisionsChanged,
                onDivisionsReset = viewModel::onProgressDivisionsReset,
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

@Preview(showBackground = true)
@Composable
private fun AcrWindowsAutoReadoutRemainingDistanceDetailPanePreview() {
    KoDriverTheme {
        AcrWindowsAutoReadoutRemainingDistanceDetailPaneContent()
    }
}
