package kurou.kodriver.feature.main

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

class MainThemeTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `ライトとダークと動的カラーに応じた配色を渡す`() {
        var darkTheme by mutableStateOf(false)
        var dynamicColorScheme by mutableStateOf(null as ColorScheme?)
        var colors = emptyList<Color>()
        rule.setContent {
            MainTheme(darkTheme = darkTheme, dynamicColorScheme = dynamicColorScheme) {
                colors =
                    listOf(
                        MaterialTheme.colorScheme.primary,
                        MainExtendedColors.warningContainer,
                        MainExtendedColors.onWarningContainer,
                    )
            }
        }

        rule.waitForIdle()
        assertEquals(listOf(Color(0xFF4C6600), Color(0xFFFFE0B2), Color(0xFF7A3E00)), colors)

        darkTheme = true
        rule.waitForIdle()
        assertEquals(listOf(Color(0xFFBFFF00), Color(0xFF5C3300), Color(0xFFFFD9B0)), colors)

        dynamicColorScheme = darkColorScheme(primary = Color.Red)
        rule.waitForIdle()
        assertEquals(listOf(Color.Red, Color(0xFF5C3300), Color(0xFFFFD9B0)), colors)
    }

    @Test
    fun `余白はKoDriverSpacingと同じ値を持つ`() {
        assertEquals(
            listOf(4.dp, 8.dp, 12.dp, 16.dp, 24.dp),
            MainSpacing.run { listOf(extraSmall, small, medium, large, extraLarge) },
        )
    }
}
