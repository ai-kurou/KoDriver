package kurou.kodriver.feature.autoreadoutlist

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.vicart.compose.material.symbols.MaterialSymbols
import dev.vicart.compose.material.symbols.SymbolIcon
import kurou.kodriver.core.designsystem.KoDriverExtendedColors
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverSymbol
import kurou.kodriver.core.designsystem.KoDriverSymbolStyle
import kurou.kodriver.core.designsystem.ListRowPartsFocusState
import kurou.kodriver.core.designsystem.ReadoutStartSoundSymbols
import kurou.kodriver.core.designsystem.animateListRowSelectionStyle
import kurou.kodriver.core.designsystem.handleListRowPartArrowKey
import kurou.kodriver.core.designsystem.koDriverNumericTextStyle
import kurou.kodriver.core.designsystem.listRowSelection
import kurou.kodriver.core.designsystem.listRowSelectionAnimationSpec
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.Gt7Ps5ReadoutItemKey
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.readoutEnabled
import kurou.kodriver.feature.autoreadoutlist.generated.resources.Res
import kurou.kodriver.feature.autoreadoutlist.generated.resources.drag_handle
import kurou.kodriver.feature.autoreadoutlist.generated.resources.queue_toggle_description
import kurou.kodriver.feature.autoreadoutlist.generated.resources.start_sound_toggle_description
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private fun itemIcon(itemId: ReadoutItemKey): SymbolIcon =
    when (itemId) {
        is LmuWindowsReadoutItemKey -> lmuWindowsItemIcon(itemId)
        is Gt7Ps5ReadoutItemKey -> gt7Ps5ItemIcon(itemId)
        is AceWindowsReadoutItemKey -> aceWindowsItemIcon(itemId)
        is AcrWindowsReadoutItemKey -> acrWindowsItemIcon(itemId)
        is IracingWindowsReadoutItemKey -> iracingWindowsItemIcon(itemId)
        else -> error("Unsupported ReadoutItemKey: ${itemId.value}")
    }

