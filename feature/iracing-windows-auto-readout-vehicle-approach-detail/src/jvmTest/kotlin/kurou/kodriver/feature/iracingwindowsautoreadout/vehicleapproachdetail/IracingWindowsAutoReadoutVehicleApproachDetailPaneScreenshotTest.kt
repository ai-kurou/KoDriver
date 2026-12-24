package kurou.kodriver.feature.iracingwindowsautoreadout.vehicleapproachdetail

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

class IracingWindowsAutoReadoutVehicleApproachDetailPaneScreenshotTest {
    private fun capture(uiState: IracingWindowsAutoReadoutVehicleApproachDetailUiState) =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(1560.dp, 1080.dp)) {
                            IracingWindowsAutoReadoutVehicleApproachDetailPaneContent(uiState = uiState)
                        }
                    }
                }
            }
            onRoot().captureRoboImage()
        }

    private val available = IracingWindowsAutoReadoutVehicleApproachDetailUiState(isTextToSpeechAvailable = true)

    @Test
    fun `デフォルト`() = capture(available)

    @Test
    fun `編集済み文言のリセットボタン表示`() =
        capture(
            available.copy(
                sustainedReadoutEnabled = true,
                texts = VehicleApproachReadoutItem.entries.associateWith { "編集済みの読み上げ文言" },
            ),
        )

    @Test
    fun `TTS利用不可`() = capture(IracingWindowsAutoReadoutVehicleApproachDetailUiState())

    @Test
    fun `ヘルプボトムシート`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(480.dp, 480.dp)) {
                            VehicleApproachHelpSheetContent()
                        }
                    }
                }
            }
            onRoot().captureRoboImage()
        }
}
