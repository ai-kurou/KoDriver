package kurou.kodriver.core.designsystem

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.HingeInfo
import androidx.compose.material3.adaptive.Posture
import androidx.compose.material3.adaptive.layout.PaneScaffoldDirective
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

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
    fun `singlePaneIfTabletopはテーブルトップ姿勢のときだけ1ペインにする`() {
        val directive =
            PaneScaffoldDirective(
                maxHorizontalPartitions = 2,
                horizontalPartitionSpacerSize = 0.dp,
                maxVerticalPartitions = 1,
                verticalPartitionSpacerSize = 0.dp,
                defaultPanePreferredWidth = 360.dp,
                excludedBounds = emptyList(),
            )
        val halfOpenedVerticalHinge = Posture(hingeList = listOf(verticalSeparatingHinge(isFlat = false)))

        assertEquals(1, directive.singlePaneIfTabletop(Posture(isTabletop = true)).maxHorizontalPartitions)
        assertEquals(2, directive.singlePaneIfTabletop(halfOpenedVerticalHinge).maxHorizontalPartitions)
    }

    private fun verticalSeparatingHinge(isFlat: Boolean): HingeInfo =
        HingeInfo(
            bounds = Rect(left = 400f, top = 0f, right = 420f, bottom = 800f),
            isFlat = isFlat,
            isVertical = true,
            isSeparating = true,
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
