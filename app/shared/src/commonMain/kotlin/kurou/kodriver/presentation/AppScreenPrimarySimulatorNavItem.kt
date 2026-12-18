package kurou.kodriver.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteItem
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import dev.vicart.compose.material.symbols.MaterialSymbols
import kurou.kodriver.app.shared.generated.resources.Res
import kurou.kodriver.app.shared.generated.resources.nav_auto_readout
import kurou.kodriver.app.shared.generated.resources.nav_manual_readout
import kurou.kodriver.app.shared.generated.resources.nav_more
import kurou.kodriver.app.shared.generated.resources.nav_speech_recognition
import kurou.kodriver.feature.main.AppScreenPrimarySimulatorIcon
import kurou.kodriver.feature.main.AppScreenPrimarySimulatorTag
import org.jetbrains.compose.resources.stringResource

/**
 * NavigationRail ヘッダーに表示するシミュレーターロゴのサイズ。
 * ナビ項目内のアイコン（24dp）より大きくし、ヘッダーであることを視覚的に強調する。
 */
internal val PrimarySimulatorRailHeaderIconSize = 40.dp

/**
 * NavigationRail ヘッダーとナビ項目を区切る [HorizontalDivider] の幅。
 */
internal val PrimarySimulatorRailHeaderDividerWidth = 32.dp

@Composable
internal fun AppDestination.label(): String =
    when (this) {
        AppDestination.AutoReadout -> stringResource(Res.string.nav_auto_readout)
        AppDestination.ManualReadout -> stringResource(Res.string.nav_manual_readout)
        AppDestination.SpeechRecognition -> stringResource(Res.string.nav_speech_recognition)
        AppDestination.More -> stringResource(Res.string.nav_more)
    }

@Composable
internal fun AppNavIcon(
    dest: AppDestination,
    showBadge: Boolean,
    modifier: Modifier = Modifier,
) {
    BadgedBox(
        badge = {
            AnimatedVisibility(
                visible = showBadge,
                enter =
                    scaleIn(animationSpec = tween(durationMillis = 300)) +
                        fadeIn(animationSpec = tween(durationMillis = 300)),
                exit =
                    scaleOut(animationSpec = tween(durationMillis = 200)) +
                        fadeOut(animationSpec = tween(durationMillis = 200)),
            ) {
                Badge()
            }
        },
    ) {
        AppSymbol(icon = dest.icon, contentDescription = dest.label(), modifier = modifier)
    }
}

/**
 * NavigationBar / NavigationRail の先頭に表示する、現在選択中のシミュレーターの項目。
 * 他の [AppDestination] とは異なりタブ切り替えの対象ではないため、常に非選択として扱う。
 * タップすると [onClick] でシミュレーター選択画面を開く。ラベルはゲームごとの色を持つ [AppScreenPrimarySimulatorTag]
 * で表示し、現在のゲームを色でも識別できるようにする。
 *
 * NavigationRail では、通常のナビ項目より大きくロゴを表示したうえで [HorizontalDivider] を添え、
 * シミュレーター選択（ヘッダ）とタブ切り替え（ナビ項目）が別の操作であることを視覚的に示すヘッダーとして表示する。
 */
@Composable
internal fun AppScreenPrimarySimulatorNavItem(
    resolvedLayoutType: NavigationSuiteType,
    selectedSimulatorId: String,
    onClick: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    if (resolvedLayoutType == NavigationSuiteType.NavigationBar) {
        NavigationSuiteItem(
            icon = {
                AppScreenPrimarySimulatorIcon(
                    simulatorId = selectedSimulatorId,
                    modifier = Modifier.size(24.dp),
                )
            },
            label = {
                AppScreenPrimarySimulatorTag(simulatorId = selectedSimulatorId)
            },
            selected = false,
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                onClick()
            },
            navigationSuiteType = resolvedLayoutType,
            modifier = Modifier.testTag("primarySimulatorNavItem"),
        )
    } else {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier =
                Modifier
                    .padding(vertical = AppSpacing.medium)
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                        onClick()
                    }.testTag("primarySimulatorNavItem"),
        ) {
            AppScreenPrimarySimulatorIcon(
                simulatorId = selectedSimulatorId,
                modifier = Modifier.size(PrimarySimulatorRailHeaderIconSize),
            )
            Spacer(modifier = Modifier.height(AppSpacing.extraSmall))
            AppScreenPrimarySimulatorTag(simulatorId = selectedSimulatorId)
            Spacer(modifier = Modifier.height(AppSpacing.medium))
            HorizontalDivider(modifier = Modifier.width(PrimarySimulatorRailHeaderDividerWidth))
        }
    }
}
