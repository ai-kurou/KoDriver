package kurou.kodriver.feature.manualreadoutlist

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.domain.model.ManualReadoutItemCategory
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ManualReadoutCategoryChipsLayoutTest {
    @get:Rule
    val rule = createComposeRule()

    private val summary =
        ManualReadoutCategorySummary(
            listOf(ManualReadoutItemCategory.FUEL to 1, ManualReadoutItemCategory.TYRE to 2),
        )

    private fun setContent(width: Int) {
        rule.setContent {
            KoDriverTheme {
                Box(Modifier.requiredWidth(width.dp)) {
                    ManualReadoutCategoryChips(summary = summary, itemCount = 3)
                }
            }
        }
    }

    private fun bounds(text: String) =
        rule.onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    @Test
    fun `幅に収まるカテゴリのチップは同じ行に並べる`() {
        setContent(width = 400)

        val fuel = bounds("燃料 1")
        val tyre = bounds("タイヤ 2")
        assertEquals(fuel.top, tyre.top)
        assertTrue(fuel.right < tyre.left)
    }

    @Test
    fun `幅を超えるカテゴリのチップは次の行へ折り返す`() {
        setContent(width = 100)

        val fuel = bounds("燃料 1")
        val tyre = bounds("タイヤ 2")
        assertTrue(fuel.bottom <= tyre.top)
        assertEquals(fuel.left, tyre.left)
    }
}
