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
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import dev.vicart.compose.material.symbols.MaterialSymbols
import dev.vicart.compose.material.symbols.SymbolIcon
import kotlinx.coroutines.launch
import kurou.kodriver.core.designsystem.FocusFirstRowOnEntry
import kurou.kodriver.core.designsystem.Gt7Ps5PcAudioHint
import kurou.kodriver.core.designsystem.KoDriverExtendedColors
import kurou.kodriver.core.designsystem.KoDriverHintRow
import kurou.kodriver.core.designsystem.KoDriverHintSheetRow
import kurou.kodriver.core.designsystem.KoDriverListEntrance
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverSymbol
import kurou.kodriver.core.designsystem.KoDriverSymbolStyle
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.core.designsystem.KoDriverTopFloatingVisibility
import kurou.kodriver.core.designsystem.KoDriverVerticalScrollbar
import kurou.kodriver.core.designsystem.ListRowFocusState
import kurou.kodriver.core.designsystem.ListRowPartsFocusState
import kurou.kodriver.core.designsystem.LocalBottomEndOverlayInset
import kurou.kodriver.core.designsystem.PreReleaseNotice
import kurou.kodriver.core.designsystem.ReadoutStartSoundSymbols
import kurou.kodriver.core.designsystem.RestoreRowFocusOnReturn
import kurou.kodriver.core.designsystem.animateListRowSelectionStyle
import kurou.kodriver.core.designsystem.handleListRowArrowKey
import kurou.kodriver.core.designsystem.handleListRowPartArrowKey
import kurou.kodriver.core.designsystem.handleListRowReorderKey
import kurou.kodriver.core.designsystem.koDriverNumericTextStyle
import kurou.kodriver.core.designsystem.listRowSelection
import kurou.kodriver.core.designsystem.listRowSelectionAnimationSpec
import kurou.kodriver.core.designsystem.shouldShowGt7Ps5PcAudioHint
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.Gt7Ps5ReadoutItemKey
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.model.readoutEnabled
import kurou.kodriver.feature.autoreadoutlist.generated.resources.Res
import kurou.kodriver.feature.autoreadoutlist.generated.resources.drag_handle
import kurou.kodriver.feature.autoreadoutlist.generated.resources.priority_hint_description
import kurou.kodriver.feature.autoreadoutlist.generated.resources.priority_hint_label
import kurou.kodriver.feature.autoreadoutlist.generated.resources.priority_hint_order
import kurou.kodriver.feature.autoreadoutlist.generated.resources.priority_hint_title
import kurou.kodriver.feature.autoreadoutlist.generated.resources.queue_hint_description
import kurou.kodriver.feature.autoreadoutlist.generated.resources.queue_toggle_description
import kurou.kodriver.feature.autoreadoutlist.generated.resources.scroll_to_top
import kurou.kodriver.feature.autoreadoutlist.generated.resources.start_sound_hint_description
import kurou.kodriver.feature.autoreadoutlist.generated.resources.start_sound_toggle_description
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import sh.calvin.reorderable.ReorderableCollectionItemScope
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

private fun itemIcon(itemId: ReadoutItemKey): SymbolIcon =
    when (itemId) {
        is LmuWindowsReadoutItemKey -> lmuWindowsItemIcon(itemId)
        is Gt7Ps5ReadoutItemKey -> gt7Ps5ItemIcon(itemId)
        is AceWindowsReadoutItemKey -> aceWindowsItemIcon(itemId)
        is AcrWindowsReadoutItemKey -> acrWindowsItemIcon(itemId)
        else -> error("Unsupported ReadoutItemKey: ${itemId.value}")
    }

private fun autoReadoutItemIndex(
    lazyListIndex: Int,
    autoReadoutItemStartIndex: Int,
    itemCount: Int,
): Int = (lazyListIndex - autoReadoutItemStartIndex).coerceIn(0, itemCount - 1)

@Composable
private fun PriorityHintRow(modifier: Modifier = Modifier) {
    KoDriverHintRow(
        label = stringResource(Res.string.priority_hint_label),
        helpContentDescription = stringResource(Res.string.priority_hint_description),
        modifier = modifier,
        trailingText = stringResource(Res.string.priority_hint_order),
    ) {
        PriorityHintSheetContent()
    }
}

