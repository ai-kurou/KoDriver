package kurou.kodriver.feature.manualreadoutlist

import androidx.compose.ui.test.junit4.v2.createComposeRule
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
            title = manualReadoutSetTitle("acr_windows", 1)
        }

        assertEquals("ACR (Win)セット1", title)
    }
}
