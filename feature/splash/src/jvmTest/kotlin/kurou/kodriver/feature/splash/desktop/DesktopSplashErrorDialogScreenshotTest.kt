package kurou.kodriver.feature.splash.desktop

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.unit.dp
import kurou.kodriver.buildlogic.screenshottest.captureRoboImage
import kurou.kodriver.buildlogic.screenshottest.composeScreenshotTest
import kurou.kodriver.core.designsystem.KoDriverTheme
import org.junit.Test

class DesktopSplashErrorDialogScreenshotTest {
    @Test
    fun `起動エラー`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Box(modifier = Modifier.requiredSize(600.dp, 500.dp)) {
                        DesktopSplashErrorDialog(
                            message = "モジュールの初期化に失敗しました",
                            onConfirm = {},
                        )
                    }
                }
            }
            onNode(isDialog()).captureRoboImage()
        }

    @Test
    fun `サーバー起動エラー`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Box(modifier = Modifier.requiredSize(600.dp, 500.dp)) {
                        DesktopSplashServerErrorDialog(onConfirm = {})
                    }
                }
            }
            onNode(isDialog()).captureRoboImage()
        }
}
