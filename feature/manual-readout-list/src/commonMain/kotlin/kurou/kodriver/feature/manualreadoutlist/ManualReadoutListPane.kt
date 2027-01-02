package kurou.kodriver.feature.manualreadoutlist

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.vicart.compose.material.symbols.MaterialSymbols
import kurou.kodriver.core.designsystem.FocusFirstRowOnEntry
import kurou.kodriver.core.designsystem.Gt7Ps5PcAudioHint
import kurou.kodriver.core.designsystem.KoDriverListEntrance
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverSymbol
import kurou.kodriver.core.designsystem.KoDriverVerticalScrollbar
import kurou.kodriver.core.designsystem.ListRowFocusState
import kurou.kodriver.core.designsystem.LocalBottomEndOverlayInset
import kurou.kodriver.core.designsystem.PreReleaseNotice
import kurou.kodriver.core.designsystem.RestoreRowFocusOnReturn
import kurou.kodriver.core.designsystem.handleListGridArrowKey
import kurou.kodriver.core.designsystem.handleListRowArrowKey
import kurou.kodriver.core.designsystem.shouldShowGt7Ps5PcAudioHint
import kurou.kodriver.domain.manualreadout.util.isManualReadoutHotkeySupported
import kurou.kodriver.domain.model.ReadoutItemKeyRegistry
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.model.displayNumberAt
import kurou.kodriver.feature.manualreadoutlist.generated.resources.Res
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_list_add_set
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_list_empty_title
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_list_set_title_ace
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_list_set_title_acr
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_list_set_title_gt7
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_list_set_title_iracing
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_list_set_title_lmu
import org.jetbrains.compose.resources.stringResource

internal const val REQUEST_FEEDBACK_MS = 1_500L

/**
 * 標準の行一覧と、再生・編集を切り替えられる2列の再生ボタン一覧を表示する。
 */
