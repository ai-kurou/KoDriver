package kurou.kodriver.feature.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kurou.kodriver.buildlogic.screenshottest.captureRoboImage
import kurou.kodriver.buildlogic.screenshottest.composeScreenshotTest
import kurou.kodriver.core.designsystem.KoDriverTheme
import org.junit.Test

/**
 * グリッドは幅に応じて列数が変わるため、1列から5列になる幅をそれぞれ撮る。
 * 1列は全カードが縦に並ぶので、他より高くする。
 */
class SimulatorSelectionScreenScreenshotTest {
    @Test
    fun `1列`() = composeScreenshotTest { captureSimulatorSelectionScreen(width = 360.dp, height = 1080.dp) }

    @Test
    fun `2列`() = composeScreenshotTest { captureSimulatorSelectionScreen(width = 720.dp) }

    @Test
    fun `3列`() = composeScreenshotTest { captureSimulatorSelectionScreen(width = 1080.dp) }

    @Test
    fun `4列`() = composeScreenshotTest { captureSimulatorSelectionScreen(width = 1360.dp) }

    @Test
    fun `5列`() = composeScreenshotTest { captureSimulatorSelectionScreen(width = 1560.dp) }

    private fun DesktopComposeUiTest.captureSimulatorSelectionScreen(
        width: Dp,
        height: Dp = 640.dp,
    ) {
        setContent {
            KoDriverTheme {
                Box(modifier = Modifier.requiredSize(width, height)) {
                    SimulatorSelectionScreen(
                        selectedSimulatorId = "lmu_windows",
                        onSimulatorSelected = {},
                        onDismiss = {},
                    )
                }
            }
        }
        onRoot().captureRoboImage()
    }
}
