package kurou.kodriver.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import dev.vicart.compose.material.symbols.MaterialSymbols
import dev.vicart.compose.material.symbols.SymbolIcon

/** ヘルプシートを開く見出し行。開閉状態は保存・復元する。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun KoDriverHintRow(
    label: String,
    helpContentDescription: String,
    modifier: Modifier = Modifier,
    trailingText: String? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    sheetContent: @Composable () -> Unit,
) {
    var showHelpSheet by rememberSaveable { mutableStateOf(false) }
    val sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden)
    val haptic = LocalHapticFeedback.current

    if (showHelpSheet) {
        KoDriverModalBottomSheet(
            onDismissRequest = { showHelpSheet = false },
            sheetState = sheetState,
        ) {
            sheetContent()
        }
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(KoDriverSpacing.extraSmall),
        modifier = modifier.padding(bottom = KoDriverSpacing.medium),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        IconButton(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                showHelpSheet = true
            },
            modifier = Modifier.size(24.dp),
        ) {
            KoDriverSymbol(
                icon = MaterialSymbols.HELP,
                contentDescription = helpContentDescription,
                style = KoDriverSymbolStyle.Outlined,
                size = 20.dp,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.outlineVariant,
        )
        if (trailingText != null) {
            Text(
                text = trailingText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        trailingContent?.invoke()
    }
}

/** アイコンバッジとタイトル・説明を並べるヘルプシートの行。 */
@Composable
public fun KoDriverHintSheetRow(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
) {
    HintSheetRowLayout(
        title = title,
        description = description,
        modifier = modifier,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(24.dp),
        )
    }
}

/** [KoDriverHintSheetRow] の Material Symbols 版。 */
@Composable
public fun KoDriverHintSheetRow(
    icon: SymbolIcon,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    iconStyle: KoDriverSymbolStyle = KoDriverSymbolStyle.Filled,
) {
    HintSheetRowLayout(
        title = title,
        description = description,
        modifier = modifier,
    ) {
        KoDriverSymbol(
            icon = icon,
            contentDescription = null,
            style = iconStyle,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}

@Composable
private fun HintSheetRowLayout(
    title: String,
    description: String,
    modifier: Modifier,
    icon: @Composable () -> Unit,
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(KoDriverSpacing.medium)) {
        HintIconBadge(icon)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(KoDriverSpacing.extraSmall),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun HintIconBadge(icon: @Composable () -> Unit) {
    Box(
        modifier =
            Modifier
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(KoDriverSpacing.small),
        contentAlignment = Alignment.Center,
    ) {
        icon()
    }
}
