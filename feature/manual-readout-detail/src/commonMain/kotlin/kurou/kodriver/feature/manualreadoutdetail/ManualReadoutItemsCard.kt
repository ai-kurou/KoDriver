package kurou.kodriver.feature.manualreadoutdetail

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.vicart.compose.material.symbols.MaterialSymbols
import kurou.kodriver.core.designsystem.DetailPaneCard
import kurou.kodriver.core.designsystem.KoDriverCollapsibleVisibility
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverSymbol
import kurou.kodriver.core.designsystem.ListRowFocusState
import kurou.kodriver.core.designsystem.handleColumnRowReorderKey
import kurou.kodriver.domain.model.MANUAL_READOUT_SET_ITEM_MAX
import kurou.kodriver.domain.model.ManualReadoutItemCategory
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.Res
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_add_item
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_drag_item
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_empty_hint
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_item_count
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_item_limit
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_item_limit_available
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_items_title
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_move_down
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_move_up
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_preview_play
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_preview_stop
import kurou.kodriver.feature.manualreadoutdetail.generated.resources.manual_readout_remove_item
import org.jetbrains.compose.resources.stringResource
import sh.calvin.reorderable.ReorderableColumn
import sh.calvin.reorderable.ReorderableListItemScope

internal fun manualReadoutPreview(uiState: ManualReadoutSetDetailUiState): String =
    uiState.selectedItemKeys
        .mapNotNull { itemKey ->
            val text = uiState.itemTexts[itemKey] ?: manualReadoutItemText(uiState, itemKey)
            text.takeIf { it.isNotBlank() }?.let {
                manualReadoutItemDefinition(uiState.simulator, itemKey)?.previewFormatter?.invoke(it) ?: it
            }
        }.joinToString("、")

private fun manualReadoutItemText(
    uiState: ManualReadoutSetDetailUiState,
    itemKey: String,
): String = manualReadoutItemTextDefault(uiState.simulator, itemKey)

@Composable
internal fun ManualReadoutItemsCard(
    uiState: ManualReadoutSetDetailUiState,
    onAddItem: (String) -> Unit,
    onRemoveItem: (String) -> Unit,
    onMoveItem: (Int, Int) -> Unit,
    onItemTextChanged: (String, String) -> Unit,
    onPreviewClick: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val reorderFocusState = remember { ListRowFocusState() }
    LaunchedEffect(uiState.selectedItemKeys) { reorderFocusState.onItemKeysChanged() }
    var showPicker by rememberSaveable { mutableStateOf(false) }
    val remaining = uiState.availableItemKeys.filterNot { it in uiState.selectedItemKeys }
    val atLimit = uiState.selectedItemKeys.size >= MANUAL_READOUT_SET_ITEM_MAX
    // 項目を全て外した直後の退場アニメーション中にプレビュー文が空にならないよう、最後の非空の値を保つ。
    val currentPreview = manualReadoutPreview(uiState)
    var lastPreview by remember(uiState.setNumber) { mutableStateOf("") }
    if (uiState.selectedItemKeys.isNotEmpty()) lastPreview = currentPreview
    if (showPicker) {
        ManualReadoutItemPickerSheet(
            itemKeys = remaining,
            selectedCount = uiState.selectedItemKeys.size,
            onSelect = {
                onAddItem(it)
                showPicker = false
            },
            onDismiss = { showPicker = false },
        )
    }
    DetailPaneCard(
        title = stringResource(Res.string.manual_readout_items_title),
        bottomContent = {
            Column(verticalArrangement = Arrangement.spacedBy(KoDriverSpacing.medium)) {
                KoDriverCollapsibleVisibility(
                    visible = uiState.selectedItemKeys.isEmpty(),
                    expandFrom = Alignment.Bottom,
                ) {
                    Text(stringResource(Res.string.manual_readout_empty_hint))
                }
                ReorderableColumn(
                    list = uiState.selectedItemKeys,
                    onSettle = onMoveItem,
                    // 項目の追加・削除で下の要素が一気にずれないよう、高さを滑らかに変える
                    modifier = Modifier.animateContentSize(),
                    verticalArrangement = Arrangement.spacedBy(KoDriverSpacing.medium),
                ) { index, itemKey, _ ->
                    key(itemKey) {
                        ReorderableItem {
                            ManualReadoutItemRow(
                                uiState = uiState,
                                index = index,
                                itemKey = itemKey,
                                reorderFocusState = reorderFocusState,
                                onRemoveItem = onRemoveItem,
                                onMoveItem = onMoveItem,
                                onItemTextChanged = onItemTextChanged,
                            )
                        }
                    }
                }
                ManualReadoutItemCountRow(count = uiState.selectedItemKeys.size, atLimit = atLimit)
                ManualReadoutAddItemButton(
                    enabled = remaining.isNotEmpty() && !atLimit,
                    onClick = { showPicker = true },
                )
                KoDriverCollapsibleVisibility(
                    visible = uiState.selectedItemKeys.isNotEmpty(),
                    expandFrom = Alignment.Bottom,
                ) {
                    ManualReadoutPreviewSection(
                        uiState = uiState,
                        previewText = lastPreview,
                        onPreviewClick = onPreviewClick,
                    )
                }
            }
        },
    )
}

