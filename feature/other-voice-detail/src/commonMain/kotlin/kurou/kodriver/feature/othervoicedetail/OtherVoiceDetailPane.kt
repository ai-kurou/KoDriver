package kurou.kodriver.feature.othervoicedetail

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlexBox
import androidx.compose.foundation.layout.FlexBoxConfig
import androidx.compose.foundation.layout.FlexWrap
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.vicart.compose.material.symbols.MaterialSymbols
import kurou.kodriver.core.designsystem.DetailPaneBodyText
import kurou.kodriver.core.designsystem.DetailPaneDescription
import kurou.kodriver.core.designsystem.DetailPaneScaffold
import kurou.kodriver.core.designsystem.DetailPaneSubtitle
import kurou.kodriver.core.designsystem.KoDriverScrollableColumn
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverSymbol
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.core.designsystem.PlayingEqualizer
import kurou.kodriver.core.designsystem.animateListRowSelectionColor
import kurou.kodriver.core.designsystem.koDriverMonospaceTextStyle
import kurou.kodriver.core.designsystem.listRowSelectionAnimationSpec
import kurou.kodriver.domain.model.TextToSpeechVoice
import kurou.kodriver.domain.model.VOICE_ID_UNSPECIFIED
import kurou.kodriver.feature.othervoicedetail.generated.resources.Res
import kurou.kodriver.feature.othervoicedetail.generated.resources.voice_alternatives_empty
import kurou.kodriver.feature.othervoicedetail.generated.resources.voice_count
import kurou.kodriver.feature.othervoicedetail.generated.resources.voice_default_section
import kurou.kodriver.feature.othervoicedetail.generated.resources.voice_description
import kurou.kodriver.feature.othervoicedetail.generated.resources.voice_empty
import kurou.kodriver.feature.othervoicedetail.generated.resources.voice_japanese_section
import kurou.kodriver.feature.othervoicedetail.generated.resources.voice_loading
import kurou.kodriver.feature.othervoicedetail.generated.resources.voice_preview_description
import kurou.kodriver.feature.othervoicedetail.generated.resources.voice_preview_sample
import kurou.kodriver.feature.othervoicedetail.generated.resources.voice_preview_stop_description
import kurou.kodriver.feature.othervoicedetail.generated.resources.voice_retry
import kurou.kodriver.feature.othervoicedetail.generated.resources.voice_saved_missing
import kurou.kodriver.feature.othervoicedetail.generated.resources.voice_system_default
import kurou.kodriver.feature.othervoicedetail.generated.resources.voice_system_default_description
import kurou.kodriver.feature.othervoicedetail.generated.resources.voice_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private val TWO_COLUMN_MIN_WIDTH = 640.dp
private val AVATAR_SIZE = 48.dp
private val CHECK_BADGE_SIZE = 18.dp
private val CARD_BORDER_WIDTH = 1.dp
private val CHECK_BADGE_PADDING = 2.dp

/**
 * OtherVoiceDetail の画面を表示する Composable。
 */
@Composable
public fun OtherVoiceDetailPane(
    canNavigateBack: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: OtherVoiceDetailViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    DisposableEffect(viewModel) {
        onDispose { viewModel.onPreviewStopped() }
    }
    OtherVoiceDetailPaneContent(
        uiState = uiState,
        onVoiceSelected = viewModel::onVoiceSelected,
        onRetryClicked = viewModel::onRetryClicked,
        onPreviewClicked = viewModel::onPreviewClicked,
        canNavigateBack = canNavigateBack,
        onBack = onBack,
        modifier = modifier,
    )
}

/**
 * OtherVoiceDetail の画面本体を表示する Composable。
 */
