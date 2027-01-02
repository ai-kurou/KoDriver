package kurou.kodriver.feature.manualreadoutlist

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import kurou.kodriver.buildlogic.screenshottest.captureRoboImage
import kurou.kodriver.buildlogic.screenshottest.composeScreenshotTest
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.Gt7Ps5ReadoutItemKey
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.ManualReadoutSet
import org.junit.Test
import kurou.kodriver.domain.model.Simulator as DomainSimulator

/**
 * 手動読み上げ一覧を、シミュレーターごとに セットなし/あり × 標準表示/再生ボタン表示 の4通りで撮影する。
 * 1クラスの関数の数を抑えるため、ACR と iRacing は別のクラスに分ける。
 * 再生ボタン表示は、見出し右上の切り替えボタンを押した後の状態を撮る。
 */
class ManualReadoutListPaneLayoutScreenshotTest {
    init {
        registerAllManualReadoutSimulators()
    }

    @Test
    fun `LMUのセットなし標準表示`() = captureListPane(Simulator.LMU, emptyList(), switchToPlayButtons = false)

    @Test
    fun `LMUのセットあり標準表示`() = captureListPane(Simulator.LMU, lmuSets(), switchToPlayButtons = false)

    @Test
    fun `LMUのセットなし再生ボタン表示`() = captureListPane(Simulator.LMU, emptyList(), switchToPlayButtons = true)

    @Test
    fun `LMUのセットあり再生ボタン表示`() = captureListPane(Simulator.LMU, lmuSets(), switchToPlayButtons = true)

    @Test
    fun `GT7のセットなし標準表示`() = captureListPane(Simulator.GT7, emptyList(), switchToPlayButtons = false)

    @Test
    fun `GT7のセットあり標準表示`() = captureListPane(Simulator.GT7, gt7Sets(), switchToPlayButtons = false)

    @Test
    fun `GT7のセットなし再生ボタン表示`() = captureListPane(Simulator.GT7, emptyList(), switchToPlayButtons = true)

    @Test
    fun `GT7のセットあり再生ボタン表示`() = captureListPane(Simulator.GT7, gt7Sets(), switchToPlayButtons = true)

    @Test
    fun `ACEのセットなし標準表示`() = captureListPane(Simulator.ACE, emptyList(), switchToPlayButtons = false)

    @Test
    fun `ACEのセットあり標準表示`() = captureListPane(Simulator.ACE, aceSets(), switchToPlayButtons = false)

    @Test
    fun `ACEのセットなし再生ボタン表示`() = captureListPane(Simulator.ACE, emptyList(), switchToPlayButtons = true)

    @Test
    fun `ACEのセットあり再生ボタン表示`() = captureListPane(Simulator.ACE, aceSets(), switchToPlayButtons = true)

    @Test
    fun `LMUの背景画像が3枚の標準表示`() =
        captureListPane(
            Simulator.LMU,
            listOf(
                ManualReadoutSet(
                    id = "set-1",
                    name = "燃料とタイヤとブレーキ",
                    itemKeys =
                        listOf(
                            LmuWindowsReadoutItemKey.RemainingFuel.Root.value,
                            LmuWindowsReadoutItemKey.TyreWear.Root.value,
                            LmuWindowsReadoutItemKey.BrakeWear.Root.value,
                        ),
                ),
            ),
            switchToPlayButtons = false,
        )

    @Test
    fun `LMUの同じカテゴリの3項目は背景画像が1枚の標準表示`() =
        captureListPane(
            Simulator.LMU,
            listOf(
                ManualReadoutSet(
                    id = "set-1",
                    name = "タイヤ3項目",
                    itemKeys =
                        listOf(
                            LmuWindowsReadoutItemKey.TyreWear.Root.value,
                            LmuWindowsReadoutItemKey.TyreTemperature.Root.value,
                            LmuWindowsReadoutItemKey.PitTiming.TyreWear.value,
                        ),
                ),
            ),
            switchToPlayButtons = false,
        )

    private fun lmuSets() =
        listOf(
            ManualReadoutSet(
                id = "set-1",
                name = "燃料とタイヤ",
                itemKeys =
                    listOf(
                        LmuWindowsReadoutItemKey.RemainingFuel.Root.value,
                        LmuWindowsReadoutItemKey.TyreWear.Root.value,
                    ),
                hotkeyVirtualKeyCode = 0x41,
            ),
            ManualReadoutSet(id = "set-2"),
            ManualReadoutSet(
                id = "set-3",
                itemKeys = listOf(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root.value),
            ),
        )

    private fun gt7Sets() =
        listOf(
            ManualReadoutSet(
                id = "set-1",
                name = "燃料と周回数",
                itemKeys =
                    listOf(
                        Gt7Ps5ReadoutItemKey.RemainingFuel.Root.value,
                        Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root.value,
                    ),
                hotkeyVirtualKeyCode = 0x41,
            ),
            ManualReadoutSet(id = "set-2"),
            ManualReadoutSet(id = "set-3", itemKeys = listOf(Gt7Ps5ReadoutItemKey.MyBestLap.Root.value)),
        )

