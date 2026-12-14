package kurou.kodriver.feature.otherlist

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertTrue

class OtherListPaneKofiSupportTest {
    @get:Rule
    val rule = createComposeRule()

    private val uriHandler: UriHandler = mockk()

    private fun setPane(items: List<OtherListItemType>) {
        rule.setContent {
            CompositionLocalProvider(LocalUriHandler provides uriHandler) {
                OtherListPane(
                    uiState = OtherListUiState(items = items),
                    onItemClick = {},
                    onOverlayVisibleChange = {},
                    onKeepScreenOnChange = {},
                    onDynamicColorEnabledChange = {},
                    onHapticFeedbackEnabledChange = {},
                    onStartupEnabledChange = {},
                    onAutoSwitchSimulatorEnabledChange = {},
                )
            }
        }
    }

    @Test
    fun `開発支援の項目があると末尾のKo-fi支援ボタンでKo-fiのURLが開かれる`() {
        every { uriHandler.openUri("https://ko-fi.com/saitouyusuke") } returns Unit
        setPane(listOf(OtherListItemType.Support))

        rule
            .onNodeWithContentDescription("Ko-fi で開発を支援する")
            .assertIsDisplayed()
            .performScrollTo()
            .performClick()

        verify(exactly = 1) { uriHandler.openUri("https://ko-fi.com/saitouyusuke") }
        confirmVerified(uriHandler)
    }

    @Test
    fun `Ko-fi支援ボタンはデータ・ログカテゴリより下の最下部に置かれる`() {
        setPane(listOf(OtherListItemType.Support, OtherListItemType.ShowLogs))

        val logsBottom = rule.onNodeWithText("ログを表示").getUnclippedBoundsInRoot().bottom
        val kofiTop = rule.onNodeWithContentDescription("Ko-fi で開発を支援する").getUnclippedBoundsInRoot().top

        assertTrue(kofiTop >= logsBottom)
    }

    @Test
    fun `開発支援の項目がないとKo-fi支援ボタンは表示されない`() {
        setPane(listOf(OtherListItemType.License))

        rule.onNodeWithContentDescription("Ko-fi で開発を支援する").assertDoesNotExist()
        confirmVerified(uriHandler)
    }
}