@Composable
internal fun OtherVoiceDetailPaneContent(
    uiState: OtherVoiceDetailUiState,
    modifier: Modifier = Modifier,
    onVoiceSelected: (String) -> Unit = {},
    onRetryClicked: () -> Unit = {},
    onPreviewClicked: (String, String) -> Unit = { _, _ -> },
    canNavigateBack: Boolean = true,
    onBack: () -> Unit = {},
) {
    val previewSample = stringResource(Res.string.voice_preview_sample)
    val voices = uiState.voices.filterNot { it.isDefault }
    val selectedId =
        if (uiState.savedVoiceMissing || uiState.voices.any { it.isDefault && it.id == uiState.selectedVoiceId }) {
            VOICE_ID_UNSPECIFIED
        } else {
            uiState.selectedVoiceId
        }
    DetailPaneScaffold(
        title = stringResource(Res.string.voice_title),
        canNavigateBack = canNavigateBack,
        onBack = onBack,
        modifier = modifier,
    ) {
        KoDriverScrollableColumn {
            DetailPaneDescription(text = stringResource(Res.string.voice_description))
            Column(
                modifier = Modifier.selectableGroup().padding(horizontal = KoDriverSpacing.large),
            ) {
                Crossfade(targetState = uiState.isLoading, label = "otherVoiceLoading") { loading ->
                    if (loading) {
                        DetailPaneBodyText(text = stringResource(Res.string.voice_loading))
                    } else {
                        VoiceListSection(
                            uiState = uiState,
                            voices = voices,
                            selectedId = selectedId,
                            onVoiceSelected = onVoiceSelected,
                            onRetryClicked = onRetryClicked,
                            onPreviewClicked = { onPreviewClicked(it, previewSample) },
                        )
                    }
                }
                AnimatedVisibility(
                    visible = uiState.savedVoiceMissing,
                    modifier = Modifier.fillMaxWidth(),
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut(),
                ) {
                    SavedVoiceMissingNotice()
                }
            }
        }
    }
}

/** 読み込み完了後の音声一覧（システム既定・日本語音声・空のときの再試行）。 */
@Suppress("UnstableCollections")
@Composable
private fun VoiceListSection(
    uiState: OtherVoiceDetailUiState,
    voices: List<TextToSpeechVoice>,
    selectedId: String,
    onVoiceSelected: (String) -> Unit,
    onRetryClicked: () -> Unit,
    onPreviewClicked: (String) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        DetailPaneSubtitle(text = stringResource(Res.string.voice_default_section))
        VoiceCards(
            voices =
                listOf(
                    TextToSpeechVoice(
                        VOICE_ID_UNSPECIFIED,
                        stringResource(Res.string.voice_system_default),
                        stringResource(Res.string.voice_system_default_description),
                    ),
                ),
            selectedId = selectedId,
            previewingId = uiState.previewingVoiceId,
            onVoiceSelected = onVoiceSelected,
            onPreviewClicked = onPreviewClicked,
        )
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            DetailPaneSubtitle(
                text = stringResource(Res.string.voice_japanese_section),
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(Res.string.voice_count, voices.size),
                style = koDriverMonospaceTextStyle(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        VoiceCards(
            voices = voices,
            selectedId = selectedId,
            previewingId = uiState.previewingVoiceId,
            onVoiceSelected = onVoiceSelected,
            onPreviewClicked = onPreviewClicked,
        )
        AnimatedVisibility(
            visible = voices.isEmpty(),
            modifier = Modifier.fillMaxWidth(),
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            VoiceEmptyRetry(isAllEmpty = uiState.voices.isEmpty(), onRetryClicked = onRetryClicked)
        }
    }
}

@Composable
private fun VoiceEmptyRetry(
    isAllEmpty: Boolean,
    onRetryClicked: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    Column {
        DetailPaneBodyText(
            text =
                stringResource(
                    if (isAllEmpty) {
                        Res.string.voice_empty
                    } else {
                        Res.string.voice_alternatives_empty
                    },
                ),
        )
        TextButton(onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
            onRetryClicked()
        }) {
            Text(stringResource(Res.string.voice_retry))
        }
    }
}

@Composable
private fun SavedVoiceMissingNotice() {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        modifier = Modifier.fillMaxWidth().padding(vertical = KoDriverSpacing.large),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(KoDriverSpacing.medium),
            modifier = Modifier.padding(KoDriverSpacing.large),
        ) {
            KoDriverSymbol(icon = MaterialSymbols.WARNING, contentDescription = null)
            Text(
                stringResource(Res.string.voice_saved_missing),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

/** 狭いペインでは1列、広いペインでは2列で音声カードを配置する。 */
@Suppress("UnstableCollections")
@Composable
private fun VoiceCards(
    voices: List<TextToSpeechVoice>,
    selectedId: String,
    previewingId: String?,
    onVoiceSelected: (String) -> Unit,
    onPreviewClicked: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val cardWidth =
            if (maxWidth >= TWO_COLUMN_MIN_WIDTH + KoDriverSpacing.medium) {
                (maxWidth - KoDriverSpacing.medium) / 2
            } else {
                maxWidth
            }
        FlexBox(
            config =
                FlexBoxConfig {
                    wrap(FlexWrap.Wrap)
                    maxItemsInEachLine(2)
                    gap(KoDriverSpacing.medium)
                },
        ) {
            voices.forEach { voice ->
                VoiceCard(
                    voice = voice,
                    selected = selectedId == voice.id,
                    previewing = previewingId == voice.id,
                    onSelect = { onVoiceSelected(voice.id) },
                    onPreview = { onPreviewClicked(voice.id) },
                    modifier = Modifier.width(cardWidth),
                )
            }
        }
    }
}

@Composable
private fun VoiceCard(
    voice: TextToSpeechVoice,
    selected: Boolean,
    previewing: Boolean,
    onSelect: () -> Unit,
    onPreview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.large,
        color = animateListRowSelectionColor(if (selected) colors.primaryContainer else colors.surfaceContainerLow),
        contentColor = animateListRowSelectionColor(if (selected) colors.onPrimaryContainer else colors.onSurface),
        border =
            BorderStroke(
                CARD_BORDER_WIDTH,
                animateListRowSelectionColor(if (selected) colors.primary else colors.outlineVariant),
            ),
        modifier =
            modifier.selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                    onSelect()
                },
            ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(KoDriverSpacing.medium),
            modifier = Modifier.padding(KoDriverSpacing.medium),
        ) {
            VoiceAvatar(voice = voice, selected = selected)
            VoiceCardLabel(voice = voice, selected = selected, modifier = Modifier.weight(1f))
            VoicePreviewButton(
                voice = voice,
                selected = selected,
                previewing = previewing,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                    onPreview()
                },
            )
        }
    }
}

