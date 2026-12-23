package kurou.kodriver.feature.iracingwindowsdebugstatedetail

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

class IracingWindowsDebugStateDetailPaneScreenshotTest {
    @Test
    fun `デフォルト データ未取得`() = captureScreenshot(IracingWindowsDebugStateDetailUiState())

    @Test
    fun `全カードにデータ取得済み`() =
        captureScreenshot(
            IracingWindowsDebugStateDetailUiState(
                status = status(),
                telemetry = telemetry(),
                enabledCardKeys = IracingWindowsDebugStateCardKey.entries.toSet(),
            ),
        )

    private fun captureScreenshot(uiState: IracingWindowsDebugStateDetailUiState) =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(1560.dp, 1080.dp)) {
                            IracingWindowsDebugStateDetailPaneContent(
                                uiState = uiState,
                                canNavigateBack = true,
                                onBack = {},
                            )
                        }
                    }
                }
            }
            onRoot().captureRoboImage()
        }
}
