package kurou.kodriver.feature.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.Posture
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.window.core.layout.WindowSizeClass
import dev.vicart.compose.material.symbols.MaterialSymbols
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverSymbol
import kurou.kodriver.core.designsystem.constrainToTabletopTopPane
import kurou.kodriver.core.designsystem.simulatorAccentColor
import kurou.kodriver.core.designsystem.simulatorDisplayName
import kurou.kodriver.core.designsystem.simulatorLargeImage
import kurou.kodriver.core.designsystem.simulatorLargeImageAlignment
import kurou.kodriver.core.designsystem.simulatorLogoImage
import kurou.kodriver.core.designsystem.simulatorPlatformIcon
import kurou.kodriver.core.designsystem.simulatorPlatformLabel
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.feature.main.generated.resources.Res
import kurou.kodriver.feature.main.generated.resources.close_simulator_selection
import kurou.kodriver.feature.main.generated.resources.confirm_simulator_selection
import kurou.kodriver.feature.main.generated.resources.select_simulator_hint
import org.jetbrains.compose.resources.stringResource

private val SimulatorSelectionMaxWidth = 1200.dp
private val SimulatorTwoPaneMinWidth = 600.dp
private const val SIMULATOR_HERO_PANE_WEIGHT = 1.5f
private const val SIMULATOR_COMPACT_HERO_FRACTION = 0.28f
private val SimulatorCompactHeroMinHeight = 168.dp
private const val SIMULATOR_TABLETOP_COLUMNS = 3
private val SimulatorCardHeight = 76.dp
private const val SIMULATOR_CARD_LOGO_SIZE_FRACTION = 0.7f
private val SimulatorCardSelectedBorderWidth = 3.dp
private val SimulatorHeroPlatformIconSize = 18.dp
private const val SIMULATOR_HERO_PLATFORM_CHIP_ALPHA = 0.72f
private const val SIMULATOR_SCRIM_ALPHA = 0.4f
private const val SIMULATOR_HERO_SCRIM_ALPHA = 0.85f

/**
 * シミュレーターを選択する全画面の画面。呼び出し側がアプリの画面の上に重ねて表示する。
 * 選択中のシミュレーターの画像を大きく表示し、一覧のカードをタップすると大きい画像を切り替える。
 * 決定ボタンで [onSimulatorSelected] に続けて [onDismiss] を呼ぶ。閉じるボタンでは選択を変えない。
 *
 * 画面の形で配置を変える。
 * - テーブルトップ姿勢: 折り目より上に大きい画像、下に一覧と決定ボタン
 * - 幅が広い（開いたフォルダブル・横向き・デスクトップ）: 左に大きい画像、右に一覧と決定ボタン
 * - それ以外（縦向きのスマートフォン）: 大きい画像・一覧・決定ボタンを縦に並べる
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
    val hero: @Composable (Modifier) -> Unit = { SimulatorHero(simulatorId = previewId, modifier = it) }
    val list: @Composable (Int, Modifier) -> Unit = { columns, listModifier ->
        SimulatorList(
            previewId = previewId,
            columns = columns,
            spacing = spacing,
            onPreview = { previewId = it },
            modifier = listModifier,
        )
    }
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
            val width = maxWidth
            val height = maxHeight
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.widthIn(max = SimulatorSelectionMaxWidth).fillMaxSize(),
            ) {
                SimulatorSelectionBody(
                    width = width,
                    height = height,
                    spacing = spacing,
                    windowPosture = windowPosture,
                    onDismiss = onDismiss,
                    hero = hero,
                    list = list,
                    confirm = confirm,
                )
            }
        }
    }
}

/** 画面の形に合わせて、見出し・大きい画像・一覧・決定ボタンを配置する。 */
@Composable
private fun ColumnScope.SimulatorSelectionBody(
    width: Dp,
    height: Dp,
    spacing: Dp,
    windowPosture: Posture,
    onDismiss: () -> Unit,
    hero: @Composable (Modifier) -> Unit,
    list: @Composable (Int, Modifier) -> Unit,
    confirm: @Composable () -> Unit,
) {
    if (windowPosture.hasTabletopHinge()) {
        Column(modifier = Modifier.constrainToTabletopTopPane(windowPosture).fillMaxSize()) {
            SimulatorSelectionHeader(onDismiss = onDismiss, spacing = spacing)
            hero(Modifier.weight(1f).padding(start = spacing, end = spacing, bottom = spacing))
        }
        // 厚みのある折り目の下に一覧が隠れないように、折り目の高さだけ空ける
        Spacer(modifier = Modifier.height(windowPosture.hingeThickness(isVertical = false)))
        list(SIMULATOR_TABLETOP_COLUMNS, Modifier.weight(1f))
        confirm()
        return
    }
    SimulatorSelectionHeader(onDismiss = onDismiss, spacing = spacing)
    if (width >= SimulatorTwoPaneMinWidth) {
        SimulatorTwoPane(spacing = spacing, windowPosture = windowPosture, hero = hero, list = list, confirm = confirm)
    } else {
        // 低いウィンドウでも大きい画像の名前が切れないように、最小の高さを確保して一覧側を縮める
        val heroHeight = max(height * SIMULATOR_COMPACT_HERO_FRACTION, SimulatorCompactHeroMinHeight)
        hero(Modifier.height(heroHeight).padding(start = spacing, end = spacing))
        list(1, Modifier.weight(1f))
        confirm()
    }
}