@Composable
internal fun ManualReadoutListPaneContent(
    uiState: ManualReadoutListUiState,
    simulator: Simulator,
    simulatorName: String,
    onAddSet: () -> Unit,
    onReadSet: (String) -> Unit,
    modifier: Modifier = Modifier,
    onSetClick: (String) -> Unit = {},
    onSelectedSetClick: () -> Unit = {},
    onDeleteSet: (String) -> Unit = {},
    onTogglePlayButtonLayout: () -> Unit = {},
    onToggleStartSound: () -> Unit = {},
    showHotkeyChip: Boolean = isManualReadoutHotkeySupported(),
    listState: LazyListState = rememberLazyListState(),
    gridState: LazyGridState = rememberLazyGridState(),
    restoreFocusSetId: String? = null,
    onFocusRestored: () -> Unit = {},
) {
    val haptic = LocalHapticFeedback.current
    val bottomEndOverlayInset = LocalBottomEndOverlayInset.current
    var additionBaseline by remember(simulator) { mutableStateOf<Set<String>?>(null) }
    val rowFocusState = remember(simulator) { ListRowFocusState() }
    val itemKeys = remember(uiState.sets) { uiState.sets.map { it.id } }
    // 一覧とグリッドのスクロール位置は呼び出し側が保持しているため、スクロールせずに行へフォーカスを戻す
    FocusFirstRowOnEntry(
        firstItemKey = itemKeys.firstOrNull(),
        enabled = focusesFirstRowOnEntry(restoreFocusSetId, uiState.selectedSetId),
        focusState = rowFocusState,
    )
    RestoreRowFocusOnReturn(
        restoreItemKey = restoreFocusSetId,
        focusState = rowFocusState,
        onRestored = onFocusRestored,
    )
    // 再生ボタン表示のグリッドでは、末尾の「セットを追加」タイルも矢印キーの移動先にする。
    val gridItemKeys = remember(itemKeys) { itemKeys + ADD_SET_TILE_KEY }
    val coroutineScope = rememberCoroutineScope()
    val enteredSetIds = remember(simulator) { mutableSetOf<String>() }
    val addSet =
        remember(simulator, itemKeys, onAddSet) {
            {
                haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                additionBaseline = itemKeys.toSet()
                onAddSet()
            }
        }
    // 退場アニメーション中も一覧が空にならないよう、最後に空でなかったセットを保持する。シミュレーターが変わったら捨てる
    var lastSets by remember(simulator) { mutableStateOf(uiState.sets) }
    lastSets = uiState.sets.ifEmpty { lastSets }
    val listContent = listContentOf(uiState)
    KoDriverListEntrance(modifier = modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize()) {
            // 上部の案内と操作部は、一覧・グリッド・空状態の先頭に置いて一緒にスクロールする
            val header: @Composable (Modifier) -> Unit = { headerModifier ->
                ManualReadoutListHeader(
                    simulator = simulator,
                    setCount = uiState.sets.size,
                    playButtonLayoutEnabled = uiState.playButtonLayoutEnabled,
                    onTogglePlayButtonLayout = onTogglePlayButtonLayout,
                    startSoundEnabled = uiState.startSoundEnabled,
                    onToggleStartSound = onToggleStartSound,
                    modifier = headerModifier,
                )
            }
            Column(modifier = Modifier.fillMaxSize().padding(bottom = KoDriverSpacing.large)) {
                Crossfade(
                    targetState = listContent,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    label = "manualReadoutPlayLayout",
                ) { content ->
                    if (content == ManualReadoutListContent.PlayButtonGrid) {
                        val tileHeightsPx = remember { mutableStateMapOf<String, Int>() }
                        val density = LocalDensity.current
                        LazyVerticalGrid(
                            state = gridState,
                            columns = GridCells.Fixed(PLAY_BUTTON_GRID_COLUMNS),
                            modifier =
                                Modifier
                                    .fillMaxSize()
                                    .onKeyEvent { event ->
                                        handleListGridArrowKey(
                                            event = event,
                                            focusState = rowFocusState,
                                            itemKeys = gridItemKeys,
                                            columns = PLAY_BUTTON_GRID_COLUMNS,
                                            firstItemLazyIndex = HEADER_ITEM_COUNT,
                                            gridState = gridState,
                                            coroutineScope = coroutineScope,
                                        )
                                    },
                            contentPadding =
                                PaddingValues(
                                    start = KoDriverSpacing.small,
                                    top = KoDriverSpacing.large,
                                    end = KoDriverSpacing.small,
                                    bottom = 56.dp + KoDriverSpacing.large + bottomEndOverlayInset,
                                ),
                            horizontalArrangement = Arrangement.spacedBy(KoDriverSpacing.small),
                            verticalArrangement = Arrangement.spacedBy(KoDriverSpacing.small),
                        ) {
                            item(key = HEADER_KEY, span = { GridItemSpan(maxLineSpan) }) { header(Modifier) }
                            itemsIndexed(uiState.sets, key = { _, set -> set.id }) { index, set ->
                                val setNumber = uiState.sets.displayNumberAt(index)
                                ManualReadoutSetEntry(
                                    animate = additionBaseline?.let { set.id !in it } == true,
                                    setId = set.id,
                                    enteredSetIds = enteredSetIds,
                                    modifier =
                                        Modifier
                                            .onSizeChanged { tileHeightsPx[set.id] = it.height }
                                            .onFocusChanged { rowFocusState.onRowFocusChanged(set.id, it.hasFocus) }
                                            .animateItem(
                                                fadeInSpec = null,
                                                placementSpec = tween(200),
                                                fadeOutSpec = null,
                                            ),
                                ) {
                                    ManualReadoutSetPlayButton(
                                        set = set,
                                        title = set.name.ifBlank { manualReadoutSetTitle(simulator, setNumber) },
                                        setNumber = setNumber,
                                        canReadSet = uiState.canReadSets && set.itemKeys.isNotEmpty(),
                                        showHotkeyChip = showHotkeyChip,
                                        hasHotkeyProblem = set.id in uiState.hotkeyProblemSetIds,
                                        onReadSet = { onReadSet(set.id) },
                                        onSetClick = { onSetClick(set.id) },
                                        onDeleteSet = { onDeleteSet(set.id) },
                                        focusRequester = rowFocusState.requesterFor(set.id),
                                    )
                                }
                            }
                            item(key = ADD_SET_TILE_KEY) {
                                val tallestTileHeightPx = uiState.sets.maxOfOrNull { tileHeightsPx[it.id] ?: 0 } ?: 0
                                val addTileMinHeight = maxOf(104.dp, with(density) { tallestTileHeightPx.toDp() })
                                Surface(
                                    modifier =
                                        Modifier
                                            .onFocusChanged {
                                                rowFocusState.onRowFocusChanged(ADD_SET_TILE_KEY, it.hasFocus)
                                            }.focusRequester(rowFocusState.requesterFor(ADD_SET_TILE_KEY))
                                            .animateItem(
                                                fadeInSpec = null,
                                                placementSpec = tween(200),
                                                fadeOutSpec = null,
                                            ),
                                    onClick = addSet,
                                    shape = MaterialTheme.shapes.large,
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                ) {
                                    Column(
                                        modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = addTileMinHeight)
                                                .padding(KoDriverSpacing.medium),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement =
                                            Arrangement.spacedBy(KoDriverSpacing.small, Alignment.CenterVertically),
                                    ) {
                                        KoDriverSymbol(MaterialSymbols.ADD, contentDescription = null)
                                        Text(stringResource(Res.string.manual_readout_list_add_set))
                                    }
                                }
                            }
                        }
                    } else if (content == ManualReadoutListContent.Empty) {
                        // 高さが足りないときはスクロールし、足りるときは残りの領域の中央に空状態を置く
                        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                            Column(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .verticalScroll(rememberScrollState())
                                        .heightIn(min = maxHeight)
                                        .padding(top = KoDriverSpacing.large),
                            ) {
                                header(Modifier.padding(horizontal = KoDriverSpacing.small))
                                // 本文は高さを確保し、余った高さだけを上下の余白で等分する
                                Spacer(modifier = Modifier.weight(1f))
                                Text(
                                    text = stringResource(Res.string.manual_readout_list_empty_title, simulatorName),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth().padding(KoDriverSpacing.extraLarge),
                                )
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    } else {
                        val sets = uiState.sets.ifEmpty { lastSets }
                        Box(modifier = Modifier.fillMaxSize()) {
                            LazyColumn(
                                state = listState,
                                modifier =
                                    Modifier
                                        .fillMaxSize()
                                        .onKeyEvent { event ->
                                            handleListRowArrowKey(
                                                event = event,
                                                focusState = rowFocusState,
                                                itemKeys = itemKeys,
                                                firstItemLazyIndex = HEADER_ITEM_COUNT,
                                                listState = listState,
                                                coroutineScope = coroutineScope,
                                            )
                                        },
                                contentPadding =
                                    PaddingValues(
                                        top = KoDriverSpacing.large,
                                        bottom = 56.dp + KoDriverSpacing.large + bottomEndOverlayInset,
                                    ),
                            ) {
                                item(key = HEADER_KEY) {
                                    header(Modifier.padding(horizontal = KoDriverSpacing.small))
                                }
                                itemsIndexed(sets, key = { _, set -> set.id }) { index, set ->
                                    ManualReadoutSetEntry(
                                        animate = additionBaseline?.let { set.id !in it } == true,
                                        setId = set.id,
                                        enteredSetIds = enteredSetIds,
                                        modifier =
                                            Modifier
                                                .onFocusChanged { rowFocusState.onRowFocusChanged(set.id, it.hasFocus) }
                                                .animateItem(
                                                    fadeInSpec = null,
                                                    placementSpec = tween(200),
                                                    fadeOutSpec = null,
                                                ),
                                    ) {
                                        ManualReadoutSetRow(
                                            setNumber = sets.displayNumberAt(index),
                                            simulator = simulator,
                                            set = set,
                                            isSelected = set.id == uiState.selectedSetId,
                                            showHotkeyChip = showHotkeyChip,
                                            hasHotkeyProblem = set.id in uiState.hotkeyProblemSetIds,
                                            canReadSet = uiState.canReadSets,
                                            onReadSet = { onReadSet(set.id) },
                                            onSetClick = {
                                                handleManualReadoutRowClick(
                                                    set.id,
                                                    uiState.selectedSetId,
                                                    onSetClick,
                                                    onSelectedSetClick,
                                                )
                                            },
                                            onEditSet = { onSetClick(set.id) },
                                            onDeleteSet = { onDeleteSet(set.id) },
                                            rowFocusRequester = rowFocusState.requesterFor(set.id),
                                        )
                                    }
                                }
                            }
                            KoDriverVerticalScrollbar(
                                listState = listState,
                                modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
                            )
                        }
                    }
                }
            }
            AnimatedVisibility(
                visible = !uiState.playButtonLayoutEnabled,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut(),
                modifier =
                    Modifier
                        .align(Alignment.BottomEnd)
                        // 下端は、共通シェルが右下に重ねる音声認識のチップがあればその上、なければ通常の余白だけ空ける
                        .padding(
                            start = KoDriverSpacing.large,
                            top = KoDriverSpacing.large,
                            end = KoDriverSpacing.large,
                            bottom = maxOf(bottomEndOverlayInset, KoDriverSpacing.large),
                        ),
            ) {
                ExtendedFloatingActionButton(
                    onClick = addSet,
                    icon = {
                        KoDriverSymbol(
                            icon = MaterialSymbols.ADD,
                            contentDescription = stringResource(Res.string.manual_readout_list_add_set),
                        )
                    },
                    text = { Text(stringResource(Res.string.manual_readout_list_add_set)) },
                )
            }
        }
    }
}

