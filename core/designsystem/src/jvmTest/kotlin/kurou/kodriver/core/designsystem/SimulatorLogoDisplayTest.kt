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
    fun `シミュレーターごとの対応OS名とアイコンを返す`() {
        val simulatorIds = listOf("lmu_windows", "ace_windows", "acr_windows", "iracing_windows", "gt7_ps5")
        var labels: List<String> = emptyList()
        var icons: List<Painter?> = emptyList()
        composeRule.setContent {
            labels = simulatorIds.map { simulatorPlatformLabel(it) }
            icons = simulatorIds.map { simulatorPlatformIcon(it) }
        }

        assertEquals(listOf("Windows", "Windows", "Windows", "Windows", "PS5"), labels)
        icons.forEachIndexed { index, icon -> assertNotNull(icon, "simulatorId: ${simulatorIds[index]}") }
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
    fun `未対応のsimulatorIdを渡すと対応OSアイコンの取得で例外が発生する`() {
        assertFailsWith<IllegalStateException> {
            composeRule.setContent {
                simulatorPlatformIcon("unknown_simulator")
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
