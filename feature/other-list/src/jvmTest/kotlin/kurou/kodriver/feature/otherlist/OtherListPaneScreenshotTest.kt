package kurou.kodriver.feature.otherlist

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import kurou.kodriver.buildlogic.screenshottest.captureRoboImage
import kurou.kodriver.buildlogic.screenshottest.composeScreenshotTest
import kurou.kodriver.core.designsystem.KoDriverTheme
import org.junit.Test

class OtherListPaneScreenshotTest {
    @Test
    fun `デフォルト`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(360.dp, 1080.dp)) {
                            OtherListPane(
                                uiState = OtherListUiState(),
                                onItemClick = {},
                                onOverlayVisibleChange = {},
                                onKeepScreenOnChange = {},
                                onDynamicColorEnabledChange = {},
                                onHapticFeedbackEnabledChange = {},
                                onStartupEnabledChange = {},
                                onAutoSwitchSimulatorEnabledChange = {},
                            )
                        }
                    }
                }
            }

            onRoot().captureRoboImage()
        }

    @Test
    fun `データログを情報の下に表示`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(360.dp, 1080.dp)) {
                            OtherListPane(
                                uiState =
                                    OtherListUiState(
                                        items =
                                            listOf(
                                                OtherListItemType.Startup,
                                                OtherListItemType.GitHubRepository,
                                                OtherListItemType.ResetAutoReadoutSettings,
                                                OtherListItemType.ResetManualReadoutSettings,
                                                OtherListItemType.DeleteAllLogs,
                                            ),
                                    ),
                                onItemClick = {},
                                onOverlayVisibleChange = {},
                                onKeepScreenOnChange = {},
                                onDynamicColorEnabledChange = {},
                                onHapticFeedbackEnabledChange = {},
                                onStartupEnabledChange = {},
                                onAutoSwitchSimulatorEnabledChange = {},
                            )
                        }
                    }
                }
            }

            onRoot().captureRoboImage()
        }

    @Test
    fun `接続先IPアドレスを表示`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(360.dp, 1080.dp)) {
                            OtherListPane(
                                uiState =
                                    OtherListUiState(
                                        items = listOf(OtherListItemType.ServerIp),
                                        serverIp = "192.168.1.100",
                                    ),
                                onItemClick = {},
                                onOverlayVisibleChange = {},
                                onKeepScreenOnChange = {},
                                onDynamicColorEnabledChange = {},
                                onHapticFeedbackEnabledChange = {},
                                onStartupEnabledChange = {},
                                onAutoSwitchSimulatorEnabledChange = {},
                            )
                        }
                    }
                }
            }

            onRoot().captureRoboImage()
        }

    @Test
    fun `ゲーム機のIPアドレスとポートを表示`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(360.dp, 1080.dp)) {
                            OtherListPane(
                                uiState =
                                    OtherListUiState(
                                        items = listOf(OtherListItemType.ConsoleIp),
                                        consoleAddress = "192.168.1.100",
                                        consolePort = 33741,
                                    ),
                                onItemClick = {},
                                onOverlayVisibleChange = {},
                                onKeepScreenOnChange = {},
                                onDynamicColorEnabledChange = {},
                                onHapticFeedbackEnabledChange = {},
                                onStartupEnabledChange = {},
                                onAutoSwitchSimulatorEnabledChange = {},
                            )
                        }
                    }
                }
            }

            onRoot().captureRoboImage()
        }

    @Test
    fun `アップデートバッジを表示`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(360.dp, 1080.dp)) {
                            OtherListPane(
                                uiState = OtherListUiState(hasAppUpdate = true),
                                onItemClick = {},
                                onOverlayVisibleChange = {},
                                onKeepScreenOnChange = {},
                                onDynamicColorEnabledChange = {},
                                onHapticFeedbackEnabledChange = {},
                                onStartupEnabledChange = {},
                                onAutoSwitchSimulatorEnabledChange = {},
                            )
                        }
                    }
                }
            }

            onNode(hasScrollAction()).performScrollToNode(hasText("リリースページ"))
            onRoot().captureRoboImage()
        }

    @Test
    fun `アプリ内で更新できる場合はボタンを表示`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(360.dp, 1080.dp)) {
                            OtherListPane(
                                uiState =
                                    OtherListUiState(
                                        hasAppUpdate = true,
                                        inAppUpdateSupported = true,
                                        appUpdateInstall = OtherListAppUpdateInstallState.Idle,
                                    ),
                                onItemClick = {},
                                onOverlayVisibleChange = {},
                                onKeepScreenOnChange = {},
                                onDynamicColorEnabledChange = {},
                                onHapticFeedbackEnabledChange = {},
                                onStartupEnabledChange = {},
                                onAutoSwitchSimulatorEnabledChange = {},
                            )
                        }
                    }
                }
            }

            onNode(hasScrollAction()).performScrollToNode(hasText("リリースページ"))
            onRoot().captureRoboImage()
        }

    @Test
    fun `アプリ内更新のダウンロード中は進行バーを表示`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(360.dp, 1080.dp)) {
                            OtherListPane(
                                uiState =
                                    OtherListUiState(
                                        hasAppUpdate = true,
                                        inAppUpdateSupported = true,
                                        appUpdateInstall = OtherListAppUpdateInstallState.Downloading(45, 100),
                                    ),
                                onItemClick = {},
                                onOverlayVisibleChange = {},
                                onKeepScreenOnChange = {},
                                onDynamicColorEnabledChange = {},
                                onHapticFeedbackEnabledChange = {},
                                onStartupEnabledChange = {},
                                onAutoSwitchSimulatorEnabledChange = {},
                            )
                        }
                    }
                }
            }

            onNode(hasScrollAction()).performScrollToNode(hasText("リリースページ"))
            onRoot().captureRoboImage()
        }

    @Test
    fun `アプリ内更新が失敗したら理由と再試行を表示`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(360.dp, 1080.dp)) {
                            OtherListPane(
                                uiState =
                                    OtherListUiState(
                                        hasAppUpdate = true,
                                        inAppUpdateSupported = true,
                                        appUpdateInstall =
                                            OtherListAppUpdateInstallState.Failed(
                                                OtherListAppUpdateFailure.HashMismatch,
                                            ),
                                    ),
                                onItemClick = {},
                                onOverlayVisibleChange = {},
                                onKeepScreenOnChange = {},
                                onDynamicColorEnabledChange = {},
                                onHapticFeedbackEnabledChange = {},
                                onStartupEnabledChange = {},
                                onAutoSwitchSimulatorEnabledChange = {},
                            )
                        }
                    }
                }
            }

            onNode(hasScrollAction()).performScrollToNode(hasText("リリースページ"))
            onRoot().captureRoboImage()
        }

    @Test
    fun `インストールが署名違いで拒否されたら再インストールの案内と再試行を表示`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(360.dp, 1080.dp)) {
                            OtherListPane(
                                uiState =
                                    OtherListUiState(
                                        hasAppUpdate = true,
                                        inAppUpdateSupported = true,
                                        appUpdateInstall =
                                            OtherListAppUpdateInstallState.Failed(
                                                OtherListAppUpdateFailure.InstallSignatureMismatch,
                                            ),
                                    ),
                                onItemClick = {},
                                onOverlayVisibleChange = {},
                                onKeepScreenOnChange = {},
                                onDynamicColorEnabledChange = {},
                                onHapticFeedbackEnabledChange = {},
                                onStartupEnabledChange = {},
                                onAutoSwitchSimulatorEnabledChange = {},
                            )
                        }
                    }
                }
            }

            onNode(hasScrollAction()).performScrollToNode(hasText("リリースページ"))
            onRoot().captureRoboImage()
        }

    @Test
    fun `振動機能がない端末ではハプティックフィードバック項目が表示されない`() =
        composeScreenshotTest {
            // Desktop向けのbuildOtherListItems()は元々HapticFeedbackとAndroid専用TTS案内を含まないため、
            // AndroidのOS別フィルタ適用後の項目セットを起点にする。
            val itemsIncludingHapticFeedback =
                (OtherListItemType.entries - OtherListItemType.WindowsSpeechUnavailable).filterNot {
                    it == OtherListItemType.DebugState || it == OtherListItemType.Startup
                }
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(360.dp, 1080.dp)) {
                            OtherListPane(
                                uiState =
                                    OtherListUiState(
                                        items =
                                            itemsIncludingHapticFeedback.filterNot {
                                                it == OtherListItemType.HapticFeedback
                                            },
                                    ),
                                onItemClick = {},
                                onOverlayVisibleChange = {},
                                onKeepScreenOnChange = {},
                                onDynamicColorEnabledChange = {},
                                onHapticFeedbackEnabledChange = {},
                                onStartupEnabledChange = {},
                                onAutoSwitchSimulatorEnabledChange = {},
                            )
                        }
                    }
                }
            }

            onNode(hasScrollAction()).performScrollToNode(hasText("ライセンス"))
            onRoot().captureRoboImage()
        }

    @Test
    fun `デフォルトを最下部までスクロール`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(360.dp, 1080.dp)) {
                            OtherListPane(
                                uiState = OtherListUiState(),
                                onItemClick = {},
                                onOverlayVisibleChange = {},
                                onKeepScreenOnChange = {},
                                onDynamicColorEnabledChange = {},
                                onHapticFeedbackEnabledChange = {},
                                onStartupEnabledChange = {},
                                onAutoSwitchSimulatorEnabledChange = {},
                            )
                        }
                    }
                }
            }

            onNode(hasScrollAction()).performScrollToNode(hasText("ログをすべて削除"))
            onRoot().captureRoboImage()
        }

    @Test
    fun `アプリバージョン行を表示して最下部までスクロール`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(360.dp, 1080.dp)) {
                            OtherListPane(
                                uiState = OtherListUiState(appVersionLabel = "バージョン", appVersion = "1.2.3"),
                                onItemClick = {},
                                onOverlayVisibleChange = {},
                                onKeepScreenOnChange = {},
                                onDynamicColorEnabledChange = {},
                                onHapticFeedbackEnabledChange = {},
                                onStartupEnabledChange = {},
                                onAutoSwitchSimulatorEnabledChange = {},
                            )
                        }
                    }
                }
            }

            onNode(hasScrollAction()).performScrollToNode(hasText("ログをすべて削除"))
            onRoot().captureRoboImage()
        }

    @Test
    fun `Windows側で自動起動が無効な場合の案内を表示`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(360.dp, 1080.dp)) {
                            OtherListPane(
                                uiState =
                                    OtherListUiState(
                                        items =
                                            listOf(
                                                OtherListItemType.Theme,
                                                OtherListItemType.Startup,
                                                OtherListItemType.License,
                                            ),
                                        startupEnabled = true,
                                        startupDisabledByOs = true,
                                    ),
                                onItemClick = {},
                                onOverlayVisibleChange = {},
                                onKeepScreenOnChange = {},
                                onDynamicColorEnabledChange = {},
                                onHapticFeedbackEnabledChange = {},
                                onStartupEnabledChange = {},
                                onAutoSwitchSimulatorEnabledChange = {},
                            )
                        }
                    }
                }
            }

            onRoot().captureRoboImage()
        }

    @Test
    fun `Windows側で自動起動が無効な場合の案内をダークテーマで表示`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme(darkTheme = true) {
                    Surface {
                        Box(modifier = Modifier.requiredSize(360.dp, 1080.dp)) {
                            OtherListPane(
                                uiState =
                                    OtherListUiState(
                                        items =
                                            listOf(
                                                OtherListItemType.Theme,
                                                OtherListItemType.Startup,
                                                OtherListItemType.License,
                                            ),
                                        startupEnabled = true,
                                        startupDisabledByOs = true,
                                    ),
                                onItemClick = {},
                                onOverlayVisibleChange = {},
                                onKeepScreenOnChange = {},
                                onDynamicColorEnabledChange = {},
                                onHapticFeedbackEnabledChange = {},
                                onStartupEnabledChange = {},
                                onAutoSwitchSimulatorEnabledChange = {},
                            )
                        }
                    }
                }
            }

            onRoot().captureRoboImage()
        }
}
