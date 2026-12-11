package kurou.kodriver.feature.othervolumedetail

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.vicart.compose.material.symbols.MaterialSymbol
import dev.vicart.compose.material.symbols.MaterialSymbols
import kurou.kodriver.core.designsystem.DetailPaneBodyText
import kurou.kodriver.core.designsystem.DetailPaneCard
import kurou.kodriver.core.designsystem.DetailPaneDescription
import kurou.kodriver.core.designsystem.DetailPaneScaffold
import kurou.kodriver.core.designsystem.DetailPaneSubtitle
import kurou.kodriver.core.designsystem.KoDriverScrollableColumn
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.core.designsystem.ThresholdSlider
import kurou.kodriver.core.designsystem.formatSliderLabel
import kurou.kodriver.domain.model.DEVICE_VOLUME_MAX
import kurou.kodriver.domain.model.DEVICE_VOLUME_MIN
import kurou.kodriver.domain.model.DEVICE_VOLUME_WARNING_THRESHOLD_DEFAULT
import kurou.kodriver.domain.model.SOUND_VOLUME_MAX
import kurou.kodriver.domain.model.SOUND_VOLUME_MIN
import kurou.kodriver.domain.model.SOUND_VOLUME_WARNING_THRESHOLD_DEFAULT
import kurou.kodriver.feature.othervolumedetail.generated.resources.Res
import kurou.kodriver.feature.othervolumedetail.generated.resources.device_volume_description
import kurou.kodriver.feature.othervolumedetail.generated.resources.device_volume_subtitle
import kurou.kodriver.feature.othervolumedetail.generated.resources.low_volume_warning_description
import kurou.kodriver.feature.othervolumedetail.generated.resources.low_volume_warning_subtitle
import kurou.kodriver.feature.othervolumedetail.generated.resources.volume_description
import kurou.kodriver.feature.othervolumedetail.generated.resources.volume_formula
import kurou.kodriver.feature.othervolumedetail.generated.resources.volume_label
import kurou.kodriver.feature.othervolumedetail.generated.resources.volume_low_warning
import kurou.kodriver.feature.othervolumedetail.generated.resources.volume_preview
import kurou.kodriver.feature.othervolumedetail.generated.resources.volume_preview_stop
import kurou.kodriver.feature.othervolumedetail.generated.resources.volume_subtitle
import kurou.kodriver.feature.othervolumedetail.generated.resources.volume_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.math.roundToInt

/**
 * OtherVolumeDetail の画面を表示する Composable。
 */
@Composable
public fun OtherVolumeDetailPane(
    canNavigateBack: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: OtherVolumeDetailViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    DisposableEffect(viewModel) {
        onDispose { viewModel.onPreviewStopped() }
    }
    OtherVolumeDetailPaneContent(
        uiState = uiState,
        onVolumeChanged = viewModel::onVolumeChanged,
        onDeviceVolumeChanged = viewModel::onDeviceVolumeChanged,
        onLowVolumeWarningEnabledChanged = viewModel::onLowVolumeWarningEnabledChanged,
        onPreviewClicked = viewModel::onPreviewClicked,
        canNavigateBack = canNavigateBack,
        onBack = onBack,
        modifier = modifier,
    )
}

/**
 * OtherVolumeDetail の画面本体を表示する Composable。
 */
