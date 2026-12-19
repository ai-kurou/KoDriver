package kurou.kodriver.core.designsystem

import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertFailsWith

class SimulatorGameTagTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `未対応のsimulatorIdを渡すとゲームタグの描画で例外が発生する`() {
        assertFailsWith<IllegalStateException> {
            composeRule.setContent {
                SimulatorGameTag(simulatorId = "unknown_simulator", isSelected = false)
            }
        }
    }
}
