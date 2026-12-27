package kurou.kodriver.core.designsystem

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import dev.vicart.compose.material.symbols.MaterialSymbols
import org.junit.Rule
import org.junit.Test

class DetailPaneStatusCardTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `見出しと説明を表示する`() {
        rule.setContent {
            KoDriverTheme {
                DetailPaneStatusCard(icon = MaterialSymbols.VOLUME_OFF, title = "見出し", description = "説明")
            }
        }

        rule.onNodeWithText("見出し").assertExists()
        rule.onNodeWithText("説明").assertExists()
    }
}