@Composable
internal fun AutoReadoutListItemCard(
    item: ReadoutItemKey,
    index: Int,
    itemName: String,
    readoutEnabled: Boolean,
    queueEnabled: Boolean,
    startSoundEnabled: Boolean,
    isSelected: Boolean,
    onItemClick: (ReadoutItemKey) -> Unit,
    onQueueEnabledChanged: (ReadoutItemKey, Boolean) -> Unit,
    onReadoutEnabledChanged: (ReadoutItemKey, Boolean) -> Unit,
    onStartSoundEnabledChanged: (ReadoutItemKey, Boolean) -> Unit,
    rowFocusRequester: FocusRequester,
    modifier: Modifier = Modifier,
    dragHandleModifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val itemInteractionSource = remember { MutableInteractionSource() }
    val hasStartSound = item is ReadoutItemKey.TopLevel
    val hasQueue = item is ReadoutItemKey.TopLevel && item.supportsQueue
    // 行内の部品の並び: 主操作領域 → 読み上げスイッチ → 開始音 → キュー（TopLevel のみ。キューは対応項目のみ）
    val partsState =
        remember(rowFocusRequester, hasStartSound, hasQueue) {
            ListRowPartsFocusState(
                partCount = autoReadoutRowPartCount(hasStartSound, hasQueue),
                firstRequester = rowFocusRequester,
            )
        }
    val partEnabled = autoReadoutRowPartEnabled(hasStartSound, hasQueue, readoutEnabled)
    val openDetail: () -> Unit =
        remember(item, onItemClick, haptic) {
            {
                haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                onItemClick(item)
            }
        }
    val categoryColor =
        autoReadoutItemCategory(item)?.let { autoReadoutCategoryColor(it, KoDriverExtendedColors.current) }
    val visualStyle = autoReadoutListItemVisualStyle(readoutEnabled, MaterialTheme.colorScheme, categoryColor)
    val rankColor by animateColorAsState(visualStyle.rankColor, label = "rankColor")
    val accentColor by animateColorAsState(visualStyle.accentColor, label = "accentColor")
    val accentAlpha by animateFloatAsState(visualStyle.accentAlpha, label = "accentAlpha")
    val tileColor by animateColorAsState(visualStyle.tileColor, label = "tileColor")
    val tileContentColor by animateColorAsState(visualStyle.tileContentColor, label = "tileContentColor")
    val backgroundImage = autoReadoutBackground(item)?.let { painterResource(it.drawable) }
    val cardShape = CardDefaults.elevatedShape
    val selectionStyle = animateListRowSelectionStyle(isSelected)
    val containerColor = selectionStyle.containerColor
    ElevatedCard(
        modifier =
            modifier
                .onKeyEvent { event -> handleListRowPartArrowKey(event, partsState, partEnabled) }
                .padding(horizontal = KoDriverSpacing.small, vertical = KoDriverSpacing.extraSmall)
                .fillMaxWidth()
                .listRowSelection(selectionStyle, cardShape),
        colors = CardDefaults.elevatedCardColors(containerColor = containerColor),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .then(optionalRightAlignedBackgroundImage(backgroundImage, containerColor))
                    .drawBehind {
                        drawRect(
                            color = accentColor.copy(alpha = accentAlpha),
                            size = Size(KoDriverSpacing.extraSmall.toPx(), size.height),
                        )
                    }.indication(itemInteractionSource, ripple())
                    .padding(start = KoDriverSpacing.small, end = KoDriverSpacing.large)
                    .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(KoDriverSpacing.small),
        ) {
            AutoReadoutListRankColumn(index = index, rankColor = rankColor, dragHandleModifier = dragHandleModifier)
            Column(
                modifier = Modifier.weight(1f).padding(vertical = KoDriverSpacing.medium),
                verticalArrangement = Arrangement.spacedBy(KoDriverSpacing.small),
            ) {
                AutoReadoutListMainRow(
                    item = item,
                    itemName = itemName,
                    readoutEnabled = readoutEnabled,
                    visualStyle = visualStyle,
                    tileColor = tileColor,
                    tileContentColor = tileContentColor,
                    partsState = partsState,
                    rowFocusRequester = rowFocusRequester,
                    itemInteractionSource = itemInteractionSource,
                    onReadoutEnabledChanged = onReadoutEnabledChanged,
                    openDetail = openDetail,
                )
                if (item is ReadoutItemKey.TopLevel) {
                    AutoReadoutListChipsRow(
                        item = item,
                        readoutEnabled = readoutEnabled,
                        queueEnabled = queueEnabled,
                        startSoundEnabled = startSoundEnabled,
                        partsState = partsState,
                        itemInteractionSource = itemInteractionSource,
                        onQueueEnabledChanged = onQueueEnabledChanged,
                        onStartSoundEnabledChanged = onStartSoundEnabledChanged,
                        openDetail = openDetail,
                    )
                }
            }
            AutoReadoutListChevronTarget(
                item = item,
                itemInteractionSource = itemInteractionSource,
                openDetail = openDetail,
            )
        }
    }
}

@Composable
private fun AutoReadoutListRankColumn(
    index: Int,
    rankColor: Color,
    dragHandleModifier: Modifier,
) {
    Column(
        modifier = Modifier.widthIn(min = 32.dp).padding(vertical = KoDriverSpacing.medium),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CompositionLocalProvider(LocalTextStyle provides MaterialTheme.typography.titleLarge) {
            Text(
                text = "${index + 1}",
                style = koDriverNumericTextStyle(),
                color = rankColor,
                textAlign = TextAlign.Center,
            )
        }
        KoDriverSymbol(
            icon = MaterialSymbols.DRAG_INDICATOR,
            contentDescription = stringResource(Res.string.drag_handle),
            size = 20.dp,
            modifier = dragHandleModifier,
        )
    }
}