/** 再生ボタン表示のグリッドの列数。 */
private const val PLAY_BUTTON_GRID_COLUMNS = 2

/** 一覧エリアの表示内容。表示の切り替えはこの単位で Crossfade する。 */
private enum class ManualReadoutListContent { PlayButtonGrid, Empty, Rows }

private fun listContentOf(uiState: ManualReadoutListUiState): ManualReadoutListContent =
    when {
        uiState.playButtonLayoutEnabled -> ManualReadoutListContent.PlayButtonGrid
        uiState.sets.isEmpty() -> ManualReadoutListContent.Empty
        else -> ManualReadoutListContent.Rows
    }

/** グリッド末尾の「セットを追加」タイルの項目キー。セットのIDとは重ならない。 */
private const val ADD_SET_TILE_KEY = "add-set"

/** 一覧・グリッドの先頭に置く見出し項目のキー。セットのIDとは重ならない。 */
private const val HEADER_KEY = "header"

/** 一覧・グリッドで最初のセットより前にある項目の数。 */
private const val HEADER_ITEM_COUNT = 1

/** 正式リリース前の案内、PC 音声の案内、説明見出し行をまとめて表示する。 */
@Composable
private fun ManualReadoutListHeader(
    simulator: Simulator,
    setCount: Int,
    playButtonLayoutEnabled: Boolean,
    onTogglePlayButtonLayout: () -> Unit,
    startSoundEnabled: Boolean,
    onToggleStartSound: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        ManualReadoutPreReleaseNotice(simulator)
        if (shouldShowGt7Ps5PcAudioHint(simulator.id)) {
            Gt7Ps5PcAudioHint()
        }
        ManualReadoutHintRow(
            setCount = setCount,
            showSimHubGuideLink = ReadoutItemKeyRegistry.showsManualReadoutSimHubGuideLink(simulator.id),
            playButtonLayoutEnabled = playButtonLayoutEnabled,
            onTogglePlayButtonLayout = onTogglePlayButtonLayout,
            startSoundEnabled = startSoundEnabled,
            onToggleStartSound = onToggleStartSound,
        )
    }
}

