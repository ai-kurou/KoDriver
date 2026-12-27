package kurou.kodriver.core.designsystem

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import dev.vicart.compose.material.symbols.MaterialSymbols
import kurou.kodriver.buildlogic.screenshottest.captureRoboImage
import kurou.kodriver.buildlogic.screenshottest.composeScreenshotTest
import org.junit.Test

class DetailPaneStatusCardScreenshotTest {
    @Test
    fun `ライトテーマ`() = capture(darkTheme = false)

    @Test
    fun `ダークテーマ`() = capture(darkTheme = true)

    private fun capture(darkTheme: Boolean) =
        composeScreenshotTest {
            setContent {
                KoDriverTheme(darkTheme = darkTheme) {
                    Surface {
                        Box(modifier = Modifier.requiredSize(360.dp, 120.dp)) {
                            DetailPaneStatusCard(
                                icon = MaterialSymbols.VOLUME_OFF,
                                title = "読み上げなし",
                                description = "読み上げなかった理由の説明",
                            )
                        }
                    }
                }
            }
            onRoot().captureRoboImage()
        }
}
