package kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kurou.kodriver.buildlogic.screenshottest.captureRoboImage
import kurou.kodriver.buildlogic.screenshottest.composeScreenshotTest
import kurou.kodriver.core.designsystem.KoDriverTheme
import org.junit.Test

class AcrWindowsAutoReadoutRemainingDistanceDetailPaneScreenshotTest {
    @Test
    fun `スマホ幅`() = capture(width = 360.dp, height = 920.dp)

    @Test
    fun `デフォルト`() = capture(width = 1560.dp, height = 640.dp)

    @Test
    fun `スマホ幅の下端`() = capture(width = 360.dp, height = 920.dp, scrollToBottom = true)

    @Test
    fun `デフォルトの下端`() = capture(width = 1560.dp, height = 640.dp, scrollToBottom = true)

    /** 1枚に収まらないため、[scrollToBottom] では末尾のコースの区切りのスライダーまでスクロールして撮影する。 */
    private fun capture(
        width: Dp,
        height: Dp,
        scrollToBottom: Boolean = false,
    ) = composeScreenshotTest {
        setContent {
            KoDriverTheme {
                Surface {
                    Box(modifier = Modifier.requiredSize(width, height)) {
                        AcrWindowsAutoReadoutRemainingDistanceDetailPaneContent()
                    }
                }
            }
        }
        if (scrollToBottom) {
            onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(2f, 2f..5f, 2))).performScrollTo()
        }
        onRoot().captureRoboImage()
    }
}
