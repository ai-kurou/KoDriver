package kurou.kodriver.core.designsystem

import androidx.compose.foundation.background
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

/** タグの左右を斜めに切り落とす水平方向の幅。 */
private val GameTagSlantWidth = 8.dp

private val GameTagTextColor = Color(0xFF0B0D12)

private val LmuTagColor = Color(0xFFFF3B4E)
private val Gt7TagColor = Color(0xFF2F7BFF)
private val AceTagColor = Color(0xFFFFB020)
private val AcrTagColor = Color(0xFF2EE6A6)

/**
 * [simulatorId] に対応するゲームごとのタグ色を返す。未対応のIDは例外とする。
 * [simulatorId] は `kurou.kodriver.domain.model.Simulator.id` の値と一致させる必要がある。
 */
private fun gameTagColor(simulatorId: String): Color =
    when (simulatorId) {
        LMU_WINDOWS_ID -> LmuTagColor
        GT7_PS5_ID -> Gt7TagColor
        ACE_WINDOWS_ID -> AceTagColor
        ACR_WINDOWS_ID -> AcrTagColor
        else -> error("未対応のsimulatorId: $simulatorId")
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
 * シミュレーターのゲーム名を表示する、ゲームごとの色を持つレーシング風の斜めタグ。
 * 選択中は背景に埋もれないよう、グラデーションを明るくする。
 * [simulatorId] は `kurou.kodriver.domain.model.Simulator.id` の値と一致させる必要がある。
 * このモジュールは core:domain に依存しないため、型ではなく文字列IDを引数にとる。
 * [text] は表示する文字列で、省略時は [simulatorShortName]（例: "LMU (Win)"）。幅が限られる場所では短い名前を渡す。
 */
@Composable
public fun SimulatorGameTag(
    simulatorId: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    text: String = simulatorShortName(simulatorId),
) {
    val base = gameTagColor(simulatorId)
    val start = if (isSelected) lerp(base, Color.White, 0.2f) else base
    val end = lerp(base, Color.White, if (isSelected) 0.65f else 0.4f)
    Text(
        text = text,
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