/** 追加操作で増えたセットだけを展開し、スクロールや表示切り替えでは再生しない。 */
@Composable
private fun ManualReadoutSetEntry(
    animate: Boolean,
    setId: String,
    enteredSetIds: MutableSet<String>,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val visibleState =
        remember(setId) {
            MutableTransitionState(!(animate && enteredSetIds.add(setId))).apply { targetState = true }
        }
    AnimatedVisibility(
        visibleState = visibleState,
        modifier = modifier,
        enter = fadeIn(tween(180)) + expandVertically(tween(220), expandFrom = Alignment.Top),
    ) {
        content()
    }
}

@Composable
internal fun manualReadoutSetTitle(
    simulator: Simulator,
    setNumber: Int,
): String =
    when (simulator) {
        Simulator.LmuWindows -> stringResource(Res.string.manual_readout_list_set_title_lmu, setNumber)
        Simulator.Gt7Ps5 -> stringResource(Res.string.manual_readout_list_set_title_gt7, setNumber)
        Simulator.AceWindows -> stringResource(Res.string.manual_readout_list_set_title_ace, setNumber)
        Simulator.AcrWindows -> stringResource(Res.string.manual_readout_list_set_title_acr, setNumber)
        Simulator.IracingWindows -> stringResource(Res.string.manual_readout_list_set_title_iracing, setNumber)
    }

/** 詳細を開いている行の再タップは詳細を閉じ、それ以外の行のタップは詳細を開く。 */
private fun handleManualReadoutRowClick(
    setId: String,
    selectedSetId: String?,
    onSetClick: (String) -> Unit,
    onSelectedSetClick: () -> Unit,
) {
    if (setId == selectedSetId) onSelectedSetClick() else onSetClick(setId)
}

/** 詳細が開いておらず、戻り先の行の復元も待っていないときだけ、一覧の先頭の行へフォーカスを置く。 */
private fun focusesFirstRowOnEntry(
    restoreFocusSetId: String?,
    selectedSetId: String?,
): Boolean = restoreFocusSetId == null && selectedSetId == null

/** 正式リリース前のシミュレーターを選択しているときだけ、正式リリース前の案内を最上部に表示する。 */
@Composable
private fun ManualReadoutPreReleaseNotice(simulator: Simulator) {
    if (simulator.isPreRelease) {
        PreReleaseNotice(simulatorId = simulator.id)
    }
}
