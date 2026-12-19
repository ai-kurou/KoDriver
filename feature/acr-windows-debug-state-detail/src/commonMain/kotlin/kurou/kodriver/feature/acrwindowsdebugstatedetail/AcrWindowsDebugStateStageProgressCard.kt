package kurou.kodriver.feature.acrwindowsdebugstatedetail

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import kurou.kodriver.core.designsystem.DebugStateUnavailableContent
import kurou.kodriver.core.designsystem.koDriverNumericTextStyle
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStageProgressData
import kurou.kodriver.domain.util.formatOneDecimal
import kurou.kodriver.feature.acrwindowsdebugstatedetail.generated.resources.Res
import kurou.kodriver.feature.acrwindowsdebugstatedetail.generated.resources.debug_state_stage_progress_distance
import kurou.kodriver.feature.acrwindowsdebugstatedetail.generated.resources.debug_state_stage_progress_length
import kurou.kodriver.feature.acrwindowsdebugstatedetail.generated.resources.debug_state_stage_progress_remaining
import org.jetbrains.compose.resources.stringResource

/**
 * 走行距離・ステージ長・残り距離を表示する。残り距離は読み上げ判定と同じく「ステージ長 − 走行距離」で、
 * ステージ長が誤っている場合に負の値になることも確認できるよう補正しない。ステージ長が取得できない（0）ときは未取得として扱う。
 */
@Composable
internal fun StageProgressContent(stageProgress: AcrWindowsStageProgressData?) {
    if (stageProgress == null || stageProgress.stageLengthMeters <= 0f) {
        DebugStateUnavailableContent()
        return
    }
    val remaining = stageProgress.stageLengthMeters - stageProgress.distanceTraveledMeters
    Column {
        Text(
            text =
                stringResource(
                    Res.string.debug_state_stage_progress_remaining,
                    formatOneDecimal(remaining.toDouble()),
                ),
            style = koDriverNumericTextStyle(MaterialTheme.typography.titleLarge),
        )
        Text(
            text =
                stringResource(
                    Res.string.debug_state_stage_progress_distance,
                    formatOneDecimal(stageProgress.distanceTraveledMeters.toDouble()),
                ),
            style = koDriverNumericTextStyle(),
        )
        Text(
            text =
                stringResource(
                    Res.string.debug_state_stage_progress_length,
                    formatOneDecimal(stageProgress.stageLengthMeters.toDouble()),
                ),
            style = koDriverNumericTextStyle(),
        )
    }
}
