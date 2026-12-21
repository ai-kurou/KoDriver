package kurou.kodriver.feature.otherconsoleipdetail

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.TextLayoutResult
import io.mockk.confirmVerified
import io.mockk.mockk
import io.mockk.verify
import kurou.kodriver.domain.serverconnection.model.DiscoveredConsole
import kurou.kodriver.domain.serverconnection.model.DiscoveredConsoleStatus
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

class OtherConsoleIpDetailPaneContentTest {
    @get:Rule
    val rule = createComposeRule()

    private val haptic: HapticFeedback = mockk(relaxUnitFun = true)

    private data class ContentParams(
        val uiState: OtherConsoleIpDetailUiState =
            OtherConsoleIpDetailUiState(
                inputAddress = "192.168.1.1",
                isInputValid = true,
            ),
        val onPortSelected: (Int) -> Unit = {},
        val onShowDiscoveredConsoles: () -> Unit = {},
        val onRetrySearch: () -> Unit = {},
        val onSave: () -> Unit = {},
        val onDismiss: () -> Unit = {},
        val onBack: () -> Unit = {},
        val onOpenGuide: () -> Unit = {},
        val onOpenSimHub: () -> Unit = {},
    )

    private fun setContent(params: ContentParams = ContentParams()) {
        rule.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides haptic) {
                OtherConsoleIpDetailPaneContent(
                    uiState = params.uiState,
                    onPortSelected = params.onPortSelected,
                    onShowDiscoveredConsoles = params.onShowDiscoveredConsoles,
                    onRetrySearch = params.onRetrySearch,
                    onSave = params.onSave,
                    onDismiss = params.onDismiss,
                    onBack = params.onBack,
                    onOpenGuide = params.onOpenGuide,
                    onOpenSimHub = params.onOpenSimHub,
                )
            }
        }
    }

    @Test
    fun `保存失敗時にエラーメッセージが表示される`() {
        setContent(ContentParams(uiState = OtherConsoleIpDetailUiState(saveStatus = ConsoleIpSaveStatus.Failed)))

        rule.onNodeWithText("保存に失敗しました").assertIsDisplayed()
    }

    @Test
    fun `保存失敗でない場合はエラーメッセージが表示されない`() {
        setContent()

        rule.onNodeWithText("保存に失敗しました").assertDoesNotExist()
    }

    @Test
    fun `保存ボタンをクリックすると触覚の後にonSaveが呼ばれる`() {
        var saveCount = 0
        setContent(
            ContentParams(
                onSave = {
                    verify(exactly = 1) { haptic.performHapticFeedback(HapticFeedbackType.ContextClick) }
                    saveCount++
                },
            ),
        )

        rule.onNodeWithText("保存").performClick()

        assertEquals(1, saveCount)
        verify(exactly = 1) { haptic.performHapticFeedback(HapticFeedbackType.ContextClick) }
        confirmVerified(haptic)
    }

    @Test
    fun `空入力では保存ボタンを押してもコールバックも触覚も発生しない`() {
        var saveCount = 0
        setContent(
            ContentParams(
                uiState = OtherConsoleIpDetailUiState(inputAddress = "", isInputValid = true),
                onSave = { saveCount++ },
            ),
        )

        rule.onNodeWithText("保存").assertIsNotEnabled().performClick()

        assertEquals(0, saveCount)
        verify(exactly = 0) { haptic.performHapticFeedback(HapticFeedbackType.ContextClick) }
        confirmVerified(haptic)
    }

    @Test
    fun `不正な入力では保存ボタンを押してもコールバックも触覚も発生しない`() {
        var saveCount = 0
        setContent(
            ContentParams(
                uiState = OtherConsoleIpDetailUiState(inputAddress = "invalid", isInputValid = false),
                onSave = { saveCount++ },
            ),
        )

        rule.onNodeWithText("保存").assertIsNotEnabled().performClick()

        assertEquals(0, saveCount)
        verify(exactly = 0) { haptic.performHapticFeedback(HapticFeedbackType.ContextClick) }
        confirmVerified(haptic)
    }

    @Test
    fun `isSavedがtrueになるとonDismissとonBackが呼ばれる`() {
        var dismissCount = 0
        var backCount = 0
        setContent(
            ContentParams(
                uiState = OtherConsoleIpDetailUiState(saveStatus = ConsoleIpSaveStatus.Saved),
                onDismiss = { dismissCount++ },
                onBack = { backCount++ },
            ),
        )

        rule.waitForIdle()

        assertEquals(1, dismissCount)
        assertEquals(1, backCount)
    }

    @Test
    fun `戻るボタンをクリックするとonDismissとonBackが呼ばれる`() {
        var dismissCount = 0
        var backCount = 0
        setContent(
            ContentParams(
                onDismiss = { dismissCount++ },
                onBack = { backCount++ },
            ),
        )

        rule.onNode(hasContentDescription("戻る")).performClick()

        assertEquals(1, dismissCount)
        assertEquals(1, backCount)
    }

    @Test
    fun `接続設定ガイドリンクをクリックするとonOpenGuideが呼ばれる`() {
        var guideCount = 0
        setContent(ContentParams(onOpenGuide = { guideCount++ }))

        rule.onNodeWithText("接続設定ガイドを開く").performClick()

        assertEquals(1, guideCount)
    }

    @Test
    fun `SimHubのリンクをタップするとonOpenSimHubが呼ばれる`() {
        var openSimHubCount = 0
        setContent(ContentParams(onOpenSimHub = { openSimHubCount++ }))

        val node = rule.onNodeWithText("ゲーム機または", substring = true)
        val textLayoutResults = mutableListOf<TextLayoutResult>()
        node
            .fetchSemanticsNode()
            .config[SemanticsActions.GetTextLayoutResult]
            .action
            ?.invoke(textLayoutResults)
        val text =
            textLayoutResults
                .first()
                .layoutInput.text.text
        val simHubStart = text.indexOf("SimHub")
        val simHubBoundingBox = textLayoutResults.first().getBoundingBox(simHubStart)
        node.performTouchInput { click(simHubBoundingBox.center) }

        assertEquals(1, openSimHubCount)
    }

    @Test
    fun `ポートのラジオボタンをクリックするとそのポートでonPortSelectedが呼ばれる`() {
        val cases =
            listOf(
                PortSelectCase(
                    label = "33740（ゲーム機に直接接続）",
                    currentPort = 33741,
                    expectedPort = 33740,
                ),
                PortSelectCase(
                    label = "33741（SimHub経由で接続）",
                    currentPort = 33740,
                    expectedPort = 33741,
                ),
            )
        val caseIndex = mutableStateOf(0)
        val currentPort = mutableStateOf(cases.first().currentPort)
        var selected: Int? = null
        rule.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides haptic) {
                // ケースごとに Pane の状態（選択など）を作り直すため key で区切る
                key(caseIndex.value) {
                    OtherConsoleIpDetailPaneContent(
                        uiState =
                            OtherConsoleIpDetailUiState(
                                inputAddress = "192.168.1.1",
                                selectedPort = currentPort.value,
                            ),
                        onPortSelected = { selected = it },
                        onSave = {},
                        onDismiss = {},
                        onBack = {},
                        onOpenGuide = {},
                        onOpenSimHub = {},
                    )
                }
            }
        }
        cases.forEachIndexed { index, case ->
            rule.runOnIdle {
                caseIndex.value = index
                currentPort.value = case.currentPort
                selected = null
            }
            rule.onNodeWithText(case.label).performClick()
            assertEquals(case.expectedPort, selected, "${case.label}をクリックしたときに選択されるポート")
        }
    }

    private data class PortSelectCase(
        val label: String,
        val currentPort: Int,
        val expectedPort: Int,
    )

    @Test
    fun `ポート行はRadioButtonのroleと選択状態を公開する`() {
        setContent(
            ContentParams(
                uiState = OtherConsoleIpDetailUiState(inputAddress = "192.168.1.1", selectedPort = 33741),
            ),
        )
        val radioRole = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)

        rule
            .onNodeWithText("33740（ゲーム機に直接接続）")
            .assert(radioRole)
            .assertIsNotSelected()
        rule
            .onNodeWithText("33741（SimHub経由で接続）")
            .assert(radioRole)
            .assertIsSelected()
    }

    @Test
    fun `ポート行の余白をタップするとそのポートでonPortSelectedが呼ばれる`() {
        var selected: Int? = null
        setContent(
            ContentParams(
                uiState = OtherConsoleIpDetailUiState(inputAddress = "192.168.1.1", selectedPort = 33741),
                onPortSelected = { selected = it },
            ),
        )

        rule
            .onNodeWithText("33740（ゲーム機に直接接続）")
            .performTouchInput { click(Offset(width - 1f, height / 2f)) }

        assertEquals(33740, selected)
        verify(exactly = 1) { haptic.performHapticFeedback(HapticFeedbackType.ContextClick) }
        confirmVerified(haptic)
    }

    @Test
    fun `入力欄でEnterキーを押すと触覚の後にonSaveが呼ばれる`() {
        var saveCount = 0
        setContent(
            ContentParams(
                onSave = {
                    verify(exactly = 1) { haptic.performHapticFeedback(HapticFeedbackType.ContextClick) }
                    saveCount++
                },
            ),
        )

        rule.onNodeWithText("IPアドレス").performImeAction()

        assertEquals(1, saveCount)
        verify(exactly = 1) { haptic.performHapticFeedback(HapticFeedbackType.ContextClick) }
        confirmVerified(haptic)
    }

    @Test
    fun `保存ボタンが無効な状態で入力欄でEnterキーを押してもonSaveは呼ばれない`() {
        var saveCount = 0
        setContent(
            ContentParams(
                uiState = OtherConsoleIpDetailUiState(inputAddress = "invalid", isInputValid = false),
                onSave = { saveCount++ },
            ),
        )

        rule.onNodeWithText("IPアドレス").performImeAction()

        assertEquals(0, saveCount)
        verify(exactly = 0) { haptic.performHapticFeedback(HapticFeedbackType.ContextClick) }
        confirmVerified(haptic)
    }

    @Test
    fun `PS5検索ボタンは検索状態ごとの文言と有効状態で表示される`() {
        val cases =
            listOf(
                Triple(Ps5SearchState.PermissionRequired, "検索にはローカルネットワークの許可が必要です", false),
                Triple(Ps5SearchState.Searching, "PS5を検索中…", false),
                Triple(Ps5SearchState.Found, "見つかったPS5を選択", true),
                Triple(Ps5SearchState.NotFound, "PS5が見つかりません。もう一度検索", true),
            )
        val state = mutableStateOf(Ps5SearchState.Hidden)
        rule.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides haptic) {
                OtherConsoleIpDetailPaneContent(
                    uiState = OtherConsoleIpDetailUiState(inputAddress = "192.168.1.1", ps5SearchState = state.value),
                )
            }
        }
        for (label in cases.map { it.second }) {
            rule.onNodeWithText(label).assertDoesNotExist()
        }

        for ((searchState, label, enabled) in cases) {
            rule.runOnIdle { state.value = searchState }
            rule.waitForIdle()
            val node = rule.onNodeWithText(label).assertIsDisplayed()
            if (enabled) node.assertIsEnabled() else node.assertIsNotEnabled()
        }
        rule.runOnIdle { state.value = Ps5SearchState.Hidden }
        rule.waitForIdle()
        for (label in cases.map { it.second }) {
            rule.onNodeWithText(label).assertDoesNotExist()
        }
    }

    @Test
    fun `PS5検索ボタンは見つかっていれば選択ダイアログを、見つからなければ再検索を触覚の後に呼ぶ`() {
        val calls = mutableListOf<String>()
        val state = mutableStateOf(Ps5SearchState.Found)
        rule.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides haptic) {
                OtherConsoleIpDetailPaneContent(
                    uiState = OtherConsoleIpDetailUiState(inputAddress = "192.168.1.1", ps5SearchState = state.value),
                    onShowDiscoveredConsoles = { calls.add("show") },
                    onRetrySearch = { calls.add("retry") },
                )
            }
        }

        rule.onNodeWithText("見つかったPS5を選択").performClick()
        rule.runOnIdle { state.value = Ps5SearchState.NotFound }
        rule.waitForIdle()
        rule.onNodeWithText("PS5が見つかりません。もう一度検索").performClick()

        assertEquals(listOf("show", "retry"), calls)
        verify(exactly = 2) { haptic.performHapticFeedback(HapticFeedbackType.ContextClick) }
        confirmVerified(haptic)
    }

    @Test
    fun `選択ダイアログの表示状態に応じてPS5の一覧ダイアログを表示する`() {
        val consoles =
            listOf(
                DiscoveredConsole("PS5-001", "192.168.1.20", DiscoveredConsoleStatus.Ready),
                DiscoveredConsole("PS5-002", "192.168.1.21", DiscoveredConsoleStatus.Standby),
            )
        val visible = mutableStateOf(false)
        rule.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides haptic) {
                OtherConsoleIpDetailPaneContent(
                    uiState =
                        OtherConsoleIpDetailUiState(
                            inputAddress = "192.168.1.1",
                            ps5SearchState = Ps5SearchState.Found,
                            discoveredConsoles = consoles,
                            isDiscoveryDialogVisible = visible.value,
                            selectedDiscoveredConsole = consoles.first(),
                        ),
                )
            }
        }
        rule.onNodeWithText("PS5を選択").assertDoesNotExist()

        rule.runOnIdle { visible.value = true }
        rule.waitForIdle()

        rule.onNodeWithText("PS5を選択").assertIsDisplayed()
        rule.onNodeWithText("PS5-001 (192.168.1.20) · 起動中").assertIsDisplayed()
        rule.onNodeWithText("PS5-002 (192.168.1.21) · スタンバイ").assertIsDisplayed()
    }
}