@Composable
internal fun PriorityHintSheetContent(modifier: Modifier = Modifier) {
    Column(
        modifier =
            modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = KoDriverSpacing.large)
                .padding(bottom = KoDriverSpacing.extraLarge),
        verticalArrangement = Arrangement.spacedBy(KoDriverSpacing.medium),
    ) {
        KoDriverHintSheetRow(
            icon = MaterialSymbols.DRAG_INDICATOR,
            title = stringResource(Res.string.priority_hint_title),
            description = stringResource(Res.string.priority_hint_description),
        )
        KoDriverHintSheetRow(
            icon = MaterialSymbols.PLAYLIST_ADD,
            title = stringResource(Res.string.queue_toggle_description),
            description = stringResource(Res.string.queue_hint_description),
        )
        KoDriverHintSheetRow(
            icon = ReadoutStartSoundSymbols.On,
            title = stringResource(Res.string.start_sound_toggle_description),
            description = stringResource(Res.string.start_sound_hint_description),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AutoReadoutListPane(
    uiState: AutoReadoutListUiState,
    onMove: (Int, Int) -> Unit,
    onReadoutEnabledChanged: (ReadoutItemKey, Boolean) -> Unit,
    onQueueEnabledChanged: (ReadoutItemKey, Boolean) -> Unit,
    onStartSoundEnabledChanged: (ReadoutItemKey, Boolean) -> Unit,
    onItemClick: (ReadoutItemKey) -> Unit,
    restoreFocusItemKey: String? = null,
    onFocusRestored: () -> Unit = {},
    sharedBounds: AutoReadoutSharedBounds? = null,
    listState: LazyListState = rememberLazyListState(),
) {
    val coroutineScope = rememberCoroutineScope()
    val preReleaseSimulatorId = uiState.selectedSimulator.takeIf { it.isPreRelease }?.id
    val isGt7Ps5DesktopHintShown = shouldShowGt7Ps5PcAudioHint(uiState.selectedSimulator.id)
    val autoReadoutItemStartIndex = autoReadoutItemStartIndex(preReleaseSimulatorId != null, isGt7Ps5DesktopHintShown)
    val isAtTop by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0
        }
    }
    val haptic = LocalHapticFeedback.current
    val rowFocusState = remember { ListRowFocusState() }
    val itemKeys = remember(uiState.items) { uiState.items.map { it.value } }
    LaunchedEffect(itemKeys) { rowFocusState.onItemKeysChanged() }
    FocusFirstRowOnEntry(
        firstItemKey = itemKeys.firstOrNull(),
        enabled = restoreFocusItemKey == null && uiState.selectedItem == null,
        focusState = rowFocusState,
        listState = listState,
        lazyIndexOf = { autoReadoutItemStartIndex },
    )
    RestoreRowFocusOnReturn(
        restoreItemKey = restoreFocusItemKey,
        focusState = rowFocusState,
        onRestored = onFocusRestored,
        listState = listState,
        lazyIndexOf = { key ->
            itemKeys.indexOf(key).takeIf { it >= 0 }?.let { autoReadoutItemStartIndex + it }
        },
    )
    val reorderableState =
        rememberReorderableLazyListState(listState) { from, to ->
            onMove(
                autoReadoutItemIndex(from.index, autoReadoutItemStartIndex, uiState.items.size),
                autoReadoutItemIndex(to.index, autoReadoutItemStartIndex, uiState.items.size),
            )
        }

    KoDriverListEntrance(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                // 右下に重なる音声認識のチップに、末尾の項目が隠れないよう下端を空ける
                contentPadding = PaddingValues(bottom = LocalBottomEndOverlayInset.current),
                modifier =
                    Modifier
                        .fillMaxSize()
                        .onKeyEvent { event ->
                            val reordered =
                                handleListRowReorderKey(
                                    event = event,
                                    focusState = rowFocusState,
                                    itemKeys = itemKeys,
                                    firstItemLazyIndex = autoReadoutItemStartIndex,
                                    listState = listState,
                                    coroutineScope = coroutineScope,
                                    onMove = onMove,
                                )
                            reordered ||
                                handleListRowArrowKey(
                                    event = event,
                                    focusState = rowFocusState,
                                    itemKeys = itemKeys,
                                    firstItemLazyIndex = autoReadoutItemStartIndex,
                                    listState = listState,
                                    coroutineScope = coroutineScope,
                                )
                        }.padding(vertical = KoDriverSpacing.large),
            ) {
                autoReadoutHeaderItems(preReleaseSimulatorId, isGt7Ps5DesktopHintShown)
                itemsIndexed(uiState.items, key = { _, item -> item.value }) { index, item ->
                    ReorderableItem(reorderableState, key = item.value) {
                        AutoReadoutReorderableRow(
                            uiState = uiState,
                            item = item,
                            index = index,
                            sharedBounds = sharedBounds,
                            rowFocusState = rowFocusState,
                            haptic = haptic,
                            onItemClick = onItemClick,
                            onQueueEnabledChanged = onQueueEnabledChanged,
                            onReadoutEnabledChanged = onReadoutEnabledChanged,
                            onStartSoundEnabledChanged = onStartSoundEnabledChanged,
                        )
                    }
                }
            }

            KoDriverVerticalScrollbar(
                listState = listState,
                modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
            )

            AutoReadoutScrollToTopButton(
                visible = !isAtTop,
                onClick = {
                    coroutineScope.launch {
                        listState.animateScrollToItem(0)
                    }
                },
            )
        }
    }
}

