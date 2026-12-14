package kurou.kodriver.feature.manualreadoutlist

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import kurou.kodriver.buildlogic.screenshottest.captureRoboImage
import kurou.kodriver.buildlogic.screenshottest.composeScreenshotTest
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.domain.model.ManualReadoutSet
import org.junit.Test

class ManualReadoutRowPlayButtonScreenshotTest {
    private val set = ManualReadoutSet(id = "set-1", name = "燃料", itemKeys = emptyList())

    @Test
    fun `待機中`() = composeScreenshotTest { captureButton(requesting = false, canReadSet = true) }

    @Test
    fun `読み上げ要求中`() = composeScreenshotTest { captureButton(requesting = true, canReadSet = true) }

    @Test
    fun `読み上げ不可`() = composeScreenshotTest { captureButton(requesting = false, canReadSet = false) }

    private fun DesktopComposeUiTest.captureButton(
        requesting: Boolean,
        canReadSet: Boolean,
    ) {
        setContent {
            KoDriverTheme {
                Surface {
                    Box(modifier = Modifier.requiredSize(96.dp, 96.dp).padding(22.dp)) {
                        ManualReadoutRowPlayButton(
                            requesting = requesting,
                            set = set,
                            setNumber = 1,
                            canReadSet = canReadSet,
                            onClick = {},
                        )
                    }
                }
            }
        }
        onRoot().captureRoboImage()
    }
}