@Composable
public fun OtherVolumeDetailPaneContent(
    uiState: OtherVolumeDetailUiState,
    onVolumeChanged: (Int) -> Unit = {},
    onDeviceVolumeChanged: (Int) -> Unit = {},
    onPreviewClicked: () -> Unit = {},
    onLowVolumeWarningEnabledChanged: (Boolean) -> Unit = {},
    canNavigateBack: Boolean = true,
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val onPreviewClickedWithHaptic: () -> Unit = {
        haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
        onPreviewClicked()
    }
    val volumeLabel = stringResource(Res.string.volume_label)

    DetailPaneScaffold(
        title = stringResource(Res.string.volume_title),
        canNavigateBack = canNavigateBack,
        onBack = onBack,
        modifier = modifier,
    ) {
        KoDriverScrollableColumn {
            DetailPaneDescription(
                text = stringResource(Res.string.volume_description),
            )
            DetailPaneSubtitle(
                text = stringResource(Res.string.volume_subtitle),
                modifier = Modifier.padding(horizontal = KoDriverSpacing.large),
            )
            Column(modifier = Modifier.padding(horizontal = KoDriverSpacing.large, vertical = KoDriverSpacing.small)) {
                DetailPaneBodyText(text = stringResource(Res.string.volume_formula))
                DetailPaneBodyText(text = stringResource(Res.string.volume_low_warning))
            }
            ThresholdSlider(
                value = uiState.volume.toFloat(),
                valueRange = SOUND_VOLUME_MIN.toFloat()..SOUND_VOLUME_MAX.toFloat(),
                labelFormatter = { volumeLabel.formatSliderLabel(it.roundToInt()) },
                onValueChangeFinished = { onVolumeChanged(it.roundToInt()) },
                modifier = Modifier.padding(horizontal = KoDriverSpacing.large),
                steps = SOUND_VOLUME_MAX - SOUND_VOLUME_MIN - 1,
            )
            FilledTonalButton(
                onClick = onPreviewClickedWithHaptic,
                modifier = Modifier.padding(horizontal = KoDriverSpacing.large),
            ) {
                AnimatedContent(
                    targetState = uiState.isPreviewing,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    contentAlignment = Alignment.Center,
                    label = "volumePreviewContent",
                ) { previewing ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MaterialSymbol.Filled(
                            icon = if (previewing) MaterialSymbols.STOP else MaterialSymbols.PLAY_ARROW,
                            modifier = Modifier.clearAndSetSemantics {},
                        )
                        Spacer(Modifier.width(KoDriverSpacing.small))
                        Text(
                            stringResource(
                                if (previewing) Res.string.volume_preview_stop else Res.string.volume_preview,
                            ),
                        )
                    }
                }
            }
            DetailPaneSubtitle(
                text = stringResource(Res.string.device_volume_subtitle),
                modifier = Modifier.padding(horizontal = KoDriverSpacing.large),
            )
            Column(modifier = Modifier.padding(horizontal = KoDriverSpacing.large, vertical = KoDriverSpacing.small)) {
                DetailPaneBodyText(text = stringResource(Res.string.device_volume_description))
            }
            ThresholdSlider(
                value = uiState.deviceVolume.toFloat(),
                valueRange = DEVICE_VOLUME_MIN.toFloat()..DEVICE_VOLUME_MAX.toFloat(),
                labelFormatter = { volumeLabel.formatSliderLabel(it.roundToInt()) },
                onValueChangeFinished = { onDeviceVolumeChanged(it.roundToInt()) },
                modifier = Modifier.padding(horizontal = KoDriverSpacing.large),
                steps = DEVICE_VOLUME_MAX - DEVICE_VOLUME_MIN - 1,
            )
            DetailPaneCard(
                title = stringResource(Res.string.low_volume_warning_subtitle),
                checked = uiState.lowVolumeWarningEnabled,
                onCheckedChange = onLowVolumeWarningEnabledChanged,
                modifier = Modifier.padding(horizontal = KoDriverSpacing.small, vertical = KoDriverSpacing.extraSmall),
                bottomContent = {
                    DetailPaneBodyText(
                        text =
                            stringResource(
                                Res.string.low_volume_warning_description,
                                DEVICE_VOLUME_WARNING_THRESHOLD_DEFAULT,
                                SOUND_VOLUME_WARNING_THRESHOLD_DEFAULT,
                            ),
                    )
                },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun OtherVolumeDetailPanePreview() {
    KoDriverTheme {
        OtherVolumeDetailPaneContent(uiState = OtherVolumeDetailUiState())
    }
}
