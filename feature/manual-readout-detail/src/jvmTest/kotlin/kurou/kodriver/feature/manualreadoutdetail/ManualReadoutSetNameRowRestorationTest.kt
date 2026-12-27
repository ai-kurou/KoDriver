package kurou.kodriver.feature.manualreadoutdetail

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.v2.runComposeUiTest
import kurou.kodriver.core.designsystem.KoDriverTheme
import org.junit.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class ManualReadoutSetNameRowRestorationTest {
    @Test
    fun `再生成しても入力中のセット名を保ち、編集を続けられる`() =
        runComposeUiTest {
            val saved = mutableListOf<String>()
            val tester = SaveableRestoration(this)
            tester.setContent {
                KoDriverTheme {
                    ManualReadoutSetNameRow(name = "元の名前", number = 1, onNameChanged = { saved.add(it) })
                }
            }
            onNodeWithContentDescription("セット名を編集").performClick()
            onNodeWithTag("manual_readout_set_name_input").performTextReplacement("入力中")

            tester.emulateSaveAndRestore()

            onNodeWithTag("manual_readout_set_name_input").assertTextContains("入力中")
            // 破棄でフォーカスが外れた分の保存を除き、復元後の確定だけを確かめる。
            runOnIdle { saved.clear() }
            onNodeWithContentDescription("確定").performClick()
            assertEquals(listOf("入力中"), saved)
        }
}
