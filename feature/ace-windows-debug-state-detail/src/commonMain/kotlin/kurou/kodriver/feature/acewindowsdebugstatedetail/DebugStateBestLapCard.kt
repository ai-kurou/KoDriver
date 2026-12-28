package kurou.kodriver.feature.acewindowsdebugstatedetail

import androidx.compose.runtime.Composable
import kurou.kodriver.core.designsystem.DebugStateHeadlineValueContent
import kurou.kodriver.domain.acewindows.model.AceWindowsMyBestLapData
import kurou.kodriver.domain.util.formatBestLapTimeMsOrNull

@Composable
internal fun BestLapContent(aceWindowsMyBestLap: AceWindowsMyBestLapData?) {
    val bestLapTimeMs = aceWindowsMyBestLap?.bestLapTimeMs?.toLong()
    DebugStateHeadlineValueContent(formatBestLapTimeMsOrNull(bestLapTimeMs))
}
