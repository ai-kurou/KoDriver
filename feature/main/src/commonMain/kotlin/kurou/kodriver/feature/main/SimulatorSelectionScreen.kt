package kurou.kodriver.feature.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.Posture
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass
import dev.vicart.compose.material.symbols.MaterialSymbols
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverSymbol
import kurou.kodriver.core.designsystem.constrainToTabletopTopPane
import kurou.kodriver.core.designsystem.simulatorDisplayName
import kurou.kodriver.core.designsystem.simulatorLargeImage
import kurou.kodriver.core.designsystem.simulatorLogoImage
import kurou.kodriver.core.designsystem.simulatorPlatformIcon
import kurou.kodriver.core.designsystem.simulatorPlatformLabel
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.feature.main.generated.resources.Res
import kurou.kodriver.feature.main.generated.resources.close_simulator_selection
import kurou.kodriver.feature.main.generated.resources.select_simulator_hint
import org.jetbrains.compose.resources.stringResource

private val SimulatorCardMinWidth = 280.dp
private const val SIMULATOR_CARD_ASPECT_RATIO = 16f / 9f
private val SimulatorGridMaxWidth = 1200.dp
private const val SIMULATOR_CARD_LOGO_SIZE_FRACTION = 0.7f
private val SimulatorCardImageBlur = 2.dp
private val SimulatorCardSelectedBorderWidth = 2.dp
private val SimulatorCardCheckBadgeSize = 28.dp
private val SimulatorCardPlatformChipIconSize = 18.dp
private const val SIMULATOR_CARD_PLATFORM_CHIP_ALPHA = 0.72f

/**
 * シミュレーターを選択する全画面の画面。呼び出し側がアプリの画面の上に重ねて表示する。
 * カード全体にシミュレーター画像を敷き詰め、幅に応じた列数のグリッドで並べる。
 * カードをタップすると [onSimulatorSelected] に続けて [onDismiss] を呼ぶ。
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
    val spacing = simulatorCardSpacing(windowSizeClass)
    Surface(
        modifier = modifier.fillMaxSize().testTag("simulatorSelectionScreen"),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier.constrainToTabletopTopPane(windowPosture),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SimulatorSelectionHeader(onDismiss = onDismiss, spacing = spacing)
            BoxWithConstraints(
                modifier =
                    Modifier
                        .widthIn(max = SimulatorGridMaxWidth)
                        .fillMaxSize(),
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(simulatorGridColumnCount(maxWidth, spacing)),
                    contentPadding = PaddingValues(spacing),
                    horizontalArrangement = Arrangement.spacedBy(spacing),
                    verticalArrangement = Arrangement.spacedBy(spacing),
                    modifier = Modifier.fillMaxSize().testTag("simulatorSelectionGrid"),
                ) {
                    items(Simulator.entries, key = { it.id }) { simulator ->
                        SimulatorCard(
                            simulatorId = simulator.id,
                            selected = simulator.id == selectedSimulatorId,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                onSimulatorSelected(simulator.id)
                                onDismiss()
                            },
                        )
                    }
                }
            }
        }
    }
}

/**
 * 両端の余白（[spacing]）を除いてカードの最小幅を保てる最大の列数を返す（最低1列）。列数だけを決め、カードは残りの幅を均等に埋めて伸びるため、
 * 端数が左右の余白として残らない。
 */
internal fun simulatorGridColumnCount(
    availableWidth: Dp,
    spacing: Dp,
): Int = ((availableWidth - spacing) / (SimulatorCardMinWidth + spacing)).toInt().coerceAtLeast(1)

