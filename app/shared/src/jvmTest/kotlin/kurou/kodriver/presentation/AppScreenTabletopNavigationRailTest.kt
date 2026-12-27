package kurou.kodriver.presentation

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.Posture
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
class AppScreenTabletopNavigationRailTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `テーブルトップ姿勢ではNavigationRailの項目を上半分に寄せる`() {
        var posture by mutableStateOf(Posture())
        rule.setContent {
            AppScreenContent(layoutType = NavigationSuiteType.NavigationRail, windowPosture = posture)
        }

        assertTrue(lastItemBottom() > rootHeight() / 2)

        posture = Posture(isTabletop = true)

        assertTrue(lastItemBottom() < rootHeight() / 2)
    }

    private fun lastItemBottom() =
        rule
            .onNodeWithText("その他")
            .fetchSemanticsNode()
            .boundsInRoot.bottom

    private fun rootHeight() =
        rule
            .onRoot()
            .fetchSemanticsNode()
            .boundsInRoot.height
}
