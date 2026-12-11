package kurou.kodriver.feature.othersupportdetail

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kurou.kodriver.core.designsystem.KoDriverTheme
import org.junit.Rule
import org.junit.Test

class OtherSupportDetailUriWiringTest {
    @get:Rule
    val rule = createComposeRule()

    private val uriHandler: UriHandler = mockk()

    @Test
    fun `支援ボタンをクリックするとKo-fiのURLが開かれる`() {
        every { uriHandler.openUri("https://ko-fi.com/saitouyusuke") } returns Unit
        rule.setContent {
            CompositionLocalProvider(LocalUriHandler provides uriHandler) {
                KoDriverTheme {
                    OtherSupportDetailPane(canNavigateBack = false, onBack = {})
                }
            }
        }

        rule.onNodeWithContentDescription("Ko-fi で開発を支援する").performClick()

        verify(exactly = 1) { uriHandler.openUri("https://ko-fi.com/saitouyusuke") }
        confirmVerified(uriHandler)
    }
}