/** 高さが Compact（横向きのスマートフォンなど）のときは、縦の余白を詰めるため間隔を小さくする。 */
internal fun simulatorCardSpacing(windowSizeClass: WindowSizeClass): Dp =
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
                .widthIn(max = SimulatorGridMaxWidth)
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
private fun SimulatorCard(
    simulatorId: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val displayName = simulatorDisplayName(simulatorId)
    val logo = simulatorLogoImage(simulatorId)
    val platformLabel = simulatorPlatformLabel(simulatorId)
    Card(
        onClick = onClick,
        modifier =
            modifier
                .testTag("simulatorCard_$simulatorId")
                .fillMaxWidth()
                .aspectRatio(SIMULATOR_CARD_ASPECT_RATIO),
        shape = MaterialTheme.shapes.extraLarge,
        border =
            if (selected) {
                BorderStroke(SimulatorCardSelectedBorderWidth, MaterialTheme.colorScheme.primary)
            } else {
                null
            },
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
    ) {
        SimulatorCardContent(
            simulatorId = simulatorId,
            selected = selected,
            displayName = displayName,
            logo = logo,
            platformLabel = platformLabel,
        )
    }
}

@Composable
private fun SimulatorCardContent(
    simulatorId: String,
    selected: Boolean,
    displayName: String,
    logo: Painter?,
    platformLabel: String,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        SimulatorCardBackground(simulatorId = simulatorId, displayName = displayName, hasLogo = logo != null)
        if (logo != null) {
            SimulatorCardLogoOverlay(logo = logo, displayName = displayName)
        }
        SimulatorCardPlatformChip(simulatorId = simulatorId, platformLabel = platformLabel)
        if (selected) {
            SimulatorCardCheckBadge()
        }
    }
}

@Composable
private fun SimulatorCardBackground(
    simulatorId: String,
    displayName: String,
    hasLogo: Boolean,
) {
    // ロゴ画像を前面に重ねるカードのみ背景をぼかす。ロゴを持たないカードは背景画像自体がロゴなのでぼかさない。
    val backgroundModifier =
        if (hasLogo) Modifier.fillMaxSize().blur(SimulatorCardImageBlur) else Modifier.fillMaxSize()
    Image(
        painter = simulatorLargeImage(simulatorId),
        contentDescription = if (hasLogo) null else displayName,
        contentScale = ContentScale.Crop,
        modifier = backgroundModifier,
    )
}

@Composable
private fun SimulatorCardLogoOverlay(
    logo: Painter,
    displayName: String,
) {
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.4f))
                .padding(KoDriverSpacing.medium),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = logo,
            contentDescription = displayName,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(SIMULATOR_CARD_LOGO_SIZE_FRACTION),
        )
    }
}

@Composable
private fun BoxScope.SimulatorCardPlatformChip(
    simulatorId: String,
    platformLabel: String,
) {
    // 対応OSを左上に黒半透明の角丸ピルで示す。ロゴの有無にかかわらず同じ位置に置く。
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier
                .align(Alignment.TopStart)
                .padding(start = KoDriverSpacing.medium, top = KoDriverSpacing.medium)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = SIMULATOR_CARD_PLATFORM_CHIP_ALPHA))
                .padding(
                    start = KoDriverSpacing.medium,
                    top = KoDriverSpacing.small,
                    end = KoDriverSpacing.medium,
                    bottom = KoDriverSpacing.small,
                ),
    ) {
        Image(
            painter = simulatorPlatformIcon(simulatorId),
            contentDescription = null,
            colorFilter = ColorFilter.tint(Color.White),
            modifier = Modifier.size(SimulatorCardPlatformChipIconSize),
        )
        Spacer(modifier = Modifier.width(KoDriverSpacing.small))
        Text(
            text = platformLabel,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
        )
    }
}

@Composable
private fun BoxScope.SimulatorCardCheckBadge() {
    Box(
        modifier =
            Modifier
                .align(Alignment.TopEnd)
                .padding(top = KoDriverSpacing.extraLarge, end = KoDriverSpacing.extraLarge)
                .size(SimulatorCardCheckBadgeSize)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center,
    ) {
        KoDriverSymbol(
            icon = MaterialSymbols.CHECK,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimary,
            size = 18.dp,
        )
    }
}
