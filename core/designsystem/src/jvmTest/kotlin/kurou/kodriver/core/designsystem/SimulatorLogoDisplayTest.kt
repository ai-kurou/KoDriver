package kurou.kodriver.core.designsystem

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class SimulatorLogoDisplayTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `gt7_ps5とlmu_windowsのロゴ画像を返す`() {
        val simulatorIds = listOf("gt7_ps5", "lmu_windows")
        var logos: List<Painter?> = emptyList()
        composeRule.setContent {
            logos = simulatorIds.map { simulatorLogoImage(it) }
        }

        simulatorIds.forEachIndexed { index, simulatorId ->
            assertNotNull(logos[index], "simulatorId: $simulatorId")
        }
    }

    @Test
    fun `ace_windowsとacr_windowsとiracing_windowsはロゴ画像がないためnullを返す`() {
        var logos: List<Painter?> = emptyList()
        composeRule.setContent {
            logos = listOf("ace_windows", "acr_windows", "iracing_windows").map { simulatorLogoImage(it) }
        }

        assertEquals(listOf<Painter?>(null, null, null), logos)
    }

    @Test
    fun `Windows版のシミュレーターのプラットフォーム名はWindows版を返す`() {
        var labels: List<String?> = emptyList()
        composeRule.setContent {
            labels =
                listOf(
                    "lmu_windows",
                    "ace_windows",
                    "acr_windows",
                ).map { simulatorPlatformLabel(it) }
        }

        assertEquals(listOf<String?>("Windows版", "Windows版", "Windows版"), labels)
    }

    @Test
    fun `gt7_ps5とiracing_windowsはプラットフォーム名を返さない`() {
        var labels: List<String?> = listOf("初期値")
        composeRule.setContent {
            labels = listOf("gt7_ps5", "iracing_windows").map { simulatorPlatformLabel(it) }
        }

        assertEquals(listOf<String?>(null, null), labels)
    }

    @Test
    fun `未対応のsimulatorIdを渡すとプラットフォーム名の取得で例外が発生する`() {
        assertFailsWith<IllegalStateException> {
            composeRule.setContent {
                simulatorPlatformLabel("unknown_simulator")
            }
        }
    }

    @Test
    fun `未対応のsimulatorIdを渡すとロゴ画像の取得で例外が発生する`() {
        assertFailsWith<IllegalStateException> {
            composeRule.setContent {
                simulatorLogoImage("unknown_simulator")
            }
        }
    }
}
