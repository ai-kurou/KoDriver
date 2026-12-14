package kurou.kodriver.feature.othervoicedetail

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
import kurou.kodriver.domain.model.TextToSpeechVoice
import org.junit.Test

class VoicePreviewButtonScreenshotTest {
    private val voice = TextToSpeechVoice("voice-a", "音声A", "ja-JP")

    @Test
    fun `未選択の待機中`() = composeScreenshotTest { captureButton(selected = false, previewing = false) }

    @Test
    fun `未選択の試聴中`() = composeScreenshotTest { captureButton(selected = false, previewing = true) }

    @Test
    fun `選択中の待機中`() = composeScreenshotTest { captureButton(selected = true, previewing = false) }

    @Test
    fun `選択中の試聴中`() = composeScreenshotTest { captureButton(selected = true, previewing = true) }

    private fun DesktopComposeUiTest.captureButton(
        selected: Boolean,
        previewing: Boolean,
    ) {
        setContent {
            KoDriverTheme {
                Surface {
                    Box(modifier = Modifier.requiredSize(96.dp, 96.dp).padding(22.dp)) {
                        VoicePreviewButton(voice = voice, selected = selected, previewing = previewing, onClick = {})
                    }
                }
            }
        }
        onRoot().captureRoboImage()
    }
}
