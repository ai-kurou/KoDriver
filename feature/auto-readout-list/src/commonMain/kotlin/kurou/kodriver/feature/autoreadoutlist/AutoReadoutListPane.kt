package kurou.kodriver.feature.autoreadoutlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import dev.vicart.compose.material.symbols.MaterialSymbols
import kotlinx.coroutines.launch
import kurou.kodriver.core.designsystem.FocusFirstRowOnEntry
import kurou.kodriver.core.designsystem.Gt7Ps5PcAudioHint
import kurou.kodriver.core.designsystem.KoDriverHintRow
import kurou.kodriver.core.designsystem.KoDriverHintSheetRow
import kurou.kodriver.core.designsystem.KoDriverListEntrance
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.core.designsystem.KoDriverTopFloatingVisibility
import kurou.kodriver.core.designsystem.KoDriverVerticalScrollbar
import kurou.kodriver.core.designsystem.ListRowFocusState
import kurou.kodriver.core.designsystem.LocalBottomEndOverlayInset
import kurou.kodriver.core.designsystem.PreReleaseNotice
import kurou.kodriver.core.designsystem.ReadoutStartSoundSymbols
import kurou.kodriver.core.designsystem.RestoreRowFocusOnReturn
import kurou.kodriver.core.designsystem.handleListRowArrowKey
import kurou.kodriver.core.designsystem.handleListRowReorderKey
import kurou.kodriver.core.designsystem.shouldShowGt7Ps5PcAudioHint
import kurou.kodriver.domain.model.Gt7Ps5ReadoutItemKey
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.model.readoutEnabled
import kurou.kodriver.feature.autoreadoutlist.generated.resources.Res
import kurou.kodriver.feature.autoreadoutlist.generated.resources.priority_hint_description
import kurou.kodriver.feature.autoreadoutlist.generated.resources.priority_hint_label
import kurou.kodriver.feature.autoreadoutlist.generated.resources.priority_hint_order
import kurou.kodriver.feature.autoreadoutlist.generated.resources.priority_hint_title
import kurou.kodriver.feature.autoreadoutlist.generated.resources.queue_hint_description
import kurou.kodriver.feature.autoreadoutlist.generated.resources.queue_toggle_description
import kurou.kodriver.feature.autoreadoutlist.generated.resources.scroll_to_top
import kurou.kodriver.feature.autoreadoutlist.generated.resources.start_sound_hint_description
import kurou.kodriver.feature.autoreadoutlist.generated.resources.start_sound_toggle_description
import org.jetbrains.compose.resources.stringResource
import sh.calvin.reorderable.ReorderableCollectionItemScope
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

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
        computedStateOf {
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
