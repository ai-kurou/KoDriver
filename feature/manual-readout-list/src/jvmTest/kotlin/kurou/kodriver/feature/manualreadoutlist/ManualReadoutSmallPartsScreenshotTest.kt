package kurou.kodriver.feature.manualreadoutlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import kurou.kodriver.buildlogic.screenshottest.captureRoboImage
import kurou.kodriver.buildlogic.screenshottest.composeScreenshotTest
import kurou.kodriver.core.designsystem.KoDriverTheme
import org.junit.Test

class ManualReadoutSmallPartsScreenshotTest {
    @Test
    fun `レイアウト切替セグメントと開始音トグル`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            ManualReadoutLayoutSegment(playButtonLayout = true, selected = true, onClick = {})
                            ManualReadoutLayoutSegment(playButtonLayout = false, selected = false, onClick = {})
                            ManualReadoutStartSoundToggle(enabled = true, onToggle = {})
                            ManualReadoutStartSoundToggle(enabled = false, onToggle = {})
                        }
                    }
                }
            }

            onRoot().captureRoboImage()
        }
}
