package kurou.kodriver.core.designsystem

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import dev.vicart.compose.material.symbols.MaterialSymbols
import dev.vicart.compose.material.symbols.SymbolIcon

/**
 * 詳細ペインで、表示中の項目の状態をアイコン・見出し・説明で知らせる色付きのカード。操作は持たない。
 */
@Composable
public fun DetailPaneStatusCard(
    icon: SymbolIcon,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
) {
    ListItem(
        content = { Text(title) },
        supportingContent = { Text(description) },
        leadingContent = { KoDriverSymbol(icon = icon, contentDescription = null) },
        colors =
            ListItemDefaults.colors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                supportingContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                leadingContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            ),
        modifier =
            modifier
                .fillMaxWidth()
                .padding(KoDriverSpacing.small)
                .clip(MaterialTheme.shapes.medium),
    )
}

@Preview(showBackground = true)
@Composable
private fun DetailPaneStatusCardPreview() {
    KoDriverTheme {
        DetailPaneStatusCard(
            icon = MaterialSymbols.VOLUME_OFF,
            title = "読み上げなし",
            description = "読み上げなかった理由の説明",
        )
    }
}
