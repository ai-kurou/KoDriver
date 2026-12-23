package kurou.kodriver.feature.iracingwindowsnarrator

import androidx.compose.runtime.Composable
import org.koin.compose.viewmodel.koinViewModel

/**
 * IracingWindowsNarrator の副作用を画面表示中に実行する Composable。
 */
@Composable
public fun IracingWindowsNarratorEffect() {
    koinViewModel<IracingWindowsNarratorViewModel>()
}