@Composable
private fun ReorderableListItemScope.ManualReadoutItemRow(
    uiState: ManualReadoutSetDetailUiState,
    index: Int,
    itemKey: String,
    reorderFocusState: ListRowFocusState,
    onRemoveItem: (String) -> Unit,
    onMoveItem: (Int, Int) -> Unit,
    onItemTextChanged: (String, String) -> Unit,
) {
    val name = manualReadoutItemName(uiState.simulator, itemKey).ifEmpty { itemKey }
    val moveActions = manualReadoutMoveActions(index, uiState.selectedItemKeys.size, onMoveItem)
    val category = manualReadoutItemDefinition(uiState.simulator, itemKey)?.category
    Row(Modifier.height(IntrinsicSize.Min)) {
        if (category != null) {
            ManualReadoutCategoryBar(category)
            Spacer(Modifier.width(KoDriverSpacing.small))
        }
        Column(
            Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(KoDriverSpacing.small),
        ) {
            Row(
                Modifier.fillMaxWidth().semantics { customActions = moveActions },
                horizontalArrangement = Arrangement.spacedBy(KoDriverSpacing.medium),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ManualReadoutDragHandle(
                    name = name,
                    index = index,
                    itemKeys = uiState.selectedItemKeys,
                    reorderFocusState = reorderFocusState,
                    onMoveItem = onMoveItem,
                )
                Text(name, modifier = Modifier.weight(1f))
                ManualReadoutRemoveButton(name = name, onRemove = { onRemoveItem(itemKey) })
            }
            ManualReadoutItemTextField(
                text = uiState.itemTexts[itemKey] ?: manualReadoutItemText(uiState, itemKey),
                defaultText = manualReadoutItemText(uiState, itemKey),
                onTextChanged = { onItemTextChanged(itemKey, it) },
                itemKey = itemKey,
                simulator = uiState.simulator,
            )
        }
    }
}

@Composable
private fun ManualReadoutCategoryBar(category: ManualReadoutItemCategory) {
    val categoryLabel = stringResource(category.label())
    Box(
        Modifier
            .semantics { contentDescription = categoryLabel }
            .fillMaxHeight()
            .width(4.dp)
            .clip(MaterialTheme.shapes.extraSmall)
            .background(manualReadoutCategoryColor(category)),
    )
}

@Composable
private fun ReorderableListItemScope.ManualReadoutDragHandle(
    name: String,
    index: Int,
    itemKeys: List<String>,
    reorderFocusState: ListRowFocusState,
    onMoveItem: (Int, Int) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    KoDriverSymbol(
        icon = MaterialSymbols.DRAG_INDICATOR,
        contentDescription = stringResource(Res.string.manual_readout_drag_item, name),
        size = 20.dp,
        modifier =
            Modifier
                .onKeyEvent { event ->
                    handleColumnRowReorderKey(
                        event = event,
                        index = index,
                        itemKeys = itemKeys,
                        focusState = reorderFocusState,
                        onMove = onMoveItem,
                    )
                }.focusable()
                .draggableHandle(
                    onDragStarted = { _ ->
                        haptic.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                    },
                    onDragStopped = { _ ->
                        haptic.performHapticFeedback(HapticFeedbackType.GestureEnd)
                    },
                ),
    )
}

