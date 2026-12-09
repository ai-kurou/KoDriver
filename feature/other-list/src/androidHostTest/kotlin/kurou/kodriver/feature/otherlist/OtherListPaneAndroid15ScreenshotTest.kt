@file:Suppress("FunctionNaming")

package kurou.kodriver.feature.otherlist

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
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
@Config(sdk = [35], qualifiers = "w360dp-h1080dp")
class OtherListPaneAndroid15ScreenshotTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `Android16未満ではローカルネットワークへのアクセス許可項目が表示されない`() {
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

        rule.activity.window.decorView
            .captureRoboImage(roborazziOptions = defaultRoborazziOptions)
    }
}
