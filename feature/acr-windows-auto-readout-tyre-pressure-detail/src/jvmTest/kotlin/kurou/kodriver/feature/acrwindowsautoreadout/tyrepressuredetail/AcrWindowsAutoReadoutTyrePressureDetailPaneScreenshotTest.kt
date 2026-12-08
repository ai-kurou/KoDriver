package kurou.kodriver.feature.acrwindowsautoreadout.tyrepressuredetail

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

class AcrWindowsAutoReadoutTyrePressureDetailPaneScreenshotTest {
    @Test
    fun `スマホ幅`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(360.dp, 1480.dp)) {
                            AcrWindowsAutoReadoutTyrePressureDetailPaneContent(
                                uiState =
                                    AcrWindowsAutoReadoutTyrePressureDetailUiState(
                                        isTextToSpeechAvailable = true,
                                    ),
                            )
                        }
                    }
                }
            }
            onRoot().captureRoboImage()
        }

    @Test
    fun `デフォルト`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(1560.dp, 1080.dp)) {
                            AcrWindowsAutoReadoutTyrePressureDetailPaneContent(
                                uiState =
                                    AcrWindowsAutoReadoutTyrePressureDetailUiState(
                                        isTextToSpeechAvailable = true,
                                    ),
                            )
                        }
                    }
                }
            }
            onRoot().captureRoboImage()
        }

    @Test
    fun `TTS利用不可`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(1560.dp, 1080.dp)) {
                            AcrWindowsAutoReadoutTyrePressureDetailPaneContent(
                                uiState = AcrWindowsAutoReadoutTyrePressureDetailUiState(),
                            )
                        }
                    }
                }
            }
            onRoot().captureRoboImage()
        }
}
