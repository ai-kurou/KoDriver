package kurou.kodriver.feature.iracingwindowsautoreadout.enginewarningdetail

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

class IracingWindowsAutoReadoutEngineWarningDetailPaneTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `4種のカードを表示しスイッチと入力と試聴とリセットを通知する`() {
        val enabledChanges = mutableListOf<Pair<EngineWarningReadoutItem, Boolean>>()
        val textChanges = mutableListOf<Pair<EngineWarningReadoutItem, String>>()
        val resets = mutableListOf<EngineWarningReadoutItem>()
        val previews = mutableListOf<String>()
        rule.setContent {
            MaterialTheme {
                IracingWindowsAutoReadoutEngineWarningDetailPaneContent(
                    uiState =
                        IracingWindowsAutoReadoutEngineWarningDetailUiState(
                            warningTexts = mapOf(EngineWarningReadoutItem.WaterTemperature to "水温注意"),
                            isTextToSpeechAvailable = true,
                        ),
                    onWarningEnabledChanged = { item, enabled -> enabledChanges += item to enabled },
                    onWarningTextChanged = { item, text -> textChanges += item to text },
                    onWarningTextReset = { resets += it },
                    onWarningTextPreviewClicked = { previews += it },
                )
            }
        }

        rule.onAllNodesWithContentDescription("入力した文言を再生").assertCountEquals(4)
        rule.onAllNodesWithText("水温警告")[0].performScrollTo().performClick()
        rule.onAllNodesWithContentDescription("入力した文言を再生")[0].performClick()
        rule.onAllNodesWithContentDescription("デフォルトに戻す")[0].performClick()
        rule.onAllNodesWithText("燃圧警告")[1].performScrollTo().performTextReplacement("燃圧注意")
        rule.waitForIdle()

        assertEquals(listOf(EngineWarningReadoutItem.WaterTemperature to false), enabledChanges)
        assertEquals(listOf("水温注意"), previews)
        assertEquals(listOf(EngineWarningReadoutItem.WaterTemperature), resets)
        assertEquals(EngineWarningReadoutItem.FuelPressure to "燃圧注意", textChanges.last())
    }
}
