package kurou.kodriver.feature.otherlist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.FlexBox
import androidx.compose.foundation.layout.FlexBoxConfig
import androidx.compose.foundation.layout.FlexWrap
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.koDriverTagTextStyle
import kurou.kodriver.core.designsystem.simulatorShortName
import kurou.kodriver.domain.model.Simulator

/**
 * [simulators] のゲーム名タグを指定された順に左から右へ横に並べ、幅が足りなければ折り返す。
 * 対象ゲームは数件の固定リストのため、ImmutableList化のコストに見合わない。
 */
@Suppress("UnstableCollections")
@Composable
internal fun OtherListGameTags(
    simulators: List<Simulator>,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
) {
    FlexBox(
        modifier = modifier.padding(top = KoDriverSpacing.extraSmall),
        config =
            FlexBoxConfig {
                wrap(FlexWrap.Wrap)
                gap(KoDriverSpacing.extraSmall)
            },
    ) {
        simulators.forEach { simulator ->
            OtherListGameTag(simulator = simulator, isSelected = isSelected)
        }
    }
}

/** タグの左右を斜めに切り落とす水平方向の幅。 */
private val GameTagSlantWidth = 8.dp

private val GameTagTextColor = Color(0xFF0B0D12)

private val LmuTagColor = Color(0xFFFF3B4E)
private val Gt7TagColor = Color(0xFF2F7BFF)
private val AceTagColor = Color(0xFFFFB020)
private val AcrTagColor = Color(0xFF2EE6A6)

private fun gameTagColor(simulator: Simulator): Color =
    when (simulator) {
        Simulator.LmuWindows -> LmuTagColor
        Simulator.Gt7Ps5 -> Gt7TagColor
        Simulator.AceWindows -> AceTagColor
        Simulator.AcrWindows -> AcrTagColor
    }

/** 左右の辺を平行四辺形のように斜めに切り落とした形状。 */
private class SlantedTagShape(
    private val slantWidth: Dp,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val slant = with(density) { slantWidth.toPx() }.coerceAtMost(size.width / 2)
        return Outline.Generic(
            Path().apply {
                moveTo(slant, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width - slant, size.height)
                lineTo(0f, size.height)
                close()
            },
        )
    }
}

/**
 * OtherList の項目が対象とするゲーム名を表示する、ゲームごとの色を持つレーシング風の斜めタグ。
 * 選択中の項目では背景に埋もれないよう、グラデーションを明るくする。
 */
@Composable
internal fun OtherListGameTag(
    simulator: Simulator,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
) {
    val base = gameTagColor(simulator)
    val start = if (isSelected) lerp(base, Color.White, 0.2f) else base
    val end = lerp(base, Color.White, if (isSelected) 0.65f else 0.4f)
    Text(
        text = simulatorShortName(simulator.id),
        style = koDriverTagTextStyle(),
        fontStyle = FontStyle.Italic,
        color = GameTagTextColor,
        textAlign = TextAlign.Center,
        maxLines = 1,
        softWrap = false,
        modifier =
            modifier
                .widthIn(min = 60.dp)
                .clip(SlantedTagShape(GameTagSlantWidth))
                .background(Brush.horizontalGradient(listOf(start, end)))
                .padding(
                    horizontal = GameTagSlantWidth + KoDriverSpacing.extraSmall,
                    vertical = KoDriverSpacing.extraSmall,
                ),
    )
}