@Composable
private fun ManualReadoutRemoveButton(
    name: String,
    onRemove: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    IconButton(onClick = {
        haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
        onRemove()
    }) {
        KoDriverSymbol(
            icon = MaterialSymbols.CLOSE,
            contentDescription = stringResource(Res.string.manual_readout_remove_item, name),
        )
    }
}

@Composable
private fun ManualReadoutItemCountRow(
    count: Int,
    atLimit: Boolean,
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(KoDriverSpacing.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(Res.string.manual_readout_item_count, count, MANUAL_READOUT_SET_ITEM_MAX),
            style = MaterialTheme.typography.labelMedium,
        )
        Text(
            stringResource(
                if (atLimit) {
                    Res.string.manual_readout_item_limit
                } else {
                    Res.string.manual_readout_item_limit_available
                },
                MANUAL_READOUT_SET_ITEM_MAX,
            ),
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun ManualReadoutAddItemButton(
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val dashColor by animateColorAsState(
        targetValue =
            if (enabled) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurface.copy(alpha = DISABLED_DASH_ALPHA)
            },
        label = "manualReadoutAddItemDashColor",
    )
    val dashShape = MaterialTheme.shapes.medium
    OutlinedButton(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
            onClick()
        },
        enabled = enabled,
        modifier =
            Modifier.fillMaxWidth().drawBehind {
                val strokeWidth = 1.5.dp.toPx()
                val outline = dashShape.createOutline(size, layoutDirection, this)
                drawOutline(
                    outline = outline,
                    color = dashColor,
                    style =
                        Stroke(
                            width = strokeWidth,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx())),
                        ),
                )
            },
        shape = dashShape,
        border = BorderStroke(0.dp, Color.Transparent),
    ) {
        Text(stringResource(Res.string.manual_readout_add_item), fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ManualReadoutPreviewSection(
    uiState: ManualReadoutSetDetailUiState,
    previewText: String,
    onPreviewClick: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    Column(verticalArrangement = Arrangement.spacedBy(KoDriverSpacing.medium)) {
        HorizontalDivider()
        if (previewText.isNotBlank()) {
            Text(
                previewText,
                modifier = Modifier.testTag("manual_readout_preview_sentence"),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            FilledTonalButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                    onPreviewClick()
                },
                enabled =
                    uiState.isTextToSpeechAvailable &&
                        uiState.selectedItemKeys.isNotEmpty() &&
                        previewText.isNotBlank(),
            ) {
                ManualReadoutPreviewButtonContent(isPreviewing = uiState.isPreviewing)
            }
        }
    }
}

/** 再生と停止で文言の長さが違うため、ボタンの幅が飛ばないようフェードしながら切り替える。 */
@Composable
private fun ManualReadoutPreviewButtonContent(isPreviewing: Boolean) {
    AnimatedContent(
        targetState = isPreviewing,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        contentAlignment = Alignment.Center,
        label = "manualReadoutPreviewButton",
    ) { previewing ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            KoDriverSymbol(
                icon = if (previewing) MaterialSymbols.STOP else MaterialSymbols.PLAY_ARROW,
                contentDescription = null,
            )
            Spacer(Modifier.width(KoDriverSpacing.small))
            Text(
                stringResource(
                    if (previewing) {
                        Res.string.manual_readout_preview_stop
                    } else {
                        Res.string.manual_readout_preview_play
                    },
                ),
            )
        }
    }
}

/** ドラッグできない利用者向けに、上下への移動をアクセシビリティ操作として提供する。 */
@Composable
private fun manualReadoutMoveActions(
    index: Int,
    count: Int,
    onMoveItem: (Int, Int) -> Unit,
): List<CustomAccessibilityAction> {
    val moveUp = stringResource(Res.string.manual_readout_move_up)
    val moveDown = stringResource(Res.string.manual_readout_move_down)
    return buildList {
        if (index > 0) {
            add(
                CustomAccessibilityAction(moveUp) {
                    onMoveItem(index, index - 1)
                    true
                },
            )
        }
        if (index < count - 1) {
            add(
                CustomAccessibilityAction(moveDown) {
                    onMoveItem(index, index + 1)
                    true
                },
            )
        }
    }
}

private const val DISABLED_DASH_ALPHA = 0.12f
