package kurou.kodriver.core.designsystem

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.ScrollbarStyle
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.defaultScrollbarStyle
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
public actual fun KoDriverVerticalScrollbar(
    listState: LazyListState,
    modifier: Modifier,
) {
    VerticalScrollbar(
        adapter = rememberScrollbarAdapter(listState),
        modifier = modifier,
        style = koDriverScrollbarStyle(),
    )
}

@Composable
public actual fun KoDriverVerticalScrollbar(
    scrollState: ScrollState,
    modifier: Modifier,
) {
    VerticalScrollbar(
        adapter = rememberScrollbarAdapter(scrollState),
        modifier = modifier,
        style = koDriverScrollbarStyle(),
    )
}

@Composable
private fun koDriverScrollbarStyle(): ScrollbarStyle {
    val thumbColor = MaterialTheme.colorScheme.onSurfaceVariant
    return defaultScrollbarStyle().copy(
        shape = MaterialTheme.shapes.extraSmall,
        unhoverColor = thumbColor.copy(alpha = UNHOVER_ALPHA),
        hoverColor = thumbColor.copy(alpha = HOVER_ALPHA),
    )
}

private const val UNHOVER_ALPHA = 0.3f
private const val HOVER_ALPHA = 0.6f
