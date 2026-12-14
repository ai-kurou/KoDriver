package kurou.kodriver.feature.otherfeedbackdetail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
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

class FeedbackSendButtonScreenshotTest {
    private val sendable = OtherFeedbackDetailUiState(message = "本文", name = "名前", email = "a@example.com")

    @Test
    fun `送信可能`() = composeScreenshotTest { captureButton(sendable) }

    @Test
    fun `送信不可`() = composeScreenshotTest { captureButton(OtherFeedbackDetailUiState()) }

    @Test
    fun `送信中`() = composeScreenshotTest { captureButton(sendable.copy(sendStatus = FeedbackSendStatus.Sending)) }

    private fun DesktopComposeUiTest.captureButton(uiState: OtherFeedbackDetailUiState) {
        mainClock.autoAdvance = false
        setContent {
            KoDriverTheme {
                Surface {
                    Box(modifier = Modifier.requiredSize(240.dp, 96.dp).padding(22.dp)) {
                        FeedbackSendButton(uiState = uiState, onSend = {})
                    }
                }
            }
        }
        onRoot().captureRoboImage()
    }
}
