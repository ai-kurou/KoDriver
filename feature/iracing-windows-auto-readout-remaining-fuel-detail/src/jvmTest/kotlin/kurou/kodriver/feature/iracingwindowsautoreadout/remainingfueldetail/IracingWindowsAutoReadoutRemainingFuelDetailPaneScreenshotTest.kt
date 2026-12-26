package kurou.kodriver.feature.iracingwindowsautoreadout.remainingfueldetail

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

class IracingWindowsAutoReadoutRemainingFuelDetailPaneScreenshotTest {
    // スマホ幅で文言欄・挿入チップ・残量説明の配置を確認する。
    @Test
    fun `スマホ幅のチップ行`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(360.dp, 1080.dp)) {
                            IracingWindowsAutoReadoutRemainingFuelDetailPaneContent(
                                uiState =
                                    IracingWindowsAutoReadoutRemainingFuelDetailUiState(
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
                            IracingWindowsAutoReadoutRemainingFuelDetailPaneContent(
                                uiState =
                                    IracingWindowsAutoReadoutRemainingFuelDetailUiState(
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
    fun `警告OFF時`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(1560.dp, 1080.dp)) {
                            IracingWindowsAutoReadoutRemainingFuelDetailPaneContent(
                                uiState =
                                    IracingWindowsAutoReadoutRemainingFuelDetailUiState(
                                        enabled = false,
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
    fun `空白文言`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(1560.dp, 1080.dp)) {
                            IracingWindowsAutoReadoutRemainingFuelDetailPaneContent(
                                uiState =
                                    IracingWindowsAutoReadoutRemainingFuelDetailUiState(
                                        readoutText = "",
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
                            IracingWindowsAutoReadoutRemainingFuelDetailPaneContent(
                                uiState =
                                    IracingWindowsAutoReadoutRemainingFuelDetailUiState(
                                        isTextToSpeechAvailable = false,
                                    ),
                            )
                        }
                    }
                }
            }
            onRoot().captureRoboImage()
        }

    @Test
    fun `未知のプレースホルダー`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(1560.dp, 1080.dp)) {
                            IracingWindowsAutoReadoutRemainingFuelDetailPaneContent(
                                uiState =
                                    IracingWindowsAutoReadoutRemainingFuelDetailUiState(
                                        readoutText = "{wheel}",
                                        isTextToSpeechAvailable = true,
                                    ),
                            )
                        }
                    }
                }
            }
            onRoot().captureRoboImage()
        }
}
