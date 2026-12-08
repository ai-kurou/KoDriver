package kurou.kodriver.presentation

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

/**
 * Material Symbols（フォント）でアイコンを描く。`Icon` の代わりに使う。
 *
 * `app:shared` は `:core:designsystem` に依存できないため、`KoDriverSymbol` と同じ方針のセマンティクス処理をここに持つ。
 * フォント描画のグリフ文字がアクセシビリティ名に混ざらないよう、配下のセマンティクスを常に置き換える。
 * [contentDescription] が `null` なら装飾として読み上げ対象から外し、指定があれば画像として [contentDescription] だけを公開する。
 */
@Composable
internal fun AppSymbol(
    icon: SymbolIcon,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color = LocalContentColor.current,
) {
    MaterialSymbol.Filled(
        icon = icon,
        size = size,
        tint = tint,
        modifier =
            modifier.clearAndSetSemantics {
                if (contentDescription != null) {
                    this.contentDescription = contentDescription
                    this.role = Role.Image
                }
            },
    )
}
