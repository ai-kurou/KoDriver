package kurou.kodriver.feature.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.simulatorAccentColor
import kurou.kodriver.core.designsystem.simulatorCardBackgroundImage
import kurou.kodriver.core.designsystem.simulatorDisplayName
import kurou.kodriver.core.designsystem.simulatorLargeImage
import kurou.kodriver.core.designsystem.simulatorLargeImageAlignment
import kurou.kodriver.core.designsystem.simulatorLogoImage
import kurou.kodriver.core.designsystem.simulatorPlatformIcon
import kurou.kodriver.core.designsystem.simulatorPlatformLabel

private val SimulatorCardSelectedBorderWidth = 3.dp
private val SimulatorPlatformIconSize = 18.dp
private const val SIMULATOR_CARD_LOGO_SIZE_FRACTION = 0.7f
private const val SIMULATOR_PLATFORM_CHIP_ALPHA = 0.72f
private const val SIMULATOR_CARD_SCRIM_ALPHA = 0.35f
private const val SIMULATOR_CARD_SATURATION = 0.45f
private const val SIMULATOR_EXPANDED_SCRIM_ALPHA = 0.85f
private const val SIMULATOR_ROTATED_LOGO_DEGREES = -90f

/** 選択中は画像・対応OS・名前を大きく表示し、それ以外は暗くしたロゴだけを表示するカード。 */
@Composable
internal fun SimulatorCard(
    simulatorId: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val displayName = simulatorDisplayName(simulatorId)
    Card(
        onClick = onClick,
        modifier =
            modifier
                .testTag("simulatorCard_$simulatorId")
                .semantics {
                    this.selected = selected
                    // 選択中は、対応OSも読み上げられるようにカード内の文字をそのまま使う
                    if (!selected) contentDescription = displayName
                },
        shape = if (selected) MaterialTheme.shapes.extraLarge else MaterialTheme.shapes.medium,
        border =
            if (selected) {
                BorderStroke(SimulatorCardSelectedBorderWidth, simulatorAccentColor(simulatorId))
            } else {
                null
            },
        // 横向きにしたロゴ画像の余白が目立たないように黒地にする
        colors = CardDefaults.cardColors(containerColor = Color.Black),
    ) {
        if (selected) {
            SimulatorExpandedContent(simulatorId = simulatorId)
        } else {
            SimulatorCollapsedContent(simulatorId = simulatorId)
        }
    }
}

@Composable
private fun SimulatorExpandedContent(simulatorId: String) {
    Box(modifier = Modifier.fillMaxSize()) {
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
                            1f to Color.Black.copy(alpha = SIMULATOR_EXPANDED_SCRIM_ALPHA),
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

/** 縦長のカードでは、ロゴを横向きにして大きく表示する。 */
@Composable
private fun SimulatorCollapsedContent(simulatorId: String) {
    val logo = simulatorLogoImage(simulatorId)
    val dim = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(SIMULATOR_CARD_SATURATION) })
    BoxWithConstraints(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
        val rotated = maxHeight > maxWidth
        val rotation = if (rotated) Modifier.quarterTurned() else Modifier.fillMaxSize()
        // ロゴを持たないカードは背景画像自体がロゴなので、縦長のときは切り抜かずに全体を見せる
        val logoInBackground = logo == null
        Image(
            painter = simulatorCardBackgroundImage(simulatorId),
            contentDescription = null,
            contentScale = if (rotated && logoInBackground) ContentScale.Fit else ContentScale.Crop,
            alignment = simulatorLargeImageAlignment(simulatorId),
            colorFilter = dim,
            modifier = if (logoInBackground) rotation else Modifier.fillMaxSize(),
        )
        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = SIMULATOR_CARD_SCRIM_ALPHA)))
        if (logo != null) {
            Box(contentAlignment = Alignment.Center, modifier = rotation) {
                Image(
                    painter = logo,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(SIMULATOR_CARD_LOGO_SIZE_FRACTION),
                )
            }
        }
    }
}

/** 親の幅と高さを入れ替えて測り、反時計回りに90度回して親の中央へ置く。 */
private fun Modifier.quarterTurned(): Modifier =
    layout { measurable, constraints ->
        val placeable = measurable.measure(Constraints.fixed(constraints.maxHeight, constraints.maxWidth))
        layout(constraints.maxWidth, constraints.maxHeight) {
            placeable.placeWithLayer(
                x = (constraints.maxWidth - placeable.width) / 2,
                y = (constraints.maxHeight - placeable.height) / 2,
            ) { rotationZ = SIMULATOR_ROTATED_LOGO_DEGREES }
        }
    }

@Composable
private fun SimulatorPlatformChip(simulatorId: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = SIMULATOR_PLATFORM_CHIP_ALPHA))
                .padding(horizontal = KoDriverSpacing.medium, vertical = KoDriverSpacing.small),
    ) {
        Image(
            painter = simulatorPlatformIcon(simulatorId),
            contentDescription = null,
            colorFilter = ColorFilter.tint(Color.White),
            modifier = Modifier.size(SimulatorPlatformIconSize),
        )
        Spacer(modifier = Modifier.width(KoDriverSpacing.small))
        Text(
            text = simulatorPlatformLabel(simulatorId),
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
        )
    }
}
