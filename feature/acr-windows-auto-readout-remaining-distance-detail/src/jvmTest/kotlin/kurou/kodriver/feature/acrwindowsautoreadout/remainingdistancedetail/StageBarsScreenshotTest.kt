package kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import kurou.kodriver.buildlogic.screenshottest.captureRoboImage
import kurou.kodriver.buildlogic.screenshottest.composeScreenshotTest
import kurou.kodriver.core.designsystem.KoDriverTheme
import org.junit.Test

class StageBarsScreenshotTest {
    @Test
    fun `帯_残り距離と区切り`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Column(
                            modifier = Modifier.width(480.dp).padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            RemainingDistanceBar(thresholdMeters = 0)
                            RemainingDistanceBar(thresholdMeters = 1000)
                            RemainingDistanceBar(thresholdMeters = 5000)
                            StageDivisionBar(divisions = 2)
                            StageDivisionBar(divisions = 5)
                        }
                    }
                }
            }

            onRoot().captureRoboImage()
        }
}
