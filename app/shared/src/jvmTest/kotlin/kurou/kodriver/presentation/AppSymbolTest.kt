package kurou.kodriver.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import dev.vicart.compose.material.symbols.MaterialSymbols
import org.junit.Rule
import org.junit.Test

class AppSymbolTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `説明があれば画像として公開し、nullなら装飾として何も公開しない`() {
        rule.setContent {
            Column {
                AppSymbol(
                    icon = MaterialSymbols.INFO,
                    contentDescription = "情報",
                    modifier = Modifier.testTag("described"),
                )
                AppSymbol(
                    icon = MaterialSymbols.INFO,
                    contentDescription = null,
                    modifier = Modifier.testTag("decorative"),
                )
            }
        }

        rule
            .onNodeWithTag("described")
            .assertContentDescriptionEquals("情報")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Image))
        rule
            .onNodeWithTag("decorative")
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.ContentDescription))
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Role))
    }
}
