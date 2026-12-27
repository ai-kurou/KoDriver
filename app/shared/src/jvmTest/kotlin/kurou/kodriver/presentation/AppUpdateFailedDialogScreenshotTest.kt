package kurou.kodriver.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.unit.dp
import kurou.kodriver.buildlogic.screenshottest.captureRoboImage
import kurou.kodriver.buildlogic.screenshottest.composeScreenshotTest
import org.junit.Test

class AppUpdateFailedDialogScreenshotTest {
    @Test
    fun `ライトテーマ`() =
        composeScreenshotTest {
            setContent {
                AppTheme(darkTheme = false) {
                    Surface {
                        Box(modifier = Modifier.requiredSize(width = 480.dp, height = 320.dp)) {
                            AppUpdateFailedDialog(onDismiss = {})
                        }
                    }
                }
            }
            onNode(isDialog()).captureRoboImage()
        }
}
