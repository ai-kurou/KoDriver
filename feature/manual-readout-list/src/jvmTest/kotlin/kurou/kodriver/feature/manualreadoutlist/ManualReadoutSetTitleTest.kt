package kurou.kodriver.feature.manualreadoutlist

import androidx.compose.ui.test.junit4.v2.createComposeRule
import kurou.kodriver.domain.model.Simulator
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

class ManualReadoutSetTitleTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `ACRの未命名セットはACRの見出しを返す`() {
        var title = ""
        composeRule.setContent {
            title = manualReadoutSetTitle(Simulator.AcrWindows, 1)
        }

        assertEquals("ACR (Win)セット1", title)
    }

    @Test
    fun `iRacingの未命名セットはiRacingの見出しを返す`() {
        var title = ""
        composeRule.setContent {
            title = manualReadoutSetTitle(Simulator.IracingWindows, 1)
        }

        assertEquals("iRacing (Win)セット1", title)
    }
}
