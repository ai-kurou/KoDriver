package kurou.kodriver.feature.otherserveripdetail

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.TextLayoutResult
import io.mockk.clearMocks
import io.mockk.confirmVerified
import io.mockk.mockk
import io.mockk.verify
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

class OtherServerIpDetailPaneContentTest {
    @get:Rule
    val rule = createComposeRule()

    private val haptic: HapticFeedback = mockk(relaxUnitFun = true)

    private fun setContent(
        uiState: OtherServerIpDetailUiState = OtherServerIpDetailUiState(inputIp = "192.168.1.1", isInputValid = true),
        onIpChanged: (String) -> Unit = {},
        onSave: () -> Unit = {},
        onSaveAnyway: () -> Unit = {},
        onDismiss: () -> Unit = {},
        onOpenGuide: () -> Unit = {},
        onBack: () -> Unit = {},
    ) {
        rule.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides haptic) {
                OtherServerIpDetailPaneContent(
                    uiState = uiState,
                    onIpChanged = onIpChanged,
                    onSave = onSave,
                    onSaveAnyway = onSaveAnyway,
                    onDismiss = onDismiss,
                    onOpenGuide = onOpenGuide,
                    onBack = onBack,
                )
            }
        }
    }

    private data class TriggerCase(
        val name: String,
        val expectedCall: String,
        val perform: () -> Unit,
    )

    /** 同一の setContent を使い回し、ケースごとに caseIndex を切り替えて key で作り直す。 */
    private fun setSwitchableContent(
        caseIndex: MutableState<Int>,
        uiState: OtherServerIpDetailUiState,
        calls: MutableList<String>,
    ) {
        rule.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides haptic) {
                key(caseIndex.value) {
                    OtherServerIpDetailPaneContent(
                        uiState = uiState,
                        onIpChanged = {},
                        onSave = { calls.add("onSave") },
                        onSaveAnyway = { calls.add("onSaveAnyway") },
                        onDismiss = {},
                        onOpenGuide = {},
                        onBack = {},
                    )
                }
            }
        }
    }

    private fun assertCallbackPerCase(
        caseIndex: MutableState<Int>,
        calls: MutableList<String>,
        cases: List<TriggerCase>,
    ) {
        cases.forEachIndexed { index, triggerCase ->
            rule.runOnIdle {
                calls.clear()
                clearMocks(haptic, answers = false)
                caseIndex.value = index
            }
            rule.waitForIdle()

            triggerCase.perform()

            assertEquals(listOf(triggerCase.expectedCall), calls, "${triggerCase.name}: コールバックの呼び出し")
            verify(exactly = 1) { haptic.performHapticFeedback(HapticFeedbackType.ContextClick) }
            confirmVerified(haptic)
        }
    }

    @Test
    fun `保存ボタンのクリックと入力欄のEnterでonSaveが呼ばれる`() {
        val calls = mutableListOf<String>()
        val caseIndex = mutableStateOf(0)
        setSwitchableContent(
            caseIndex = caseIndex,
            uiState = OtherServerIpDetailUiState(inputIp = "192.168.1.1", isInputValid = true),
            calls = calls,
        )

        assertCallbackPerCase(
            caseIndex = caseIndex,
            calls = calls,
            cases =
                listOf(
                    TriggerCase("保存ボタンをクリック", "onSave") { rule.onNodeWithText("保存").performClick() },
                    TriggerCase("入力欄でEnterキー", "onSave") { rule.onNodeWithText("IPアドレス").performImeAction() },
                ),
        )
    }

    @Test
    fun `このまま保存ボタンと接続警告表示中の入力欄のEnterでonSaveAnywayが呼ばれる`() {
        val calls = mutableListOf<String>()
        val caseIndex = mutableStateOf(0)
        setSwitchableContent(
            caseIndex = caseIndex,
            uiState =
                OtherServerIpDetailUiState(
                    inputIp = "192.168.1.1",
                    isInputValid = true,
                    saveStatus = ServerIpSaveStatus.Unreachable,
                ),
            calls = calls,
        )

        assertCallbackPerCase(
            caseIndex = caseIndex,
            calls = calls,
            cases =
                listOf(
                    TriggerCase("このまま保存ボタンをクリック", "onSaveAnyway") {
                        rule.onNodeWithText("このまま保存").performClick()
                    },
                    TriggerCase("接続警告表示中の入力欄でEnterキー", "onSaveAnyway") {
                        rule.onNodeWithText("IPアドレス").performImeAction()
                    },
                ),
        )
    }

    @Test
    fun `isSavedがtrueになるとonDismissとonBackが呼ばれる`() {
        var dismissCount = 0
        var backCount = 0
        setContent(
            uiState = OtherServerIpDetailUiState(saveStatus = ServerIpSaveStatus.Saved),
            onDismiss = { dismissCount++ },
            onBack = { backCount++ },
        )

        rule.waitForIdle()

        assertEquals(1, dismissCount)
        assertEquals(1, backCount)
    }

    @Test
    fun `接続確認中は保存ボタンにスピナーを表示し確認が終わると非表示にする`() {
        val uiState =
            mutableStateOf(
                OtherServerIpDetailUiState(
                    inputIp = "192.168.1.1",
                    isInputValid = true,
                    saveStatus = ServerIpSaveStatus.Checking,
                ),
            )
        rule.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides haptic) {
                OtherServerIpDetailPaneContent(
                    uiState = uiState.value,
                    onIpChanged = {},
                    onSave = {},
                    onSaveAnyway = {},
                    onDismiss = {},
                    onOpenGuide = {},
                    onBack = {},
                )
            }
        }
        rule.onNodeWithTag("save-checking-spinner").assertExists()

        rule.runOnIdle {
            uiState.value =
                OtherServerIpDetailUiState(
                    inputIp = "192.168.1.1",
                    isInputValid = true,
                    saveStatus = ServerIpSaveStatus.Idle,
                )
        }
        rule.waitForIdle()

        rule.onNodeWithTag("save-checking-spinner").assertDoesNotExist()
    }

    @Test
    fun `インストールガイドリンクをクリックするとonOpenGuideが呼ばれる`() {
        var guideCount = 0
        setContent(onOpenGuide = { guideCount++ })

        rule.onNodeWithText("インストールガイドを開く").performClick()

        assertEquals(1, guideCount)
    }

    @Test
    fun `説明文のWindows版KoDriverリンクをクリックするとonOpenGuideが呼ばれる`() {
        var guideCount = 0
        setContent(onOpenGuide = { guideCount++ })

        val node = rule.onNodeWithText("が動作しているPC", substring = true)
        val textLayoutResults = mutableListOf<TextLayoutResult>()
        node
            .fetchSemanticsNode()
            .config[SemanticsActions.GetTextLayoutResult]
            .action
            ?.invoke(textLayoutResults)
        val textLayoutResult = textLayoutResults.first()
        val linkStart =
            textLayoutResult.layoutInput.text.text
                .indexOf("Windows版KoDriver")
        val boundingBox = textLayoutResult.getBoundingBox(linkStart)
        node.performTouchInput { click(boundingBox.center) }

        assertEquals(1, guideCount)
    }

    @Test
    fun `保存ボタンが無効な状態で入力欄でEnterキーを押してもonSaveは呼ばれない`() {
        var saveCount = 0
        setContent(
            uiState = OtherServerIpDetailUiState(inputIp = "invalid", isInputValid = false),
            onSave = { saveCount++ },
        )

        rule.onNodeWithText("IPアドレス").performImeAction()

        assertEquals(0, saveCount)
        verify(exactly = 0) { haptic.performHapticFeedback(HapticFeedbackType.ContextClick) }
        confirmVerified(haptic)
    }

    @Test
    fun `空入力では保存ボタンとIME保存でコールバックも触覚も発生しない`() {
        var saveCount = 0
        setContent(
            uiState = OtherServerIpDetailUiState(inputIp = ""),
            onSave = { saveCount++ },
        )

        rule.onNodeWithText("保存").assertIsNotEnabled()
        rule.onNodeWithText("IPアドレス").performImeAction()

        assertEquals(0, saveCount)
        verify(exactly = 0) { haptic.performHapticFeedback(HapticFeedbackType.ContextClick) }
        confirmVerified(haptic)
    }

    @Test
    fun `不正な入力では保存ボタンとIME保存でコールバックも触覚も発生しない`() {
        var saveCount = 0
        setContent(
            uiState = OtherServerIpDetailUiState(inputIp = "invalid", isInputValid = false),
            onSave = { saveCount++ },
        )

        rule.onNodeWithText("保存").assertIsNotEnabled()
        rule.onNodeWithText("IPアドレス").performImeAction()

        assertEquals(0, saveCount)
        verify(exactly = 0) { haptic.performHapticFeedback(HapticFeedbackType.ContextClick) }
        confirmVerified(haptic)
    }

    @Test
    fun `接続確認中では保存ボタンとIME保存でコールバックも触覚も発生しない`() {
        var saveCount = 0
        setContent(
            uiState = OtherServerIpDetailUiState(inputIp = "192.168.1.1", saveStatus = ServerIpSaveStatus.Checking),
            onSave = { saveCount++ },
        )

        rule.onNodeWithText("保存").assertIsNotEnabled()
        rule.onNodeWithText("IPアドレス").performImeAction()

        assertEquals(0, saveCount)
        verify(exactly = 0) { haptic.performHapticFeedback(HapticFeedbackType.ContextClick) }
        confirmVerified(haptic)
    }

    @Test
    fun `通常の文字入力では触覚が発生しない`() {
        val inputs = mutableListOf<String>()
        setContent(
            uiState = OtherServerIpDetailUiState(inputIp = ""),
            onIpChanged = { inputs.add(it) },
        )

        rule.onNodeWithText("IPアドレス").performTextInput("192.168.1.2")

        assertEquals(listOf("192.168.1.2"), inputs)
        verify(exactly = 0) { haptic.performHapticFeedback(HapticFeedbackType.ContextClick) }
        confirmVerified(haptic)
    }

    @Test
    fun `戻るボタンをクリックするとonDismissとonBackが呼ばれる`() {
        var dismissCount = 0
        var backCount = 0
        setContent(
            onDismiss = { dismissCount++ },
            onBack = { backCount++ },
        )

        rule.onNode(hasContentDescription("戻る")).performClick()

        assertEquals(1, dismissCount)
        assertEquals(1, backCount)
    }
}
