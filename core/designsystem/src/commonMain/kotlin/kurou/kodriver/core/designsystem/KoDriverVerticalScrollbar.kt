package kurou.kodriver.core.designsystem

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * [LazyListState] を持つ一覧の右端に重ねる縦スクロールバー。Desktop（JVM）でのみ表示し、Android では何も描画しない。
 *
 * 一覧と同じ `Box` の中に置き、`Modifier.align(Alignment.CenterEnd).fillMaxHeight()` で右端へ寄せる。
 */
@Composable
public expect fun KoDriverVerticalScrollbar(
    listState: LazyListState,
    modifier: Modifier = Modifier,
)

/**
 * [ScrollState]（`verticalScroll`）を持つ領域の右端に重ねる縦スクロールバー。Desktop（JVM）でのみ表示し、Android では何も描画しない。
 *
 * 詳細ペインなど `Column` + `verticalScroll` の領域には、同じ `Box` に重ねる [KoDriverScrollableColumn] を使う。
 */
@Composable
public expect fun KoDriverVerticalScrollbar(
    scrollState: ScrollState,
    modifier: Modifier = Modifier,
)
