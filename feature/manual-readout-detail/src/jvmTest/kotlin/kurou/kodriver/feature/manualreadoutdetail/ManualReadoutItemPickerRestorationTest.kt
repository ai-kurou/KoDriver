package kurou.kodriver.feature.manualreadoutdetail

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.domain.lmuwindows.model.lmuWindowsManualReadoutItemKeys
import kurou.kodriver.domain.model.Simulator
import org.junit.Test

@OptIn(ExperimentalTestApi::class)
class ManualReadoutItemPickerRestorationTest {
    @Test
    fun `再生成しても項目追加のシートを開いたままにする`() =
        runComposeUiTest {
            val tester = SaveableRestoration(this)
            tester.setContent {
                KoDriverTheme {
                    ManualReadoutSetDetailPane(
                        uiState =
                            ManualReadoutSetDetailUiState(
                                simulator = Simulator.LmuWindows,
                                setNumber = 1,
                                availableItemKeys = lmuWindowsManualReadoutItemKeys(),
                            ),
                        onAddItem = {},
                        onDelete = {},
                        showHotkey = false,
                    )
                }
            }
            onNodeWithText("＋ 項目を追加").performClick()
            onNodeWithText("読み上げる項目を選択").assertExists()

            tester.emulateSaveAndRestore()

            onNodeWithText("読み上げる項目を選択").assertExists()
        }
}
