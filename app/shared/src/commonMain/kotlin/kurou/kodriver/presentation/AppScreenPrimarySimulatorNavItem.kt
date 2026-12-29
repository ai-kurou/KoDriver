package kurou.kodriver.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteItem
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.vicart.compose.material.symbols.MaterialSymbols
import kurou.kodriver.app.shared.generated.resources.Res
import kurou.kodriver.app.shared.generated.resources.nav_auto_readout
import kurou.kodriver.app.shared.generated.resources.nav_manual_readout
import kurou.kodriver.app.shared.generated.resources.nav_more
import kurou.kodriver.app.shared.generated.resources.nav_speech_recognition
import kurou.kodriver.feature.main.AppScreenPrimarySimulatorIcon
import kurou.kodriver.feature.main.MainSpacing
import kurou.kodriver.feature.main.appScreenPrimarySimulatorLabel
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

/**
 * NavigationBar のシミュレーター項目ラベルの最大幅。超える場合はスペース位置で折り返し、
 * 「LMU (Win)」「ACE (Win)」を「LMU」「(Win)」の2行で表示する。単語1つのラベル（GT7）は1行のまま。
 */
internal val PrimarySimulatorBarLabelMaxWidth = 44.dp

/**
 * NavigationBar のシミュレーター項目ラベルの最大行数。
 */
internal const val PRIMARY_SIMULATOR_BAR_LABEL_MAX_LINES = 2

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
 * タップすると [onClick] でシミュレーター選択画面を開く。ラベル横に矢印アイコン
 * （NavigationBar は上向き、NavigationRail は右向き）を添えて、単なるタブではないことを示す。
 *
 * NavigationRail では、通常のナビ項目より大きくロゴを表示したうえで [HorizontalDivider] を添え、
 * シミュレーター選択（ヘッダ）とタブ切り替え（ナビ項目）が別の操作であることを視覚的に示すヘッダーとして表示する。
 * ラベルは「(Win)」の前で改行し、「LMU」「(Win)」の2行で表示する。
 * [compact] が true の場合は、ヘッダーの上下の余白を詰める（高さが限られるテーブルトップ姿勢向け）。
 */
@Composable
internal fun AppScreenPrimarySimulatorNavItem(
    resolvedLayoutType: NavigationSuiteType,
    selectedSimulatorId: String,
    onClick: () -> Unit,
    compact: Boolean = false,
    absorbState: SimulatorSelectionAbsorbState = remember { SimulatorSelectionAbsorbState() },
) {
    val haptic = LocalHapticFeedback.current
    if (resolvedLayoutType == NavigationSuiteType.NavigationBar) {
        NavigationSuiteItem(
            icon = {
                AppScreenPrimarySimulatorIcon(
                    simulatorId = selectedSimulatorId,
                    modifier = Modifier.size(24.dp).simulatorAbsorbTarget(absorbState, SIMULATOR_ICON_POP_SCALE_BAR),
                )
            },
            label = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = appScreenPrimarySimulatorLabel(selectedSimulatorId),
                        textAlign = TextAlign.Center,
                        maxLines = PRIMARY_SIMULATOR_BAR_LABEL_MAX_LINES,
                        modifier = Modifier.widthIn(max = PrimarySimulatorBarLabelMaxWidth),
                    )
                    AppSymbol(
                        icon = MaterialSymbols.ARROW_DROP_UP,
                        contentDescription = null,
                        size = 20.dp,
                    )
                }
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
            modifier = Modifier.padding(vertical = if (compact) 0.dp else MainSpacing.medium - MainSpacing.extraSmall),
        ) {
            // 波紋とタップ範囲はロゴとラベルに限り、下の余白と区切り線は含めない
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier =
                    Modifier
                        .clip(MaterialTheme.shapes.medium)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                            onClick()
                        }.testTag("primarySimulatorNavItem")
                        .padding(MainSpacing.extraSmall),
            ) {
                AppScreenPrimarySimulatorIcon(
                    simulatorId = selectedSimulatorId,
                    modifier =
                        Modifier
                            .size(PrimarySimulatorRailHeaderIconSize)
                            .simulatorAbsorbTarget(absorbState, SIMULATOR_ICON_POP_SCALE_RAIL),
                )
                Spacer(modifier = Modifier.height(MainSpacing.extraSmall))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = appScreenPrimarySimulatorLabel(selectedSimulatorId).replace(" (", "\n("),
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center,
                    )
                    AppSymbol(
                        icon = MaterialSymbols.ARROW_RIGHT,
                        contentDescription = null,
                        size = 20.dp,
                    )
                }
            }
            Spacer(modifier = Modifier.height(if (compact) MainSpacing.small else MainSpacing.medium))
            HorizontalDivider(modifier = Modifier.width(PrimarySimulatorRailHeaderDividerWidth))
        }
    }
}