/**
 * 左に大きい画像、右に一覧と決定ボタンを並べる。縦の折り目があるときは、中央にない場合も含めて
 * 折り目の左端までを大きい画像、右端からを一覧にし、どちらも折り目にかからないようにする。
 */
@Composable
private fun ColumnScope.SimulatorTwoPane(
    spacing: Dp,
    windowPosture: Posture,
    hero: @Composable (Modifier) -> Unit,
    list: @Composable (Int, Modifier) -> Unit,
    confirm: @Composable () -> Unit,
) {
    // 折り目の座標はウィンドウ座標なので、左右の配置の開始位置を引いて使う
    var startPx by remember { mutableFloatStateOf(0f) }
    BoxWithConstraints(
        modifier = Modifier.weight(1f).onGloballyPositioned { startPx = it.positionInWindow().x },
    ) {
        val hinge = windowPosture.hingeList.firstOrNull { it.isVertical }?.bounds
        val heroPaneWidth =
            hinge
                ?.let { with(LocalDensity.current) { (it.left - startPx).toDp() } }
                ?.takeIf { it > 0.dp && it < maxWidth }
        Row(modifier = Modifier.fillMaxSize()) {
            val heroModifier =
                if (heroPaneWidth !=
                    null
                ) {
                    Modifier.width(heroPaneWidth)
                } else {
                    Modifier.weight(SIMULATOR_HERO_PANE_WEIGHT)
                }
            hero(heroModifier.padding(start = spacing, bottom = spacing))
            Spacer(modifier = Modifier.width(windowPosture.hingeThickness(isVertical = true)))
            Column(modifier = Modifier.weight(1f)) {
                list(1, Modifier.weight(1f))
                confirm()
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
private fun SimulatorHero(
    simulatorId: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .clip(MaterialTheme.shapes.extraLarge)
                .testTag("simulatorHero_$simulatorId"),
    ) {
        Image(
            painter = simulatorLargeImage(simulatorId),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = simulatorLargeImageAlignment(simulatorId),
            modifier = Modifier.fillMaxSize(),
        )
        // 画像の明暗にかかわらず白い文字を読めるように、下側へ暗幕を掛ける
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.5f to Color.Transparent,
                            1f to Color.Black.copy(alpha = SIMULATOR_HERO_SCRIM_ALPHA),
                        ),
                    ),
        )
        Column(modifier = Modifier.align(Alignment.BottomStart).padding(KoDriverSpacing.large)) {
            SimulatorPlatformChip(simulatorId = simulatorId)
            Spacer(modifier = Modifier.height(KoDriverSpacing.small))
            Text(
                text = simulatorDisplayName(simulatorId),
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
            )
        }
    }
}

@Composable
private fun SimulatorPlatformChip(simulatorId: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = SIMULATOR_HERO_PLATFORM_CHIP_ALPHA))
                .padding(horizontal = KoDriverSpacing.medium, vertical = KoDriverSpacing.small),
    ) {
        Image(
            painter = simulatorPlatformIcon(simulatorId),
            contentDescription = null,
            colorFilter = ColorFilter.tint(Color.White),
            modifier = Modifier.size(SimulatorHeroPlatformIconSize),
        )
        Spacer(modifier = Modifier.width(KoDriverSpacing.small))
        Text(
            text = simulatorPlatformLabel(simulatorId),
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
        )
    }
}

@Composable
private fun SimulatorList(
    previewId: String,
    columns: Int,
    spacing: Dp,
    onPreview: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        contentPadding = PaddingValues(start = spacing, top = spacing, end = spacing, bottom = spacing),
        horizontalArrangement = Arrangement.spacedBy(KoDriverSpacing.small),
        verticalArrangement = Arrangement.spacedBy(KoDriverSpacing.small),
        modifier = modifier.fillMaxWidth().testTag("simulatorSelectionGrid"),
    ) {
        items(Simulator.entries, key = { it.id }) { simulator ->
            SimulatorCard(
                simulatorId = simulator.id,
                selected = simulator.id == previewId,
                onClick = { onPreview(simulator.id) },
            )
        }
    }
}

@Composable
private fun SimulatorCard(
    simulatorId: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val displayName = simulatorDisplayName(simulatorId)
    val logo = simulatorLogoImage(simulatorId)
    Card(
        onClick = onClick,
        modifier =
            Modifier
                .testTag("simulatorCard_$simulatorId")
                .semantics { this.selected = selected }
                .fillMaxWidth()
                .height(SimulatorCardHeight),
        shape = MaterialTheme.shapes.medium,
        border =
            if (selected) {
                BorderStroke(SimulatorCardSelectedBorderWidth, simulatorAccentColor(simulatorId))
            } else {
                null
            },
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // ロゴを持たないカードは背景画像自体がロゴなので、画像に読み上げ名を付ける
            Image(
                painter = simulatorLargeImage(simulatorId),
                contentDescription = if (logo != null) null else displayName,
                contentScale = ContentScale.Crop,
                alignment = simulatorLargeImageAlignment(simulatorId),
                modifier = Modifier.fillMaxSize(),
            )
            if (logo != null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = SIMULATOR_SCRIM_ALPHA)),
                ) {
                    Image(
                        painter = logo,
                        contentDescription = displayName,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(SIMULATOR_CARD_LOGO_SIZE_FRACTION),
                    )
                }
            }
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
