package kurou.kodriver.core.designsystem

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class Gt7Ps5PcAudioHintTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `デスクトップ版でGT7を選択しているときだけ表示対象になる`() {
        assertTrue(shouldShowGt7Ps5PcAudioHint("gt7_ps5"))
        assertFalse(shouldShowGt7Ps5PcAudioHint("lmu_windows"))
    }

    @Test
    fun `マイクの案内は指定したときだけ表示する`() {
        var showsMicrophoneNote by mutableStateOf(false)
        composeRule.setContent { Gt7Ps5PcAudioHint(showsMicrophoneNote = showsMicrophoneNote) }

        composeRule.onNodeWithText("読み上げ音声はWindows PCから再生されます。PS5からは再生されません。").assertExists()
        composeRule.onNodeWithText("呼びかけはPCのマイクで認識します。PS5側のマイクは使われません。").assertDoesNotExist()

        showsMicrophoneNote = true

        composeRule.onNodeWithText("呼びかけはPCのマイクで認識します。PS5側のマイクは使われません。").assertExists()
    }
}
