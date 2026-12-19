package kurou.kodriver.feature.otherconsoleipdetail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.unit.dp
import kurou.kodriver.buildlogic.screenshottest.captureRoboImage
import kurou.kodriver.buildlogic.screenshottest.composeScreenshotTest
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.domain.serverconnection.model.DiscoveredConsole
import kurou.kodriver.domain.serverconnection.model.DiscoveredConsoleStatus
import kurou.kodriver.domain.serverconnection.model.Ps5Game
import org.junit.Test

class OtherConsoleIpDiscoveryDialogScreenshotTest {
    private val consoles =
        listOf(
            DiscoveredConsole("PS5-001", "192.168.1.20", DiscoveredConsoleStatus.Ready),
            DiscoveredConsole("PS5-002", "192.168.1.21", DiscoveredConsoleStatus.Standby),
        )

    @Test
    fun `1台検出時`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(480.dp, 320.dp)) {
                            OtherConsoleIpDiscoveryDialog(
                                discoveredConsoles = consoles.take(1),
                                selectedDiscoveredConsole = consoles.first(),
                                onConsoleSelected = {},
                                onConfirm = {},
                                onDismiss = {},
                            )
                        }
                    }
                }
            }
            onNode(isDialog()).captureRoboImage()
        }

    @Test
    fun `起動中とスタンバイの複数台検出時`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(480.dp, 320.dp)) {
                            OtherConsoleIpDiscoveryDialog(
                                discoveredConsoles = consoles,
                                selectedDiscoveredConsole = consoles.last(),
                                onConsoleSelected = {},
                                onConfirm = {},
                                onDismiss = {},
                            )
                        }
                    }
                }
            }
            onNode(isDialog()).captureRoboImage()
        }

    @Test
    fun `GT7の応答を確認できた時`() =
        composeScreenshotTest {
            val checked = listOf(consoles.first().copy(runningGames = setOf(Ps5Game.Gt7)), consoles.last())
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(480.dp, 320.dp)) {
                            OtherConsoleIpDiscoveryDialog(
                                discoveredConsoles = checked,
                                selectedDiscoveredConsole = consoles.first(),
                                onConsoleSelected = {},
                                onConfirm = {},
                                onDismiss = {},
                            )
                        }
                    }
                }
            }
            onNode(isDialog()).captureRoboImage()
        }
}
