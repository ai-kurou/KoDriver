package kurou.kodriver.feature.otherandroidaudiousagedetail

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.vicart.compose.material.symbols.MaterialSymbols
import kurou.kodriver.core.designsystem.DetailPaneDescription
import kurou.kodriver.core.designsystem.DetailPaneScaffold
import kurou.kodriver.core.designsystem.DetailPaneSubtitle
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverSymbol
import kurou.kodriver.core.designsystem.KoDriverSymbolStyle
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.core.designsystem.PlayingEqualizer
import kurou.kodriver.core.designsystem.listRowSelectionAnimationSpec
import kurou.kodriver.domain.model.AndroidAudioUsage
import kurou.kodriver.feature.otherandroidaudiousagedetail.generated.resources.Res
import kurou.kodriver.feature.otherandroidaudiousagedetail.generated.resources.audio_usage_alarm
import kurou.kodriver.feature.otherandroidaudiousagedetail.generated.resources.audio_usage_alarm_description
import kurou.kodriver.feature.otherandroidaudiousagedetail.generated.resources.audio_usage_assistant
import kurou.kodriver.feature.otherandroidaudiousagedetail.generated.resources.audio_usage_assistant_description
import kurou.kodriver.feature.otherandroidaudiousagedetail.generated.resources.audio_usage_communication
import kurou.kodriver.feature.otherandroidaudiousagedetail.generated.resources.audio_usage_communication_description
import kurou.kodriver.feature.otherandroidaudiousagedetail.generated.resources.audio_usage_description
import kurou.kodriver.feature.otherandroidaudiousagedetail.generated.resources.audio_usage_media
import kurou.kodriver.feature.otherandroidaudiousagedetail.generated.resources.audio_usage_media_description
import kurou.kodriver.feature.otherandroidaudiousagedetail.generated.resources.audio_usage_notification
import kurou.kodriver.feature.otherandroidaudiousagedetail.generated.resources.audio_usage_notification_description
import kurou.kodriver.feature.otherandroidaudiousagedetail.generated.resources.audio_usage_preview_description
import kurou.kodriver.feature.otherandroidaudiousagedetail.generated.resources.audio_usage_preview_sample
import kurou.kodriver.feature.otherandroidaudiousagedetail.generated.resources.audio_usage_preview_stop_description
import kurou.kodriver.feature.otherandroidaudiousagedetail.generated.resources.audio_usage_ringtone
import kurou.kodriver.feature.otherandroidaudiousagedetail.generated.resources.audio_usage_ringtone_description
import kurou.kodriver.feature.otherandroidaudiousagedetail.generated.resources.audio_usage_sound_settings
import kurou.kodriver.feature.otherandroidaudiousagedetail.generated.resources.audio_usage_sound_settings_description
import kurou.kodriver.feature.otherandroidaudiousagedetail.generated.resources.audio_usage_title
import kurou.kodriver.feature.otherandroidaudiousagedetail.generated.resources.audio_usage_volume_hint
import kurou.kodriver.feature.otherandroidaudiousagedetail.generated.resources.audio_usage_volume_panel
import kurou.kodriver.feature.otherandroidaudiousagedetail.generated.resources.audio_usage_volume_panel_description
import kurou.kodriver.feature.otherandroidaudiousagedetail.generated.resources.audio_usage_volume_section_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private val AVATAR_SIZE = 48.dp
private val CARD_BORDER_WIDTH = 1.dp
private val CHECK_BADGE_SIZE = 18.dp
private val CHECK_BADGE_PADDING = 2.dp

/** 音声の用途設定を表示する詳細ペイン。 */
@Composable
public fun OtherAndroidAudioUsageDetailPane(
    canNavigateBack: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: OtherAndroidAudioUsageDetailViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val onOpenVolumePanel = rememberOpenVolumePanel()
    val onOpenSoundSettings = rememberOpenSoundSettings()
    DisposableEffect(viewModel) { onDispose { viewModel.onPreviewStopped() } }
    OtherAndroidAudioUsageDetailPaneContent(
        uiState = uiState,
        onUsageSelected = viewModel::onUsageSelected,
        onPreviewClicked = viewModel::onPreviewClicked,
        onOpenVolumePanel = onOpenVolumePanel,
        onOpenSoundSettings = onOpenSoundSettings,
        canNavigateBack = canNavigateBack,
        onBack = onBack,
        modifier = modifier,
    )
}

