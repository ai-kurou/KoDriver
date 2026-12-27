package kurou.kodriver.feature.manualreadoutdetail

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.domain.model.Simulator
import org.junit.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class ManualReadoutSetDetailPaneRestorationTest {
    @Test
    fun `再生成しても削除の確認ダイアログを開いたままにする`() =
        runComposeUiTest {
            var deleted = 0
            val tester = SaveableRestoration(this)
            tester.setContent {
                KoDriverTheme {
                    ManualReadoutSetDetailPane(
                        uiState = ManualReadoutSetDetailUiState(simulator = Simulator.LmuWindows, setNumber = 1),
                        onAddItem = {},
                        onDelete = { deleted++ },
                        showHotkey = false,
                    )
                }
            }
            onNodeWithContentDescription("セットを削除").performClick()

            tester.emulateSaveAndRestore()

            assertEquals(0, deleted)
            onNodeWithText("削除").performClick()
            assertEquals(1, deleted)
        }
}
