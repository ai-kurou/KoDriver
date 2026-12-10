@file:Suppress("FunctionNaming")

package kurou.kodriver.feature.otherlist

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import com.github.takahirom.roborazzi.captureRoboImage
import kurou.kodriver.buildlogic.screenshottest.defaultRoborazziOptions
import kurou.kodriver.core.designsystem.KoDriverTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w360dp-h1080dp")
class OtherListPaneScreenshotTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `音声の用途の詳細遷移アイコンを表示`() {
        rule.setContent {
            KoDriverTheme {
                Surface {
                    Box(modifier = Modifier.fillMaxSize()) {
                        OtherListPane(
                            uiState = OtherListUiState(items = listOf(OtherListItemType.AndroidAudioUsage)),
                            onItemClick = {},
                            onOverlayVisibleChange = {},
                            onKeepScreenOnChange = {},
                            onDynamicColorEnabledChange = {},
                            onHapticFeedbackEnabledChange = {},
                            onStartupEnabledChange = {},
                            onAutoSwitchSimulatorEnabledChange = {},
                        )
                    }
                }
            }
        }

        rule.onNodeWithText("音声の用途").captureRoboImage(roborazziOptions = defaultRoborazziOptions)
    }

    @Test
    fun `ローカルネットワークへのアクセス許可バッジを表示`() {
        rule.setContent {
            KoDriverTheme {
                Surface {
                    Box(modifier = Modifier.fillMaxSize()) {
                        OtherListPane(
                            uiState = OtherListUiState(accessLocalNetworkPermissionGranted = false),
                            onItemClick = {},
                            onOverlayVisibleChange = {},
                            onKeepScreenOnChange = {},
                            onDynamicColorEnabledChange = {},
                            onHapticFeedbackEnabledChange = {},
                            onStartupEnabledChange = {},
                            onAutoSwitchSimulatorEnabledChange = {},
                        )
                    }
                }
            }
        }

        rule.activity.window.decorView
            .captureRoboImage(roborazziOptions = defaultRoborazziOptions)
    }

    @Test
    fun `スマホ幅で一覧の先頭を表示`() {
        setDefaultListContent()

        rule.activity.window.decorView
            .captureRoboImage(roborazziOptions = defaultRoborazziOptions)
    }

    @Test
    fun `スマホ幅でゲーム名タグが並ぶ項目までスクロールして表示`() {
        setDefaultListContent()

        rule.onNode(hasScrollAction()).performScrollToNode(hasText("シミュレーターの自動切り替え"))
        rule.activity.window.decorView
            .captureRoboImage(roborazziOptions = defaultRoborazziOptions)
    }

    @Test
    fun `スマホ幅で一覧の最下部までスクロールして表示`() {
        setDefaultListContent()

        rule.onNode(hasScrollAction()).performScrollToNode(hasText("ログをすべて削除"))
        rule.activity.window.decorView
            .captureRoboImage(roborazziOptions = defaultRoborazziOptions)
    }

    private fun setDefaultListContent() {
        rule.setContent {
            KoDriverTheme {
                Surface {
                    Box(modifier = Modifier.fillMaxSize()) {
                        OtherListPane(
                            uiState = OtherListUiState(),
                            onItemClick = {},
                            onOverlayVisibleChange = {},
                            onKeepScreenOnChange = {},
                            onDynamicColorEnabledChange = {},
                            onHapticFeedbackEnabledChange = {},
                            onStartupEnabledChange = {},
                            onAutoSwitchSimulatorEnabledChange = {},
                        )
                    }
                }
            }
        }
    }
}
