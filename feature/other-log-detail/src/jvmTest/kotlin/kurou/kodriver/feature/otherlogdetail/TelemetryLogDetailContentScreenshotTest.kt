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
    fun `読み上げなし_ほかの読み上げを優先`() = capture(narratedText = "イエローフラッグ", skipReason = TelemetryLogDetailSkipReason.PRIORITY)

    @Test
    fun `読み上げなし_文言がないか音声合成が使えない`() = capture(narratedText = null, skipReason = TelemetryLogDetailSkipReason.NO_TEXT)

    private fun capture(
        narratedText: String?,
        skipReason: TelemetryLogDetailSkipReason? = null,
    ) = composeScreenshotTest {
        setContent {
            KoDriverTheme {
                Surface {
                    Box(modifier = Modifier.requiredSize(1560.dp, 1080.dp)) {
                        TelemetryLogDetailContent(
                            uiState =
                                TelemetryLogDetailUiState(
                                    skipReason = skipReason,
                                    narratedText = narratedText,
                                    items =
                                        listOf(
                                            TelemetryLogDetailItemUiState(
                                                kind = TelemetryLogDetailItemKind.SELECTED,
                                                telemetryJson = """{"speed":120,"gear":4}""",
                                            ),
                                            TelemetryLogDetailItemUiState(
                                                kind = TelemetryLogDetailItemKind.PREVIOUS,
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
