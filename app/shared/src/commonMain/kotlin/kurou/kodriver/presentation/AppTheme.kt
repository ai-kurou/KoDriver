package kurou.kodriver.presentation

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import kurou.kodriver.feature.main.MainTheme

@Composable
internal expect fun dynamicAppColorScheme(darkTheme: Boolean): ColorScheme?

/**
 * AppTheme を提供する公開関数。
 */
@Composable
internal fun AppTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    MainTheme(
        darkTheme = darkTheme,
        dynamicColorScheme = if (dynamicColor) dynamicAppColorScheme(darkTheme) else null,
        content = content,
    )
}
