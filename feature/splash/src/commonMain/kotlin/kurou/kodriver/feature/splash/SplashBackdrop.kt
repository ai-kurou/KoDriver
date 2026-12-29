package kurou.kodriver.feature.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kurou.kodriver.core.designsystem.ReadoutBackground
import kurou.kodriver.core.designsystem.bottomAlignedBackgroundImage
import kurou.kodriver.core.designsystem.rightAlignedBackgroundImage
import kurou.kodriver.feature.splash.generated.resources.Res
import kurou.kodriver.feature.splash.generated.resources.app_icon
import org.jetbrains.compose.resources.painterResource

/** 光の帯の幅の、画面幅に対する割合。 */
internal const val SHINE_BAND_WIDTH_FRACTION = 0.45f

/** 光の帯が最も濃いところの不透明度。 */
internal const val SHINE_PEAK_ALPHA = 0.35f

/** 光の帯の傾きを決める、グラデーション終点の y 座標の画面高さに対する割合。 */
private const val SHINE_BAND_SLANT_FRACTION = 0.5f

/** スプラッシュに表示するアプリアイコンの標準の大きさ。 */
internal val SplashAppIconSize: Dp = 144.dp

/**
 * 光の帯の中心の x 座標（px）を返す。[progress] が 0 のとき帯は画面の左外、1 のとき右外にあり、
 * 画面全体を左から右へ横切る。drawWithContent 内はユニットテストできないため切り出している。
 *
 * 帯は斜め（グラデーションの終点が [height] × [slantFraction] だけ下）なので、画面の角でも
 * 両端で光が残らないよう、斜めの分（角をグラデーションの向きへ射影した長さ）を移動量に含める。
 */
internal fun shineBandCenter(
    progress: Float,
    width: Float,
    height: Float,
    bandWidth: Float,
    slantFraction: Float,
): Float {
    val pad = 1.5f * bandWidth + slantFraction * height * height / bandWidth
    return -pad + (width + 2f * pad) * progress
}

/**
 * 光が画面を横切る演出の描画。[progress] が 0 以下または 1 以上のときは何も描かない。
 * 帯は斜めのグラデーションで、色は [color] を中央で [SHINE_PEAK_ALPHA] まで濃くする。
 */
private fun Modifier.shine(
    progress: Float,
    color: Color,
): Modifier =
    drawWithContent {
        drawContent()
        if (progress > 0f && progress < 1f) {
            val bandWidth = size.width * SHINE_BAND_WIDTH_FRACTION
            val center = shineBandCenter(progress, size.width, size.height, bandWidth, SHINE_BAND_SLANT_FRACTION)
            drawRect(
                brush =
                    Brush.linearGradient(
                        colors =
                            listOf(
                                Color.Transparent,
                                color.copy(alpha = SHINE_PEAK_ALPHA),
                                Color.Transparent,
                            ),
                        start = Offset(center - bandWidth / 2f, 0f),
                        end = Offset(center + bandWidth / 2f, size.height * SHINE_BAND_SLANT_FRACTION),
                    ),
            )
        }
    }

/** 写真の置き方を [portrait] で切り替える。縦長のときは下端に置いて上へ、横長のときは右側に置いて左へ溶かす。 */
private fun Modifier.photoBackground(
    portrait: Boolean,
    photo: Painter,
    fadeColor: Color,
): Modifier =
    if (portrait) {
        bottomAlignedBackgroundImage(photo, fadeColor)
    } else {
        rightAlignedBackgroundImage(photo, fadeColor, fillHeight = true)
    }

/**
 * スプラッシュ画面の背景。自己ベストラップの写真を右側に置いて左へ背景色へ溶かし、その上に光の帯を重ねる。
 * [shineProgress]（0〜1）は光の位置で、範囲外のときは光を描かない。[portrait] が true のときは写真を下端に置いて上へ溶かす（縦長の画面向け）。
 * [content] は背景の上に重ねる。
 * [backgroundAlpha] を 1 未満にすると、下地の色と写真を1枚にまとめたうえで透けさせる（[content] と光の帯は透けない）。
 * デスクトップと Android のスプラッシュで共通に使う。
 */
@Composable
internal fun SplashBackdrop(
    shineProgress: Float,
    modifier: Modifier = Modifier,
    portrait: Boolean = false,
    backgroundAlpha: Float = 1f,
    content: @Composable BoxScope.() -> Unit,
) {
    val surface = MaterialTheme.colorScheme.surface
    val photo = painterResource(ReadoutBackground.BEST_LAP.drawable)
    Box(
        modifier =
            modifier
                .fillMaxSize()
                .shine(shineProgress, MaterialTheme.colorScheme.primary),
    ) {
        // 写真とグラデーションを別々に透けさせると場所ごとに透け方が変わるため、1枚のレイヤーに描いてから透けさせる。
        Box(
            modifier =
                Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        alpha = backgroundAlpha
                        if (backgroundAlpha < 1f) compositingStrategy = CompositingStrategy.Offscreen
                    }.then(if (backgroundAlpha < 1f) Modifier.background(surface) else Modifier)
                    .photoBackground(portrait, photo, surface),
        )
        content()
    }
}

/** スプラッシュに表示するアプリアイコン。大きさは [size] で変えられる。 */
@Composable
internal fun SplashAppIcon(
    modifier: Modifier = Modifier,
    size: Dp = SplashAppIconSize,
) {
    Image(
        painter = painterResource(Res.drawable.app_icon),
        contentDescription = "KoDriver",
        modifier = modifier.size(size),
    )
}
