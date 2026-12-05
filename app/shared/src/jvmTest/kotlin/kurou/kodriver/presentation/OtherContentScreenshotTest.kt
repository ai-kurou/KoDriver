package kurou.kodriver.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Surface
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import kurou.kodriver.buildlogic.screenshottest.captureRoboImage
import kurou.kodriver.buildlogic.screenshottest.composeScreenshotTest
import kurou.kodriver.buildlogic.screenshottest.singlePaneDirective
import kurou.kodriver.buildlogic.screenshottest.twoPaneDirective
import kurou.kodriver.feature.lmuwindowsdebugstatedetail.LmuWindowsDebugStateDetailPaneContent
import kurou.kodriver.feature.lmuwindowsdebugstatedetail.LmuWindowsDebugStateDetailUiState
import kurou.kodriver.feature.otherconsoleipdetail.OtherConsoleIpDetailPaneContent
import kurou.kodriver.feature.otherconsoleipdetail.OtherConsoleIpDetailUiState
import kurou.kodriver.feature.otherfeedbackdetail.OtherFeedbackDetailPaneContent
import kurou.kodriver.feature.otherfeedbackdetail.OtherFeedbackDetailUiState
import kurou.kodriver.feature.otherlicensedetail.OtherLicenseDetailPane
import kurou.kodriver.feature.otherlist.OtherListContent
import kurou.kodriver.feature.otherlist.OtherListItemType
import kurou.kodriver.feature.otherlist.OtherListUiState
import kurou.kodriver.feature.otheroverlaybackgroundopacitydetail.OtherOverlayBackgroundOpacityDetailPaneContent
import kurou.kodriver.feature.otheroverlaybackgroundopacitydetail.OtherOverlayBackgroundOpacityDetailUiState
import kurou.kodriver.feature.othervoicepitchdetail.OtherVoicePitchDetailPaneContent
import kurou.kodriver.feature.othervoicepitchdetail.OtherVoicePitchDetailUiState
import kurou.kodriver.feature.othervoicespeeddetail.OtherVoiceSpeedDetailPaneContent
import kurou.kodriver.feature.othervoicespeeddetail.OtherVoiceSpeedDetailUiState
import kurou.kodriver.feature.othervolumedetail.OtherVolumeDetailPaneContent
import kurou.kodriver.feature.othervolumedetail.OtherVolumeDetailUiState
import org.junit.Test

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
class OtherContentScreenshotTest {
    // Windows版KoDriverへ接続するIPアドレスは Android 専用項目のため JVM では表示しない。

