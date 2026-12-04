package kurou.kodriver.feature.speechrecognition

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import kurou.kodriver.core.designsystem.KoDriverTheme
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertTrue

class SpeechRecognitionChipMorphTest {
    @get:Rule
    val rule = createComposeRule()

    /** 背景と異なる画素の数。円より星形のほうが小さいので、変形が進むほど減る。 */
    private fun filledPixelCount(): Int {
        val pixels = rule.onRoot().captureToImage().toPixelMap()
        val background = pixels[0, 0]
        return (0 until pixels.width).sumOf { x -> (0 until pixels.height).count { y -> pixels[x, y] != background } }
    }

    @Test
    fun `コマンド待ちに入ると円から星形へ途中の形を経て変形する`() {
        val uiState =
            mutableStateOf(SpeechRecognitionUiState(enabled = true, status = SpeechRecognitionStatus.Listening))
        rule.setContent { KoDriverTheme { SpeechRecognitionChip(uiState = uiState.value) } }
        rule.waitForIdle()
        val circle = filledPixelCount()

        rule.mainClock.autoAdvance = false
        uiState.value = SpeechRecognitionUiState(enabled = true, status = SpeechRecognitionStatus.CommandWaiting)
        rule.mainClock.advanceTimeByFrame()
        rule.mainClock.advanceTimeByFrame()
        rule.mainClock.advanceTimeBy(60)
        val morphing = filledPixelCount()
        rule.mainClock.advanceTimeBy(1_000)
        val star = filledPixelCount()

        assertTrue(star < morphing && morphing < circle, "circle=$circle morphing=$morphing star=$star")
    }
}
