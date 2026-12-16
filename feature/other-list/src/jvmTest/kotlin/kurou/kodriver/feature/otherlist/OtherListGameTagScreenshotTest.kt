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
import kurou.kodriver.domain.model.Simulator
import org.junit.Test

class OtherListGameTagScreenshotTest {
    @Test
    fun `ゲームタグ_通常と選択中`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            OtherListGameTags(simulators = Simulator.entries, isSelected = false)
                            OtherListGameTags(simulators = Simulator.entries, isSelected = true)
                        }
                    }
                }
            }

            onRoot().captureRoboImage()
        }
}
