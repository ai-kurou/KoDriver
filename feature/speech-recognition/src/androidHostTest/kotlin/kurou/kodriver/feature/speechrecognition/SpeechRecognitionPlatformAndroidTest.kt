@file:Suppress("FunctionNaming")

package kurou.kodriver.feature.speechrecognition

import org.junit.Test
import kotlin.test.assertTrue

class SpeechRecognitionPlatformAndroidTest {
    @Test
    fun `見えなくなると聞き取りを止める判定がAndroidではtrueになる`() {
        assertTrue(isSpeechRecognitionStoppedInBackgroundOnPlatform())
    }
}
