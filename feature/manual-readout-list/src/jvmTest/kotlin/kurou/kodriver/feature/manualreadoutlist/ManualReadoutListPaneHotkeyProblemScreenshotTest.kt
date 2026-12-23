package kurou.kodriver.feature.manualreadoutlist

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import kurou.kodriver.buildlogic.screenshottest.captureRoboImage
import kurou.kodriver.buildlogic.screenshottest.composeScreenshotTest
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.Simulator
import org.junit.Test

/**
 * ホットキーの登録が競合・失敗したセットの一覧表示を、標準表示と再生ボタン表示で撮影する。
 * 競合のないセットは、同じ一覧に並べて通常のチップとの違いを見られるようにする。
 */
class ManualReadoutListPaneHotkeyProblemScreenshotTest {
    init {
        registerAllManualReadoutSimulators()
    }

    @Test
    fun `ホットキー競合ありの標準表示`() = captureListPane(playButtonLayoutEnabled = false)

    @Test
    fun `ホットキー競合ありの再生ボタン表示`() = captureListPane(playButtonLayoutEnabled = true)

    @OptIn(ExperimentalTestApi::class)
    private fun captureListPane(playButtonLayoutEnabled: Boolean) =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(360.dp, 480.dp)) {
                            ManualReadoutListPaneContent(
                                uiState =
                                    ManualReadoutListUiState(
                                        playButtonLayoutEnabled = playButtonLayoutEnabled,
                                        canReadSets = true,
                                        sets =
                                            listOf(
                                                ManualReadoutSet(
                                                    id = "conflict",
                                                    name = "競合するセット",
                                                    itemKeys =
                                                        listOf(
                                                            LmuWindowsReadoutItemKey.RemainingFuel.Root.value,
                                                        ),
                                                    hotkeyVirtualKeyCode = 0x41,
                                                ),
                                                ManualReadoutSet(
                                                    id = "ok",
                                                    name = "正常なセット",
                                                    itemKeys = listOf(LmuWindowsReadoutItemKey.TyreWear.Root.value),
                                                    hotkeyVirtualKeyCode = 0x42,
                                                ),
                                            ),
                                        hotkeyProblemSetIds = setOf("conflict"),
                                    ),
                                simulator = Simulator.LmuWindows,
                                simulatorName = "LMU",
                                onAddSet = {},
                                onReadSet = {},
                                onTogglePlayButtonLayout = {},
                                showHotkeyChip = true,
                            )
                        }
                    }
                }
            }
            onRoot().captureRoboImage()
        }
}