@Composable
private fun VoiceCardLabel(
    voice: TextToSpeechVoice,
    selected: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = modifier) {
        Text(voice.displayName, style = MaterialTheme.typography.bodyLarge)
        Text(
            voice.cultureName,
            style = koDriverMonospaceTextStyle(),
            color = animateListRowSelectionColor(if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant),
        )
    }
}

/** 試聴ボタンの待機中の角丸（円）。 */
private const val PREVIEW_BUTTON_IDLE_CORNER_PERCENT = 50f

/** 試聴中の角丸。円から角丸四角へ変形させ、試聴中であることを形でも示す（手動読み上げの再生ボタンと同じ形）。 */
private const val PREVIEW_BUTTON_PLAYING_CORNER_PERCENT = 28f

@Composable
internal fun VoicePreviewButton(
    voice: TextToSpeechVoice,
    selected: Boolean,
    previewing: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val cornerPercent by animateFloatAsState(
        targetValue = if (previewing) PREVIEW_BUTTON_PLAYING_CORNER_PERCENT else PREVIEW_BUTTON_IDLE_CORNER_PERCENT,
        label = "voicePreviewButtonCorner",
    )
    FilledTonalIconButton(
        onClick = onClick,
        shape = RoundedCornerShape(CornerSize(cornerPercent)),
        colors =
            IconButtonDefaults.filledTonalIconButtonColors(
                containerColor =
                    animateListRowSelectionColor(
                        if (selected) colors.primary else colors.surfaceContainerHighest,
                    ),
                contentColor = animateListRowSelectionColor(if (selected) colors.onPrimary else colors.primary),
            ),
    ) {
        AnimatedContent(
            targetState = previewing,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            contentAlignment = Alignment.Center,
            label = "voicePreviewIcon",
        ) { animatedPreviewing ->
            if (animatedPreviewing) {
                PlayingEqualizer(
                    contentDescription =
                        stringResource(Res.string.voice_preview_stop_description, voice.displayName),
                )
            } else {
                KoDriverSymbol(
                    icon = MaterialSymbols.PLAY_ARROW,
                    contentDescription = stringResource(Res.string.voice_preview_description, voice.displayName),
                )
            }
        }
    }
}

@Composable
private fun VoiceAvatar(
    voice: TextToSpeechVoice,
    selected: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Box(modifier = modifier.size(AVATAR_SIZE)) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = animateListRowSelectionColor(if (selected) colors.primary else colors.surfaceContainerHighest),
            contentColor = animateListRowSelectionColor(if (selected) colors.onPrimary else colors.onSurfaceVariant),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (voice.id == VOICE_ID_UNSPECIFIED) {
                    KoDriverSymbol(icon = MaterialSymbols.SETTINGS, contentDescription = null)
                } else {
                    Text(voice.displayName.take(1), style = MaterialTheme.typography.titleMedium)
                }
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
                    icon = MaterialSymbols.CHECK,
                    contentDescription = null,
                    modifier = Modifier.padding(CHECK_BADGE_PADDING),
                )
            }
        }
    }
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

@Preview(showBackground = true)
@Composable
private fun OtherVoiceDetailPanePreview() {
    KoDriverTheme {
        OtherVoiceDetailPaneContent(uiState = OtherVoiceDetailUiState())
    }
}
