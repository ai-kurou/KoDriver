package kurou.kodriver.presentation

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

class AppUpdateFailedDialogTest {
    @get:Rule
    val rule = createComposeRule()

    private val haptic: HapticFeedback = mockk()
    private val uriHandler: UriHandler = mockk()
    private var dismissCount = 0

    @Test
    fun `リリースページを開くとURLを開いて閉じる`() {
        every { uriHandler.openUri("https://github.com/ai-kurou/KoDriver/releases") } returns Unit
        show()
        rule.onNodeWithText("更新できませんでした").assertIsDisplayed()
        rule
            .onNodeWithText("インストールが完了しませんでした。リリースページからインストーラーをダウンロードして更新できます。")
            .assertIsDisplayed()

        rule.onNodeWithText("リリースページを開く").performClick()

        verify(exactly = 1) { uriHandler.openUri("https://github.com/ai-kurou/KoDriver/releases") }
        verifyDismissedOnce()
    }

    @Test
    fun `閉じるを押すとURLを開かずに閉じる`() {
        show()

        rule.onNodeWithText("閉じる").performClick()

        verifyDismissedOnce()
    }

    private fun verifyDismissedOnce() {
        verify(exactly = 1) { haptic.performHapticFeedback(HapticFeedbackType.ContextClick) }
        assertEquals(1, dismissCount)
        confirmVerified(haptic, uriHandler)
    }

    private fun show() {
        every { haptic.performHapticFeedback(HapticFeedbackType.ContextClick) } returns Unit
        rule.setContent {
            CompositionLocalProvider(
                LocalHapticFeedback provides haptic,
                LocalUriHandler provides uriHandler,
            ) {
                AppTheme {
                    AppUpdateFailedDialog(onDismiss = { dismissCount++ })
                }
            }
        }
    }
}