/** 音声の用途設定の画面本体。 */
@Composable
internal fun OtherAndroidAudioUsageDetailPaneContent(
    uiState: OtherAndroidAudioUsageDetailUiState,
    onUsageSelected: (AndroidAudioUsage) -> Unit = {},
    onPreviewClicked: (AndroidAudioUsage, String) -> Unit = { _, _ -> },
    onOpenVolumePanel: (() -> Unit)? = null,
    onOpenSoundSettings: (() -> Unit)? = null,
    canNavigateBack: Boolean = true,
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val previewSample = stringResource(Res.string.audio_usage_preview_sample)
    DetailPaneScaffold(
        title = stringResource(Res.string.audio_usage_title),
        canNavigateBack = canNavigateBack,
        onBack = onBack,
        modifier = modifier,
    ) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            DetailPaneDescription(text = stringResource(Res.string.audio_usage_description))
            Column(Modifier.selectableGroup().padding(horizontal = KoDriverSpacing.large)) {
                AndroidAudioUsage.entries.forEach { usage ->
                    val label = stringResource(audioUsageLabel(usage))
                    AndroidAudioUsageCard(
                        usage = usage,
                        label = label,
                        description = stringResource(audioUsageDescription(usage)),
                        selected = uiState.usage == usage,
                        previewing = uiState.previewingUsage == usage,
                        previewSample = previewSample,
                        onUsageSelected = onUsageSelected,
                        onPreviewClicked = onPreviewClicked,
                    )
                }
            }
            if (onOpenVolumePanel != null || onOpenSoundSettings != null) {
                AudioVolumeSection(
                    usage = uiState.usage,
                    onOpenVolumePanel = onOpenVolumePanel,
                    onOpenSoundSettings = onOpenSoundSettings,
                )
            }
        }
    }
}

@Composable
private fun AudioVolumeSection(
    usage: AndroidAudioUsage,
    onOpenVolumePanel: (() -> Unit)?,
    onOpenSoundSettings: (() -> Unit)?,
) {
    val haptic = LocalHapticFeedback.current
    Column(Modifier.fillMaxWidth().padding(horizontal = KoDriverSpacing.large)) {
        Spacer(Modifier.height(KoDriverSpacing.medium))
        HorizontalDivider()
        Spacer(Modifier.height(KoDriverSpacing.large))
        DetailPaneSubtitle(
            text = stringResource(Res.string.audio_usage_volume_section_title),
            modifier = Modifier.padding(horizontal = KoDriverSpacing.large),
        )
        Spacer(Modifier.height(KoDriverSpacing.small))
        Text(
            stringResource(
                Res.string.audio_usage_volume_hint,
                stringResource(audioUsageLabel(usage)),
                stringResource(audioUsageStreamLabel(usage)),
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(KoDriverSpacing.medium))
        onOpenVolumePanel?.let {
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                    it()
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                KoDriverSymbol(
                    MaterialSymbols.VOLUME_UP,
                    contentDescription = null,
                    style = KoDriverSymbolStyle.Outlined,
                )
                Text(
                    stringResource(Res.string.audio_usage_volume_panel),
                    Modifier.weight(1f).padding(start = KoDriverSpacing.small),
                )
                KoDriverSymbol(
                    MaterialSymbols.UNFOLD_MORE,
                    contentDescription = null,
                    style = KoDriverSymbolStyle.Outlined,
                )
            }
            Text(
                stringResource(Res.string.audio_usage_volume_panel_description),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = KoDriverSpacing.extraSmall, bottom = KoDriverSpacing.medium),
            )
        }
        onOpenSoundSettings?.let {
            OutlinedButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                    it()
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                KoDriverSymbol(
                    MaterialSymbols.SETTINGS,
                    contentDescription = null,
                    style = KoDriverSymbolStyle.Outlined,
                )
                Text(
                    stringResource(Res.string.audio_usage_sound_settings),
                    Modifier.weight(1f).padding(start = KoDriverSpacing.small),
                )
                KoDriverSymbol(
                    MaterialSymbols.OPEN_IN_NEW,
                    contentDescription = null,
                    style = KoDriverSymbolStyle.Outlined,
                )
            }
            Text(
                stringResource(Res.string.audio_usage_sound_settings_description),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = KoDriverSpacing.extraSmall),
            )
        }
        Spacer(Modifier.height(KoDriverSpacing.large))
    }
}

@Composable
private fun AndroidAudioUsageCard(
    usage: AndroidAudioUsage,
    label: String,
    description: String,
    selected: Boolean,
    previewing: Boolean,
    previewSample: String,
    onUsageSelected: (AndroidAudioUsage) -> Unit,
    onPreviewClicked: (AndroidAudioUsage, String) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.large,
        color = animateSelectionColor(if (selected) colors.primaryContainer else colors.surfaceContainerLow),
        contentColor = animateSelectionColor(if (selected) colors.onPrimaryContainer else colors.onSurface),
        border =
            BorderStroke(
                CARD_BORDER_WIDTH,
                animateSelectionColor(if (selected) colors.primary else colors.outlineVariant),
            ),
        modifier =
            Modifier.fillMaxWidth().padding(vertical = KoDriverSpacing.small).selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                    onUsageSelected(usage)
                },
            ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(KoDriverSpacing.medium),
            modifier = Modifier.padding(KoDriverSpacing.medium),
        ) {
            AndroidAudioUsageAvatar(label = label, selected = selected)
            AndroidAudioUsageTexts(
                label = label,
                description = description,
                selected = selected,
                modifier = Modifier.weight(1f),
            )
            AndroidAudioUsagePreviewButton(
                label = label,
                selected = selected,
                previewing = previewing,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                    onPreviewClicked(usage, previewSample)
                },
            )
        }
    }
}

