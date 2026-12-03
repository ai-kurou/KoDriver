package kurou.kodriver.feature.otherlist

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test

private const val KEEP_SCREEN_ON_SUMMARY =
    "画面オフや他アプリ表示中は、読み上げと音声認識が止まります"

class OtherListPaneKeepScreenOnTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `画面スリープ無効がONのとき説明に画面オフやバックグラウンドで止まることを表示する`() {
        setPane(keepScreenOn = true)

        rule.onNodeWithText(KEEP_SCREEN_ON_SUMMARY).assertIsDisplayed()
    }

    @Test
    fun `画面スリープ無効がOFFのときも説明に画面オフやバックグラウンドで止まることを表示する`() {
        setPane(keepScreenOn = false)

        rule.onNodeWithText(KEEP_SCREEN_ON_SUMMARY).assertIsDisplayed()
    }

    private fun setPane(keepScreenOn: Boolean) {
        rule.setContent {
            OtherListPane(
                uiState =
                    OtherListUiState(
                        items = listOf(OtherListItemType.KeepScreenOn),
                        keepScreenOn = keepScreenOn,
                    ),
                onItemClick = {},
                onOverlayVisibleChange = {},
                onKeepScreenOnChange = {},
                onDynamicColorEnabledChange = {},
                onHapticFeedbackEnabledChange = {},
                onStartupEnabledChange = {},
            )
        }
    }
}
