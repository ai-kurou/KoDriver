@file:Suppress("FunctionNaming")

package kurou.kodriver.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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
    fun `平らでない縦ヒンジの姿勢でも選択中の詳細を表示する`() {
        captureRoboImage(roborazziOptions = defaultRoborazziOptions) {
            AppTheme {
                Surface {
                    Box(modifier = Modifier.fillMaxSize()) {
                        OtherListContent(
                            uiState = OtherListUiState(selectedItem = OtherListItemType.Volume),
                            onItemSelected = {},
                            onClearSelectedItem = {},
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
