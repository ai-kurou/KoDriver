package kurou.kodriver.feature.main

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import kurou.kodriver.core.designsystem.KoDriverExtendedColors
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverTheme

// app:shared は moduleGraphAssert で core:.* へ依存できないため、core:designsystem のテーマの値をここで中継する。
// 値は持たず、core:designsystem を参照するだけにする。

/**
 * app:shared から [KoDriverTheme] を適用する。
 */
@Composable
public fun MainTheme(
    darkTheme: Boolean,
    dynamicColorScheme: ColorScheme?,
    content: @Composable () -> Unit,
) {
    KoDriverTheme(darkTheme = darkTheme, colorScheme = dynamicColorScheme, content = content)
}

/**
 * [MainTheme] 配下で app:shared が拡張カラーを参照するためのエントリポイント。
 */
public object MainExtendedColors {
    public val warningContainer: Color
        @Composable
        get() = KoDriverExtendedColors.current.warningContainer

    public val onWarningContainer: Color
        @Composable
        get() = KoDriverExtendedColors.current.onWarningContainer
}

/**
 * app:shared が参照する余白。
 */
public object MainSpacing {
    public val extraSmall: Dp = KoDriverSpacing.extraSmall
    public val small: Dp = KoDriverSpacing.small
    public val medium: Dp = KoDriverSpacing.medium
    public val large: Dp = KoDriverSpacing.large
    public val extraLarge: Dp = KoDriverSpacing.extraLarge
}
