package kurou.kodriver.feature.acrwindowsnarrator

import androidx.compose.runtime.Composable
import org.koin.compose.viewmodel.koinViewModel

/** AcrWindowsNarrator の副作用を画面表示中に実行する Composable。 */
@Composable
public fun AcrWindowsNarratorEffect() {
    koinViewModel<AcrWindowsNarratorViewModel>()
}
