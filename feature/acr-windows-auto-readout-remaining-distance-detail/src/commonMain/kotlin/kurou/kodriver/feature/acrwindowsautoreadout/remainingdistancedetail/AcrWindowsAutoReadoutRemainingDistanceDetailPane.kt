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
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.Res
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.remaining_distance_card_title
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.remaining_distance_description
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.remaining_distance_threshold_description
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.remaining_distance_threshold_label
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.remaining_distance_threshold_reset
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.math.roundToInt

private const val METERS_PER_KILOMETER = 1000f

/**
 * ACR のステージ残り距離アナウンスの詳細ペイン。読み上げる距離を設定する。
 */
@Composable
public fun AcrWindowsAutoReadoutRemainingDistanceDetailPane(modifier: Modifier = Modifier) {
    val viewModel: AcrWindowsAutoReadoutRemainingDistanceDetailViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    AcrWindowsAutoReadoutRemainingDistanceDetailPaneContent(
        uiState = uiState,
        onEnabledChanged = viewModel::onEnabledChanged,
        onThresholdChanged = viewModel::onThresholdChanged,
        onThresholdReset = viewModel::onThresholdReset,
        modifier = modifier,
    )
}

@Composable
internal fun AcrWindowsAutoReadoutRemainingDistanceDetailPaneContent(
    uiState: AcrWindowsAutoReadoutRemainingDistanceDetailUiState =
        AcrWindowsAutoReadoutRemainingDistanceDetailUiState(),
    onEnabledChanged: (Boolean) -> Unit = {},
    onThresholdChanged: (Int) -> Unit = {},
    onThresholdReset: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val labelTemplate = stringResource(Res.string.remaining_distance_threshold_label)
    val descriptionTemplate = stringResource(Res.string.remaining_distance_threshold_description)
    val min = ACR_WINDOWS_REMAINING_DISTANCE_METERS_MIN.toFloat()
    val max = ACR_WINDOWS_REMAINING_DISTANCE_METERS_MAX.toFloat()
    KoDriverScrollableColumn(modifier = modifier) {
        DetailPaneDescription(text = stringResource(Res.string.remaining_distance_description))
        DetailPaneCard(
            title = stringResource(Res.string.remaining_distance_card_title),
            checked = uiState.enabled,
            onCheckedChange = onEnabledChanged,
            modifier = Modifier.padding(horizontal = KoDriverSpacing.small, vertical = KoDriverSpacing.extraSmall),
            bottomContent = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    DetailPaneBodyText(
                        text = descriptionTemplate.formatSliderLabel(uiState.thresholdMeters / METERS_PER_KILOMETER),
                    )
                    ThresholdSlider(
                        value = uiState.thresholdMeters.toFloat(),
                        valueRange = min..max,
                        steps = ((max - min) / ACR_WINDOWS_REMAINING_DISTANCE_METERS_STEP).roundToInt() - 1,
                        labelFormatter = { labelTemplate.formatSliderLabel(it / METERS_PER_KILOMETER) },
                        onValueChangeFinished = { onThresholdChanged(it.roundToInt()) },
                        defaultValue = ACR_WINDOWS_REMAINING_DISTANCE_METERS_DEFAULT.toFloat(),
                        onResetToDefault = onThresholdReset,
                        resetContentDescription = stringResource(Res.string.remaining_distance_threshold_reset),
                    )
                }
            },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AcrWindowsAutoReadoutRemainingDistanceDetailPanePreview() {
    KoDriverTheme {
        AcrWindowsAutoReadoutRemainingDistanceDetailPaneContent()
    }
}
