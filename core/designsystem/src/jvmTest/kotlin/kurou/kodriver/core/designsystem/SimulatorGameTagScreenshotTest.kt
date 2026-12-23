package kurou.kodriver.core.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import kurou.kodriver.buildlogic.screenshottest.captureRoboImage
import kurou.kodriver.buildlogic.screenshottest.composeScreenshotTest
import org.junit.Test

class SimulatorGameTagScreenshotTest {
    private val simulatorIds = listOf("lmu_windows", "gt7_ps5", "ace_windows", "acr_windows", "iracing_windows")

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
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                simulatorIds.forEach { SimulatorGameTag(simulatorId = it, isSelected = false) }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                simulatorIds.forEach { SimulatorGameTag(simulatorId = it, isSelected = true) }
                            }
                        }
                    }
                }
            }

            onRoot().captureRoboImage()
        }
}