@Composable
private fun AutoReadoutListMainRow(
    item: ReadoutItemKey,
    itemName: String,
    readoutEnabled: Boolean,
    visualStyle: AutoReadoutListItemVisualStyle,
    tileColor: Color,
    tileContentColor: Color,
    partsState: ListRowPartsFocusState,
    rowFocusRequester: FocusRequester,
    itemInteractionSource: MutableInteractionSource,
    onReadoutEnabledChanged: (ReadoutItemKey, Boolean) -> Unit,
    openDetail: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .semantics { contentDescription = itemName }
                .onFocusChanged { partsState.onPartFocusChanged(0, it.isFocused) }
                .focusRequester(rowFocusRequester)
                .clickable(
                    indication = null,
                    interactionSource = itemInteractionSource,
                ) {
                    openDetail()
                },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val itemContentColor by
            animateColorAsState(
                targetValue =
                    if (readoutEnabled) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
            )
        Box(
            modifier =
                Modifier
                    .size(40.dp)
                    .background(tileColor, MaterialTheme.shapes.medium),
            contentAlignment = Alignment.Center,
        ) {
            KoDriverSymbol(
                icon = itemIcon(item),
                contentDescription = null,
                tint = tileContentColor,
            )
        }
        Text(
            text = itemName,
            color = itemContentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = KoDriverSpacing.medium).weight(1f),
        )
        AutoReadoutListReadoutSwitch(
            item = item,
            checked = readoutEnabled,
            trackColor = visualStyle.switchTrackColor,
            onCheckedChange = { onReadoutEnabledChanged(item, it) },
            modifier =
                Modifier
                    .onFocusChanged { partsState.onPartFocusChanged(1, it.hasFocus) }
                    .focusRequester(partsState.requesterFor(1)),
        )
    }
}

@Composable
private fun AutoReadoutListChipsRow(
    item: ReadoutItemKey.TopLevel,
    readoutEnabled: Boolean,
    queueEnabled: Boolean,
    startSoundEnabled: Boolean,
    partsState: ListRowPartsFocusState,
    itemInteractionSource: MutableInteractionSource,
    onQueueEnabledChanged: (ReadoutItemKey, Boolean) -> Unit,
    onStartSoundEnabledChanged: (ReadoutItemKey, Boolean) -> Unit,
    openDetail: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(KoDriverSpacing.small),
    ) {
        AutoReadoutListStartSoundToggle(
            item = item,
            checked = startSoundEnabled,
            enabled = readoutEnabled,
            onCheckedChange = { onStartSoundEnabledChanged(item, it) },
            modifier =
                Modifier
                    .weight(1f)
                    .onFocusChanged { partsState.onPartFocusChanged(2, it.hasFocus) }
                    .focusRequester(partsState.requesterFor(2)),
        )
        if (item.supportsQueue) {
            AutoReadoutListQueueToggle(
                item = item,
                checked = queueEnabled,
                enabled = readoutEnabled,
                onCheckedChange = { onQueueEnabledChanged(item, it) },
                modifier =
                    Modifier
                        .weight(1f)
                        .onFocusChanged { partsState.onPartFocusChanged(3, it.hasFocus) }
                        .focusRequester(partsState.requesterFor(3)),
            )
        } else {
            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        .heightIn(min = 40.dp)
                        .testTag("autoReadoutListQueueBlankTouchTarget:${item.value}")
                        .focusProperties { canFocus = false }
                        .clickable(
                            indication = null,
                            interactionSource = itemInteractionSource,
                        ) {
                            openDetail()
                        },
            )
        }
    }
}

@Composable
private fun AutoReadoutListChevronTarget(
    item: ReadoutItemKey,
    itemInteractionSource: MutableInteractionSource,
    openDetail: () -> Unit,
) {
    Box(
        modifier =
            Modifier
                .fillMaxHeight()
                .width(24.dp)
                .testTag("autoReadoutListChevronTouchTarget:${item.value}")
                .focusProperties { canFocus = false }
                .clickable(
                    indication = null,
                    interactionSource = itemInteractionSource,
                ) {
                    openDetail()
                },
        contentAlignment = Alignment.Center,
    ) {
        KoDriverSymbol(
            icon = MaterialSymbols.CHEVRON_RIGHT,
            contentDescription = null,
            style = KoDriverSymbolStyle.Outlined,
        )
    }
}

