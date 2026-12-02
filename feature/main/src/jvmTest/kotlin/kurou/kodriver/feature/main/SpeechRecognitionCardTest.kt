package kurou.kodriver.feature.main

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.domain.util.SPEECH_RECOGNITION_CORRECTIONS
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

class SpeechRecognitionCardTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `停止中は停止中を表示しスイッチは置かない`() {
        rule.setContent {
            KoDriverTheme {
                SpeechRecognitionCard(
                    uiState = SpeechRecognitionUiState(),
                    onDeviceMenuOpen = {},
                    onDeviceSelected = {},
                )
            }
        }

        rule.onNodeWithText("音声認識").assertExists()
        rule.onNodeWithText("停止中").assertExists()
        rule.onNodeWithContentDescription("音声認識の聞き取りを切り替え").assertDoesNotExist()
    }

    @Test
    fun `停止中は始め方の案内を表示し停止中以外では表示しない`() {
        val status = mutableStateOf(SpeechRecognitionStatus.Stopped)
        rule.setContent {
            KoDriverTheme {
                SpeechRecognitionCard(
                    uiState = SpeechRecognitionUiState(status = status.value),
                    onDeviceMenuOpen = {},
                    onDeviceSelected = {},
                )
            }
        }

        rule.onNodeWithText("右下のマイクボタンを押すと聞き取りを始めます").assertExists()
        SpeechRecognitionStatus.entries.filter { it != SpeechRecognitionStatus.Stopped }.forEach { expectedStatus ->
            status.value = expectedStatus
            rule.onNodeWithText("右下のマイクボタンを押すと聞き取りを始めます").assertDoesNotExist()
        }
    }

    @Test
    fun `音量が閾値以上のときだけ認識に使われる`() {
        assertEquals(true, isLevelUsed(level = 0.3f, cutThreshold = 0.3f))
        assertEquals(true, isLevelUsed(level = 0.5f, cutThreshold = 0.3f))
        assertEquals(false, isLevelUsed(level = 0.29f, cutThreshold = 0.3f))
        assertEquals(true, isLevelUsed(level = 0f, cutThreshold = 0f))
    }

    @Test
    fun `閾値があるときも閾値がないときも音量ゲージを表示する`() {
        val uiState = mutableStateOf(SpeechRecognitionUiState(level = 0.2f, cutThreshold = 0.3f))
        rule.setContent {
            KoDriverTheme {
                SpeechRecognitionCard(uiState = uiState.value, onDeviceMenuOpen = {}, onDeviceSelected = {})
            }
        }
        rule.onNodeWithContentDescription("マイクの入力音量").assertIsDisplayed()

        uiState.value = SpeechRecognitionUiState(level = 0.5f, cutThreshold = 0.3f)
        rule.waitForIdle()
        rule.onNodeWithContentDescription("マイクの入力音量").assertIsDisplayed()

        uiState.value = SpeechRecognitionUiState(level = 0.5f, cutThreshold = 0f)
        rule.waitForIdle()
        rule.onNodeWithContentDescription("マイクの入力音量").assertIsDisplayed()
    }

    @Test
    fun `認識結果の未知語記号は分かりやすい記号に置き換えて表示する`() {
        rule.setContent {
            KoDriverTheme {
                SpeechRecognitionCard(
                    uiState =
                        SpeechRecognitionUiState(
                            enabled = true,
                            status = SpeechRecognitionStatus.Listening,
                            recognized = listOf(listOf("[unk]", "燃料")),
                        ),
                    onDeviceMenuOpen = {},
                    onDeviceSelected = {},
                )
            }
        }

        rule.onNodeWithText("？").assertExists()
        rule.onNodeWithText("[unk]").assertDoesNotExist()
        rule.onNodeWithText("燃料").assertExists()
    }

    @Test
    fun `認識途中の文字列の未知語記号も分かりやすい記号に置き換えて表示する`() {
        rule.setContent {
            KoDriverTheme {
                SpeechRecognitionCard(
                    uiState =
                        SpeechRecognitionUiState(
                            enabled = true,
                            status = SpeechRecognitionStatus.Listening,
                            partialText = "[unk]タイ",
                        ),
                    onDeviceMenuOpen = {},
                    onDeviceSelected = {},
                )
            }
        }

        rule.onNodeWithText("？タイ").assertExists()
        rule.onNodeWithText("[unk]タイ").assertDoesNotExist()
    }

    @Test
    fun `聞き取り中は認識途中の文字列と結果の履歴を表示する`() {
        rule.setContent {
            KoDriverTheme {
                SpeechRecognitionCard(
                    uiState =
                        SpeechRecognitionUiState(
                            enabled = true,
                            status = SpeechRecognitionStatus.Listening,
                            partialText = "タイ",
                            recognized = listOf(listOf("燃料", "然料"), listOf("ブレーキ")),
                        ),
                    onDeviceMenuOpen = {},
                    onDeviceSelected = {},
                )
            }
        }

        rule.onNodeWithText("「コドライバー」の呼びかけを待っています（マイクを使用中）").assertExists()
        rule.onNodeWithText("タイ").assertExists()
        rule.onNodeWithText("燃料").assertExists()
        rule.onNodeWithText("然料").assertExists()
        rule.onNodeWithText("ブレーキ").assertExists()
    }

    @Test
    fun `入力音量があるときだけ音量のゲージを表示する`() {
        val level = mutableStateOf<Float?>(null)
        rule.setContent {
            KoDriverTheme {
                SpeechRecognitionCard(
                    uiState =
                        SpeechRecognitionUiState(
                            enabled = true,
                            status = SpeechRecognitionStatus.Listening,
                            level = level.value,
                        ),
                    onDeviceMenuOpen = {},
                    onDeviceSelected = {},
                )
            }
        }

        rule.onNodeWithContentDescription("マイクの入力音量").assertDoesNotExist()
        level.value = 0.4f
        rule.onNodeWithContentDescription("マイクの入力音量").assertExists()
        rule.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(0.4f, 0f..1f))).assertIsDisplayed()
    }

    @Test
    fun `状態ごとの案内文を表示する`() {
        val status = mutableStateOf(SpeechRecognitionStatus.Stopped)
        rule.setContent {
            KoDriverTheme {
                SpeechRecognitionCard(
                    uiState = SpeechRecognitionUiState(status = status.value),
                    onDeviceMenuOpen = {},
                    onDeviceSelected = {},
                )
            }
        }
        mapOf(
            SpeechRecognitionStatus.Stopped to "停止中",
            SpeechRecognitionStatus.Starting to "準備中（マイクを使用中）",
            SpeechRecognitionStatus.Listening to "「コドライバー」の呼びかけを待っています（マイクを使用中）",
            SpeechRecognitionStatus.CommandWaiting to "コマンドを聞き取り中（マイクを使用中）",
            SpeechRecognitionStatus.PermissionDenied to "マイクの権限が許可されていません",
            SpeechRecognitionStatus.Unavailable to "この端末では音声認識を利用できません",
            SpeechRecognitionStatus.MicrophoneUnavailable to "マイクを開けないか、使えなくなりました",
            SpeechRecognitionStatus.NoSignal to "マイクの音声が届いていません。OSのマイク設定を確認してください",
            SpeechRecognitionStatus.RecognitionFailed to "音声認識中にエラーが発生しました",
        ).forEach { (expectedStatus, text) ->
            status.value = expectedStatus
            rule.onNodeWithText(text).assertExists()
        }
    }

    @Test
    fun `入力デバイスの一覧があるときは選択中のデバイスを表示しメニューを開くと通知し選ぶと通知する`() {
        var menuOpenCount = 0
        val selected = mutableListOf<String>()
        rule.setContent {
            KoDriverTheme {
                SpeechRecognitionCard(
                    uiState = SpeechRecognitionUiState(deviceName = "Mic A", devices = listOf("Mic A", "Mic B")),
                    onDeviceMenuOpen = { menuOpenCount++ },
                    onDeviceSelected = { selected += it },
                )
            }
        }

        rule.onNodeWithTag("speech_recognition_device").assertTextContains("Mic A")
        rule.onNodeWithTag("speech_recognition_device").performClick()
        rule.onNodeWithTag("speech_recognition_device_Mic B").performClick()

        rule.runOnIdle {
            assertEquals(1, menuOpenCount)
            assertEquals(listOf("Mic B"), selected)
        }
        rule.onNodeWithTag("speech_recognition_device_Mic B").assertDoesNotExist()
    }

    @Test
    fun `入力デバイスの一覧が空か選択中のデバイスが無いときはデバイスの選択を表示しない`() {
        val uiState = mutableStateOf(SpeechRecognitionUiState(devices = listOf("Mic A")))
        rule.setContent {
            KoDriverTheme {
                SpeechRecognitionCard(
                    uiState = uiState.value,
                    onDeviceMenuOpen = {},
                    onDeviceSelected = {},
                )
            }
        }

        rule.onNodeWithTag("speech_recognition_device").assertDoesNotExist()
        uiState.value = SpeechRecognitionUiState(deviceName = "Mic A")
        rule.onNodeWithTag("speech_recognition_device").assertDoesNotExist()
    }

    @Test
    fun `情報アイコンを押すと補正の一覧のダイアログを開き、閉じるで閉じる`() {
        rule.setContent {
            KoDriverTheme {
                SpeechRecognitionCard(
                    uiState = SpeechRecognitionUiState(),
                    onDeviceMenuOpen = {},
                    onDeviceSelected = {},
                    corrections = listOf("まーも" to "摩耗", "方法" to "後方"),
                )
            }
        }
        rule.onNodeWithText("認識の補正について").assertDoesNotExist()

        rule.onNodeWithContentDescription("認識の補正について").performClick()
        rule.onNodeWithText("認識の補正について").assertIsDisplayed()
        rule.onNodeWithText("まーも").assertIsDisplayed()
        rule.onNodeWithText("摩耗").assertIsDisplayed()
        rule.onNodeWithText("方法").assertIsDisplayed()
        rule.onNodeWithText("後方").assertIsDisplayed()

        rule.onNodeWithText("閉じる").performClick()
        rule.onNodeWithText("まーも").assertDoesNotExist()
    }

    @Test
    fun `既定では実際の補正リストを表示する`() {
        rule.setContent {
            KoDriverTheme {
                SpeechRecognitionCard(
                    uiState = SpeechRecognitionUiState(),
                    onDeviceMenuOpen = {},
                    onDeviceSelected = {},
                )
            }
        }

        rule.onNodeWithContentDescription("認識の補正について").performClick()
        SPEECH_RECOGNITION_CORRECTIONS.forEach { (wrong, right) ->
            rule.onNode(hasScrollAction()).performScrollToNode(hasText(wrong))
            rule.onNodeWithText(wrong).assertExists()
            assertEquals(true, rule.onAllNodesWithText(right).fetchSemanticsNodes().isNotEmpty())
        }
    }

    @Test
    fun `音量ゲージは音量がなくなると退場してから消える`() {
        val uiState = mutableStateOf(SpeechRecognitionUiState(level = 0.5f))
        rule.setContent {
            KoDriverTheme {
                SpeechRecognitionCard(uiState = uiState.value, onDeviceMenuOpen = {}, onDeviceSelected = {})
            }
        }
        rule.onNodeWithContentDescription("マイクの入力音量").assertIsDisplayed()
        rule.mainClock.autoAdvance = false
        rule.runOnIdle { uiState.value = SpeechRecognitionUiState() }
        rule.mainClock.advanceTimeBy(100)
        rule.onNodeWithContentDescription("マイクの入力音量").assertExists()
        rule.mainClock.advanceTimeBy(300)
        rule.onNodeWithContentDescription("マイクの入力音量").assertDoesNotExist()
    }
}
