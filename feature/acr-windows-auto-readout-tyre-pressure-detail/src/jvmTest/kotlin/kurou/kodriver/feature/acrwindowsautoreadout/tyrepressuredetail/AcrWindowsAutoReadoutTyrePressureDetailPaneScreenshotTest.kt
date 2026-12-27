package kurou.kodriver.feature.acrwindowsautoreadout.tyrepressuredetail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import kurou.kodriver.buildlogic.screenshottest.captureRoboImage
import kurou.kodriver.buildlogic.screenshottest.composeScreenshotTest
import kurou.kodriver.core.designsystem.KoDriverTheme
import org.junit.Test

class AcrWindowsAutoReadoutTyrePressureDetailPaneScreenshotTest {
    // 撮影ウィンドウの高さ（1080dp）には収まらないため、スクロール位置を変えて分けて撮る。
    @Test
    fun `スマホ幅の先頭`() = captureSmartphone()

    @Test
    fun `スマホ幅の下端`() = captureSmartphone(scrollToBottom = true)

    @Test
    fun `デフォルト`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(1560.dp, 1080.dp)) {
                            AcrWindowsAutoReadoutTyrePressureDetailPaneContent(
                                uiState =
                                    AcrWindowsAutoReadoutTyrePressureDetailUiState(
                                        isTextToSpeechAvailable = true,
                                    ),
                            )
                        }
                    }
                }
            }
            onRoot().captureRoboImage()
        }

    @Test
    fun `TTS利用不可`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(1560.dp, 1080.dp)) {
                            AcrWindowsAutoReadoutTyrePressureDetailPaneContent(
                                uiState = AcrWindowsAutoReadoutTyrePressureDetailUiState(),
                            )
                        }
                    }
                }
            }
            onRoot().captureRoboImage()
        }

    private fun captureSmartphone(scrollToBottom: Boolean = false) =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(360.dp, 1080.dp)) {
                            AcrWindowsAutoReadoutTyrePressureDetailPaneContent(
                                uiState =
                                    AcrWindowsAutoReadoutTyrePressureDetailUiState(
                                        isTextToSpeechAvailable = true,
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

private const val SCROLL_TO_BOTTOM_SWIPE_COUNT = 8