    @Test
    fun `ゲーム機とSimHubへ接続するIPアドレス詳細を表示`() =
        composeScreenshotTest {
            setContent {
                AppTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(840.dp, 640.dp)) {
                            OtherListContent(
                                uiState = OtherListUiState(selectedItem = OtherListItemType.ConsoleIp),
                                onItemSelected = {},
                                onClearSelectedItem = {},
                                scaffoldDirective = twoPaneDirective,
                                detailContent = { itemType, canNavigateBack, onBack, _, _, _ ->
                                    if (itemType == OtherListItemType.ConsoleIp) {
                                        OtherConsoleIpDetailPaneContent(
                                            uiState = OtherConsoleIpDetailUiState(inputAddress = "192.168.1.100"),
                                            canNavigateBack = canNavigateBack,
                                            onBack = onBack,
                                        )
                                    }
                                },
                            )
                        }
                    }
                }
            }

            onRoot().captureRoboImage()
        }

    @Test
    fun `音量詳細を表示`() =
        composeScreenshotTest {
            setContent {
                AppTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(840.dp, 1080.dp)) {
                            OtherListContent(
                                uiState = OtherListUiState(selectedItem = OtherListItemType.Volume),
                                onItemSelected = {},
                                onClearSelectedItem = {},
                                scaffoldDirective = twoPaneDirective,
                                detailContent = { itemType, canNavigateBack, onBack, _, _, _ ->
                                    if (itemType == OtherListItemType.Volume) {
                                        OtherVolumeDetailPaneContent(
                                            uiState = OtherVolumeDetailUiState(volume = 80),
                                            canNavigateBack = canNavigateBack,
                                            onBack = onBack,
                                        )
                                    }
                                },
                            )
                        }
                    }
                }
            }

            onRoot().captureRoboImage()
        }

    @Test
    fun `読み上げ速度詳細を表示`() =
        composeScreenshotTest {
            setContent {
                AppTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(840.dp, 640.dp)) {
                            OtherListContent(
                                uiState = OtherListUiState(selectedItem = OtherListItemType.VoiceSpeed),
                                onItemSelected = {},
                                onClearSelectedItem = {},
                                scaffoldDirective = twoPaneDirective,
                                detailContent = { itemType, canNavigateBack, onBack, _, _, _ ->
                                    if (itemType == OtherListItemType.VoiceSpeed) {
                                        OtherVoiceSpeedDetailPaneContent(
                                            uiState = OtherVoiceSpeedDetailUiState(),
                                            canNavigateBack = canNavigateBack,
                                            onBack = onBack,
                                        )
                                    }
                                },
                            )
                        }
                    }
                }
            }

            onRoot().captureRoboImage()
        }

    @Test
    fun `声の高さ詳細を表示`() =
        composeScreenshotTest {
            setContent {
                AppTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(840.dp, 640.dp)) {
                            OtherListContent(
                                uiState = OtherListUiState(selectedItem = OtherListItemType.VoicePitch),
                                onItemSelected = {},
                                onClearSelectedItem = {},
                                scaffoldDirective = twoPaneDirective,
                                detailContent = { itemType, canNavigateBack, onBack, _, _, _ ->
                                    if (itemType == OtherListItemType.VoicePitch) {
                                        OtherVoicePitchDetailPaneContent(
                                            uiState = OtherVoicePitchDetailUiState(),
                                            canNavigateBack = canNavigateBack,
                                            onBack = onBack,
                                        )
                                    }
                                },
                            )
                        }
                    }
                }
            }

            onRoot().captureRoboImage()
        }

    @Test
    fun `背景の透明度詳細を表示`() =
        composeScreenshotTest {
            setContent {
                AppTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(840.dp, 640.dp)) {
                            OtherListContent(
                                uiState = OtherListUiState(selectedItem = OtherListItemType.OverlayBackgroundOpacity),
                                onItemSelected = {},
                                onClearSelectedItem = {},
                                scaffoldDirective = twoPaneDirective,
                                detailContent = { itemType, canNavigateBack, onBack, _, _, _ ->
                                    if (itemType == OtherListItemType.OverlayBackgroundOpacity) {
                                        OtherOverlayBackgroundOpacityDetailPaneContent(
                                            uiState = OtherOverlayBackgroundOpacityDetailUiState(opacity = 50),
                                            canNavigateBack = canNavigateBack,
                                            onBack = onBack,
                                        )
                                    }
                                },
                            )
                        }
                    }
                }
            }

            onRoot().captureRoboImage()
        }

    @Test
    fun `フィードバックを送信を表示`() =
        composeScreenshotTest {
            setContent {
                AppTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(840.dp, 1080.dp)) {
                            OtherListContent(
                                uiState = OtherListUiState(selectedItem = OtherListItemType.Feedback),
                                onItemSelected = {},
                                onClearSelectedItem = {},
                                scaffoldDirective = twoPaneDirective,
                                detailContent = { itemType, canNavigateBack, onBack, _, _, _ ->
                                    if (itemType == OtherListItemType.Feedback) {
                                        OtherFeedbackDetailPaneContent(
                                            uiState = OtherFeedbackDetailUiState(),
                                            canNavigateBack = canNavigateBack,
                                            onBack = onBack,
                                        )
                                    }
                                },
                            )
                        }
                    }
                }
            }

            onRoot().captureRoboImage()
        }

    @Test
    fun `ライセンスを表示`() =
        composeScreenshotTest {
            setContent {
                AppTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(840.dp, 640.dp)) {
                            OtherListContent(
                                uiState = OtherListUiState(selectedItem = OtherListItemType.License),
                                onItemSelected = {},
                                onClearSelectedItem = {},
                                scaffoldDirective = twoPaneDirective,
                                detailContent = { itemType, canNavigateBack, onBack, _, _, _ ->
                                    if (itemType == OtherListItemType.License) {
                                        OtherLicenseDetailPane(
                                            canNavigateBack = canNavigateBack,
                                            onBack = onBack,
                                        )
                                    }
                                },
                            )
                        }
                    }
                }
            }

            onRoot().captureRoboImage()
        }

    @Test
    fun `DebugStateDetailを表示`() =
        composeScreenshotTest {
            setContent {
                AppTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(840.dp, 640.dp)) {
                            OtherListContent(
                                uiState = OtherListUiState(selectedItem = OtherListItemType.DebugState),
                                onItemSelected = {},
                                onClearSelectedItem = {},
                                scaffoldDirective = twoPaneDirective,
                                detailContent = { itemType, canNavigateBack, onBack, _, _, _ ->
                                    if (itemType == OtherListItemType.DebugState) {
                                        LmuWindowsDebugStateDetailPaneContent(
                                            uiState = LmuWindowsDebugStateDetailUiState(),
                                            canNavigateBack = canNavigateBack,
                                            onBack = onBack,
                                        )
                                    }
                                },
                            )
                        }
                    }
                }
            }

            onRoot().captureRoboImage()
        }

    @Test
    fun `一覧のみ表示`() =
        composeScreenshotTest {
            setContent {
                AppTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(840.dp, 640.dp)) {
                            OtherListContent(
                                uiState = OtherListUiState(selectedItem = null),
                                onItemSelected = {},
                                onClearSelectedItem = {},
                                scaffoldDirective = singlePaneDirective,
                            )
                        }
                    }
                }
            }

            onRoot().captureRoboImage()
        }
}