@Composable
private fun AutoReadoutListBottomChip(
    checked: Boolean,
    enabled: Boolean,
    icon: SymbolIcon,
    label: String,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    // ON/OFF・有効/無効の切り替えで色が瞬時に変わらないよう、一覧の行の選択と同じ速さでアニメーションする。
    val containerColor by animateColorAsState(
        targetValue =
            if (checked) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            },
        animationSpec = listRowSelectionAnimationSpec(),
        label = "bottomChipContainerColor",
    )
    val contentColor =
        if (checked) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        }
    val resolvedContentColor by animateColorAsState(
        targetValue = if (enabled) contentColor else contentColor.copy(alpha = DISABLED_CHIP_CONTENT_ALPHA),
        animationSpec = listRowSelectionAnimationSpec(),
        label = "bottomChipContentColor",
    )
    Row(
        modifier =
            modifier
                .heightIn(min = 40.dp)
                .clip(MaterialTheme.shapes.medium)
                .background(containerColor)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = MaterialTheme.shapes.medium,
                ).testTag(testTag)
                .clickable(
                    enabled = enabled,
                    role = Role.Checkbox,
                ) {
                    haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                    onCheckedChange(!checked)
                }.padding(horizontal = KoDriverSpacing.small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement =
            Arrangement.spacedBy(KoDriverSpacing.extraSmall, alignment = Alignment.CenterHorizontally),
    ) {
        Crossfade(
            targetState = icon,
            animationSpec = listRowSelectionAnimationSpec(),
            label = "bottomChipIcon",
        ) { targetIcon ->
            KoDriverSymbol(
                icon = targetIcon,
                contentDescription = null,
                tint = resolvedContentColor,
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = resolvedContentColor,
        )
    }
}

private const val DISABLED_CHIP_CONTENT_ALPHA = 0.38f

@Composable
private fun AutoReadoutListStartSoundToggle(
    item: ReadoutItemKey.TopLevel,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    AutoReadoutListBottomChip(
        checked = checked,
        enabled = enabled,
        icon = if (checked) ReadoutStartSoundSymbols.On else ReadoutStartSoundSymbols.Off,
        label = stringResource(Res.string.start_sound_toggle_description),
        testTag = "autoReadoutListStartSoundTouchTarget:${item.value}",
        onCheckedChange = onCheckedChange,
        modifier = modifier,
    )
}

@Composable
private fun AutoReadoutListQueueToggle(
    item: ReadoutItemKey.TopLevel,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    AutoReadoutListBottomChip(
        checked = checked,
        enabled = enabled,
        icon = if (checked) MaterialSymbols.PLAYLIST_ADD else MaterialSymbols.PLAYLIST_REMOVE,
        label = stringResource(Res.string.queue_toggle_description),
        testTag = "autoReadoutListQueueTouchTarget:${item.value}",
        onCheckedChange = onCheckedChange,
        modifier = modifier,
    )
}

@Composable
private fun AutoReadoutListReadoutSwitch(
    item: ReadoutItemKey,
    checked: Boolean,
    trackColor: Color?,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val onCheckedChangeWithHaptic: (Boolean) -> Unit = { newChecked ->
        haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
        onCheckedChange(newChecked)
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier =
            Modifier
                .size(width = 64.dp, height = 48.dp)
                .testTag("autoReadoutListSwitchTouchTarget:${item.value}")
                .focusProperties { canFocus = false }
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                ) {
                    onCheckedChangeWithHaptic(!checked)
                },
    ) {
        Switch(
            modifier = modifier,
            checked = checked,
            onCheckedChange = onCheckedChangeWithHaptic,
            colors =
                if (trackColor == null) {
                    SwitchDefaults.colors()
                } else {
                    SwitchDefaults.colors(checkedTrackColor = trackColor)
                },
        )
    }
}
