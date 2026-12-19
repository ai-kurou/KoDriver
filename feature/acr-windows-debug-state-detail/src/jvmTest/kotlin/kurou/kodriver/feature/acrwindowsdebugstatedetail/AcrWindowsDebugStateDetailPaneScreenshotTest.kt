package kurou.kodriver.feature.acrwindowsdebugstatedetail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import kurou.kodriver.buildlogic.screenshottest.captureRoboImage
import kurou.kodriver.buildlogic.screenshottest.composeScreenshotTest
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStageProgressData
import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
import kurou.kodriver.domain.model.CelsiusReading
import kurou.kodriver.domain.model.PressureKpa
import kurou.kodriver.domain.model.WheelIndex
import org.junit.Test

class AcrWindowsDebugStateDetailPaneScreenshotTest {
    @Test
    fun `デフォルト データ未取得`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(1560.dp, 1080.dp)) {
                            AcrWindowsDebugStateDetailPaneContent(
                                uiState = AcrWindowsDebugStateDetailUiState(),
                                canNavigateBack = true,
                                onBack = {},
                            )
                        }
                    }
                }
            }
            onRoot().captureRoboImage()
        }

    @Test
    fun `全カードにデータ取得済み`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(1560.dp, 1080.dp)) {
                            AcrWindowsDebugStateDetailPaneContent(
                                uiState = filledUiState,
                                canNavigateBack = true,
                                onBack = {},
                            )
                        }
                    }
                }
            }
            onRoot().captureRoboImage()
        }

    private val filledUiState =
        AcrWindowsDebugStateDetailUiState(
            stageProgress = AcrWindowsStageProgressData(distanceTraveledMeters = 4200f, stageLengthMeters = 5000f),
            vehicle =
                AcrWindowsVehicleData(
                    isActive = true,
                    speedKmh = 123.4f,
                    engineRpm = 6500,
                    gear = 4,
                    brakeTemperatures =
                        WheelIndex.entries
                            .associateWith {
                                CelsiusReading(350.5f)
                            },
                    tyrePressures = WheelIndex.entries.associateWith { PressureKpa(206.8) },
                ),
            enabledCardKeys = AcrWindowsDebugStateCardKey.entries.toSet(),
        )
}
