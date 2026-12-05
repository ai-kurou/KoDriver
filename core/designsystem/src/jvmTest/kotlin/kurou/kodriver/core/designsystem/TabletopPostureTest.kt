package kurou.kodriver.core.designsystem

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.HingeInfo
import androidx.compose.material3.adaptive.Posture
import androidx.compose.ui.geometry.Rect
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
class TabletopPostureTest {
    @Test
    fun `テーブルトップ姿勢で分離する水平ヒンジが無い場合はnullを返す`() {
        listOf(
            Posture(isTabletop = false, hingeList = listOf(horizontalSeparatingHinge(top = 400f))),
            Posture(isTabletop = true, hingeList = emptyList()),
            Posture(
                isTabletop = true,
                hingeList = listOf(horizontalSeparatingHinge(top = 400f, isSeparating = false)),
            ),
            Posture(
                isTabletop = true,
                hingeList = listOf(horizontalSeparatingHinge(top = 400f, isVertical = true)),
            ),
        ).forEachIndexed { index, posture -> assertNull(posture.tabletopTopPaneHeightPx(), "ケース$index") }
    }

    @Test
    fun `テーブルトップ姿勢で分離する水平ヒンジがある場合は最初に見つかったヒンジ上端のpxを返す`() {
        val single = Posture(isTabletop = true, hingeList = listOf(horizontalSeparatingHinge(top = 400f)))
        val multiple =
            Posture(
                isTabletop = true,
                hingeList =
                    listOf(
                        horizontalSeparatingHinge(top = 400f, isVertical = true),
                        horizontalSeparatingHinge(top = 500f),
                        horizontalSeparatingHinge(top = 600f),
                    ),
            )

        assertEquals(400f, single.tabletopTopPaneHeightPx(), "ヒンジ1つ")
        assertEquals(500f, multiple.tabletopTopPaneHeightPx(), "複数ヒンジ")
    }

    @Test
    fun `shouldCollapseDetailPaneがtrueになる姿勢`() {
        listOf(
            Posture(isTabletop = true, hingeList = emptyList()),
            Posture(isTabletop = false, hingeList = listOf(verticalSeparatingHinge(isFlat = false))),
        ).forEachIndexed { index, posture -> assertTrue(posture.shouldCollapseDetailPane, "ケース$index") }
    }

    @Test
    fun `shouldCollapseDetailPaneがfalseになる姿勢`() {
        listOf(
            Posture(isTabletop = false, hingeList = emptyList()),
            Posture(isTabletop = false, hingeList = listOf(verticalSeparatingHinge(isFlat = true))),
            Posture(
                isTabletop = false,
                hingeList = listOf(verticalSeparatingHinge(isFlat = false, isSeparating = false)),
            ),
        ).forEachIndexed { index, posture -> assertFalse(posture.shouldCollapseDetailPane, "ケース$index") }
    }

    private fun verticalSeparatingHinge(
        isFlat: Boolean,
        isSeparating: Boolean = true,
    ): HingeInfo =
        HingeInfo(
            bounds = Rect(left = 400f, top = 0f, right = 420f, bottom = 800f),
            isFlat = isFlat,
            isVertical = true,
            isSeparating = isSeparating,
            isOccluding = false,
        )

    private fun horizontalSeparatingHinge(
        top: Float,
        isVertical: Boolean = false,
        isSeparating: Boolean = true,
    ): HingeInfo =
        HingeInfo(
            bounds = Rect(left = 0f, top = top, right = 800f, bottom = top + 20f),
            isFlat = true,
            isVertical = isVertical,
            isSeparating = isSeparating,
            isOccluding = false,
        )
}
