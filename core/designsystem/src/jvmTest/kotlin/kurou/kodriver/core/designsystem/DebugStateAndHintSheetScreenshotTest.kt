package kurou.kodriver.core.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.unit.dp
import dev.vicart.compose.material.symbols.MaterialSymbols
import kurou.kodriver.buildlogic.screenshottest.captureRoboImage
import kurou.kodriver.buildlogic.screenshottest.composeScreenshotTest
import kurou.kodriver.core.designsystem.generated.resources.Res
import kurou.kodriver.core.designsystem.generated.resources.class_hypercar
import org.junit.Test

/** 状態の組み合わせを持つ小さな部品を、ライト（左）・ダーク（右）のテーマで並べて撮る。 */
@Composable
private fun LightAndDark(
    height: Int = 400,
    content: @Composable () -> Unit,
) {
    Box(modifier = Modifier.requiredSize(560.dp, height.dp)) {
        Row {
            listOf(false, true).forEach { dark ->
                KoDriverTheme(darkTheme = dark) {
                    Surface(modifier = Modifier.requiredSize(280.dp, height.dp)) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) { content() }
                    }
                }
            }
        }
    }
}

class DebugStateAndHintSheetScreenshotTest {
    @Test
    fun `デバッグ状態の熱タイルとチップ`() =
        composeScreenshotTest {
            setContent {
                LightAndDark {
                    HeatLevel.entries.forEach { DebugStateHeatTile(text = "${it.name} 80℃", heatLevel = it) }
                    DebugStateHeatTile(text = "-", heatLevel = null)
                    DebugStateStatusChip(text = "取得中")
                    DebugStateStatusChip(text = "警告", accent = heatColor(HeatLevel.HOT))
                }
            }
            onAllNodes(isRoot())[0].captureRoboImage()
        }

    @Test
    fun `デバッグ状態のタイヤ温度グリッド`() =
        composeScreenshotTest {
            setContent {
                LightAndDark {
                    DebugStateWheelGrid(
                        frontLeft = { DebugStateWheelTemperatureTile({ "FL $it" }, "70", HeatLevel.COOL, it) },
                        frontRight = { DebugStateWheelTemperatureTile({ "FR $it" }, "90", HeatLevel.OK, it) },
                        rearLeft = { DebugStateWheelTemperatureTile({ "RL $it" }, "110", HeatLevel.HOT, it) },
                        rearRight = { DebugStateWheelTemperatureTile({ "RR $it" }, null, null, it) },
                    )
                }
            }
            onAllNodes(isRoot())[0].captureRoboImage()
        }

    @Test
    fun `ヒントシート行と車両クラス選択`() =
        composeScreenshotTest {
            setContent {
                LightAndDark(height = 640) {
                    KoDriverHintSheetRow(
                        icon = MaterialSymbols.PLAY_ARROW,
                        title = "再生",
                        description = "タップで読み上げます",
                    )
                    VehicleClassImageOption(
                        image = Res.drawable.class_hypercar,
                        accessibleName = "ハイパーカー",
                        label = "HY",
                        selected = true,
                        enabled = true,
                        onClick = {},
                    )
                    VehicleClassImageOption(
                        image = Res.drawable.class_hypercar,
                        accessibleName = "ハイパーカー",
                        label = "HY",
                        selected = false,
                        enabled = true,
                        onClick = {},
                    )
                    VehicleClassTargetOption(
                        image = Res.drawable.class_hypercar,
                        accessibleName = "ハイパーカー",
                        label = "HY",
                        target = true,
                    )
                    VehicleClassTargetOption(
                        image = Res.drawable.class_hypercar,
                        accessibleName = "ハイパーカー",
                        label = "HY",
                        target = false,
                    )
                }
            }
            onAllNodes(isRoot())[0].captureRoboImage()
        }
}
