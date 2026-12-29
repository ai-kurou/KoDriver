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
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsCarLeftRight
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsEngineWarningData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsEngineWarningType
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagType
import org.junit.Test

class IracingWindowsDebugStateDetailPaneScreenshotTest {
    @Test
    fun `デフォルト データ未取得`() = captureScreenshot(IracingWindowsDebugStateDetailUiState())

    @Test
    fun `全カードにデータ取得済み`() =
        captureScreenshot(
            IracingWindowsDebugStateDetailUiState(
                status =
                    status(sessionFlags = SESSION_FLAGS, carLeftRight = IracingWindowsCarLeftRight.CAR_LEFT_RIGHT)
                        .copy(myIncidentCount = 4, driverIncidentCount = 6, teamIncidentCount = 10),
                flag = IracingWindowsFlagData.fromSessionFlags(SESSION_FLAGS),
                engineWarning =
                    IracingWindowsEngineWarningData(
                        setOf(
                            IracingWindowsEngineWarningType.WATER_TEMPERATURE,
                            IracingWindowsEngineWarningType.OIL_PRESSURE,
                        ),
                    ),
                telemetry = telemetry().copy(steeringWheelPctTorque = 1f),
                fuelConsumptionLiters = 2.5f,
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

private val SESSION_FLAGS = IracingWindowsFlagType.YELLOW.bit or IracingWindowsFlagType.BLUE.bit
