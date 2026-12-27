package kurou.kodriver.feature.iracingwindowsautoreadout.enginewarningdetail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import kurou.kodriver.buildlogic.screenshottest.captureRoboImage
import kurou.kodriver.buildlogic.screenshottest.composeScreenshotTest
import kurou.kodriver.core.designsystem.KoDriverTheme
import org.junit.Test

class IracingWindowsAutoReadoutEngineWarningDetailPaneScreenshotTest {
    @Test
    fun `デフォルト`() =
        composeScreenshotTest {
            capturePane(IracingWindowsAutoReadoutEngineWarningDetailUiState(isTextToSpeechAvailable = true))
        }

    @Test
    fun `TTS利用不可`() =
        composeScreenshotTest {
            capturePane(IracingWindowsAutoReadoutEngineWarningDetailUiState())
        }

    private fun DesktopComposeUiTest.capturePane(uiState: IracingWindowsAutoReadoutEngineWarningDetailUiState) {
        setContent {
            KoDriverTheme {
                Surface {
                    Box(modifier = Modifier.requiredSize(1560.dp, 1080.dp)) {
                        IracingWindowsAutoReadoutEngineWarningDetailPaneContent(uiState = uiState)
                    }
                }
            }
        }
        onRoot().captureRoboImage()
    }
}
