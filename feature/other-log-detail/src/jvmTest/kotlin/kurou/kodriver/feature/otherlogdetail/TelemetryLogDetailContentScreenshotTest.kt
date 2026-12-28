package kurou.kodriver.feature.otherlogdetail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import kurou.kodriver.buildlogic.screenshottest.captureRoboImage
import kurou.kodriver.buildlogic.screenshottest.composeScreenshotTest
import kurou.kodriver.core.designsystem.KoDriverTheme
import org.junit.Test

class TelemetryLogDetailContentScreenshotTest {
    @Test
    fun `デフォルト`() = capture(narratedText = "イエローフラッグ")

    @Test
    fun `読み上げなし_ほかの読み上げを優先`() = capture(narratedText = "イエローフラッグ", skipReason = OtherLogDetailSkipReason.PRIORITY)

    @Test
    fun `読み上げなし_文言がないか音声合成が使えない`() = capture(narratedText = null, skipReason = OtherLogDetailSkipReason.NO_TEXT)

    private fun capture(
        narratedText: String?,
        skipReason: OtherLogDetailSkipReason? = null,
    ) = composeScreenshotTest {
        setContent {
            KoDriverTheme {
                Surface {
                    Box(modifier = Modifier.requiredSize(1560.dp, 1080.dp)) {
                        OtherLogDetailContent(
                            uiState =
                                OtherLogDetailUiState(
                                    skipReason = skipReason,
                                    narratedText = narratedText,
                                    items =
                                        listOf(
                                            OtherLogDetailItemUiState(
                                                kind = OtherLogDetailItemKind.SELECTED,
                                                telemetryJson = """{"speed":120,"gear":4}""",
                                            ),
                                            OtherLogDetailItemUiState(
                                                kind = OtherLogDetailItemKind.PREVIOUS,
                                                telemetryJson = """{"speed":118,"gear":4}""",
                                            ),
                                        ),
                                ),
                        )
                    }
                }
            }
        }

        onRoot().captureRoboImage()
    }
}