private fun LazyListScope.autoReadoutHeaderItems(
    preReleaseSimulatorId: String?,
    isGt7Ps5DesktopHintShown: Boolean,
) {
    if (preReleaseSimulatorId != null) {
        item(key = "preReleaseNotice") {
            PreReleaseNotice(
                simulatorId = preReleaseSimulatorId,
                modifier = Modifier.animateItem().padding(start = KoDriverSpacing.small, end = KoDriverSpacing.small),
            )
        }
    }
    if (isGt7Ps5DesktopHintShown) {
        item(key = "gt7Ps5DesktopReadoutHint") {
            Gt7Ps5PcAudioHint(
                modifier = Modifier.animateItem().padding(start = KoDriverSpacing.small, end = KoDriverSpacing.small),
            )
        }
    }
    item(key = "priorityHint") {
        PriorityHintRow(
            modifier = Modifier.animateItem().padding(start = KoDriverSpacing.small, end = KoDriverSpacing.small),
        )
    }
}

@Composable
private fun ReorderableCollectionItemScope.AutoReadoutReorderableRow(
    uiState: AutoReadoutListUiState,
    item: ReadoutItemKey,
    index: Int,
    sharedBounds: AutoReadoutSharedBounds?,
    rowFocusState: ListRowFocusState,
    haptic: HapticFeedback,
    onItemClick: (ReadoutItemKey) -> Unit,
    onQueueEnabledChanged: (ReadoutItemKey, Boolean) -> Unit,
    onReadoutEnabledChanged: (ReadoutItemKey, Boolean) -> Unit,
    onStartSoundEnabledChanged: (ReadoutItemKey, Boolean) -> Unit,
) {
    // 項目種別を持たない行（詳細画面が未実装の項目）は、未選択（null）と一致しても選択扱いにしない。
    val itemType = AutoReadoutListItemType.fromId(uiState.selectedSimulator, item)
    val isSelected = itemType != null && itemType == uiState.selectedItem
    AutoReadoutListItemCard(
        modifier =
            (sharedBounds?.modifier(item) ?: Modifier)
                .onFocusChanged { rowFocusState.onRowFocusChanged(item.value, it.hasFocus) },
        rowFocusRequester = rowFocusState.requesterFor(item.value),
        item = item,
        index = index,
        itemName = autoReadoutItemDisplayName(item),
        dragHandleModifier =
            Modifier.draggableHandle(
                onDragStarted = { _ ->
                    haptic.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                },
                onDragStopped = {
                    haptic.performHapticFeedback(HapticFeedbackType.GestureEnd)
                },
            ),
        readoutEnabled = uiState.autoReadoutEnabledStates.readoutEnabled(item),
        queueEnabled = queueEnabledOf(uiState.queueEnabledStates, item),
        startSoundEnabled = startSoundEnabledOf(uiState.startSoundEnabledStates, item),
        isSelected = isSelected,
        onItemClick = onItemClick,
        onQueueEnabledChanged = onQueueEnabledChanged,
        onReadoutEnabledChanged = onReadoutEnabledChanged,
        onStartSoundEnabledChanged = onStartSoundEnabledChanged,
    )
}

@Composable
private fun BoxScope.AutoReadoutScrollToTopButton(
    visible: Boolean,
    onClick: () -> Unit,
) {
    KoDriverTopFloatingVisibility(
        visible = visible,
        modifier =
            Modifier
                .align(Alignment.TopCenter)
                .padding(top = KoDriverSpacing.large),
    ) {
        ScrollToTopButton(onClick = onClick)
    }
}

@Composable
private fun AutoReadoutListItemCard(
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

@Composable
private fun ScrollToTopButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    TextButton(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
            onClick()
        },
        modifier = modifier,
        colors =
            ButtonDefaults.textButtonColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
    ) {
        Text(stringResource(Res.string.scroll_to_top))
    }
}

@Preview(showBackground = true)
@Composable
private fun AutoReadoutListPanePreview(
    @PreviewParameter(AutoReadoutListPanePreviewParameterProvider::class)
    uiState: AutoReadoutListUiState,
) {
    KoDriverTheme {
        AutoReadoutListPane(
            uiState = uiState,
            onMove = { _, _ -> },
            onReadoutEnabledChanged = { _, _ -> },
            onQueueEnabledChanged = { _, _ -> },
            onStartSoundEnabledChanged = { _, _ -> },
            onItemClick = { _ -> },
        )
    }
}

private class AutoReadoutListPanePreviewParameterProvider : PreviewParameterProvider<AutoReadoutListUiState> {
    override val values: Sequence<AutoReadoutListUiState> =
        sequenceOf(
            AutoReadoutListUiState(
                selectedSimulator = Simulator.LmuWindows,
                items =
                    listOf(
                        LmuWindowsReadoutItemKey.VehicleApproach.Root,
                        LmuWindowsReadoutItemKey.Flag.Root,
                        LmuWindowsReadoutItemKey.VehicleDamage.Root,
                        LmuWindowsReadoutItemKey.TyreTemperature.Root,
                        LmuWindowsReadoutItemKey.MyBestLap.Root,
                    ),
            ),
            AutoReadoutListUiState(
                selectedSimulator = Simulator.Gt7Ps5,
                items =
                    listOf(
                        Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root,
                        Gt7Ps5ReadoutItemKey.MyBestLap.Root,
                    ),
            ),
        )
}
