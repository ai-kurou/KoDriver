package kurou.kodriver.feature.otherlist

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Rule
import org.junit.Test

class OtherListPaneVoiceSpeedTest {
    @get:Rule
    val rule = createComposeRule()

    private val onItemClick: (OtherListItemType) -> Unit = mockk()

    @Test
    fun `読み上げ設定に既定速度を表示しタップすると選択を通知する`() {
        every { onItemClick(OtherListItemType.VoiceSpeed) } returns Unit
        setPane(OtherListUiState(items = listOf(OtherListItemType.VoiceSpeed)))

        rule.onNodeWithText("読み上げ設定").assertIsDisplayed()
        rule.onNodeWithText("1.0倍").assertIsDisplayed()
        rule
            .onNodeWithText("読み上げ速度")
            .assertIsDisplayed()
            .assertIsNotSelected()
            .performClick()
        rule.onNodeWithText("読み上げ速度").assertIsNotSelected()

        verify(exactly = 1) { onItemClick(OtherListItemType.VoiceSpeed) }
        confirmVerified(onItemClick)
    }

    @Test
    fun `保存済み速度を小数1桁に丸めて表示する`() {
        val uiStates =
            listOf(
                OtherListUiState(items = listOf(OtherListItemType.VoiceSpeed), voiceSpeed = 1.26f),
                OtherListUiState(items = listOf(OtherListItemType.VoiceSpeed), voiceSpeed = 2f),
            )
        val expectedLabels =
            listOf(
                "1.3倍",
                "2.0倍",
            )
        val caseIndex = setPaneCases(uiStates)
        expectedLabels.forEachIndexed { index, label ->
            rule.runOnIdle { caseIndex.value = index }
            rule.onNodeWithText(label).assertIsDisplayed()
        }
        confirmVerified(onItemClick)
    }

    @Test
    fun `選択された読み上げ速度を強調する`() {
        setPane(
            OtherListUiState(
                items = listOf(OtherListItemType.VoiceSpeed),
                selectedItem = OtherListItemType.VoiceSpeed,
            ),
        )

        rule.onNodeWithText("読み上げ速度").assertIsSelected()
        confirmVerified(onItemClick)
    }

    private fun setPane(uiState: OtherListUiState) {
        rule.setContent {
            OtherListPane(
                uiState = uiState,
                onItemClick = onItemClick,
                onOverlayVisibleChange = {},
                onKeepScreenOnChange = {},
                onDynamicColorEnabledChange = {},
                onHapticFeedbackEnabledChange = {},
                onStartupEnabledChange = {},
                onAutoSwitchSimulatorEnabledChange = {},
            )
        }
    }

    /** ケースごとに Pane を作り直し、表示状態を検証できるよう key で区切る */
    private fun setPaneCases(uiStates: List<OtherListUiState>): MutableState<Int> {
        val caseIndex = mutableStateOf(0)
        rule.setContent {
            key(caseIndex.value) {
                OtherListPane(
                    uiState = uiStates[caseIndex.value],
                    onItemClick = onItemClick,
                    onOverlayVisibleChange = {},
                    onKeepScreenOnChange = {},
                    onDynamicColorEnabledChange = {},
                    onHapticFeedbackEnabledChange = {},
                    onStartupEnabledChange = {},
                    onAutoSwitchSimulatorEnabledChange = {},
                )
            }
        }
        return caseIndex
    }
}
