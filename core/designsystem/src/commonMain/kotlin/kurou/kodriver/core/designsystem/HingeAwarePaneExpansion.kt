package kurou.kodriver.core.designsystem

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.PaneExpansionState
import androidx.compose.material3.adaptive.layout.PaneScaffoldDirective

/**
 * 避けるべき縦ヒンジがある場合は null を返す。
 *
 * [PaneExpansionState] による一覧幅の固定（[KoDriverListPaneWidth]）はヒンジの回避より優先されるため、
 * ヒンジがあるときは渡さず、`ListDetailPaneScaffold` にヒンジの左右へペインを配置させる。
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
public fun PaneExpansionState.takeUnlessHinged(directive: PaneScaffoldDirective): PaneExpansionState? =
    takeIf { directive.excludedBounds.isEmpty() }
