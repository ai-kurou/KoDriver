package kurou.kodriver.feature.iracingwindowsautoreadout.flagdetail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import kurou.kodriver.buildlogic.screenshottest.captureRoboImage
import kurou.kodriver.buildlogic.screenshottest.composeScreenshotTest
import kurou.kodriver.core.designsystem.KoDriverTheme
import org.junit.Test

class IracingWindowsAutoReadoutFlagDetailPaneScreenshotTest {
    @Test
    fun `デフォルト`() =
        composeScreenshotTest {
            captureFlagDetailPane(IracingWindowsAutoReadoutFlagDetailUiState(isTextToSpeechAvailable = true))
        }

    @Test
    fun `TTS利用不可`() =
        composeScreenshotTest {
            captureFlagDetailPane(IracingWindowsAutoReadoutFlagDetailUiState())
        }

    @Test
    fun `編集済み文言のリセットボタン表示`() =
        composeScreenshotTest {
            captureFlagDetailPane(editedUiState())
        }

    @Test
    fun `編集済み文言 最下部までスクロール`() =
        composeScreenshotTest {
            captureFlagDetailPane(editedUiState(), scrollToBottom = true)
        }

    private fun editedUiState() =
        IracingWindowsAutoReadoutFlagDetailUiState(
            enabledStates = FlagReadoutItem.entries.associate { it.key to true },
            flagTexts = FlagReadoutItem.entries.associateWith { "編集済みの読み上げ文言" },
            isTextToSpeechAvailable = true,
        )

    private fun DesktopComposeUiTest.captureFlagDetailPane(
        uiState: IracingWindowsAutoReadoutFlagDetailUiState,
        scrollToBottom: Boolean = false,
    ) {
        setContent {
            KoDriverTheme {
                Surface {
                    Box(modifier = Modifier.requiredSize(1560.dp, 1080.dp)) {
                        IracingWindowsAutoReadoutFlagDetailPaneContent(uiState = uiState)
                    }
                }
            }
        }
        if (scrollToBottom) {
            onNode(hasScrollAction()).performTouchInput { repeat(SCROLL_TO_BOTTOM_SWIPE_COUNT) { swipeUp() } }
        }
        onRoot().captureRoboImage()
    }
}

private const val SCROLL_TO_BOTTOM_SWIPE_COUNT = 5
