package kurou.kodriver.core.designsystem

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.PaneExpansionAnchor
import androidx.compose.material3.adaptive.layout.PaneExpansionState
import androidx.compose.material3.adaptive.layout.rememberPaneExpansionState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.min

/**
 * list/detail 構成の画面で一覧ペインの初期幅として使う 400.dp。
 */
internal val KoDriverListPaneWidth: Dp = 400.dp

private val DetailPaneMinWidth: Dp = 360.dp

/**
 * [availableWidth] の list/detail 構成で使う一覧ペインの幅。
 *
 * 基本は [KoDriverListPaneWidth] だが、折りたたみ端末のように幅が狭いと詳細ペインがほとんど残らないため、
 * 詳細ペインに 360.dp を確保できるまで一覧ペインを縮める。それも確保できない幅では半分ずつにする。
 */
internal fun koDriverListPaneWidth(availableWidth: Dp): Dp =
    min(KoDriverListPaneWidth, max(availableWidth - DetailPaneMinWidth, availableWidth / 2))

/**
 * 一覧ペインの幅を [koDriverListPaneWidth] に固定した [PaneExpansionState] を返す。
 *
 * [PaneExpansionState] はアンカーを差し替えても区切り位置を更新しないため、表示中に一覧幅が変わる場合は作り直す。
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
public fun rememberKoDriverPaneExpansionState(availableWidth: Dp): PaneExpansionState {
    val listPaneWidth = koDriverListPaneWidth(availableWidth)
    return key(listPaneWidth) {
        rememberPaneExpansionState(
            anchors = listOf(PaneExpansionAnchor.Offset.fromStart(listPaneWidth)),
            initialAnchoredIndex = 0,
        )
    }
}
