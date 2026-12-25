@file:Suppress("FunctionNaming")

package kurou.kodriver.feature.autoreadoutlist

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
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
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.model.registerAceWindowsReadoutItemKeys
import kurou.kodriver.domain.model.registerGt7Ps5ReadoutItemKeys
import kurou.kodriver.domain.model.registerLmuWindowsReadoutItemKeys
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w840dp-h640dp")
class AutoReadoutContentScreenshotTest {
    init {
        registerLmuWindowsReadoutItemKeys()
        registerGt7Ps5ReadoutItemKeys()
        registerAceWindowsReadoutItemKeys()
    }

    @Test
    fun `折りたたみ端末の縦ヒンジを避けて2ペイン表示`() {
        captureRoboImage(roborazziOptions = defaultRoborazziOptions) {
            KoDriverTheme {
                Surface {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AutoReadoutContent(
                            uiState =
                                AutoReadoutListUiState(
                                    selectedSimulator = Simulator.LmuWindows,
                                    items = AutoReadoutListItemType.defaultOrder(Simulator.LmuWindows),
                                    selectedItem = LmuWindowsAutoReadoutListItemType.Flag,
                                ),
                            onMove = { _, _ -> },
                            onReadoutEnabledChanged = { _, _ -> },
                            onQueueEnabledChanged = { _, _ -> },
                            onStartSoundEnabledChanged = { _, _ -> },
                            onItemSelected = {},
                            onClearSelectedItem = {},
                            scaffoldDirective = rememberFoldedVerticalHingeDirective(),
                            detailContent = { item -> Text("Detail: $item") },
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
            KoDriverTheme {
                Surface {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AutoReadoutContent(
                            uiState =
                                AutoReadoutListUiState(
                                    selectedSimulator = Simulator.LmuWindows,
                                    items = AutoReadoutListItemType.defaultOrder(Simulator.LmuWindows),
                                    selectedItem = null,
                                ),
                            onMove = { _, _ -> },
                            onReadoutEnabledChanged = { _, _ -> },
                            onQueueEnabledChanged = { _, _ -> },
                            onStartSoundEnabledChanged = { _, _ -> },
                            onItemSelected = {},
                            onClearSelectedItem = {},
                            windowPosture = rememberTabletopPosture(),
                            detailContent = { item -> Text("Detail: $item") },
                        )
                    }
                }
            }
        }
    }

    @Test
    fun `平らでない縦ヒンジの姿勢でも選択中の詳細を表示する`() {
        captureRoboImage(roborazziOptions = defaultRoborazziOptions) {
            KoDriverTheme {
                Surface {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AutoReadoutContent(
                            uiState =
                                AutoReadoutListUiState(
                                    selectedSimulator = Simulator.LmuWindows,
                                    items = AutoReadoutListItemType.defaultOrder(Simulator.LmuWindows),
                                    selectedItem = LmuWindowsAutoReadoutListItemType.Flag,
                                ),
                            onMove = { _, _ -> },
                            onReadoutEnabledChanged = { _, _ -> },
                            onQueueEnabledChanged = { _, _ -> },
                            onStartSoundEnabledChanged = { _, _ -> },
                            onItemSelected = {},
                            onClearSelectedItem = {},
                            windowPosture = rememberNonFlatVerticalHingePosture(),
                            detailContent = { item -> Text("Detail: $item") },
                        )
                    }
                }
            }
        }
    }

    @Test
    @Config(sdk = [36], qualifiers = "w673dp-h640dp")
    fun `幅673dpの折りたたみ端末では一覧を縮めて2ペイン表示`() {
        captureRoboImage(roborazziOptions = defaultRoborazziOptions) {
            KoDriverTheme {
                Surface {
                    // NavigationRail の分を引いた、この画面に渡る幅
                    Box(modifier = Modifier.width(593.dp).fillMaxHeight()) {
                        AutoReadoutContent(
                            uiState =
                                AutoReadoutListUiState(
                                    selectedSimulator = Simulator.LmuWindows,
                                    items = AutoReadoutListItemType.defaultOrder(Simulator.LmuWindows),
                                    selectedItem = LmuWindowsAutoReadoutListItemType.Flag,
                                ),
                            onMove = { _, _ -> },
                            onReadoutEnabledChanged = { _, _ -> },
                            onQueueEnabledChanged = { _, _ -> },
                            onStartSoundEnabledChanged = { _, _ -> },
                            onItemSelected = {},
                            onClearSelectedItem = {},
                            detailContent = { item -> Text("Detail: $item") },
                        )
                    }
                }
            }
        }
    }
}
