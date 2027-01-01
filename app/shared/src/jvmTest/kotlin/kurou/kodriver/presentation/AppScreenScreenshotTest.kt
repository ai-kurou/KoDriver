package kurou.kodriver.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kurou.kodriver.app.shared.generated.resources.Res
import kurou.kodriver.app.shared.generated.resources.banner_simulator_disconnected
import kurou.kodriver.app.shared.generated.resources.nav_more
import kurou.kodriver.buildlogic.screenshottest.captureRoboImage
import kurou.kodriver.buildlogic.screenshottest.composeScreenshotTest
import kurou.kodriver.buildlogic.screenshottest.singlePaneDirective
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.feature.autoreadoutlist.AutoReadoutContent
import kurou.kodriver.feature.autoreadoutlist.autoReadoutListModule
import kurou.kodriver.feature.autoreadoutlist.fakeAutoReadoutListModule
import kurou.kodriver.feature.autoreadoutlist.registerAllReadoutItemKeys
import kurou.kodriver.feature.otherlist.OtherListContent
import kurou.kodriver.feature.otherlist.OtherListUiState
import org.jetbrains.compose.resources.stringResource
import org.junit.AfterClass
import org.junit.BeforeClass
import org.junit.Test
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin as koinStop

class AppScreenScreenshotTest {
    companion object {
        @OptIn(ExperimentalCoroutinesApi::class)
        private val testDispatcher = UnconfinedTestDispatcher()

        @OptIn(ExperimentalCoroutinesApi::class)
        @BeforeClass
        @JvmStatic
        fun setUpKoin() {
            Dispatchers.setMain(testDispatcher)
            registerAllReadoutItemKeys()
            startKoin {
                modules(
                    listOf(
                        fakeAutoReadoutListModule,
                        autoReadoutListModule,
                    ),
                )
            }
        }

        @OptIn(ExperimentalCoroutinesApi::class)
        @AfterClass
        @JvmStatic
        fun tearDownKoin() {
            koinStop()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `NavigationRail 自動読み上げタブ`() =
        composeScreenshotTest {
            setAppContent {
                val bannerMessage = stringResource(Res.string.banner_simulator_disconnected)
                Box(modifier = Modifier.requiredSize(720.dp, 640.dp)) {
                    AppScreenContent(
                        layoutType = NavigationSuiteType.NavigationRail,
                        bannerUiState =
                            ConnectionBannerUiState(
                                status = ConnectionBannerStatus.DISCONNECTED,
                                message = bannerMessage,
                            ),
                        hasAppUpdate = true,
                        autoReadoutContent = {
                            AutoReadoutContent(scaffoldDirective = singlePaneDirective)
                        },
                    )
                }
            }
            onRoot().captureRoboImage()
        }

    @Test
    fun `NavigationRail 手動読み上げタブ`() =
        composeScreenshotTest {
            setAppContent {
                val bannerMessage = stringResource(Res.string.banner_simulator_disconnected)
                Box(modifier = Modifier.requiredSize(720.dp, 640.dp)) {
                    AppScreenContent(
                        layoutType = NavigationSuiteType.NavigationRail,
                        bannerUiState =
                            ConnectionBannerUiState(
                                status = ConnectionBannerStatus.DISCONNECTED,
                                message = bannerMessage,
                            ),
                        hasAppUpdate = true,
                        manualReadoutContent = { _, _ -> Text("手動画面") },
                    )
                }
            }
            onNodeWithText("手動").performClick()
            waitForIdle()
            onRoot().captureRoboImage()
        }

    @Test
    fun `NavigationRail 音声タブ`() =
        composeScreenshotTest {
            setAppContent {
                val bannerMessage = stringResource(Res.string.banner_simulator_disconnected)
                Box(modifier = Modifier.requiredSize(720.dp, 640.dp)) {
                    AppScreenContent(
                        layoutType = NavigationSuiteType.NavigationRail,
                        bannerUiState =
                            ConnectionBannerUiState(
                                status = ConnectionBannerStatus.DISCONNECTED,
                                message = bannerMessage,
                            ),
                        hasAppUpdate = true,
                        speechRecognitionContent = { Text("音声画面") },
                    )
                }
            }
            onNodeWithText("音声").performClick()
            waitForIdle()
            onRoot().captureRoboImage()
        }

    @Test
    fun `NavigationRail 手動読み上げタブ ホットキー警告バッジ`() =
        composeScreenshotTest {
            setAppContent {
                Box(modifier = Modifier.requiredSize(720.dp, 640.dp)) {
                    AppScreenContent(
                        layoutType = NavigationSuiteType.NavigationRail,
                        manualReadoutHotkeyProblem = true,
                        manualReadoutContent = { _, _ -> Text("手動画面") },
                    )
                }
            }
            onRoot().captureRoboImage()
        }

    @Test
    fun `NavigationRail その他タブ ホットキー警告バッジ`() =
        composeScreenshotTest {
            setAppContent {
                Box(modifier = Modifier.requiredSize(720.dp, 640.dp)) {
                    AppScreenContent(
                        layoutType = NavigationSuiteType.NavigationRail,
                        wakeWordHotkeyProblem = true,
                        manualReadoutContent = { _, _ -> Text("手動画面") },
                    )
                }
            }
            onRoot().captureRoboImage()
        }

    @Test
    fun `NavigationRail その他タブ`() =
        composeScreenshotTest {
            var navMore by mutableStateOf("")

            setAppContent {
                navMore = stringResource(Res.string.nav_more)
                val bannerMessage = stringResource(Res.string.banner_simulator_disconnected)
                Box(modifier = Modifier.requiredSize(720.dp, 640.dp)) {
                    AppScreenContent(
                        layoutType = NavigationSuiteType.NavigationRail,
                        bannerUiState =
                            ConnectionBannerUiState(
                                status = ConnectionBannerStatus.DISCONNECTED,
                                message = bannerMessage,
                            ),
                        hasAppUpdate = true,
                        otherContent = { _, _ ->
                            OtherListContent(
                                uiState = OtherListUiState(),
                                onItemSelected = {},
                                onClearSelectedItem = {},
                                scaffoldDirective = singlePaneDirective,
                            )
                        },
                    )
                }
            }
            onNodeWithText(navMore).performClick()
            waitForIdle()
            onRoot().captureRoboImage()
        }

    @Test
    fun `NavigationRail シミュレーター選択画面`() =
        composeScreenshotTest {
            setAppContent {
                val bannerMessage = stringResource(Res.string.banner_simulator_disconnected)
                Box(modifier = Modifier.requiredSize(720.dp, 640.dp)) {
                    AppScreenContent(
                        layoutType = NavigationSuiteType.NavigationRail,
                        bannerUiState =
                            ConnectionBannerUiState(
                                status = ConnectionBannerStatus.DISCONNECTED,
                                message = bannerMessage,
                            ),
                        hasAppUpdate = true,
                        autoReadoutContent = {
                            AutoReadoutContent(scaffoldDirective = singlePaneDirective)
                        },
                    )
                }
            }
            onNodeWithTag("primarySimulatorNavItem").performClick()
            waitUntil {
                onAllNodesWithTag("simulatorSelectionScreen").fetchSemanticsNodes().isNotEmpty()
            }
            waitForIdle()
            onNodeWithTag("simulatorSelectionScreen").captureRoboImage()
        }

    @Test
    fun `NavigationRail シミュレーター選択画面 最下部までスクロール`() =
        composeScreenshotTest {
            setAppContent {
                val bannerMessage = stringResource(Res.string.banner_simulator_disconnected)
                Box(modifier = Modifier.requiredSize(720.dp, 640.dp)) {
                    AppScreenContent(
                        layoutType = NavigationSuiteType.NavigationRail,
                        bannerUiState =
                            ConnectionBannerUiState(
                                status = ConnectionBannerStatus.DISCONNECTED,
                                message = bannerMessage,
                            ),
                        hasAppUpdate = true,
                        autoReadoutContent = {
                            AutoReadoutContent(scaffoldDirective = singlePaneDirective)
                        },
                    )
                }
            }
            onNodeWithTag("primarySimulatorNavItem").performClick()
            waitUntil {
                onAllNodesWithTag("simulatorSelectionScreen").fetchSemanticsNodes().isNotEmpty()
            }
            // 画面に収まらない場合はスクロールするため、最後のカードまでスクロールして表示を確認する。
            onNodeWithTag("simulatorSelectionGrid")
                .performScrollToNode(hasTestTag("simulatorCard_${Simulator.entries.last().id}"))
            onNodeWithTag("simulatorCard_${Simulator.entries.last().id}").assertIsDisplayed()
            waitForIdle()
            onNodeWithTag("simulatorSelectionScreen").captureRoboImage()
        }

    @Test
    fun `NavigationBar 自動読み上げタブ`() =
        composeScreenshotTest {
            setAppContent {
                val bannerMessage = stringResource(Res.string.banner_simulator_disconnected)
                Box(modifier = Modifier.requiredSize(360.dp, 640.dp)) {
                    AppScreenContent(
                        layoutType = NavigationSuiteType.NavigationBar,
                        bannerUiState =
                            ConnectionBannerUiState(
                                status = ConnectionBannerStatus.DISCONNECTED,
                                message = bannerMessage,
                            ),
                        hasAppUpdate = true,
                        autoReadoutContent = {
                            AutoReadoutContent(scaffoldDirective = singlePaneDirective)
                        },
                    )
                }
            }
            onRoot().captureRoboImage()
        }

    @Test
    fun `NavigationBar 手動読み上げタブ`() =
        composeScreenshotTest {
            setAppContent {
                val bannerMessage = stringResource(Res.string.banner_simulator_disconnected)
                Box(modifier = Modifier.requiredSize(360.dp, 640.dp)) {
                    AppScreenContent(
                        layoutType = NavigationSuiteType.NavigationBar,
                        bannerUiState =
                            ConnectionBannerUiState(
                                status = ConnectionBannerStatus.DISCONNECTED,
                                message = bannerMessage,
                            ),
                        hasAppUpdate = true,
                        manualReadoutContent = { _, _ -> Text("手動画面") },
                    )
                }
            }
            onNodeWithText("手動").performClick()
            waitForIdle()
            onRoot().captureRoboImage()
        }

    @Test
    fun `NavigationBar 音声タブ`() =
        composeScreenshotTest {
            setAppContent {
                val bannerMessage = stringResource(Res.string.banner_simulator_disconnected)
                Box(modifier = Modifier.requiredSize(360.dp, 640.dp)) {
                    AppScreenContent(
                        layoutType = NavigationSuiteType.NavigationBar,
                        bannerUiState =
                            ConnectionBannerUiState(
                                status = ConnectionBannerStatus.DISCONNECTED,
                                message = bannerMessage,
                            ),
                        hasAppUpdate = true,
                        speechRecognitionContent = { Text("音声画面") },
                    )
                }
            }
            onNodeWithText("音声").performClick()
            waitForIdle()
            onRoot().captureRoboImage()
        }

    @Test
    fun `NavigationBar その他タブ`() =
        composeScreenshotTest {
            var navMore by mutableStateOf("")

            setAppContent {
                navMore = stringResource(Res.string.nav_more)
                val bannerMessage = stringResource(Res.string.banner_simulator_disconnected)
                Box(modifier = Modifier.requiredSize(360.dp, 640.dp)) {
                    AppScreenContent(
                        layoutType = NavigationSuiteType.NavigationBar,
                        bannerUiState =
                            ConnectionBannerUiState(
                                status = ConnectionBannerStatus.DISCONNECTED,
                                message = bannerMessage,
                            ),
                        hasAppUpdate = true,
                        otherContent = { _, _ ->
                            OtherListContent(
                                uiState = OtherListUiState(),
                                onItemSelected = {},
                                onClearSelectedItem = {},
                                scaffoldDirective = singlePaneDirective,
                            )
                        },
                    )
                }
            }
            onNodeWithText(navMore).performClick()
            waitForIdle()
            onRoot().captureRoboImage()
        }

    @Test
    fun `NavigationBar シミュレーター選択画面`() =
        composeScreenshotTest {
            setAppContent {
                val bannerMessage = stringResource(Res.string.banner_simulator_disconnected)
                Box(modifier = Modifier.requiredSize(360.dp, 640.dp)) {
                    AppScreenContent(
                        layoutType = NavigationSuiteType.NavigationBar,
                        bannerUiState =
                            ConnectionBannerUiState(
                                status = ConnectionBannerStatus.DISCONNECTED,
                                message = bannerMessage,
                            ),
                        hasAppUpdate = true,
                        autoReadoutContent = {
                            AutoReadoutContent(scaffoldDirective = singlePaneDirective)
                        },
                    )
                }
            }
            onNodeWithTag("primarySimulatorNavItem").performClick()
            waitUntil {
                onAllNodesWithTag("simulatorSelectionScreen").fetchSemanticsNodes().isNotEmpty()
            }
            waitForIdle()
            onNodeWithTag("simulatorSelectionScreen").captureRoboImage()
        }

    @Test
    fun `NavigationBar シミュレーター選択画面 最下部までスクロール`() =
        composeScreenshotTest {
            setAppContent {
                val bannerMessage = stringResource(Res.string.banner_simulator_disconnected)
                Box(modifier = Modifier.requiredSize(360.dp, 640.dp)) {
                    AppScreenContent(
                        layoutType = NavigationSuiteType.NavigationBar,
                        bannerUiState =
                            ConnectionBannerUiState(
                                status = ConnectionBannerStatus.DISCONNECTED,
                                message = bannerMessage,
                            ),
                        hasAppUpdate = true,
                        autoReadoutContent = {
                            AutoReadoutContent(scaffoldDirective = singlePaneDirective)
                        },
                    )
                }
            }
            onNodeWithTag("primarySimulatorNavItem").performClick()
            waitUntil {
                onAllNodesWithTag("simulatorSelectionScreen").fetchSemanticsNodes().isNotEmpty()
            }
            // 画面に収まらない場合はスクロールするため、最後のカードまでスクロールして表示を確認する。
            onNodeWithTag("simulatorSelectionGrid")
                .performScrollToNode(hasTestTag("simulatorCard_${Simulator.entries.last().id}"))
            onNodeWithTag("simulatorCard_${Simulator.entries.last().id}").assertIsDisplayed()
            waitForIdle()
            onNodeWithTag("simulatorSelectionScreen").captureRoboImage()
        }

    @Test
    fun `アップデートバッジ非表示`() =
        composeScreenshotTest {
            setAppContent {
                val bannerMessage = stringResource(Res.string.banner_simulator_disconnected)
                Box(modifier = Modifier.requiredSize(720.dp, 640.dp)) {
                    AppScreenContent(
                        layoutType = NavigationSuiteType.NavigationRail,
                        bannerUiState =
                            ConnectionBannerUiState(
                                status = ConnectionBannerStatus.DISCONNECTED,
                                message = bannerMessage,
                            ),
                        hasAppUpdate = false,
                        autoReadoutContent = {
                            AutoReadoutContent(scaffoldDirective = singlePaneDirective)
                        },
                    )
                }
            }
            onRoot().captureRoboImage()
        }

    private fun DesktopComposeUiTest.setAppContent(content: @Composable () -> Unit) {
        setContent {
            AppTheme {
                content()
            }
        }
    }
}
