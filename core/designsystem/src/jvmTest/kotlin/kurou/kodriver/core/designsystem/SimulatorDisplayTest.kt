package kurou.kodriver.core.designsystem

import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull

class SimulatorDisplayTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `対応する全simulatorIdの表示名を返す`() {
        val cases =
            listOf(
                "lmu_windows" to "Le Mans Ultimate（Windows版）",
                "gt7_ps5" to "Gran Turismo 7（PS5）",
                "ace_windows" to "Assetto Corsa EVO（Windows版）",
                "acr_windows" to "Assetto Corsa Rally（Windows版）",
                "iracing_windows" to "iRacing",
            )
        var names: List<String?> = emptyList()
        composeRule.setContent {
            names = cases.map { (simulatorId, _) -> simulatorDisplayName(simulatorId) }
        }

        cases.forEachIndexed { index, (simulatorId, expected) ->
            assertEquals(expected, names[index], "simulatorId: $simulatorId")
        }
    }

    @Test
    fun `未対応のsimulatorIdを渡すと表示名の取得で例外が発生する`() {
        assertFailsWith<IllegalStateException> {
            composeRule.setContent {
                simulatorDisplayName("unknown_simulator")
            }
        }
    }

    @Test
    fun `対応する全simulatorIdのアイコンを返す`() {
        val simulatorIds = listOf("lmu_windows", "gt7_ps5", "ace_windows", "acr_windows", "iracing_windows")
        var icons: List<Painter?> = emptyList()
        composeRule.setContent {
            icons = simulatorIds.map { simulatorIcon(it) }
        }

        simulatorIds.forEachIndexed { index, simulatorId ->
            assertNotNull(icons[index], "simulatorId: $simulatorId")
        }
    }

    @Test
    fun `未対応のsimulatorIdを渡すとアイコンの取得で例外が発生する`() {
        assertFailsWith<IllegalStateException> {
            composeRule.setContent {
                simulatorIcon("unknown_simulator")
            }
        }
    }

    @Test
    fun `対応する全simulatorIdの大きな画像を返す`() {
        val simulatorIds = listOf("lmu_windows", "gt7_ps5", "ace_windows", "acr_windows", "iracing_windows")
        var images: List<Painter?> = emptyList()
        composeRule.setContent {
            images = simulatorIds.map { simulatorLargeImage(it) }
        }

        simulatorIds.forEachIndexed { index, simulatorId ->
            assertNotNull(images[index], "simulatorId: $simulatorId")
        }
    }

    @Test
    fun `未対応のsimulatorIdを渡すと大きな画像の取得で例外が発生する`() {
        assertFailsWith<IllegalStateException> {
            composeRule.setContent {
                simulatorLargeImage("unknown_simulator")
            }
        }
    }

    @Test
    fun `対応する全simulatorIdの短縮名を返す`() {
        val cases =
            listOf(
                "lmu_windows" to "LMU (Win)",
                "gt7_ps5" to "GT7",
                "ace_windows" to "ACE (Win)",
                "acr_windows" to "ACR (Win)",
                "iracing_windows" to "iRacing",
            )

        cases.forEach { (simulatorId, expected) ->
            assertEquals(expected, simulatorShortName(simulatorId), "simulatorId: $simulatorId")
        }
    }

    @Test
    fun `未対応のsimulatorIdを渡すと短縮名の取得で例外が発生する`() {
        assertFailsWith<IllegalStateException> {
            simulatorShortName("unknown_simulator")
        }
    }

    @Test
    fun `ロゴが中央にないシミュレーターの大きな画像だけを寄せる`() {
        val centered =
            listOf("lmu_windows", "gt7_ps5", "ace_windows", "iracing_windows").map { simulatorLargeImageAlignment(it) }

        assertEquals(List(4) { Alignment.Center }, centered)
        assertEquals(BiasAlignment(1f, -0.6f), simulatorLargeImageAlignment("acr_windows"))
    }

    @Test
    fun `シミュレーターごとに異なるアクセント色を返し未対応のIDは例外にする`() {
        val ids = listOf("lmu_windows", "gt7_ps5", "ace_windows", "acr_windows", "iracing_windows")

        assertEquals(ids.size, ids.map { simulatorAccentColor(it) }.toSet().size)
        assertFailsWith<IllegalStateException> { simulatorAccentColor("unknown_simulator") }
        assertFailsWith<IllegalStateException> { simulatorLargeImageAlignment("unknown_simulator") }
    }
}
