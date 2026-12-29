package kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail

import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.dp
import kurou.kodriver.buildlogic.screenshottest.assertEditableTextEquals
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_INCIDENT_POINT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsIncidentPointTarget
import kurou.kodriver.domain.model.READOUT_CUSTOM_TEXT_MAX_LENGTH
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

private const val DEFAULT_TEXT = IRACING_WINDOWS_INCIDENT_POINT_READOUT_TEXT_DEFAULT

@Suppress("TooManyFunctions")
class IracingWindowsAutoReadoutIncidentPointDetailPaneTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `タイトルと入力欄の間に4dpを確保する`() {
        rule.setContent {
            KoDriverTheme {
                IracingWindowsAutoReadoutIncidentPointDetailPaneContent(
                    uiState = IracingWindowsAutoReadoutIncidentPointDetailUiState(isTextToSpeechAvailable = true),
                    modifier = Modifier.requiredSize(360.dp, 4000.dp),
                )
            }
        }

        val expected = with(rule.density) { KoDriverSpacing.extraSmall.toPx() }
        val fields = rule.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().map { it.boundsInRoot }
        listOf(
            "インシデントポイントの文言",
        ).forEach { label ->
            rule.onAllNodesWithText(label).assertCountEquals(1)
            rule.onAllNodesWithText(label).fetchSemanticsNodes().forEach { node ->
                val labelBounds = node.boundsInRoot
                val fieldBounds = fields.first { it.top >= labelBounds.bottom }
                assertEquals(expected, fieldBounds.top - labelBounds.bottom, absoluteTolerance = 1f)
            }
        }
    }

    @Test
    fun `説明文が表示される`() {
        rule.setContent {
            KoDriverTheme {
                IracingWindowsAutoReadoutIncidentPointDetailPaneContent()
            }
        }

        rule.onNodeWithText("インシデントポイントが増えたときに音声でお知らせします。\n読み上げる文言は下の欄で設定できます。").assertIsDisplayed()
    }

    @Test
    fun `更新カードと文言入力欄とポイント置換のヒントが表示される`() {
        rule.setContent {
            KoDriverTheme {
                IracingWindowsAutoReadoutIncidentPointDetailPaneContent(
                    uiState = IracingWindowsAutoReadoutIncidentPointDetailUiState(isTextToSpeechAvailable = true),
                )
            }
        }
        rule.onNodeWithText("インシデントポイント加算").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("インシデントポイントの文言").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText(DEFAULT_TEXT).performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("{points} は選んだ対象の累計インシデントポイントに置き換わります（例: 4）").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("{points}を挿入").performScrollTo().assertIsEnabled()
    }

    @Test
    fun `スイッチOFFでも入力中の文言を編集して試聴できる`() {
        val changed = mutableListOf<String>()
        val previews = mutableListOf<String>()
        rule.setContent {
            KoDriverTheme {
                IracingWindowsAutoReadoutIncidentPointDetailPaneContent(
                    uiState =
                        IracingWindowsAutoReadoutIncidentPointDetailUiState(
                            enabled = false,
                            isTextToSpeechAvailable = true,
                        ),
                    onReadoutTextChanged = { changed += it },
                    onReadoutTextPreviewClicked = { previews += it },
                )
            }
        }
        rule.onNode(hasSetTextAction()).assertIsEnabled().performTextReplacement(
            "あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH + 1),
        )
        rule.onNodeWithContentDescription("入力した文言を再生").performClick()
        assertEquals(listOf("あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH)), changed)
        assertEquals(changed, previews)
    }

    @Test
    fun `未知プレースホルダーの警告が表示される`() {
        rule.setContent {
            KoDriverTheme {
                IracingWindowsAutoReadoutIncidentPointDetailPaneContent(
                    uiState =
                        IracingWindowsAutoReadoutIncidentPointDetailUiState(
                            readoutText = "{lap}{x}{lap}",
                            isTextToSpeechAvailable = true,
                        ),
                )
            }
        }
        rule.onNodeWithText("{lap}、{x} は置き換えられません。{points} を使用してください").assertExists()
    }

    @Test
    fun `スイッチをタップするとonEnabledChangedが呼ばれる`() {
        var changedEnabled: Boolean? = null
        rule.setContent {
            KoDriverTheme {
                IracingWindowsAutoReadoutIncidentPointDetailPaneContent(
                    uiState = IracingWindowsAutoReadoutIncidentPointDetailUiState(enabled = true),
                    onEnabledChanged = { changedEnabled = it },
                )
            }
        }

        rule.onNodeWithText("インシデントポイント加算").performClick()

        assertEquals(false, changedEnabled)
    }

    @Test
    fun `編集後のリセットは既定文言を表示して保存を通知する`() {
        val changes = mutableListOf<String>()
        setResetTestContent(changes = changes)

        rule.onNode(hasSetTextAction()).performTextReplacement("編集済み文言")
        rule.onAllNodesWithContentDescription("デフォルトに戻す")[0].assertIsEnabled().performClick()
        rule.onNode(hasSetTextAction()).assertEditableTextEquals(DEFAULT_TEXT)
        rule.onAllNodesWithContentDescription("デフォルトに戻す")[0].assertIsNotEnabled()
        assertEquals(listOf("編集済み文言", DEFAULT_TEXT), changes)
    }

    @Test
    fun `読み上げる対象を3択で表示して選択を通知する`() {
        val selected = mutableListOf<IracingWindowsIncidentPointTarget>()
        rule.setContent {
            KoDriverTheme {
                IracingWindowsAutoReadoutIncidentPointDetailPaneContent(
                    onTargetSelected = { selected += it },
                )
            }
        }

        rule.onNodeWithText("チーム").assertIsSelected()
        rule
            .onNodeWithText("自分")
            .assertIsNotSelected()
            .performScrollTo()
            .performClick()
        rule.onNodeWithText("現在のドライバー").performScrollTo().performClick()

        assertEquals(
            listOf(IracingWindowsIncidentPointTarget.MY, IracingWindowsIncidentPointTarget.CURRENT_DRIVER),
            selected,
        )
    }

    private fun setResetTestContent(
        changes: MutableList<String>,
        initialState: IracingWindowsAutoReadoutIncidentPointDetailUiState =
            IracingWindowsAutoReadoutIncidentPointDetailUiState(isTextToSpeechAvailable = true),
    ) {
        var uiState by mutableStateOf(initialState)
        rule.setContent {
            KoDriverTheme {
                IracingWindowsAutoReadoutIncidentPointDetailPaneContent(
                    uiState = uiState,
                    onReadoutTextChanged = {
                        changes += it
                        uiState = uiState.copy(readoutText = it)
                    },
                )
            }
        }
    }
}
