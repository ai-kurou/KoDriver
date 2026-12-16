package kurou.kodriver.feature.otherlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import kurou.kodriver.buildlogic.screenshottest.captureRoboImage
import kurou.kodriver.buildlogic.screenshottest.composeScreenshotTest
import kurou.kodriver.core.designsystem.KoDriverTheme
import org.junit.Test

class OtherListAppUpdateButtonScreenshotTest {
    @Test
    fun `ボタンの3状態`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            OtherListAppUpdateButtonContent(failed = false, isSelected = false, onClick = {})
                            OtherListAppUpdateButtonContent(failed = false, isSelected = true, onClick = {})
                            OtherListAppUpdateButtonContent(failed = true, isSelected = false, onClick = {})
                        }
                    }
                }
            }

            onRoot().captureRoboImage()
        }
}
