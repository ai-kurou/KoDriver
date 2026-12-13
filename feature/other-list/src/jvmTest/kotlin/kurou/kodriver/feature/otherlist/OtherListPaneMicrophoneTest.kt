package kurou.kodriver.feature.otherlist

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kurou.kodriver.domain.microphone.model.MICROPHONE_CUT_QUIET_SOUND_LEVEL_DEFAULT
import kurou.kodriver.domain.microphone.model.MICROPHONE_CUT_QUIET_SOUND_LEVEL_MIN
import org.junit.Rule
import org.junit.Test

class OtherListPaneMicrophoneTest {
    @get:Rule
    val rule = createComposeRule()

    private val onItemClick: (OtherListItemType) -> Unit = mockk()

    @Test
    fun `マイク設定カテゴリに小さい音をカットを表示する`() {
        setPane()

        rule.onNodeWithText("マイク設定").assertIsDisplayed()
        rule
            .onNodeWithText("小さい音をカット")
            .assertIsDisplayed()
            .assertHasClickAction()
            .assertIsNotSelected()
        confirmVerified(onItemClick)
    }

    @Test
    fun `小さい音をカットをクリックすると選択を通知する`() {
        every { onItemClick(OtherListItemType.MicrophoneCutQuietSound) } returns Unit
        setPane()

        rule.onNodeWithText("小さい音をカット").performClick()

        verify(exactly = 1) { onItemClick(OtherListItemType.MicrophoneCutQuietSound) }
        confirmVerified(onItemClick)
    }

    @Test
    fun `保存されたレベルをサブ項目に表示する`() {
        setPane(level = 3)

        rule.onNodeWithText("レベル 3").assertIsDisplayed()
        confirmVerified(onItemClick)
    }

    @Test
    fun `レベルが最小値ならオフをサブ項目に表示する`() {
        setPane(level = MICROPHONE_CUT_QUIET_SOUND_LEVEL_MIN)

        rule.onNodeWithText("オフ（カットしない）").assertIsDisplayed()
        confirmVerified(onItemClick)
    }

    @Test
    fun `マイク設定カテゴリにウェイクワードホットキーを副テキストなしで表示する`() {
        setPane(items = listOf(OtherListItemType.WakeWordHotkey))

        rule.onNodeWithText("マイク設定").assertIsDisplayed()
        rule
            .onNodeWithText("ウェイクワードホットキー")
            .assertIsDisplayed()
            .assertHasClickAction()
            .assertIsNotSelected()
        rule.onAllNodesWithText("⚠ ホットキーが登録できていません（競合など）").assertCountEquals(0)
        confirmVerified(onItemClick)
    }

    @Test
    fun `ホットキーの登録に問題があるときは警告を副テキストに表示する`() {
        setPane(items = listOf(OtherListItemType.WakeWordHotkey), wakeWordHotkeyProblem = true)

        rule.onNodeWithText("⚠ ホットキーが登録できていません（競合など）").assertIsDisplayed()
        confirmVerified(onItemClick)
    }

    @Test
    fun `ウェイクワードホットキーをクリックすると選択を通知する`() {
        every { onItemClick(OtherListItemType.WakeWordHotkey) } returns Unit
        setPane(items = listOf(OtherListItemType.WakeWordHotkey))

        rule.onNodeWithText("ウェイクワードホットキー").performClick()

        verify(exactly = 1) { onItemClick(OtherListItemType.WakeWordHotkey) }
        confirmVerified(onItemClick)
    }

    private fun setPane(
        level: Int = MICROPHONE_CUT_QUIET_SOUND_LEVEL_DEFAULT,
        items: List<OtherListItemType> = listOf(OtherListItemType.MicrophoneCutQuietSound),
        wakeWordHotkeyProblem: Boolean = false,
    ) {
        rule.setContent {
            OtherListPane(
                uiState =
                    OtherListUiState(
                        items = items,
                        microphoneCutQuietSoundLevel = level,
                        wakeWordHotkeyProblem = wakeWordHotkeyProblem,
                    ),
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
}