@Composable
private fun AndroidAudioUsageAvatar(
    label: String,
    selected: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    Box(modifier = Modifier.size(AVATAR_SIZE).clearAndSetSemantics {}) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = animateSelectionColor(if (selected) colors.primary else colors.surfaceContainerHighest),
            contentColor = animateSelectionColor(if (selected) colors.onPrimary else colors.onSurfaceVariant),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(label.take(1), style = MaterialTheme.typography.titleMedium)
            }
        }
        SelectionCheckBadge(visible = selected, modifier = Modifier.align(Alignment.BottomEnd)) {
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = colors.onPrimaryContainer,
                contentColor = colors.primaryContainer,
                modifier = Modifier.size(CHECK_BADGE_SIZE),
            ) {
                KoDriverSymbol(
                    MaterialSymbols.CHECK,
                    contentDescription = null,
                    modifier = Modifier.padding(CHECK_BADGE_PADDING),
                )
            }
        }
    }
}

@Composable
private fun AndroidAudioUsageTexts(
    label: String,
    description: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Text(
            description,
            style = MaterialTheme.typography.bodyMedium,
            color = animateSelectionColor(if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant),
        )
    }
}

@Composable
private fun AndroidAudioUsagePreviewButton(
    label: String,
    selected: Boolean,
    previewing: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    FilledTonalIconButton(
        onClick = onClick,
        shape = MaterialTheme.shapes.extraLarge,
        colors =
            IconButtonDefaults.filledTonalIconButtonColors(
                containerColor =
                    animateSelectionColor(
                        if (selected) colors.primary else colors.surfaceContainerHighest,
                    ),
                contentColor = animateSelectionColor(if (selected) colors.onPrimary else colors.primary),
            ),
    ) {
        AnimatedContent(
            targetState = previewing,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            contentAlignment = Alignment.Center,
            label = "audioUsagePreviewIcon",
        ) { animatedPreviewing ->
            if (animatedPreviewing) {
                PlayingEqualizer(stringResource(Res.string.audio_usage_preview_stop_description, label))
            } else {
                KoDriverSymbol(
                    MaterialSymbols.PLAY_ARROW,
                    contentDescription = stringResource(Res.string.audio_usage_preview_description, label),
                )
            }
        }
    }
}

private fun audioUsageLabel(usage: AndroidAudioUsage) =
    when (usage) {
        AndroidAudioUsage.MEDIA -> Res.string.audio_usage_media
        AndroidAudioUsage.COMMUNICATION -> Res.string.audio_usage_communication
        AndroidAudioUsage.RINGTONE -> Res.string.audio_usage_ringtone
        AndroidAudioUsage.NOTIFICATION -> Res.string.audio_usage_notification
        AndroidAudioUsage.ALARM -> Res.string.audio_usage_alarm
        AndroidAudioUsage.ASSISTANT -> Res.string.audio_usage_assistant
    }

private fun audioUsageDescription(usage: AndroidAudioUsage) =
    when (usage) {
        AndroidAudioUsage.MEDIA -> Res.string.audio_usage_media_description
        AndroidAudioUsage.COMMUNICATION -> Res.string.audio_usage_communication_description
        AndroidAudioUsage.RINGTONE -> Res.string.audio_usage_ringtone_description
        AndroidAudioUsage.NOTIFICATION -> Res.string.audio_usage_notification_description
        AndroidAudioUsage.ALARM -> Res.string.audio_usage_alarm_description
        AndroidAudioUsage.ASSISTANT -> Res.string.audio_usage_assistant_description
    }

private fun audioUsageStreamLabel(usage: AndroidAudioUsage) =
    when (usage) {
        AndroidAudioUsage.ASSISTANT -> Res.string.audio_usage_media
        else -> audioUsageLabel(usage)
    }

/** 選択中を示すチェックバッジを、選択色の切り替えと同じ速さで拡大・フェードしながら出し入れする。 */
@Composable
private fun SelectionCheckBadge(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = scaleIn(listRowSelectionAnimationSpec()) + fadeIn(listRowSelectionAnimationSpec()),
        exit = scaleOut(listRowSelectionAnimationSpec()) + fadeOut(listRowSelectionAnimationSpec()),
        modifier = modifier,
    ) {
        content()
    }
}

/** 選択状態で変わる色を、一覧の行の選択と同じ速さで切り替える。 */
@Composable
private fun animateSelectionColor(target: Color): Color {
    val color by animateColorAsState(
        targetValue = target,
        animationSpec = listRowSelectionAnimationSpec(),
        label = "selectionColor",
    )
    return color
}

@Preview(showBackground = true)
@Composable
private fun OtherAndroidAudioUsageDetailPanePreview() {
    KoDriverTheme {
        OtherAndroidAudioUsageDetailPaneContent(uiState = OtherAndroidAudioUsageDetailUiState())
    }
}
