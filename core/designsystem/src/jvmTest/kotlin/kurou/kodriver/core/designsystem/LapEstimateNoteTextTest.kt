package kurou.kodriver.core.designsystem

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test

class LapEstimateNoteTextTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `補給・タイヤ交換を除く指定なしでは起動後の走行が必要な旨だけが表示される`() {
        rule.setContent { KoDriverTheme { LapEstimateNoteText(excludingPit = false) } }

        rule
            .onNodeWithText("起動後に1周以上走行すると読み上げできます。値は起動後の消費量からの推定です。")
            .assertIsDisplayed()
        rule.onNodeWithTag(LAP_ESTIMATE_NOTE_TEST_TAG).assertIsDisplayed()
    }

    @Test
    fun `補給・タイヤ交換を除く指定では計測に使わない旨が続けて表示される`() {
        rule.setContent { KoDriverTheme { LapEstimateNoteText(excludingPit = true) } }

        rule
            .onNodeWithText(
                "起動後に1周以上走行すると読み上げできます。値は起動後の消費量からの推定です。" +
                    "補給・タイヤ交換をした周は計測に使いません。",
            ).assertIsDisplayed()
    }
}
