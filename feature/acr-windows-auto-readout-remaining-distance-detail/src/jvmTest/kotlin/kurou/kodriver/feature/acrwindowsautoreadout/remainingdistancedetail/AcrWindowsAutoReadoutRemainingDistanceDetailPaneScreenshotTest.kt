package kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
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

    @Test
    fun `TTS利用不可`() = capture(width = 1560.dp, height = 640.dp, isTextToSpeechAvailable = false)

    /** 1枚に収まらないため、[scrollToBottom] では最下部までスクロールして撮影する。 */
    private fun capture(
        width: Dp,
        height: Dp,
        scrollToBottom: Boolean = false,
        isTextToSpeechAvailable: Boolean = true,
    ) = composeScreenshotTest {
        setContent {
            KoDriverTheme {
                Surface {
                    Box(modifier = Modifier.requiredSize(width, height)) {
                        AcrWindowsAutoReadoutRemainingDistanceDetailPaneContent(
                            uiState =
                                AcrWindowsAutoReadoutRemainingDistanceDetailUiState(
                                    isTextToSpeechAvailable = isTextToSpeechAvailable,
                                ),
                        )
                    }
                }
            }
        }
        if (scrollToBottom) {
            onAllNodes(
                hasScrollAction(),
            ).onFirst().performTouchInput { repeat(SCROLL_TO_BOTTOM_SWIPE_COUNT) { swipeUp() } }
        }
        onRoot().captureRoboImage()
    }
}

private const val SCROLL_TO_BOTTOM_SWIPE_COUNT = 5
