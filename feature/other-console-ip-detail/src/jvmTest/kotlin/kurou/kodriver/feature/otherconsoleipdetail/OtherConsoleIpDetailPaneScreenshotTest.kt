package kurou.kodriver.feature.otherconsoleipdetail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.unit.dp
import kurou.kodriver.buildlogic.screenshottest.captureRoboImage
import kurou.kodriver.buildlogic.screenshottest.composeScreenshotTest
import kurou.kodriver.core.designsystem.KoDriverTheme
import org.junit.Test

class OtherConsoleIpDetailPaneScreenshotTest {
    @Test
    fun `デフォルト`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(1560.dp, 1080.dp)) {
                            OtherConsoleIpDetailPaneContent(
                                uiState = OtherConsoleIpDetailUiState(inputAddress = "192.168.1.100"),
                            )
                        }
                    }
                }
            }
            onAllNodes(isRoot())[0].captureRoboImage()
        }

    @Test
    fun `空入力`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(1560.dp, 1080.dp)) {
                            OtherConsoleIpDetailPaneContent(
                                uiState = OtherConsoleIpDetailUiState(inputAddress = ""),
                            )
                        }
                    }
                }
            }
            onAllNodes(isRoot())[0].captureRoboImage()
        }

    @Test
    fun `不正なIPアドレス`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(1560.dp, 1080.dp)) {
                            OtherConsoleIpDetailPaneContent(
                                uiState = OtherConsoleIpDetailUiState(inputAddress = "invalid", isInputValid = false),
                            )
                        }
                    }
                }
            }
            onAllNodes(isRoot())[0].captureRoboImage()
        }

    @Test
    fun `保存失敗`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(1560.dp, 1080.dp)) {
                            OtherConsoleIpDetailPaneContent(
                                uiState =
                                    OtherConsoleIpDetailUiState(
                                        inputAddress = "192.168.1.100",
                                        saveStatus = ConsoleIpSaveStatus.Failed,
                                    ),
                            )
                        }
                    }
                }
            }
            onAllNodes(isRoot())[0].captureRoboImage()
        }

    @Test
    fun `PS5検索_許可が必要`() = captureWithSearchState(Ps5SearchState.PermissionRequired)

    @Test
    fun `PS5検索_検索中`() = captureWithSearchState(Ps5SearchState.Searching)

    @Test
    fun `PS5検索_見つかった`() = captureWithSearchState(Ps5SearchState.Found)

    @Test
    fun `PS5検索_見つからなかった`() = captureWithSearchState(Ps5SearchState.NotFound)

    private fun captureWithSearchState(state: Ps5SearchState) =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(1560.dp, 1080.dp)) {
                            OtherConsoleIpDetailPaneContent(
                                uiState =
                                    OtherConsoleIpDetailUiState(
                                        inputAddress = "192.168.1.100",
                                        ps5SearchState = state,
                                    ),
                            )
                        }
                    }
                }
            }
            onAllNodes(isRoot())[0].captureRoboImage()
        }
}
