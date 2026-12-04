@file:Suppress("FunctionNaming")

package kurou.kodriver.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.PaneScaffoldDirective
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import kurou.kodriver.buildlogic.screenshottest.defaultRoborazziOptions
import kurou.kodriver.buildlogic.screenshottest.rememberFoldedVerticalHingeDirective
import kurou.kodriver.buildlogic.screenshottest.rememberNonFlatVerticalHingePosture
import kurou.kodriver.buildlogic.screenshottest.rememberTabletopPosture
import kurou.kodriver.buildlogic.screenshottest.twoPaneDirective
import kurou.kodriver.domain.serverconnection.model.DiscoveredServer
import kurou.kodriver.feature.otherconsoleipdetail.OtherConsoleIpDetailPaneContent
import kurou.kodriver.feature.otherconsoleipdetail.OtherConsoleIpDetailUiState
import kurou.kodriver.feature.otherlist.OtherListContent
import kurou.kodriver.feature.otherlist.OtherListItemType
import kurou.kodriver.feature.otherlist.OtherListUiState
import kurou.kodriver.feature.otherserveripdetail.OtherServerIpDetailPaneContent
import kurou.kodriver.feature.otherserveripdetail.OtherServerIpDetailUiState
import kurou.kodriver.feature.othervolumedetail.OtherVolumeDetailPaneContent
import kurou.kodriver.feature.othervolumedetail.OtherVolumeDetailUiState
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w840dp-h640dp")
class OtherContentScreenshotTest {
    // build-logic の paneDirectiveAndroidHostTest には singlePaneDirective が定義されていないため、
    // OtherContentTest.kt と同様にこのテストクラス内で定義する。
    private val singlePaneDirective =
        PaneScaffoldDirective(
            maxHorizontalPartitions = 1,
            horizontalPartitionSpacerSize = 0.dp,
            maxVerticalPartitions = 1,
            verticalPartitionSpacerSize = 0.dp,
            defaultPanePreferredWidth = 360.dp,
            excludedBounds = emptyList(),
        )

    @Test
    fun `Windows版KoDriverへ接続するIPアドレス詳細を表示`() {
        captureRoboImage(roborazziOptions = defaultRoborazziOptions) {
            AppTheme {
                Surface {
                    Box(modifier = Modifier.fillMaxSize()) {
                        OtherListContent(
                            uiState = OtherListUiState(selectedItem = OtherListItemType.ServerIp),
                            onItemSelected = {},
                            onClearSelectedItem = {},
                            scaffoldDirective = twoPaneDirective,
                            detailContent = { itemType, canNavigateBack, onBack, _, _, _ ->
                                if (itemType == OtherListItemType.ServerIp) {
                                    OtherServerIpDetailPaneContent(
                                        uiState =
                                            OtherServerIpDetailUiState(
                                                inputIp = "192.168.1.100",
                                                // discoveredServersが空のままだと検出中の
                                                // CircularProgressIndicatorが表示され、アニメーションの
                                                // 描画タイミングによってスクリーンショットが不安定になるため、
                                                // 検出済みサーバーがある状態にしてインジケーターを回避する。
                                                discoveredServers =
                                                    listOf(
                                                        DiscoveredServer(
                                                            hostName = "DESKTOP-ABC123",
                                                            ipAddress = "192.168.1.10",
                                                        ),
                                                    ),
                                            ),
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
    }

    @Test
    fun `ゲーム機とSimHubへ接続するIPアドレス詳細を表示`() {
        captureRoboImage(roborazziOptions = defaultRoborazziOptions) {
            AppTheme {
                Surface {
                    Box(modifier = Modifier.fillMaxSize()) {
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
    }

    @Test
    fun `音量詳細を表示`() {
        captureRoboImage(roborazziOptions = defaultRoborazziOptions) {
            AppTheme {
                Surface {
                    Box(modifier = Modifier.fillMaxSize()) {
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
    }

    @Test
    fun `一覧のみ表示`() {
        captureRoboImage(roborazziOptions = defaultRoborazziOptions) {
            AppTheme {
                Surface {
                    Box(modifier = Modifier.fillMaxSize()) {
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
    }

    @Test
    fun `折りたたみ端末の展開状態では縦ヒンジを避けて一覧・詳細の両ペインを表示`() {
        captureRoboImage(roborazziOptions = defaultRoborazziOptions) {
            AppTheme {
                Surface {
                    Box(modifier = Modifier.fillMaxSize()) {
                        OtherListContent(
                            uiState = OtherListUiState(selectedItem = OtherListItemType.Volume),
                            onItemSelected = {},
                            onClearSelectedItem = {},
                            scaffoldDirective = rememberFoldedVerticalHingeDirective(),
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
    }

    @Test
    fun `テーブルトップ姿勢では一覧のみをヒンジより上側に収めて表示する`() {
        // テーブルトップ姿勢では detailPane を閉じて一覧のみ表示するため、
        // 無選択状態（selectedItem = null）の一覧がヒンジ上端までに収まることを確認する。
        captureRoboImage(roborazziOptions = defaultRoborazziOptions) {
            AppTheme {
                Surface {
                    Box(modifier = Modifier.fillMaxSize()) {
                        OtherListContent(
                            uiState = OtherListUiState(selectedItem = null),
                            onItemSelected = {},
                            onClearSelectedItem = {},
                            windowPosture = rememberTabletopPosture(),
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
    }

    @Test
    fun `平らでない縦ヒンジの姿勢では一覧のみを表示する`() {
        // 平らでない縦ヒンジ（本を途中まで開いた姿勢）へ遷移すると、選択中だった detailPane が
        // shouldCollapseDetailPane 経由で自動的に閉じられ、一覧のみが潰れずに表示されることを確認する。
        captureRoboImage(roborazziOptions = defaultRoborazziOptions) {
            AppTheme {
                Surface {
                    Box(modifier = Modifier.fillMaxSize()) {
                        var selectedItem by remember { mutableStateOf<OtherListItemType?>(OtherListItemType.Volume) }
                        OtherListContent(
                            uiState = OtherListUiState(selectedItem = selectedItem),
                            onItemSelected = { selectedItem = it },
                            onClearSelectedItem = { selectedItem = null },
                            windowPosture = rememberNonFlatVerticalHingePosture(),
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
    }
}
