package kurou.kodriver.feature.manualreadoutlist

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isPopup
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import kurou.kodriver.buildlogic.screenshottest.captureRoboImage
import kurou.kodriver.buildlogic.screenshottest.composeScreenshotTest
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.Simulator
import org.junit.Test

class ManualReadoutListPaneScreenshotTest {
    init {
        registerAllManualReadoutSimulators()
    }

    @Test
    fun `セットの長押し削除メニュー`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(360.dp, 1080.dp)) {
                            ManualReadoutListPaneContent(
                                uiState =
                                    ManualReadoutListUiState(
                                        sets = listOf(ManualReadoutSet(id = "set-1", name = "Fuel & Tyres")),
                                    ),
                                simulator = Simulator.LmuWindows,
                                simulatorName = "LMU",
                                onAddSet = {},
                                onReadSet = {},
                                onTogglePlayButtonLayout = {},
                            )
                        }
                    }
                }
            }

            onNodeWithText("Fuel & Tyres").performTouchInput { longClick() }
            onNodeWithText("削除").assertIsDisplayed()
            onNode(isPopup()).captureRoboImage()
        }

    @Test
    fun `詳細を開いている行を選択表示にした標準表示`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(360.dp, 480.dp)) {
                            ManualReadoutListPaneContent(
                                uiState =
                                    ManualReadoutListUiState(
                                        sets =
                                            listOf(
                                                ManualReadoutSet(id = "set-1", name = "Fuel & Tyres"),
                                                ManualReadoutSet(id = "set-2", name = "Brakes"),
                                            ),
                                        selectedSetId = "set-1",
                                    ),
                                simulator = Simulator.LmuWindows,
                                simulatorName = "LMU",
                                onAddSet = {},
                                onReadSet = {},
                                onTogglePlayButtonLayout = {},
                            )
                        }
                    }
                }
            }
            onNodeWithText("Brakes").assertIsDisplayed()
            onRoot().captureRoboImage()
        }

    @Test
    fun `ヘルプボトムシートホットキーあり`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Column(modifier = Modifier.requiredSize(480.dp, 1080.dp)) {
                            ManualReadoutHintSheetContent(showHotkeyHint = true)
                        }
                    }
                }
            }
            onNodeWithText("ステアリングのボタンから実行する方法を見る").assertIsDisplayed()
            onRoot().captureRoboImage()
        }

    @Test
    fun `ヘルプボトムシートGT7ではSimHub手順書リンクなし`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Column(modifier = Modifier.requiredSize(480.dp, 1080.dp)) {
                            ManualReadoutHintSheetContent(showHotkeyHint = true, showSimHubGuideLink = false)
                        }
                    }
                }
            }
            onNodeWithText("ステアリングのボタンから実行する方法を見る").assertDoesNotExist()
            onNodeWithText("選んだ修飾キーと数字または英字キーの組み合わせで、セットを読み上げられます。").assertIsDisplayed()
            onRoot().captureRoboImage()
        }

    @Test
    fun `ヘルプボトムシートホットキーなし`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Column(modifier = Modifier.requiredSize(480.dp, 1080.dp)) {
                            ManualReadoutHintSheetContent(showHotkeyHint = false)
                        }
                    }
                }
            }
            onNodeWithText("セットを長押しすると、メニューから編集と、確認してからの削除ができます。標準表示では行を、再生ボタン表示ではボタンを長押しします。").assertIsDisplayed()
            onRoot().captureRoboImage()
        }

    @Test
    fun `削除確認ダイアログ`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Box(modifier = Modifier.requiredSize(480.dp, 320.dp)) {
                        ManualReadoutListDeleteConfirmDialog(onConfirm = {}, onDismiss = {})
                    }
                }
            }
            onNode(isDialog()).captureRoboImage()
        }
}
