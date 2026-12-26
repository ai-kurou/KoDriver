package kurou.kodriver.presentation

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import dev.vicart.compose.material.symbols.MaterialSymbols
import kurou.kodriver.app.shared.generated.resources.Res
import kurou.kodriver.app.shared.generated.resources.low_volume_both
import kurou.kodriver.app.shared.generated.resources.low_volume_device
import kurou.kodriver.app.shared.generated.resources.low_volume_dismiss
import kurou.kodriver.app.shared.generated.resources.low_volume_sound
import kurou.kodriver.app.shared.generated.resources.silent_output_muted
import kurou.kodriver.app.shared.generated.resources.silent_output_no_device
import kurou.kodriver.feature.main.LowVolumeWarningUiState
import kurou.kodriver.feature.main.MainExtendedColors
import kurou.kodriver.feature.main.MainSpacing
import kurou.kodriver.feature.main.SilentOutputReason
import org.jetbrains.compose.resources.stringResource

private val LowVolumeBannerActionWidth = 40.dp

@Composable
internal fun LowVolumeBanner(
    uiState: LowVolumeWarningUiState,
    onClick: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val contentColor = MainExtendedColors.onWarningContainer
    val message =
        when (uiState) {
            LowVolumeWarningUiState.Hidden -> {
                return
            }

            is LowVolumeWarningUiState.Silent -> {
                when (uiState.reason) {
                    SilentOutputReason.NoOutputDevice -> Res.string.silent_output_no_device
                    SilentOutputReason.Muted -> Res.string.silent_output_muted
                }
            }

            is LowVolumeWarningUiState.LowVolume -> {
                when {
                    uiState.deviceVolume != null && uiState.soundVolume != null -> Res.string.low_volume_both
                    uiState.deviceVolume != null -> Res.string.low_volume_device
                    else -> Res.string.low_volume_sound
                }
            }
        }
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .background(MainExtendedColors.warningContainer)
                .clickable(role = Role.Button) {
                    haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                    onClick()
                },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier =
                    Modifier
                        .width(LowVolumeBannerActionWidth)
                        .fillMaxHeight()
                        .clickable(role = Role.Button) {
                            haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                            onDismiss()
                        },
                contentAlignment = Alignment.Center,
            ) {
                AppSymbol(
                    icon = MaterialSymbols.CLOSE,
                    contentDescription = stringResource(Res.string.low_volume_dismiss),
                    tint = contentColor,
                    size = 14.dp,
                )
            }
            Box(
                modifier =
                    Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .padding(vertical = MainSpacing.small)
                        .background(contentColor.copy(alpha = 0.35f)),
            )
            Box(
                modifier = Modifier.weight(1f).fillMaxHeight().padding(vertical = MainSpacing.small),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    modifier = Modifier.testTag("lowVolumeBannerMessage"),
                    horizontalArrangement = Arrangement.spacedBy(MainSpacing.small),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Crossfade(
                        targetState =
                            if (uiState is LowVolumeWarningUiState.LowVolume && uiState.deviceVolume != null) {
                                MaterialSymbols.VOLUME_DOWN
                            } else {
                                MaterialSymbols.VOLUME_OFF
                            },
                        animationSpec = tween(BANNER_ENTER_MILLIS),
                        label = "lowVolumeBannerIcon",
                    ) { icon ->
                        AppSymbol(
                            icon = icon,
                            contentDescription = null,
                            tint = contentColor,
                            size = 18.dp,
                        )
                    }
                    Text(stringResource(message), style = MaterialTheme.typography.labelMedium, color = contentColor)
                }
            }
            Box(
                modifier = Modifier.width(LowVolumeBannerActionWidth).fillMaxHeight(),
                contentAlignment = Alignment.Center,
            ) {
                AppSymbol(
                    icon = MaterialSymbols.KEYBOARD_ARROW_RIGHT,
                    contentDescription = null,
                    tint = contentColor,
                    size = 18.dp,
                    modifier = Modifier.testTag("lowVolumeBannerChevron"),
                )
            }
        }
    }
}
