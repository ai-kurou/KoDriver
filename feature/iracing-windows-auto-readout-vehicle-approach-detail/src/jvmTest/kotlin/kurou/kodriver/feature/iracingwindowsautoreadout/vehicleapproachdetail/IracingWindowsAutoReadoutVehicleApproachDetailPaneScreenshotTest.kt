package kurou.kodriver.feature.iracingwindowsautoreadout.vehicleapproachdetail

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

class IracingWindowsAutoReadoutVehicleApproachDetailPaneScreenshotTest {
    private fun capture(
        uiState: IracingWindowsAutoReadoutVehicleApproachDetailUiState,
        scrollToBottom: Boolean = false,
    ) = composeScreenshotTest {
        setContent {
            KoDriverTheme {
                Surface {
                    Box(modifier = Modifier.requiredSize(1560.dp, 1080.dp)) {
                        IracingWindowsAutoReadoutVehicleApproachDetailPaneContent(uiState = uiState)
                    }
                }
            }
        }
        if (scrollToBottom) {
            onAllNodes(hasScrollAction()).onFirst().performTouchInput { repeat(5) { swipeUp() } }
        }
        onRoot().captureRoboImage()
    }

    private val available = IracingWindowsAutoReadoutVehicleApproachDetailUiState(isTextToSpeechAvailable = true)

    @Test
    fun `デフォルト`() = capture(available)

    @Test
    fun `デフォルト 最下部までスクロール`() = capture(available, scrollToBottom = true)

    @Test
    fun `TTS利用不可`() = capture(IracingWindowsAutoReadoutVehicleApproachDetailUiState())
}
