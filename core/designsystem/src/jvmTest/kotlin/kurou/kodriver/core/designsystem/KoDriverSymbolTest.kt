package kurou.kodriver.core.designsystem

import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import dev.vicart.compose.material.symbols.MaterialSymbols
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class KoDriverSymbolTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `説明がなければ装飾として親のセマンティクスにグリフ文字を混ぜない`() {
        rule.setContent {
            Box(Modifier.testTag("parent").semantics(mergeDescendants = true) {}) {
                KoDriverSymbol(icon = MaterialSymbols.PLAY_ARROW, contentDescription = null)
                KoDriverSymbol(
                    icon = MaterialSymbols.PLAY_ARROW,
                    contentDescription = null,
                    style = KoDriverSymbolStyle.Outlined,
                )
            }
        }

        val config = rule.onNodeWithTag("parent").fetchSemanticsNode().config
        assertFalse(config.contains(SemanticsProperties.Text))
        assertFalse(config.contains(SemanticsProperties.ContentDescription))
    }

    @Test
    fun `説明があれば画像として説明だけを公開しグリフ文字は公開しない`() {
        rule.setContent {
            Box(Modifier.testTag("parent").semantics(mergeDescendants = true) {}) {
                KoDriverSymbol(icon = MaterialSymbols.CHECK, contentDescription = "選択済み")
            }
            Box(Modifier.testTag("outlined").semantics(mergeDescendants = true) {}) {
                KoDriverSymbol(
                    icon = MaterialSymbols.CHECK,
                    contentDescription = "選択済み",
                    style = KoDriverSymbolStyle.Outlined,
                )
            }
        }

        listOf("parent", "outlined").forEach { tag ->
            val config = rule.onNodeWithTag(tag).fetchSemanticsNode().config
            assertEquals(listOf("選択済み"), config[SemanticsProperties.ContentDescription])
            assertFalse(config.contains(SemanticsProperties.Text))
        }
        val imageNode =
            rule
                .onAllNodesWithContentDescription(
                    "選択済み",
                    useUnmergedTree = true,
                )[0]
                .fetchSemanticsNode()
                .config
        assertEquals(Role.Image, imageNode[SemanticsProperties.Role])
    }
}