    private fun aceSets() =
        listOf(
            ManualReadoutSet(
                id = "set-1",
                name = "燃料とタイヤ",
                itemKeys =
                    listOf(
                        AceWindowsReadoutItemKey.RemainingFuel.Root.value,
                        AceWindowsReadoutItemKey.TyreTemperature.Root.value,
                    ),
                hotkeyVirtualKeyCode = 0x41,
            ),
            ManualReadoutSet(id = "set-2"),
            ManualReadoutSet(id = "set-3", itemKeys = listOf(AceWindowsReadoutItemKey.MyBestLap.Root.value)),
        )
}

class ManualReadoutListPaneAcrLayoutScreenshotTest {
    init {
        registerAllManualReadoutSimulators()
    }

    @Test
    fun `ACRのセットなし標準表示`() = captureListPane(Simulator.ACR, emptyList(), switchToPlayButtons = false)

    @Test
    fun `ACRのセットあり標準表示`() = captureListPane(Simulator.ACR, acrSets(), switchToPlayButtons = false)

    @Test
    fun `ACRのセットなし再生ボタン表示`() = captureListPane(Simulator.ACR, emptyList(), switchToPlayButtons = true)

    @Test
    fun `ACRのセットあり再生ボタン表示`() = captureListPane(Simulator.ACR, acrSets(), switchToPlayButtons = true)

    private fun acrSets() =
        listOf(
            ManualReadoutSet(
                id = "set-1",
                name = "ブレーキとタイヤ",
                itemKeys =
                    listOf(
                        AcrWindowsReadoutItemKey.BrakeTemperature.Root.value,
                        AcrWindowsReadoutItemKey.TyrePressure.Root.value,
                    ),
                hotkeyVirtualKeyCode = 0x41,
            ),
            ManualReadoutSet(id = "set-2"),
            ManualReadoutSet(id = "set-3", itemKeys = listOf(AcrWindowsReadoutItemKey.RemainingDistance.Root.value)),
        )
}

class ManualReadoutListPaneIracingLayoutScreenshotTest {
    init {
        registerAllManualReadoutSimulators()
    }

    @Test
    fun `iRacingのセットなし標準表示`() = captureListPane(Simulator.IRACING, emptyList(), switchToPlayButtons = false)

    @Test
    fun `iRacingのセットあり標準表示`() = captureListPane(Simulator.IRACING, iracingSets(), switchToPlayButtons = false)

    @Test
    fun `iRacingのセットなし再生ボタン表示`() = captureListPane(Simulator.IRACING, emptyList(), switchToPlayButtons = true)

    @Test
    fun `iRacingのセットあり再生ボタン表示`() = captureListPane(Simulator.IRACING, iracingSets(), switchToPlayButtons = true)

    private fun iracingSets() =
        listOf(
            ManualReadoutSet(
                id = "set-1",
                name = "警告とインシデント",
                itemKeys =
                    listOf(
                        IracingWindowsReadoutItemKey.EngineWarning.Root.value,
                        IracingWindowsReadoutItemKey.IncidentPoint.Root.value,
                    ),
                hotkeyVirtualKeyCode = 0x41,
            ),
            ManualReadoutSet(id = "set-2"),
            ManualReadoutSet(id = "set-3", itemKeys = listOf(IracingWindowsReadoutItemKey.FfbClipping.Root.value)),
        )
}

@OptIn(ExperimentalTestApi::class)
private fun captureListPane(
    simulator: Simulator,
    sets: List<ManualReadoutSet>,
    switchToPlayButtons: Boolean,
) = composeScreenshotTest {
    showListPane(simulator, sets)
    if (switchToPlayButtons) {
        onNodeWithContentDescription("再生ボタン表示").performClick()
    }
    onRoot().captureRoboImage()
}

@OptIn(ExperimentalTestApi::class)
private fun DesktopComposeUiTest.showListPane(
    simulator: Simulator,
    sets: List<ManualReadoutSet>,
) {
    setContent {
        var playButtonLayoutEnabled by remember { mutableStateOf(false) }
        KoDriverTheme {
            Surface {
                Box(modifier = Modifier.requiredSize(360.dp, 1080.dp)) {
                    ManualReadoutListPaneContent(
                        uiState =
                            ManualReadoutListUiState(
                                playButtonLayoutEnabled = playButtonLayoutEnabled,
                                canReadSets = true,
                                sets = sets,
                            ),
                        simulator = simulator.domain,
                        simulatorName = simulator.displayName,
                        onAddSet = {},
                        onReadSet = {},
                        onTogglePlayButtonLayout = { playButtonLayoutEnabled = !playButtonLayoutEnabled },
                        showHotkeyChip = true,
                    )
                }
            }
        }
    }
}

private enum class Simulator(
    val domain: DomainSimulator,
    val displayName: String,
) {
    LMU(DomainSimulator.LmuWindows, "LMU"),
    GT7(DomainSimulator.Gt7Ps5, "GT7"),
    ACE(DomainSimulator.AceWindows, "ACE"),
    ACR(DomainSimulator.AcrWindows, "ACR"),
    IRACING(DomainSimulator.IracingWindows, "iRacing"),
}
