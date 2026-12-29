package kurou.kodriver.feature.main

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.adaptive.Posture
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.domain.model.Simulator

private val SimulatorCardCollapsedHeight = 64.dp
private val SimulatorCardExpandedMinHeight = 168.dp
private val SimulatorCardExpandedMaxHeight = 240.dp

/** 横に並べるときに、選んだカードの幅を他のカードの何倍にするか。 */
private const val SIMULATOR_CARD_EXPANDED_WEIGHT = 5

/** 縦の折り目があるときに、折り目の左側へ置くカードの枚数。 */
private const val SIMULATOR_CARDS_LEFT_OF_HINGE = 2

private const val SIMULATOR_CARD_RESIZE_MS = 320

/** カードを縦に並べる。高さが足りないときはスクロールする。 */
@Composable
internal fun SimulatorCardColumn(
    previewId: String,
    spacing: Dp,
    onPreview: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier) {
        val collapsedTotal =
            (SimulatorCardCollapsedHeight + KoDriverSpacing.small) * (Simulator.entries.size - 1)
        val expandedHeight =
            (maxHeight - collapsedTotal - spacing * 2)
                .coerceIn(SimulatorCardExpandedMinHeight, SimulatorCardExpandedMaxHeight)
        val selectedIndex = Simulator.entries.indexOfFirst { it.id == previewId }
        // 低いウィンドウでも、開いた直後に選択中のカードが見えるようにする
        val listState = rememberLazyListState(selectedIndex)
        // 低いウィンドウでは広がったカードが画面外へはみ出すことがあるので、広がりきってから見える位置へ送る
        LaunchedEffect(selectedIndex) {
            delay(SIMULATOR_CARD_RESIZE_MS.toLong())
            val layout = listState.layoutInfo
            val item = layout.visibleItemsInfo.firstOrNull { it.index == selectedIndex }
            val fullyVisible =
                item != null && item.offset >= 0 && item.offset + item.size <= layout.viewportEndOffset
            if (!fullyVisible) listState.animateScrollToItem(selectedIndex)
        }
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(spacing),
            verticalArrangement = Arrangement.spacedBy(KoDriverSpacing.small),
            modifier = Modifier.fillMaxSize().testTag("simulatorSelectionGrid"),
        ) {
            items(Simulator.entries, key = { it.id }) { simulator ->
                val selected = simulator.id == previewId
                val height by animateDpAsState(
                    targetValue = if (selected) expandedHeight else SimulatorCardCollapsedHeight,
                    animationSpec = tween(SIMULATOR_CARD_RESIZE_MS),
                )
                SimulatorCard(
                    simulatorId = simulator.id,
                    selected = selected,
                    onClick = { onPreview(simulator.id) },
                    modifier = Modifier.fillMaxWidth().height(height),
                )
            }
        }
    }
}

/**
 * カードを横に並べる。縦の折り目があるときは、折り目の左右でそれぞれ幅を割り当て、
 * どのカードも折り目にかからないようにする。決定ボタン（[confirm]）は折り目の右側に置く。
 */
@Composable
internal fun SimulatorCardRow(
    previewId: String,
    spacing: Dp,
    windowPosture: Posture,
    onPreview: (String) -> Unit,
    confirm: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    // 折り目の座標はウィンドウ座標なので、一覧の開始位置を引いて使う
    var startPx by remember { mutableFloatStateOf(0f) }
    BoxWithConstraints(modifier = modifier.onGloballyPositioned { startPx = it.positionInWindow().x }) {
        val hinge = windowPosture.verticalHingeRange(startPx, inner = spacing..maxWidth - spacing)
        val widths =
            simulatorRowWidths(
                ids = Simulator.entries.map { it.id },
                selectedId = previewId,
                leftWidth = hinge?.let { it.start - spacing },
                rightWidth = maxWidth - spacing - (hinge?.endInclusive ?: spacing),
            )
        Column(modifier = Modifier.fillMaxSize()) {
            SimulatorCardRowItems(
                widths = widths,
                previewId = previewId,
                spacing = spacing,
                hingeGap = hinge?.let { it.endInclusive - it.start },
                onPreview = onPreview,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            )
            Box(modifier = Modifier.padding(start = hinge?.endInclusive ?: 0.dp)) { confirm() }
        }
    }
}

/**
 * 縦の折り目の左右の端を、ウィンドウの左から [startPx] の位置にある一覧の座標で返す。
 * 折り目がないときや [inner] の内側にないときは `null` を返す。
 */
@Composable
private fun Posture.verticalHingeRange(
    startPx: Float,
    inner: ClosedRange<Dp>,
): ClosedRange<Dp>? {
    val bounds = hingeList.firstOrNull { it.isVertical }?.bounds ?: return null
    val range = with(LocalDensity.current) { (bounds.left - startPx).toDp()..(bounds.right - startPx).toDp() }
    return range.takeIf { it.start > inner.start && it.endInclusive < inner.endInclusive }
}

/** [widths] の幅でカードを横に並べる。[hingeGap] があるときは、折り目の位置のカード間をその幅だけ空ける。 */
@Composable
private fun SimulatorCardRowItems(
    widths: List<Dp>,
    previewId: String,
    spacing: Dp,
    hingeGap: Dp?,
    onPreview: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        contentPadding = PaddingValues(spacing),
        modifier = modifier.testTag("simulatorSelectionGrid"),
    ) {
        itemsIndexed(Simulator.entries, key = { _, simulator -> simulator.id }) { index, simulator ->
            val width by animateDpAsState(
                targetValue = widths[index],
                animationSpec = tween(SIMULATOR_CARD_RESIZE_MS),
            )
            val startGap =
                when {
                    index == 0 -> 0.dp
                    hingeGap != null && index == SIMULATOR_CARDS_LEFT_OF_HINGE -> hingeGap
                    else -> KoDriverSpacing.small
                }
            SimulatorCard(
                simulatorId = simulator.id,
                selected = simulator.id == previewId,
                onClick = { onPreview(simulator.id) },
                modifier = Modifier.padding(start = startGap).width(width).fillParentMaxHeight(),
            )
        }
    }
}

/**
 * 横に並べるカードの幅を返す。縦の折り目で分けるときは、左側の幅 [leftWidth] と右側の幅 [rightWidth] を
 * それぞれ使い切る。分けないとき（[leftWidth] が `null`）は、全体を [rightWidth] に並べる。
 */
private fun simulatorRowWidths(
    ids: List<String>,
    selectedId: String,
    leftWidth: Dp?,
    rightWidth: Dp,
): List<Dp> {
    if (leftWidth == null) return simulatorCardWidths(ids, selectedId, rightWidth)
    return simulatorCardWidths(ids.take(SIMULATOR_CARDS_LEFT_OF_HINGE), selectedId, leftWidth) +
        simulatorCardWidths(ids.drop(SIMULATOR_CARDS_LEFT_OF_HINGE), selectedId, rightWidth)
}

/** [ids] のカードと間隔で [available] を使い切る幅を返す。選択中のカードは他より広くする。 */
internal fun simulatorCardWidths(
    ids: List<String>,
    selectedId: String,
    available: Dp,
): List<Dp> {
    val weights = ids.map { if (it == selectedId) SIMULATOR_CARD_EXPANDED_WEIGHT else 1 }
    val unit = (available - KoDriverSpacing.small * (ids.size - 1)) / weights.sum()
    return weights.map { unit * it }
}
