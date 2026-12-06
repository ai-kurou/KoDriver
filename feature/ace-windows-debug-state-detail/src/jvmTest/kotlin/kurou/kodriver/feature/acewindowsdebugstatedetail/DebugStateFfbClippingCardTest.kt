package kurou.kodriver.feature.acewindowsdebugstatedetail

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import kurou.kodriver.domain.acewindows.model.AceWindowsFfbClippingData
import org.junit.Rule
import org.junit.Test

class DebugStateFfbClippingCardTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `FFBが未取得の場合は未取得と表示する`() {
        rule.setContent {
            MaterialTheme {
                FfbClippingContent(ffbClipping = null)
            }
        }

        rule.onNodeWithText("未取得").assertIsDisplayed()
    }

    @Test
    fun `クリッピングしていない場合は強度を百分率で表示する`() {
        rule.setContent {
            MaterialTheme {
                FfbClippingContent(ffbClipping = AceWindowsFfbClippingData(ffbStrength = 0.5f))
            }
        }

        rule.onNodeWithText("クリッピングなし").assertIsDisplayed()
        rule.onNodeWithText("強度 50.0%").assertIsDisplayed()
    }

    @Test
    fun `強度が1に達するとクリッピング中と表示する`() {
        rule.setContent {
            MaterialTheme {
                AceWindowsDebugStateDetailPaneContent(
                    uiState =
                        AceWindowsDebugStateDetailUiState(
                            cardOrder = listOf(AceWindowsDebugStateCardKey.FFB_CLIPPING),
                            aceWindows =
                                AceWindowsDebugState(ffbClipping = AceWindowsFfbClippingData(ffbStrength = 1.0f)),
                        ),
                    canNavigateBack = true,
                    onBack = {},
                )
            }
        }

        rule.onNodeWithText("FFB").assertIsDisplayed()
        rule.onNodeWithText("クリッピング中").assertIsDisplayed()
        rule.onNodeWithText("強度 100.0%").assertIsDisplayed()
    }
}
