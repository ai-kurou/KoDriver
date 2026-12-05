package kurou.kodriver.core.designsystem

import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.vicart.compose.material.symbols.MaterialSymbol
import dev.vicart.compose.material.symbols.SymbolIcon

/** [KoDriverSymbol] の描画様式。 */
public enum class KoDriverSymbolStyle {
    Filled,
    Outlined,
}

/**
 * Material Symbols（フォント）でアイコンを描く。`Icon` の代わりに使う。
 *
 * フォント描画のため、そのままだとグリフ文字がアクセシビリティ名に混ざる。
 * このコンポーザブルは常に配下のセマンティクスを置き換え、[contentDescription] が `null` なら装飾として読み上げ対象から外し、
 * 指定があれば画像として [contentDescription] だけを公開する。
 */
@Composable
public fun KoDriverSymbol(
    icon: SymbolIcon,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    style: KoDriverSymbolStyle = KoDriverSymbolStyle.Filled,
    size: Dp = 24.dp,
    tint: Color = LocalContentColor.current,
) {
    val semanticsModifier =
        Modifier.clearAndSetSemantics {
            if (contentDescription != null) {
                this.contentDescription = contentDescription
                this.role = Role.Image
            }
        }
    when (style) {
        KoDriverSymbolStyle.Filled -> {
            MaterialSymbol.Filled(icon = icon, size = size, tint = tint, modifier = modifier.then(semanticsModifier))
        }

        KoDriverSymbolStyle.Outlined -> {
            MaterialSymbol.Outlined(icon = icon, size = size, tint = tint, modifier = modifier.then(semanticsModifier))
        }
    }
}
