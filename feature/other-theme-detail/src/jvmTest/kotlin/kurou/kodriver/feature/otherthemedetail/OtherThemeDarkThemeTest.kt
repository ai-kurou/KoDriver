package kurou.kodriver.feature.otherthemedetail

import kurou.kodriver.domain.model.ThemeMode
import kotlin.test.Test
import kotlin.test.assertEquals

class OtherThemeDarkThemeTest {
    @Test
    fun `SYSTEMはシステムのダーク状態を使いLIGHTはfalse・DARKはtrueで固定する`() {
        listOf(
            Triple(ThemeMode.SYSTEM, true, true),
            Triple(ThemeMode.SYSTEM, false, false),
            Triple(ThemeMode.LIGHT, true, false),
            Triple(ThemeMode.LIGHT, false, false),
            Triple(ThemeMode.DARK, true, true),
            Triple(ThemeMode.DARK, false, true),
        ).forEach { (mode, systemDarkTheme, expected) ->
            assertEquals(
                expected,
                resolveDarkTheme(mode, systemDarkTheme = systemDarkTheme),
                "mode=$mode systemDarkTheme=$systemDarkTheme",
            )
        }
    }
}
