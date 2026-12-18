package kurou.kodriver.feature.otherhelpdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import dev.vicart.compose.material.symbols.MaterialSymbols
import kurou.kodriver.core.designsystem.DetailPaneScaffold
import kurou.kodriver.core.designsystem.KoDriverScrollableColumn
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverSymbol
import kurou.kodriver.core.designsystem.KoDriverSymbolStyle
import kurou.kodriver.core.designsystem.isDesktopPlatform
import kurou.kodriver.feature.otherhelpdetail.generated.resources.Res
import kurou.kodriver.feature.otherhelpdetail.generated.resources.help_badge_android
import kurou.kodriver.feature.otherhelpdetail.generated.resources.help_badge_windows
import kurou.kodriver.feature.otherhelpdetail.generated.resources.help_lead
import kurou.kodriver.feature.otherhelpdetail.generated.resources.help_open_in_browser
import kurou.kodriver.feature.otherhelpdetail.generated.resources.help_title
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/**
 * 設定方法・ヘルプの詳細画面を表示する Composable。
 *
 * セットアップ手順を書いたドキュメントへのリンクカードを、やりたいこと別に並べる。
 * タップするとブラウザで GitHub 上のドキュメントを開く。
 * Windows 専用のカードは Android では表示しない（[isDesktop] で切り替える）。
 */
@Composable
public fun OtherHelpDetailPane(
    canNavigateBack: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    isDesktop: Boolean = isDesktopPlatform(),
) {
    DetailPaneScaffold(
        title = stringResource(Res.string.help_title),
        canNavigateBack = canNavigateBack,
        onBack = onBack,
        modifier = modifier,
    ) {
        KoDriverScrollableColumn(contentPadding = PaddingValues(KoDriverSpacing.large)) {
            Column(verticalArrangement = Arrangement.spacedBy(KoDriverSpacing.medium)) {
                Text(
                    text = stringResource(Res.string.help_lead),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                helpGroups(isDesktop).forEach { group ->
                    HelpGroup(group)
                }
            }
        }
    }
}

@Composable
private fun HelpGroup(group: HelpGroupSpec) {
    Column(verticalArrangement = Arrangement.spacedBy(KoDriverSpacing.small)) {
        Text(
            text = stringResource(group.title),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        group.links.forEach { link ->
            HelpLinkCard(link)
        }
    }
}

@Composable
private fun HelpLinkCard(link: HelpLinkSpec) {
    val uriHandler = LocalUriHandler.current
    val haptic = LocalHapticFeedback.current
    val title = stringResource(link.title)
    Card(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
            uriHandler.openUri(link.url)
        },
        modifier =
            Modifier
                .fillMaxWidth()
                .semantics { role = Role.Button },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Row(
            modifier = Modifier.padding(KoDriverSpacing.medium),
            horizontalArrangement = Arrangement.spacedBy(KoDriverSpacing.medium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(KoDriverSpacing.small),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    link.badge?.let { PlatformBadge(it) }
                }
                Text(
                    text = stringResource(link.description),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            KoDriverSymbol(
                icon = MaterialSymbols.OPEN_IN_NEW,
                contentDescription = stringResource(Res.string.help_open_in_browser),
                style = KoDriverSymbolStyle.Outlined,
            )
        }
    }
}

@Composable
private fun PlatformBadge(badge: StringResource) {
    Surface(
        shape = MaterialTheme.shapes.extraSmall,
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Text(
            text = stringResource(badge),
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = KoDriverSpacing.small, vertical = KoDriverSpacing.extraSmall),
        )
    }
}
