package kurou.kodriver.feature.autoreadoutlist

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.vicart.compose.material.symbols.MaterialSymbols
import kurou.kodriver.core.designsystem.DetailPaneTopAppBar
import kurou.kodriver.core.designsystem.KoDriverExtendedColors
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverSymbol
import kurou.kodriver.core.designsystem.KoDriverSymbolStyle
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.core.designsystem.LocalBottomEndOverlayInset
import kurou.kodriver.core.designsystem.ReadoutBackground
import kurou.kodriver.core.designsystem.detailPaneInitialFocus
import kurou.kodriver.feature.autoreadoutlist.generated.resources.Res
import kurou.kodriver.feature.autoreadoutlist.generated.resources.root_disabled_banner_enable
import kurou.kodriver.feature.autoreadoutlist.generated.resources.root_disabled_banner_message
import org.jetbrains.compose.resources.stringResource

private const val READOUT_DETAIL_ROOT_DISABLED_ALPHA = 0.38f

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AutoReadoutDetailPane(
    title: String,
    canNavigateBack: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    rootEnabled: Boolean = true,
    rootItemName: String = title,
    background: ReadoutBackground? = null,
    onEnableRoot: () -> Unit = {},
    topBarModifier: Modifier = Modifier,
    scrollBehavior: TopAppBarScrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(),
    content: @Composable () -> Unit,
) {
    val contentAlpha by animateFloatAsState(
        targetValue = if (rootEnabled) 1f else READOUT_DETAIL_ROOT_DISABLED_ALPHA,
        label = "contentAlpha",
    )
    Scaffold(
        modifier =
            modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            DetailPaneTopAppBar(
                modifier = topBarModifier,
                title = title,
                canNavigateBack = canNavigateBack,
                onBack = onBack,
                scrollBehavior = scrollBehavior,
                background = background,
            )
        },
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues)) {
            AnimatedVisibility(
                visible = !rootEnabled,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                RootDisabledBanner(itemName = rootItemName, onEnableRoot = onEnableRoot)
            }
            // 操作は可能なまま、読み上げられないことを視覚的に示すため薄く表示する。
            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        // 右下に重なる音声認識のチップに、スクロール末尾の内容が隠れないよう、その高さだけ下端を空ける
                        .padding(bottom = LocalBottomEndOverlayInset.current)
                        .alpha(contentAlpha)
                        .detailPaneInitialFocus(),
            ) {
                content()
            }
        }
    }
}

@Composable
private fun RootDisabledBanner(
    itemName: String,
    onEnableRoot: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val contentColor = KoDriverExtendedColors.current.onWarningContainer
    Surface(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
            onEnableRoot()
        },
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = KoDriverSpacing.large,
                    vertical = KoDriverSpacing.small,
                ).semantics { role = Role.Button },
        shape = MaterialTheme.shapes.medium,
        color = KoDriverExtendedColors.current.warningContainer,
        contentColor = contentColor,
        border = BorderStroke(1.dp, contentColor.copy(alpha = 0.4f)),
    ) {
        Row(
            modifier = Modifier.padding(KoDriverSpacing.medium),
            horizontalArrangement = Arrangement.spacedBy(KoDriverSpacing.medium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KoDriverSymbol(
                icon = MaterialSymbols.WARNING,
                contentDescription = null,
                style = KoDriverSymbolStyle.Outlined,
            )
            Text(
                text = stringResource(Res.string.root_disabled_banner_message, itemName),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.root_disabled_banner_enable),
                    style = MaterialTheme.typography.labelLarge,
                    textDecoration = TextDecoration.Underline,
                )
                KoDriverSymbol(icon = MaterialSymbols.KEYBOARD_ARROW_RIGHT, contentDescription = null)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AutoReadoutDetailPanePreview() {
    KoDriverTheme {
        AutoReadoutDetailPane(title = "フラッグ", canNavigateBack = true, onBack = {}, content = {})
    }
}
