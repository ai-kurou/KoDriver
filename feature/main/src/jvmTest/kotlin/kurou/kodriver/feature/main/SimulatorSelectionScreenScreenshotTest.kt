package kurou.kodriver.feature.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.adaptive.HingeInfo
import androidx.compose.material3.adaptive.Posture
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass
import kurou.kodriver.buildlogic.screenshottest.captureRoboImage
import kurou.kodriver.buildlogic.screenshottest.composeScreenshotTest
import kurou.kodriver.core.designsystem.KoDriverTheme
import org.junit.Test

/** 画面の形で配置が変わるため、それぞれの形を撮る。 */
class SimulatorSelectionScreenScreenshotTest {
    @Test
    fun `縦向きスマートフォン`() = composeScreenshotTest { captureSimulatorSelectionScreen(width = 360.dp, height = 780.dp) }

    @Test
    fun `低い縦向きウィンドウ`() = composeScreenshotTest { captureSimulatorSelectionScreen(width = 360.dp, height = 360.dp) }

    @Test
    fun `開いたフォルダブル`() = composeScreenshotTest { captureSimulatorSelectionScreen(width = 700.dp, height = 780.dp) }

    @Test
    fun `横向きスマートフォン`() = composeScreenshotTest { captureSimulatorSelectionScreen(width = 800.dp, height = 360.dp) }

    @Test
    fun `デスクトップ`() = composeScreenshotTest { captureSimulatorSelectionScreen(width = 1280.dp, height = 720.dp) }

    @Test
    fun `テーブルトップ`() =
        composeScreenshotTest {
            captureSimulatorSelectionScreen(width = 700.dp, height = 780.dp, hingeTop = 390.dp)
        }

    private fun DesktopComposeUiTest.captureSimulatorSelectionScreen(
        width: Dp,
        height: Dp,
        hingeTop: Dp? = null,
    ) {
        setContent {
            KoDriverTheme {
                Box(modifier = Modifier.requiredSize(width, height)) {
                    val hingeTopPx = hingeTop?.let { with(LocalDensity.current) { it.toPx() } }
                    SimulatorSelectionScreen(
                        selectedSimulatorId = "lmu_windows",
                        onSimulatorSelected = {},
                        onDismiss = {},
                        windowSizeClass = WindowSizeClass(width.value.toInt(), height.value.toInt()),
                        windowPosture =
                            Posture(
                                isTabletop = hingeTopPx != null,
                                hingeList =
                                    listOfNotNull(
                                        hingeTopPx?.let {
                                            HingeInfo(
                                                bounds = Rect(left = 0f, top = it, right = 10000f, bottom = it),
                                                isFlat = false,
                                                isVertical = false,
                                                isSeparating = true,
                                                isOccluding = false,
                                            )
                                        },
                                    ),
                            ),
                    )
                }
            }
        }
        onRoot().captureRoboImage()
    }
}
