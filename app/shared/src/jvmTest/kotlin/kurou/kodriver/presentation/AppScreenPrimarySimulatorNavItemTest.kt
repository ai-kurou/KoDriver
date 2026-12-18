package kurou.kodriver.presentation

import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Rule
import org.junit.Test

class AppScreenPrimarySimulatorNavItemTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `NavigationBarとNavigationRailのシミュレーター項目は括弧書きを除いたゲーム名のタグで表示される`() {
        var layoutType by mutableStateOf(NavigationSuiteType.NavigationBar)
        var selectedSimulatorId by mutableStateOf("lmu_windows")
        rule.setContent {
            AppScreenContent(
                layoutType = layoutType,
                selectedSimulatorId = selectedSimulatorId,
            )
        }

        listOf(NavigationSuiteType.NavigationBar, NavigationSuiteType.NavigationRail).forEach { type ->
            rule.runOnIdle { layoutType = type }
            listOf("lmu_windows" to "LMU", "gt7_ps5" to "GT7", "ace_windows" to "ACE", "acr_windows" to "ACR")
                .forEach { (simulatorId, name) ->
                    rule.runOnIdle { selectedSimulatorId = simulatorId }
                    rule.onNode(hasText(name)).assertExists("type=$type simulatorId=$simulatorId")
                }
        }
    }
}
