package kurou.kodriver.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.HingeInfo
import androidx.compose.material3.adaptive.Posture
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
class TabletopPostureLayoutTest {
    @get:Rule
    val rule = createComposeRule()

    private var childSize = IntSize.Zero
    private var childPosition = Offset.Unspecified

    @Test
    fun `テーブルトップ姿勢でない場合は子の高さを制限しない`() {
        setContent(tabletopPosture().copy(isTabletop = false), parentMinHeight = 0, parentMaxHeight = 1000)

        assertEquals(1000, childSize.height)
    }

    @Test
    fun `テーブルトップ姿勢でもヒンジ情報が無い場合は子の高さを制限しない`() {
        setContent(Posture(isTabletop = true, hingeList = emptyList()), parentMinHeight = 0, parentMaxHeight = 1000)

        assertEquals(1000, childSize.height)
    }

    @Test
    fun `テーブルトップ姿勢で子が最大まで広がる場合はヒンジ上端の高さちょうどになる`() {
        setContent(tabletopPosture(), parentMinHeight = 0, parentMaxHeight = 1000)

        assertEquals(400, childSize.height)
        assertEquals(1000, childSize.width)
    }

    @Test
    fun `親の最大の高さがヒンジ上端より小さい場合は親の最大の高さに収まる`() {
        setContent(tabletopPosture(), parentMinHeight = 0, parentMaxHeight = 300)

        assertEquals(300, childSize.height)
    }

    @Test
    fun `親の最小の高さが画面いっぱいに固定されていてもヒンジ上端の高さになる`() {
        setContent(tabletopPosture(), parentMinHeight = 1000, parentMaxHeight = 1000)

        assertEquals(400, childSize.height)
    }

    @Test
    fun `ヒンジ上端より小さい固定サイズの子は元のサイズのままになる`() {
        setContent(
            tabletopPosture(),
            parentMinHeight = 0,
            parentMaxHeight = 1000,
            childModifier = Modifier.fixedPxSize(width = 200, height = 100),
        )

        assertEquals(IntSize(200, 100), childSize)
    }

    @Test
    fun `子は左上に配置される`() {
        setContent(tabletopPosture(), parentMinHeight = 0, parentMaxHeight = 1000)

        assertEquals(Offset.Zero, childPosition)
    }

    private fun setContent(
        posture: Posture,
        parentMinHeight: Int,
        parentMaxHeight: Int,
        childModifier: Modifier = Modifier.fillMaxSize(),
    ) {
        rule.setContent {
            Box(
                propagateMinConstraints = true,
                modifier =
                    Modifier.layout { measurable, _ ->
                        val placeable =
                            measurable.measure(
                                Constraints(
                                    minWidth = 0,
                                    maxWidth = 1000,
                                    minHeight = parentMinHeight,
                                    maxHeight = parentMaxHeight,
                                ),
                            )
                        layout(placeable.width, placeable.height) { placeable.place(0, 0) }
                    },
            ) {
                Box(
                    modifier =
                        Modifier
                            .constrainToTabletopTopPane(posture)
                            .then(childModifier)
                            .onGloballyPositioned {
                                childSize = it.size
                                childPosition = it.positionInParent()
                            },
                )
            }
        }
        rule.waitForIdle()
    }

    private fun Modifier.fixedPxSize(
        width: Int,
        height: Int,
    ): Modifier =
        layout { measurable, _ ->
            val placeable = measurable.measure(Constraints.fixed(width, height))
            layout(placeable.width, placeable.height) { placeable.place(0, 0) }
        }

    private fun tabletopPosture(top: Float = 400f): Posture =
        Posture(
            isTabletop = true,
            hingeList =
                listOf(
                    HingeInfo(
                        bounds = Rect(left = 0f, top = top, right = 800f, bottom = top + 20f),
                        isFlat = true,
                        isVertical = false,
                        isSeparating = true,
                        isOccluding = false,
                    ),
                ),
        )

    private fun Posture.copy(isTabletop: Boolean): Posture = Posture(isTabletop = isTabletop, hingeList = hingeList)
}
