package kurou.kodriver.core.designsystem

import kotlin.test.Test
import kotlin.test.assertEquals

class ReadoutBackgroundImageTest {
    @Test
    fun `背景画像の一辺は幅基準と高さ基準の小さい方になる`() {
        // 幅基準 400 * 0.55 = 220 < 高さ基準 200 * 1.5 = 300
        assertEquals(220f, backgroundImageSide(width = 400f, height = 200f))
        // 幅基準 1200 * 0.55 = 660 > 高さ基準 200 * 1.5 = 300
        assertEquals(300f, backgroundImageSide(width = 1200f, height = 200f))
        // 幅基準 600 * 0.55 = 330 == 高さ基準 220 * 1.5 = 330
        assertEquals(330f, backgroundImageSide(width = 600f, height = 220f))
    }

    @Test
    fun `高さを埋める指定のときの一辺は描画領域の高さ以上になる`() {
        // 幅基準 720 * 0.55 = 396 < 高さ 405 のため高さまで広がる（白い帯が出ない）
        assertEquals(405f, rightAlignedBackgroundImageSide(width = 720f, height = 405f, fillHeight = true))
        // 指定なしは従来どおり幅基準の一辺
        assertEquals(396f, rightAlignedBackgroundImageSide(width = 720f, height = 405f, fillHeight = false))
        // 幅基準の一辺 220 がすでに高さ 200 以上なら、高さ指定でも変わらない
        assertEquals(220f, rightAlignedBackgroundImageSide(width = 400f, height = 200f, fillHeight = true))
    }

    @Test
    fun `背景画像が1枚の領域幅は一辺と同じになる`() {
        assertEquals(backgroundImageSide(400f, 200f), backgroundImagesWidth(400f, 200f, 1))
    }

    @Test
    fun `背景画像が複数枚の領域幅は幅基準と高さ基準の小さい方になる`() {
        // 幅基準 400 * 0.65 = 260 < 高さ基準 200 * 1.5 * 2 = 600
        assertEquals(260f, backgroundImagesWidth(400f, 200f, 2))
        // 幅基準 2000 * 0.65 = 1300 > 高さ基準 200 * 1.5 * 2 = 600
        assertEquals(600f, backgroundImagesWidth(2000f, 200f, 2))
    }

    @Test
    fun `下寄せの背景画像の一辺は幅基準と高さ基準の小さい方になる`() {
        // 幅基準 300 < 高さ基準 1000 * 0.6 = 600
        assertEquals(300f, bottomBackgroundImageSide(width = 300f, height = 1000f))
        // 幅基準 800 > 高さ基準 500 * 0.6 = 300
        assertEquals(300f, bottomBackgroundImageSide(width = 800f, height = 500f))
    }
}
