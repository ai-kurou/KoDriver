package kurou.kodriver.feature.lmuwindowsautoreadout.brakeweardetail

import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.domain.engine.LmuWindowsBrakeWearLow
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_BRAKE_WEAR_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.formatLmuWindowsBrakeWearWarningReadoutText
import kurou.kodriver.domain.model.WheelIndex
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

class LmuWindowsAutoReadoutBrakeWearDetailPaneNarratedTextConsistencyTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `既定文言の入力欄とイベントの輪名と残量の置換が一致する`() {
        rule.setContent {
            KoDriverTheme {
                LmuWindowsAutoReadoutBrakeWearDetailPaneContent(
                    uiState = LmuWindowsAutoReadoutBrakeWearDetailUiState(isTextToSpeechAvailable = true),
                )
            }
        }
        rule.onNode(hasSetTextAction()).assertTextContains(LMU_WINDOWS_BRAKE_WEAR_READOUT_TEXT_DEFAULT)
        assertEquals(
            formatLmuWindowsBrakeWearWarningReadoutText(
                LMU_WINDOWS_BRAKE_WEAR_READOUT_TEXT_DEFAULT,
                WheelIndex.FRONT_LEFT,
                20,
            ),
            LmuWindowsBrakeWearLow(20, WheelIndex.FRONT_LEFT).narratedText,
        )
    }
}
