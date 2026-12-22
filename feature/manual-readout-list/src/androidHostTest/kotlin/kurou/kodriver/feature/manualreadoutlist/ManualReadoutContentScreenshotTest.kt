@file:Suppress("FunctionNaming")

package kurou.kodriver.feature.manualreadoutlist

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.Simulator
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
class ManualReadoutContentScreenshotTest {
    init {
        registerLmuWindowsReadoutItemKeys()
    }

    private val sets = List(8) { ManualReadoutSet(id = "set-${it + 1}", name = "Set ${it + 1}") }

    @Test
    fun `折りたたみ端末の縦ヒンジを避けて再生ボタン表示と詳細の2ペインを表示`() {
        captureRoboImage(roborazziOptions = defaultRoborazziOptions) {
            KoDriverTheme {
                Surface {
                    Box(modifier = Modifier.fillMaxSize()) {
                        ManualReadoutContentScaffold(
                            uiState =
                                ManualReadoutListUiState(
                                    sets = sets,
                                    selectedSetId = "set-1",
                                    canReadSets = true,
                                    playButtonLayoutEnabled = true,
                                ),
                            simulator = Simulator.LmuWindows,
                            simulatorName = "LMU",
                            onAddSet = {},
                            onReadSet = {},
                            onSetClick = {},
                            onClearSelectedSet = {},
                            scaffoldDirective = rememberFoldedVerticalHingeDirective(),
                            detailContent = { setId, _, _ -> Text("Detail: $setId") },
                        )
                    }
                }
            }
        }
    }

    @Test
    fun `テーブルトップ姿勢では追加ボタンを含む一覧をヒンジより上側に収めて表示する`() {
        captureRoboImage(roborazziOptions = defaultRoborazziOptions) {
            KoDriverTheme {
                Surface {
                    Box(modifier = Modifier.fillMaxSize()) {
                        ManualReadoutContentScaffold(
                            uiState =
                                ManualReadoutListUiState(
                                    sets = sets,
                                ),
                            simulator = Simulator.LmuWindows,
                            simulatorName = "LMU",
                            onAddSet = {},
                            onReadSet = {},
                            onSetClick = {},
                            onClearSelectedSet = {},
                            windowPosture = rememberTabletopPosture(),
                            detailContent = { setId, _, _ -> Text("Detail: $setId") },
                        )
                    }
                }
            }
        }
    }

    @Test
    fun `平らでない縦ヒンジの姿勢では一覧のみを表示する`() {
        // 選択中だった detailPane が shouldCollapseDetailPane 経由で閉じられ、一覧のみになることを確認する。
        captureRoboImage(roborazziOptions = defaultRoborazziOptions) {
            KoDriverTheme {
                Surface {
                    Box(modifier = Modifier.fillMaxSize()) {
                        var selectedSetId by remember { mutableStateOf<String?>("set-1") }
                        ManualReadoutContentScaffold(
                            uiState =
                                ManualReadoutListUiState(
                                    sets = sets,
                                    selectedSetId = selectedSetId,
                                ),
                            simulator = Simulator.LmuWindows,
                            simulatorName = "LMU",
                            onAddSet = {},
                            onReadSet = {},
                            onSetClick = {},
                            onClearSelectedSet = { selectedSetId = null },
                            windowPosture = rememberNonFlatVerticalHingePosture(),
                            detailContent = { setId, _, _ -> Text("Detail: $setId") },
                        )
                    }
                }
            }
        }
    }
}
