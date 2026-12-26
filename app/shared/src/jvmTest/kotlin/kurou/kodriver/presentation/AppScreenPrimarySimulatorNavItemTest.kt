package kurou.kodriver.presentation

import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import kurou.kodriver.feature.main.MainSpacing
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

class AppScreenPrimarySimulatorNavItemTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `NavigationBarのLMU (Win)はスペースで2行に折り返す`() {
        rule.setContent {
            AppScreenContent(
                layoutType = NavigationSuiteType.NavigationBar,
                selectedSimulatorId = "lmu_windows",
            )
        }

        assertEquals(2, lineCountOf("LMU (Win)"))
    }

    @Test
    fun `NavigationBarの単語1つのシミュレーター名は1行のまま`() {
        rule.setContent {
            AppScreenContent(
                layoutType = NavigationSuiteType.NavigationBar,
                selectedSimulatorId = "gt7_ps5",
            )
        }

        assertEquals(1, lineCountOf("GT7"))
    }

    @Test
    fun `NavigationRailのLMU (Win)とACE (Win)は「(Win)」の前で改行して2行になる`() {
        var selectedSimulatorId by mutableStateOf("lmu_windows")
        rule.setContent {
            AppScreenContent(
                layoutType = NavigationSuiteType.NavigationRail,
                selectedSimulatorId = selectedSimulatorId,
            )
        }

        listOf("lmu_windows" to "LMU\n(Win)", "ace_windows" to "ACE\n(Win)").forEach { (simulatorId, label) ->
            rule.runOnIdle { selectedSimulatorId = simulatorId }
            assertEquals(2, lineCountOf(label), "simulatorId=$simulatorId")
        }
    }

    @Test
    fun `NavigationRailの単語1つのシミュレーター名は1行のまま`() {
        rule.setContent {
            AppScreenContent(
                layoutType = NavigationSuiteType.NavigationRail,
                selectedSimulatorId = "gt7_ps5",
            )
        }

        assertEquals(1, lineCountOf("GT7"))
    }

    @Test
    fun `NavigationRailのシミュレーター項目のタップ範囲はラベルの直下で終わる`() {
        rule.setContent {
            AppScreenContent(
                layoutType = NavigationSuiteType.NavigationRail,
                selectedSimulatorId = "lmu_windows",
            )
        }

        val itemBottom = rule.onNodeWithTag("primarySimulatorNavItem").getUnclippedBoundsInRoot().bottom
        val labelBottom = rule.onNodeWithText("LMU\n(Win)", useUnmergedTree = true).getUnclippedBoundsInRoot().bottom
        assertEquals(MainSpacing.extraSmall.value, (itemBottom - labelBottom).value, 0.5f)
    }

    private fun lineCountOf(label: String): Int {
        val results = mutableListOf<TextLayoutResult>()
        rule.onNode(hasText(label)).performSemanticsAction(SemanticsActions.GetTextLayoutResult) { action ->
            action(results)
        }
        return results.single().lineCount
    }
}
