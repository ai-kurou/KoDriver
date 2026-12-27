package kurou.kodriver.feature.speechrecognitionlist

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.HingeInfo
import androidx.compose.material3.adaptive.Posture
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import kurou.kodriver.core.designsystem.KoDriverTheme
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
class SpeechRecognitionListPaneTabletopTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `テーブルトップ姿勢では一覧の下端をヒンジ上端までにする`() {
        rule.setContent {
            val hingeTopPx = with(LocalDensity.current) { 300.dp.toPx() }
            val posture =
                Posture(
                    isTabletop = true,
                    hingeList =
                        listOf(
                            HingeInfo(
                                bounds = Rect(left = 0f, top = hingeTopPx, right = 1000f, bottom = hingeTopPx),
                                isFlat = false,
                                isVertical = false,
                                isSeparating = true,
                                isOccluding = false,
                            ),
                        ),
                )
            KoDriverTheme {
                SpeechRecognitionListPaneContent(SpeechRecognitionListUiState(), windowPosture = posture)
            }
        }

        assertEquals(
            300.dp,
            rule.onNodeWithTag(SPEECH_RECOGNITION_LIST_PANE_TEST_TAG).getUnclippedBoundsInRoot().bottom,
        )
    }
}
