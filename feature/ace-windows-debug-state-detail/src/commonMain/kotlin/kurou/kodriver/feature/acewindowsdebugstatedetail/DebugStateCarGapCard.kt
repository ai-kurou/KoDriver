package kurou.kodriver.feature.acewindowsdebugstatedetail

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import kurou.kodriver.core.designsystem.DebugStateFadeContent
import kurou.kodriver.core.designsystem.DebugStateUnavailableContent
import kurou.kodriver.core.designsystem.koDriverNumericTextStyle
import kurou.kodriver.domain.acewindows.model.AceWindowsCarGapData
import kurou.kodriver.domain.acewindows.model.AceWindowsOverallPositionData
import kurou.kodriver.feature.acewindowsdebugstatedetail.generated.resources.Res
import kurou.kodriver.feature.acewindowsdebugstatedetail.generated.resources.debug_state_car_gap_car_ahead
import kurou.kodriver.feature.acewindowsdebugstatedetail.generated.resources.debug_state_car_gap_car_behind
import kurou.kodriver.feature.acewindowsdebugstatedetail.generated.resources.debug_state_car_gap_debug_active_cars
import kurou.kodriver.feature.acewindowsdebugstatedetail.generated.resources.debug_state_car_gap_early_access_note
import kurou.kodriver.feature.acewindowsdebugstatedetail.generated.resources.debug_state_car_gap_overall_position
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun CarGapContent(
    gap: AceWindowsCarGapData?,
    overallPosition: AceWindowsOverallPositionData?,
) {
    // 未取得と取得済みの切り替えだけをフェードする。値の更新ではフェードし直さない。
    DebugStateFadeContent(
        state = gap to overallPosition,
        contentKey = { it.first == null && it.second == null },
    ) { (animatedGap, position) ->
        CarGapBody(animatedGap, position)
    }
}

@Composable
private fun CarGapBody(
    gap: AceWindowsCarGapData?,
    overallPosition: AceWindowsOverallPositionData?,
) {
    if (gap == null && overallPosition == null) {
        DebugStateUnavailableContent()
        return
    }
    Column {
        Text(
            text =
                stringResource(
                    Res.string.debug_state_car_gap_overall_position,
                    formatOverallPosition(overallPosition?.position),
                    formatOverallPosition(overallPosition?.totalDrivers),
                ),
            style = koDriverNumericTextStyle(),
        )
        Text(
            text =
                stringResource(
                    Res.string.debug_state_car_gap_car_ahead,
                    gap?.let { formatCarGapSeconds(it.gapAheadSeconds) } ?: "--",
                ),
            style = koDriverNumericTextStyle(),
        )
        Text(
            text =
                stringResource(
                    Res.string.debug_state_car_gap_car_behind,
                    gap?.let { formatCarGapSeconds(it.gapBehindSeconds) } ?: "--",
                ),
            style = koDriverNumericTextStyle(),
        )
        Text(
            text = stringResource(Res.string.debug_state_car_gap_early_access_note),
            style = MaterialTheme.typography.bodySmall,
        )
        gap?.let { GapDebugRawContent(it) }
    }
}

@Composable
private fun GapDebugRawContent(gap: AceWindowsCarGapData) {
    gap.debugActiveCars?.let {
        Text(
            text = stringResource(Res.string.debug_state_car_gap_debug_active_cars, it),
            style = MaterialTheme.typography.bodySmall,
        )
    }
    gap.debugRawWords.forEachIndexed { index, raw ->
        Text(
            text = formatGapDebugWord(AceWindowsCarGapData.GAP_DEBUG_WINDOW_START_OFFSET + index * Int.SIZE_BYTES, raw),
            style = MaterialTheme.typography.bodySmall,
        )
    }
}
