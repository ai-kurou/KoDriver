package kurou.kodriver.feature.manualreadoutdetail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.SaveableStateRegistry
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi

/**
 * 画面の再生成を模して、保存した状態だけを引き継いで表示し直す。
 *
 * `StateRestorationTester` はデスクトップ向けの保存処理が未実装のため、代わりに使う。
 */
@OptIn(ExperimentalTestApi::class)
internal class SaveableRestoration(
    private val test: ComposeUiTest,
) {
    private var registry by mutableStateOf(SaveableStateRegistry(restoredValues = null) { true })
    private var shown by mutableStateOf(true)

    fun setContent(content: @Composable () -> Unit) {
        test.setContent {
            if (shown) {
                CompositionLocalProvider(LocalSaveableStateRegistry provides registry, content = content)
            }
        }
    }

    fun emulateSaveAndRestore() {
        // 実機の保存と同じく値の写しを取り、破棄中の書き換えが復元後へ漏れないようにする。
        val saved =
            test.runOnIdle {
                registry.performSave().mapValues { (_, values) ->
                    values.map { if (it is MutableState<*>) mutableStateOf(it.value) else it }
                }
            }
        test.runOnIdle { shown = false }
        test.runOnIdle {
            registry = SaveableStateRegistry(restoredValues = saved) { true }
            shown = true
        }
        test.waitForIdle()
    }
}
