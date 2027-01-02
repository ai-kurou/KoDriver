package kurou.kodriver.feature.otherloglist

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.vicart.compose.material.symbols.MaterialSymbols
import dev.vicart.compose.material.symbols.SymbolIcon
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverSymbol
import kurou.kodriver.core.designsystem.listRowSelectionAnimationSpec
import kurou.kodriver.core.designsystem.simulatorIcon
import kurou.kodriver.domain.telemetrylog.model.NarrationOutcome
import kurou.kodriver.domain.telemetrylog.model.NarrationSource
import kurou.kodriver.domain.telemetrylog.model.TelemetryLogSummary
import kurou.kodriver.feature.otherloglist.generated.resources.Res
import kurou.kodriver.feature.otherloglist.generated.resources.telemetry_log_delete_menu_item
import kurou.kodriver.feature.otherloglist.generated.resources.telemetry_log_feedback_menu_item
import kurou.kodriver.feature.otherloglist.generated.resources.telemetry_log_more_button
import kurou.kodriver.feature.otherloglist.generated.resources.telemetry_log_narration_interrupted_description
import kurou.kodriver.feature.otherloglist.generated.resources.telemetry_log_narration_queued_description
import kurou.kodriver.feature.otherloglist.generated.resources.telemetry_log_narration_skipped_description
import kurou.kodriver.feature.otherloglist.generated.resources.telemetry_log_narration_spoken_description
import kurou.kodriver.feature.otherloglist.generated.resources.telemetry_log_source_auto_description
import kurou.kodriver.feature.otherloglist.generated.resources.telemetry_log_source_manual_description
import kurou.kodriver.feature.otherloglist.generated.resources.telemetry_log_source_voice_description
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun OtherLogListItem(
    log: TelemetryLogSummary,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    onFeedbackClick: () -> Unit = {},
    onDeleteClick: () -> Unit = {},
) {
    val haptic = LocalHapticFeedback.current
    var menuExpanded by rememberSaveable { mutableStateOf(false) }
    val containerColor by animateColorAsState(
        targetValue =
            if (isSelected) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            },
        animationSpec = listRowSelectionAnimationSpec(),
        label = "telemetryLogListItemContainerColor",
    )
    val headlineColor by animateColorAsState(
        targetValue =
            if (isSelected) {
                MaterialTheme.colorScheme.onSecondaryContainer
            } else {
                MaterialTheme.colorScheme.onSurface
            }.applySkippedAlpha(log.narrationOutcome),
        animationSpec = listRowSelectionAnimationSpec(),
        label = "telemetryLogListItemHeadlineColor",
    )
    val supportingColor by animateColorAsState(
        targetValue =
            if (isSelected) {
                MaterialTheme.colorScheme.onSecondaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }.applySkippedAlpha(log.narrationOutcome),
        animationSpec = listRowSelectionAnimationSpec(),
        label = "telemetryLogListItemSupportingColor",
    )

    ListItem(
        content = {
            Text(
                text = readoutItemDisplayName(log.readoutItemKey),
                color = headlineColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        supportingContent = {
            Text(
                text =
                    listOf(formatTelemetryLogTime(createdAt = log.createdAt), log.narratedText)
                        .filter { it.isNotBlank() }
                        .joinToString("・"),
                color = supportingColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        leadingContent = {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(width = 40.dp, height = 64.dp),
            ) {
                Image(
                    painter = simulatorIcon(log.simulator.id),
                    contentDescription = null,
                    modifier =
                        Modifier
                            .size(40.dp)
                            .clip(MaterialTheme.shapes.small),
                )
            }
        },
        trailingContent = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(KoDriverSpacing.extraSmall),
            ) {
                TelemetryLogNarrationSourceBadge(
                    source = log.narrationSource,
                    isSelected = isSelected,
                    narrationOutcome = log.narrationOutcome,
                )
                KoDriverSymbol(
                    icon = narrationOutcomeIcon(log.narrationOutcome),
                    contentDescription =
                        stringResource(
                            when (log.narrationOutcome) {
                                NarrationOutcome.QUEUED -> {
                                    Res.string.telemetry_log_narration_queued_description
                                }

                                NarrationOutcome.SPOKEN -> {
                                    Res.string.telemetry_log_narration_spoken_description
                                }

                                NarrationOutcome.INTERRUPTED -> {
                                    Res.string.telemetry_log_narration_interrupted_description
                                }

                                NarrationOutcome.SKIPPED -> {
                                    Res.string.telemetry_log_narration_skipped_description
                                }
                            },
                        ),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.applySkippedAlpha(log.narrationOutcome),
                )
                VerticalDivider(
                    modifier = Modifier.height(24.dp),
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
                Box {
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                            menuExpanded = true
                        },
                    ) {
                        KoDriverSymbol(
                            icon = MaterialSymbols.MORE_VERT,
                            contentDescription = stringResource(Res.string.telemetry_log_more_button),
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(Res.string.telemetry_log_feedback_menu_item)) },
                            leadingIcon = {
                                KoDriverSymbol(
                                    icon = MaterialSymbols.FEEDBACK,
                                    contentDescription = null,
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                onFeedbackClick()
                            },
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = stringResource(Res.string.telemetry_log_delete_menu_item),
                                    color = MaterialTheme.colorScheme.error,
                                )
                            },
                            leadingIcon = {
                                KoDriverSymbol(
                                    icon = MaterialSymbols.DELETE,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                onDeleteClick()
                            },
                        )
                    }
                }
            }
        },
        colors = ListItemDefaults.colors(containerColor = containerColor),
        modifier =
            modifier
                .fillMaxWidth()
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                    onClick()
                },
    )
}

