package kurou.kodriver.feature.otherhelpdetail

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kurou.kodriver.core.designsystem.KoDriverTheme
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

class OtherHelpDetailPaneTest {
    @get:Rule
    val rule = createComposeRule()

    private val uriHandler: UriHandler = mockk()

    private fun show(isDesktop: Boolean) {
        rule.setContent {
            CompositionLocalProvider(LocalUriHandler provides uriHandler) {
                KoDriverTheme {
                    OtherHelpDetailPane(canNavigateBack = false, onBack = {}, isDesktop = isDesktop)
                }
            }
        }
    }

    @Test
    fun `デスクトップでは全カードが表示されタップでドキュメントが開かれる`() {
        val docs =
            mapOf(
                "Windows 版のインストール" to "windows-install.md",
                "Android 版のインストール" to "android-install.md",
                "GT7 (PS5) 接続設定" to "gt7-ps5-connection-setup.md",
                "ステアリングのボタンでホットキー" to "simhub-hotkey-setup.md",
            )
        docs.values.forEach {
            every { uriHandler.openUri("https://github.com/ai-kurou/KoDriver/blob/main/docs/$it") } returns Unit
        }
        show(isDesktop = true)

        docs.forEach { (title, file) ->
            rule.onNodeWithText(title).performClick()
            verify(exactly = 1) { uriHandler.openUri("https://github.com/ai-kurou/KoDriver/blob/main/docs/$file") }
        }
        confirmVerified(uriHandler)
    }

    @Test
    fun `Androidではデスクトップ専用カードが表示されない`() {
        show(isDesktop = false)

        rule.onNodeWithText("Android 版のインストール").assertExists()
        rule.onNodeWithText("GT7 (PS5) 接続設定").assertExists()
        rule.onNodeWithText("Windows 版のインストール").assertDoesNotExist()
        rule.onNodeWithText("ステアリングのボタンでホットキー").assertDoesNotExist()
    }

    @Test
    fun `Androidではグループごとのデスクトップ専用リンクだけが除かれる`() {
        val groups = helpGroups(isDesktop = false)

        assertEquals(listOf(1, 1), groups.map { it.links.size })
        assertEquals(listOf(2, 2), helpGroups(isDesktop = true).map { it.links.size })
    }
}
