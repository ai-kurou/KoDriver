package kurou.kodriver.feature.manualreadoutlist

import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.domain.model.ManualReadoutHotkeyModifiers
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.Simulator
import org.junit.Rule
import org.junit.Test

class ManualReadoutHotkeyChipProblemTest {
    @get:Rule
    val rule = createComposeRule()

    private val set =
        ManualReadoutSet(
            id = "assigned",
            hotkeyModifiers = ManualReadoutHotkeyModifiers.CTRL_SHIFT,
            hotkeyVirtualKeyCode = 0x41,
        )

    @Test
    fun `登録に問題があるときだけチップに競合を表示する`() {
        rule.setContent {
            KoDriverTheme {
                ManualReadoutHotkeyChip(set, hasProblem = false)
            }
        }
        rule.onNodeWithText("Ctrl+Shift+A", useUnmergedTree = true).assertIsDisplayed()
        rule.onNodeWithText("⚠ Ctrl+Shift+A 競合", useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun `標準表示の行は登録に問題があるセットのチップに競合を表示する`() {
        rule.setContent {
            KoDriverTheme {
                ManualReadoutSetRow(
                    setNumber = 1,
                    simulator = Simulator.LmuWindows,
                    set = set,
                    isSelected = false,
                    showHotkeyChip = true,
                    hasHotkeyProblem = true,
                    canReadSet = true,
                    onReadSet = {},
                    onSetClick = {},
                    onEditSet = {},
                    onDeleteSet = {},
                    rowFocusRequester = FocusRequester(),
                )
            }
        }
        rule.onNodeWithText("⚠ Ctrl+Shift+A 競合", useUnmergedTree = true).assertIsDisplayed()
        rule.onNodeWithText("Ctrl+Shift+A", useUnmergedTree = true).assertDoesNotExist()
    }
}
