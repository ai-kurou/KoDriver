package kurou.kodriver.feature.iracingwindowsautoreadout.vehicleapproachdetail

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

class IracingWindowsAutoReadoutVehicleApproachDetailPaneTest {
    @get:Rule
    val rule = createComposeRule()

    private val events = mutableListOf<Any>()

    private var uiState by mutableStateOf(
        IracingWindowsAutoReadoutVehicleApproachDetailUiState(
            texts = VehicleApproachReadoutItem.entries.associateWith { "初期${it.name}" },
            isTextToSpeechAvailable = true,
        ),
    )

    private fun setContent() {
        rule.setContent {
            MaterialTheme {
                IracingWindowsAutoReadoutVehicleApproachDetailPaneContent(
                    uiState = uiState,
                    onSkipFirstLapChanged = { events += "skip $it" },
                    onStartReadoutEnabledChanged = { events += "start $it" },
                    onSustainedReadoutEnabledChanged = { events += "sustained $it" },
                    onSustainedDurationSecondsChanged = { events += "duration $it" },
                    onSustainedDurationSecondsReset = { events += "duration reset" },
                    onTextChanged = { item, text -> events += item to text },
                    onTextReset = { events += "reset $it" },
                    onPreviewClick = { events += "preview $it" },
                )
            }
        }
    }

    @Test
    fun `ヘルプボタンをタップすると読み上げの条件が表示される`() {
        setContent()

        rule.onNode(hasContentDescription("読み上げの条件の説明を表示")).performClick()

        rule.onNode(hasText("自車の左右に車が並んだときに読み上げます", substring = true)).assertIsDisplayed()
        assertEquals(emptyList<Any>(), events)
    }

    @Test
    fun `スイッチと継続秒数の操作を通知する`() {
        uiState = uiState.copy(sustainedDurationSeconds = 8)
        setContent()

        rule.onNode(hasContentDescription("フォーメーションラップ・1周目スキップ")).performScrollTo().performClick()
        rule.onNode(hasText("接近開始時の読み上げ")).performScrollTo().performClick()
        rule.onNode(hasText("接近継続時の読み上げ")).performScrollTo().performClick()
        rule
            .onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(current = 8f, range = 4f..10f, steps = 5)))
            .performScrollTo()
            .performSemanticsAction(SemanticsActions.SetProgress) { it(5f) }
        rule.onAllNodesWithContentDescription("デフォルトに戻す")[5].performScrollTo().performClick()

        assertEquals(listOf<Any>("skip false", "start false", "sustained true", "duration 5", "duration reset"), events)
    }

    @Test
    fun `5つの文言欄はそれぞれの項目として編集と試聴とリセットを通知する`() {
        setContent()

        VehicleApproachReadoutItem.entries.forEachIndexed { index, item ->
            events.clear()
            rule.onAllNodesWithContentDescription("入力した文言を再生")[index].performScrollTo().performClick()
            rule
                .onNode(hasSetTextAction() and hasText("初期${item.name}"))
                .performScrollTo()
                .performTextReplacement("変更${item.name}")
            rule.onAllNodesWithContentDescription("デフォルトに戻す")[index].performScrollTo().performClick()
            rule.waitForIdle()

            assertEquals("preview 初期${item.name}", events.first())
            assertEquals("reset $item", events.last())
            assertEquals(true, (item to "変更${item.name}") in events)
        }
    }

    @Test
    fun `古い保存結果を無視し保存完了後は外部更新を反映する`() {
        setContent()
        val item = VehicleApproachReadoutItem.LeftRight
        rule
            .onNode(hasSetTextAction() and hasText("初期${item.name}"))
            .performScrollTo()
            .performTextReplacement("先の入力")
        rule.onNode(hasSetTextAction() and hasText("先の入力")).performTextReplacement("最新入力")

        listOf("先の入力" to "最新入力", "最新入力" to "最新入力", "外部更新" to "外部更新").forEach { (saved, shown) ->
            rule.runOnIdle { uiState = uiState.copy(texts = uiState.texts + (item to saved)) }
            rule.waitForIdle()
            rule.onNode(hasSetTextAction() and hasText(shown)).assertExists()
        }
    }

    @Test
    fun `空欄は案内を表示し TTS 利用不可では入力を無効にする`() {
        uiState = uiState.copy(texts = VehicleApproachReadoutItem.entries.associateWith { "" })
        setContent()
        rule.onAllNodes(hasText("空欄のままなら読み上げません")).assertCountEquals(5)

        rule.runOnIdle { uiState = uiState.copy(isTextToSpeechAvailable = false) }
        rule.waitForIdle()

        rule.onAllNodes(hasText("この端末では音声合成を利用できないため、接近開始時は読み上げません")).assertCountEquals(3)
        rule.onAllNodes(hasText("この端末では音声合成を利用できないため、接近継続時は読み上げません")).assertCountEquals(2)
        rule.onAllNodes(hasSetTextAction()).assertCountEquals(0)
    }
}
