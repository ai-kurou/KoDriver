package kurou.kodriver.feature.manualreadoutlist

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import kurou.kodriver.core.designsystem.KoDriverTheme
import org.junit.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class ManualReadoutSetMenuRestorationTest {
    @Test
    fun `再生成しても削除の確認ダイアログを開いたままにする`() =
        runComposeUiTest {
            var deleted = 0
            val tester = SaveableRestoration(this)
            // メニューの開閉は保存対象外のため、削除を選んで閉じた後の状態を外で持つ。
            var expanded by mutableStateOf(true)
            tester.setContent {
                KoDriverTheme {
                    ManualReadoutSetMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        onEdit = {},
                        onDelete = { deleted++ },
                    )
                }
            }
            onNodeWithText("削除").performClick()
            runOnIdle { expanded = false }

            tester.emulateSaveAndRestore()

            assertEquals(0, deleted)
            onAllNodesWithText("削除").onLast().performClick()
            assertEquals(1, deleted)
        }
}
