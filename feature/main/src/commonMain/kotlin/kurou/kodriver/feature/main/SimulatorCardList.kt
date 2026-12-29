package kurou.kodriver.feature.main

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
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
        LazyColumn(
            // 低いウィンドウでも、開いた直後に選択中のカードが見えるようにする
            state = rememberLazyListState(Simulator.entries.indexOfFirst { it.id == previewId }),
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
 * どのカードも折り目にかからないようにする。
 */
@Composable
internal fun SimulatorCardRow(
    previewId: String,
    spacing: Dp,
    windowPosture: Posture,
    onPreview: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    // 折り目の座標はウィンドウ座標なので、一覧の開始位置を引いて使う
    var startPx by remember { mutableFloatStateOf(0f) }
    BoxWithConstraints(modifier = modifier.onGloballyPositioned { startPx = it.positionInWindow().x }) {
        val ids = Simulator.entries.map { it.id }
        val hinge = windowPosture.hingeList.firstOrNull { it.isVertical }?.bounds
        val (hingeLeft, hingeRight) =
            with(LocalDensity.current) {
                if (hinge == null) 0.dp to 0.dp else (hinge.left - startPx).toDp() to (hinge.right - startPx).toDp()
            }
        val splits = hingeLeft > spacing && hingeRight < maxWidth - spacing
        val widths =
            if (splits) {
                simulatorCardWidths(ids.take(SIMULATOR_CARDS_LEFT_OF_HINGE), previewId, hingeLeft - spacing) +
                    simulatorCardWidths(
                        ids.drop(SIMULATOR_CARDS_LEFT_OF_HINGE),
                        previewId,
                        maxWidth - hingeRight - spacing,
                    )
            } else {
                simulatorCardWidths(ids, previewId, maxWidth - spacing * 2)
            }
        LazyRow(
            contentPadding = PaddingValues(spacing),
            modifier = Modifier.fillMaxSize().testTag("simulatorSelectionGrid"),
        ) {
            itemsIndexed(ids, key = { _, id -> id }) { index, id ->
                val width by animateDpAsState(
                    targetValue = widths[index],
                    animationSpec = tween(SIMULATOR_CARD_RESIZE_MS),
                )
                val startGap =
                    when {
                        index == 0 -> 0.dp
                        splits && index == SIMULATOR_CARDS_LEFT_OF_HINGE -> hingeRight - hingeLeft
                        else -> KoDriverSpacing.small
                    }
                SimulatorCard(
                    simulatorId = id,
                    selected = id == previewId,
                    onClick = { onPreview(id) },
                    modifier = Modifier.padding(start = startGap).width(width).fillParentMaxHeight(),
                )
            }
        }
    }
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