@Composable
private fun TelemetryLogNarrationSourceBadge(
    source: NarrationSource,
    isSelected: Boolean,
    narrationOutcome: NarrationOutcome,
) {
    val backgroundColor =
        when {
            isSelected -> MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.12f)
            source == NarrationSource.MANUAL -> MaterialTheme.colorScheme.tertiaryContainer
            source == NarrationSource.VOICE -> MaterialTheme.colorScheme.primaryContainer
            else -> MaterialTheme.colorScheme.surfaceVariant
        }
    val contentColor =
        when {
            isSelected -> MaterialTheme.colorScheme.onSecondaryContainer
            source == NarrationSource.MANUAL -> MaterialTheme.colorScheme.onTertiaryContainer
            source == NarrationSource.VOICE -> MaterialTheme.colorScheme.onPrimaryContainer
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        }
    val backgroundAlpha = backgroundColor.copy(alpha = 1f).applySkippedAlpha(narrationOutcome).alpha
    Box(
        modifier =
            Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(backgroundColor.copy(alpha = backgroundColor.alpha * backgroundAlpha)),
        contentAlignment = Alignment.Center,
    ) {
        KoDriverSymbol(
            icon = narrationSourceIcon(source),
            contentDescription =
                stringResource(
                    when (source) {
                        NarrationSource.AUTO -> Res.string.telemetry_log_source_auto_description
                        NarrationSource.MANUAL -> Res.string.telemetry_log_source_manual_description
                        NarrationSource.VOICE -> Res.string.telemetry_log_source_voice_description
                    },
                ),
            tint = contentColor.applySkippedAlpha(narrationOutcome),
            size = 18.dp,
        )
    }
}

internal fun narrationSourceIcon(source: NarrationSource): SymbolIcon =
    when (source) {
        NarrationSource.AUTO -> MaterialSymbols.HEADSET_MIC
        NarrationSource.MANUAL -> MaterialSymbols.TOUCH_APP
        NarrationSource.VOICE -> MaterialSymbols.MIC
    }

internal fun narrationOutcomeIcon(outcome: NarrationOutcome): SymbolIcon =
    when (outcome) {
        NarrationOutcome.QUEUED -> MaterialSymbols.PLAYLIST_ADD
        NarrationOutcome.SPOKEN -> MaterialSymbols.VOLUME_UP
        NarrationOutcome.INTERRUPTED -> MaterialSymbols.PLAYLIST_REMOVE
        NarrationOutcome.SKIPPED -> MaterialSymbols.VOLUME_OFF
    }

/**
 * 読み上げされなかった（[NarrationOutcome.SKIPPED]）項目の前景色を減光する。
 *
 * `AutoReadoutListPane` の OFF 項目と同じ扱いにし、読み上げ済みの項目と一目で区別できるようにする。
 */
internal fun Color.applySkippedAlpha(narrationOutcome: NarrationOutcome): Color =
    if (narrationOutcome == NarrationOutcome.SKIPPED) copy(alpha = SKIPPED_CONTENT_ALPHA) else this

internal const val SKIPPED_CONTENT_ALPHA = 0.38f
