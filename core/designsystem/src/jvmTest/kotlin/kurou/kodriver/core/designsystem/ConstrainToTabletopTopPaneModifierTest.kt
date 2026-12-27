package kurou.kodriver.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.HingeInfo
import androidx.compose.material3.adaptive.Posture
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertTopPositionInRootIsEqualTo
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
class ConstrainToTabletopTopPaneModifierTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `祖先がfillMaxSizeで高さをtightに固定していてもヒンジ上端までコンテンツの高さを縮める`() {
        val hingeTopDp = 100.dp
        rule.setContent {
            val hingeTopPx = with(androidx.compose.ui.platform.LocalDensity.current) { hingeTopDp.toPx() }
            val posture =
                Posture(
                    isTabletop = true,
                    hingeList =
                        listOf(
                            HingeInfo(
                                bounds = Rect(left = 0f, top = hingeTopPx, right = 300f, bottom = hingeTopPx + 20f),
                                isFlat = true,
                                isVertical = false,
                                isSeparating = true,
                                isOccluding = false,
                            ),
                        ),
                )
            // 祖先の fillMaxSize() が親の高さをそのまま子へ tight な制約として伝えるケースを再現する。
            Box(modifier = Modifier.size(width = 300.dp, height = 300.dp)) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .constrainToTabletopTopPane(posture)
                                .testTag("tabletopTopPane"),
                    ) {
                        Box(modifier = Modifier.fillMaxSize().background(Color.Red))
                    }
                }
            }
        }

        rule
            .onNodeWithTag("tabletopTopPane")
            .assertHeightIsEqualTo(hingeTopDp)
            .assertTopPositionInRootIsEqualTo(0.dp)
    }

    @Test
    fun `開始位置がずれた配置やヒンジの移動でも下端をヒンジ上端に合わせる`() {
        var hingeTop by mutableStateOf(100.dp)
        var offsetTop by mutableStateOf(40.dp)
        rule.setContent {
            val hingeTopPx = with(LocalDensity.current) { hingeTop.toPx() }
            Column(modifier = Modifier.size(width = 300.dp, height = 300.dp)) {
                Spacer(modifier = Modifier.height(offsetTop))
                Box(
                    modifier =
                        Modifier
                            .constrainToTabletopTopPane(tabletopPosture(hingeTopPx))
                            .fillMaxSize()
                            .testTag("tabletopTopPane"),
                )
            }
        }

        rule.onNodeWithTag("tabletopTopPane").assertHeightIsEqualTo(60.dp)

        hingeTop = 150.dp
        rule.onNodeWithTag("tabletopTopPane").assertHeightIsEqualTo(110.dp)

        offsetTop = 70.dp
        rule.onNodeWithTag("tabletopTopPane").assertHeightIsEqualTo(80.dp)

        // 開始位置がヒンジより下の場合は、内容が消えないよう制限しない
        offsetTop = 200.dp
        rule.onNodeWithTag("tabletopTopPane").assertHeightIsEqualTo(100.dp)
    }

    private fun tabletopPosture(hingeTopPx: Float) =
        Posture(
            isTabletop = true,
            hingeList =
                listOf(
                    HingeInfo(
                        bounds = Rect(left = 0f, top = hingeTopPx, right = 300f, bottom = hingeTopPx + 20f),
                        isFlat = true,
                        isVertical = false,
                        isSeparating = true,
                        isOccluding = false,
                    ),
                ),
        )
}
