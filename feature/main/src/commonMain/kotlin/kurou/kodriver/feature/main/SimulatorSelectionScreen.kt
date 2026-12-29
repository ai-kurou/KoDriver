package kurou.kodriver.feature.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.Posture
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.window.core.layout.WindowSizeClass
import dev.vicart.compose.material.symbols.MaterialSymbols
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverSymbol
import kurou.kodriver.core.designsystem.constrainToTabletopTopPane
import kurou.kodriver.core.designsystem.simulatorAccentColor
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.feature.main.generated.resources.Res
import kurou.kodriver.feature.main.generated.resources.close_simulator_selection
import kurou.kodriver.feature.main.generated.resources.confirm_simulator_selection
import kurou.kodriver.feature.main.generated.resources.select_simulator_hint
import org.jetbrains.compose.resources.stringResource

private val SimulatorSelectionMaxWidth = 1200.dp
private val SimulatorHorizontalMinWidth = 600.dp

/**
 * シミュレーターを選択する全画面の画面。呼び出し側がアプリの画面の上に重ねて表示する。
 * カードをタップすると、選んだカードがその場で大きく広がり、ほかのカードは暗く縮む。
 * 決定ボタンで [onSimulatorSelected] に続けて [onDismiss] を呼ぶ。閉じるボタンでは選択を変えない。
 *
 * 画面の形で配置を変える。
 * - テーブルトップ姿勢: 折り目より上に選んだカード、下に残りのカードと決定ボタン
 * - 幅が広い（開いたフォルダブル・横向き・デスクトップ）: カードを横に並べる。縦の折り目にはカードを重ねない
 * - それ以外（縦向きのスマートフォン）: カードを縦に並べる
 *
 * [selectedSimulatorId] は `kurou.kodriver.domain.model.Simulator.id` の値と一致させる必要がある。
 */
@Composable
public fun SimulatorSelectionScreen(
    selectedSimulatorId: String,
    onSimulatorSelected: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    windowSizeClass: WindowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass,
    windowPosture: Posture = currentWindowAdaptiveInfoV2().windowPosture,
) {
    val haptic = LocalHapticFeedback.current
    val spacing = simulatorSelectionSpacing(windowSizeClass)
    var previewId by rememberSaveable(selectedSimulatorId) {
        mutableStateOf(
            Simulator.entries.firstOrNull { it.id == selectedSimulatorId }?.id ?: Simulator.entries.first().id,
        )
    }
    val onPreview: (String) -> Unit = { previewId = it }
    val confirm: @Composable () -> Unit = {
        SimulatorConfirmButton(
            simulatorId = previewId,
            spacing = spacing,
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                onSimulatorSelected(previewId)
                onDismiss()
            },
        )
    }
    Surface(
        modifier = modifier.fillMaxSize().testTag("simulatorSelectionScreen"),
        color = MaterialTheme.colorScheme.background,
    ) {
        BoxWithConstraints(contentAlignment = Alignment.TopCenter) {
            val horizontal = maxWidth >= SimulatorHorizontalMinWidth
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.widthIn(max = SimulatorSelectionMaxWidth).fillMaxSize(),
            ) {
                if (windowPosture.hasTabletopHinge()) {
                    SimulatorTabletop(
                        previewId = previewId,
                        spacing = spacing,
                        windowPosture = windowPosture,
                        onPreview = onPreview,
                        onDismiss = onDismiss,
                    )
                } else {
                    SimulatorSelectionHeader(onDismiss = onDismiss, spacing = spacing)
                    val listModifier = Modifier.weight(1f).fillMaxWidth()
                    if (horizontal) {
                        SimulatorCardRow(previewId, spacing, windowPosture, onPreview, listModifier)
                    } else {
                        SimulatorCardColumn(previewId, spacing, onPreview, listModifier)
                    }
                }
                confirm()
            }
        }
    }
}

/** 折り目より上に選んだカードを大きく表示し、下に残りのカードを横に並べる。 */
@Composable
private fun ColumnScope.SimulatorTabletop(
    previewId: String,
    spacing: Dp,
    windowPosture: Posture,
    onPreview: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    Column(modifier = Modifier.constrainToTabletopTopPane(windowPosture).fillMaxSize()) {
        SimulatorSelectionHeader(onDismiss = onDismiss, spacing = spacing)
        SimulatorCard(
            simulatorId = previewId,
            selected = true,
            onClick = {},
            modifier = Modifier.weight(1f).fillMaxWidth().padding(start = spacing, end = spacing, bottom = spacing),
        )
    }
    // 厚みのある折り目の下にカードが隠れないように、折り目の高さだけ空ける
    Spacer(modifier = Modifier.height(windowPosture.hingeThickness(isVertical = false)))
    val others = Simulator.entries.filter { it.id != previewId }
    BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
        val cardWidth = (maxWidth - spacing * 2 - KoDriverSpacing.small * (others.size - 1)) / others.size
        LazyRow(
            contentPadding = PaddingValues(spacing),
            horizontalArrangement = Arrangement.spacedBy(KoDriverSpacing.small),
            modifier = Modifier.fillMaxSize().testTag("simulatorSelectionGrid"),
        ) {
            items(others, key = { it.id }) { simulator ->
                SimulatorCard(
                    simulatorId = simulator.id,
                    selected = false,
                    onClick = { onPreview(simulator.id) },
                    modifier = Modifier.width(cardWidth).fillParentMaxHeight(),
                )
            }
        }
    }
}

private fun Posture.hasTabletopHinge(): Boolean = isTabletop && hingeList.any { it.isSeparating && !it.isVertical }

@Composable
private fun Posture.hingeThickness(isVertical: Boolean): Dp {
    val bounds = hingeList.firstOrNull { it.isVertical == isVertical }?.bounds ?: return 0.dp
    return with(LocalDensity.current) { (if (isVertical) bounds.width else bounds.height).toDp() }
}

/** 高さが Compact（横向きのスマートフォンなど）のときは、縦の余白を詰めるため間隔を小さくする。 */
internal fun simulatorSelectionSpacing(windowSizeClass: WindowSizeClass): Dp =
    if (windowSizeClass.isHeightAtLeastBreakpoint(WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND)) {
        KoDriverSpacing.large
    } else {
        KoDriverSpacing.medium
    }

@Composable
private fun SimulatorSelectionHeader(
    onDismiss: () -> Unit,
    spacing: Dp,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(start = spacing, top = KoDriverSpacing.small, end = KoDriverSpacing.small),
    ) {
        Text(
            text = stringResource(Res.string.select_simulator_hint),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onDismiss) {
            KoDriverSymbol(
                icon = MaterialSymbols.CLOSE,
                contentDescription = stringResource(Res.string.close_simulator_selection),
            )
        }
    }
}

@Composable
private fun SimulatorConfirmButton(
    simulatorId: String,
    spacing: Dp,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        colors =
            ButtonDefaults.buttonColors(
                containerColor = simulatorAccentColor(simulatorId),
                contentColor = Color.White,
            ),
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(start = spacing, end = spacing, bottom = spacing)
                .testTag("simulatorSelectionConfirm"),
    ) {
        Text(text = stringResource(Res.string.confirm_simulator_selection))
    }
}
