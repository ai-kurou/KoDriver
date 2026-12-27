package kurou.kodriver.feature.otherlogdetail

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import org.junit.Rule
import org.junit.Test

class TelemetryLogDetailContentTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `空の詳細ペインを表示する`() {
        rule.setContent {
            TelemetryLogDetailContent(uiState = TelemetryLogDetailUiState())
        }

        rule.onRoot().assertExists()
    }

    @Test
    fun `2つのテレメトリデータJSONを表示する`() {
        rule.setContent {
            TelemetryLogDetailContent(
                uiState =
                    TelemetryLogDetailUiState(
                        narratedText = "イエローフラッグ",
                        items =
                            listOf(
                                TelemetryLogDetailItemUiState(
                                    kind = TelemetryLogDetailItemKind.SELECTED,
                                    telemetryJson = """{"speed":120}""",
                                ),
                                TelemetryLogDetailItemUiState(
                                    kind = TelemetryLogDetailItemKind.PREVIOUS,
                                    telemetryJson = """{"speed":118}""",
                                ),
                            ),
                    ),
            )
        }

        rule.onNodeWithText("読み上げ文言").assertExists()
        rule.onNodeWithText("イエローフラッグ").assertExists()
        rule.onNodeWithText("選択したログ").assertExists()
        rule.onNodeWithText("""{"speed":120}""").assertExists()
        rule.onNodeWithText("一つ前のログ").assertExists()
        rule.onNodeWithText("""{"speed":118}""").assertExists()
    }

    @Test
    fun `読み上げなしの理由を切り替えて表示する`() {
        val uiState = mutableStateOf(TelemetryLogDetailUiState(skipReason = TelemetryLogDetailSkipReason.PRIORITY))
        rule.setContent {
            TelemetryLogDetailContent(uiState = uiState.value)
        }

        rule.onNodeWithText("読み上げなし：ほかの読み上げを優先したため").assertExists()
        rule.onNodeWithText("優先度が同じか高い読み上げの再生中でした。").assertExists()

        rule.runOnIdle {
            uiState.value = TelemetryLogDetailUiState(skipReason = TelemetryLogDetailSkipReason.NO_TEXT)
        }

        rule.onNodeWithText("読み上げなし：文言がないか、音声合成が使えないため").assertExists()
        rule.onNodeWithText("読み上げ文言と、端末の音声合成の設定を確認してください。").assertExists()
    }
}
