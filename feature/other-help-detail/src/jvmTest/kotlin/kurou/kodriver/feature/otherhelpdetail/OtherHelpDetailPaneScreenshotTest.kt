package kurou.kodriver.feature.otherhelpdetail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import kurou.kodriver.buildlogic.screenshottest.captureRoboImage
import kurou.kodriver.buildlogic.screenshottest.composeScreenshotTest
import kurou.kodriver.core.designsystem.KoDriverTheme
import org.junit.Test

class OtherHelpDetailPaneScreenshotTest {
    @Test
    fun `デスクトップ`() = capture(isDesktop = true)

    @Test
    fun `Android`() = capture(isDesktop = false)

    private fun capture(isDesktop: Boolean) =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(1560.dp, 1080.dp)) {
                            OtherHelpDetailPane(canNavigateBack = true, onBack = {}, isDesktop = isDesktop)
                        }
                    }
                }
            }
            onRoot().captureRoboImage()
        }
}
