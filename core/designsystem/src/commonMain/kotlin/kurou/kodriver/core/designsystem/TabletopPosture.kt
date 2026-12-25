package kurou.kodriver.core.designsystem

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.Posture
import androidx.compose.material3.adaptive.layout.PaneScaffoldDirective
import androidx.compose.material3.adaptive.separatingHorizontalHingeBounds
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateMeasurement
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import kotlin.math.roundToInt

/**
 * テーブルトップ姿勢（水平ヒンジで半開き）の場合、ヒンジより下側は操作しづらいため、
 * コンテンツの下端がヒンジ上端を超えないように高さを制限する。テーブルトップ姿勢でない場合、
 * または分離する水平ヒンジの情報が無い場合は何もしない。
 *
 * ヒンジの座標はウィンドウ座標なので、ステータスバーの inset や警告バナーで下にずれた配置でも
 * はみ出さないように、コンテンツのウィンドウ上の開始位置を差し引いた値を最大の高さにする。
 * 開始位置がヒンジより下の場合は、内容が消えないように制限しない。
 *
 * `heightIn(max = ...)` は incoming constraints の minHeight を下回る max を
 * 指定できない（呼び出し元やさらに祖先の `fillMaxSize()` 等で minHeight が
 * 既に画面いっぱいに固定されていると、指定した max が無視される）ため使用しない。
 * ここでは子の測定に渡す constraints を直接上書きし、minHeight も最大の高さ以下に
 * coerce したうえで maxHeight を強制する。これにより、子が `fillMaxSize()` で自身を
 * 最大まで広げようとする場合は下端がヒンジ上端ちょうどになり、子がそれより小さい
 * コンテンツであれば元の意図通りのサイズになる。
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
public fun Modifier.constrainToTabletopTopPane(posture: Posture): Modifier {
    val hingeTopPx = posture.tabletopTopPaneHeightPx() ?: return this
    return this.then(TabletopTopPaneElement(hingeTopPx))
}

private data class TabletopTopPaneElement(
    private val hingeTopPx: Float,
) : ModifierNodeElement<TabletopTopPaneNode>() {
    override fun create(): TabletopTopPaneNode = TabletopTopPaneNode(hingeTopPx)

    override fun update(node: TabletopTopPaneNode) {
        node.hingeTopPx = hingeTopPx
    }
}

private class TabletopTopPaneNode(
    var hingeTopPx: Float,
) : Modifier.Node(),
    LayoutModifierNode,
    GlobalPositionAwareModifierNode {
    private var startPx = 0f

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints,
    ): MeasureResult {
        val availablePx = (hingeTopPx - startPx).roundToInt()
        val maxHeightPx =
            if (availablePx > 0) availablePx.coerceAtMost(constraints.maxHeight) else constraints.maxHeight
        val childConstraints =
            constraints.copy(
                minHeight = constraints.minHeight.coerceAtMost(maxHeightPx),
                maxHeight = maxHeightPx,
            )
        val placeable = measurable.measure(childConstraints)
        // 受け取った制約より小さいサイズを返すと上下中央に配置され、開始位置が下にずれるため、制約の範囲に収める
        return layout(constraints.constrainWidth(placeable.width), constraints.constrainHeight(placeable.height)) {
            placeable.place(0, 0)
        }
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        val y = coordinates.positionInWindow().y
        if (y != startPx) {
            startPx = y
            invalidateMeasurement()
        }
    }
}

/**
 * テーブルトップ姿勢における、ヒンジより上側（操作可能な上半分）の高さを px で返す。
 * テーブルトップ姿勢でない場合、または分離する水平ヒンジの情報が無い場合は null を返す。
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
internal fun Posture.tabletopTopPaneHeightPx(): Float? {
    if (!isTabletop) return null
    return separatingHorizontalHingeBounds.firstOrNull()?.top
}

/**
 * テーブルトップ姿勢では list/detail を1ペインにする。上半分の高さしか使えないため、選択は解除せず
 * 現在の表示先（詳細を開いていれば詳細）だけを表示する。
 *
 * 分離する縦ヒンジは、完全に平らでなくても Material3 Adaptive がヒンジの左右にペインを配置するため、
 * ここでは変更しない。
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
public fun PaneScaffoldDirective.singlePaneIfTabletop(posture: Posture): PaneScaffoldDirective =
    if (posture.isTabletop) copy(maxHorizontalPartitions = 1) else this
