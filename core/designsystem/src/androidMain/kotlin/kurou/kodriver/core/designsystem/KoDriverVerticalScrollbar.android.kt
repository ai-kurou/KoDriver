package kurou.kodriver.core.designsystem

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
public actual fun KoDriverVerticalScrollbar(
    listState: LazyListState,
    modifier: Modifier,
) {
    // タッチ操作が主のためスクロールバーは表示しない。
}

@Composable
public actual fun KoDriverVerticalScrollbar(
    scrollState: ScrollState,
    modifier: Modifier,
) {
    // タッチ操作が主のためスクロールバーは表示しない。
}
