package kurou.kodriver.feature.manualreadoutdetail

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.domain.lmuwindows.model.lmuWindowsManualReadoutItemKeys
import kurou.kodriver.domain.model.Simulator
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertTrue

class ManualReadoutItemsCardAnimationTest {
    init {
        registerAllManualReadoutSimulators()
    }

    @get:Rule
    val rule = createComposeRule()

    private val keys = lmuWindowsManualReadoutItemKeys()
    private val addItemText = "＋ 項目を追加"

    @Test
    fun `項目を削除すると下の要素は滑らかに上へ移動する`() {
        val uiState = mutableStateOf(uiState(selected = keys.take(2)))
        show(uiState)
        rule.waitForIdle()
        val before = addButtonTop()

        rule.mainClock.autoAdvance = false
        uiState.value = uiState(selected = keys.take(1))
        rule.mainClock.advanceTimeByFrame()
        rule.mainClock.advanceTimeByFrame()
        rule.mainClock.advanceTimeBy(100)
        val moving = addButtonTop()
        rule.mainClock.autoAdvance = true
        rule.waitForIdle()
        val after = addButtonTop()

        assertTrue(moving < before && moving > after, "before=$before moving=$moving after=$after")
    }

    @Test
    fun `試聴の開始と停止の文言はフェードしながら入れ替わる`() {
        val uiState = mutableStateOf(uiState(selected = keys.take(1)))
        show(uiState)
        rule.waitForIdle()

        rule.mainClock.autoAdvance = false
        uiState.value = uiState.value.copy(isPreviewing = true)
        rule.mainClock.advanceTimeByFrame()
        rule.mainClock.advanceTimeByFrame()
        rule.mainClock.advanceTimeBy(50)
        rule.onNodeWithText("試聴", useUnmergedTree = true).assertExists()
        rule.onNodeWithText("試聴を停止", useUnmergedTree = true).assertExists()

        rule.mainClock.autoAdvance = true
        rule.waitForIdle()
        rule.onNodeWithText("試聴", useUnmergedTree = true).assertDoesNotExist()
    }

    private fun addButtonTop(): Float =
        rule
            .onNodeWithText(addItemText)
            .fetchSemanticsNode()
            .positionInRoot.y

    private fun uiState(selected: List<String>) =
        ManualReadoutSetDetailUiState(
            simulatorId = Simulator.LmuWindows.id,
            setNumber = 1,
            availableItemKeys = keys,
            selectedItemKeys = selected,
            isTextToSpeechAvailable = true,
        )

    private fun show(uiState: MutableState<ManualReadoutSetDetailUiState>) {
        rule.setContent {
            KoDriverTheme {
                ManualReadoutSetDetailPane(
                    uiState = uiState.value,
                    onAddItem = {},
                    onDelete = {},
                )
            }
        }
    }
}
