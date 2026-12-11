package kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.formatSliderLabel
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_REMAINING_DISTANCE_METERS_MAX
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.Res
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.stage_bar_goal
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.stage_bar_goal_range
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.generated.resources.stage_bar_start
import org.jetbrains.compose.resources.stringResource

private const val METERS_PER_KILOMETER = 1000f
private val BAR_HEIGHT = 12.dp
private val MARKER_WIDTH = 4.dp

/**
 * ゴール手前の範囲のうち、設定した距離が占める割合。範囲は設定できる最大の距離（ゴール手前5km）で、
 * ステージ長が分からなくても位置を見せられるようにしている。
 */
internal fun remainingZoneFraction(thresholdMeters: Int): Float =
    (thresholdMeters.toFloat() / ACR_WINDOWS_REMAINING_DISTANCE_METERS_MAX).coerceIn(0f, 1f)

/** ゴール手前の範囲を帯で示し、設定した距離の区間（ゴール側）を塗る。装飾のため読み上げ対象にしない。 */
@Composable
internal fun RemainingDistanceBar(
    thresholdMeters: Int,
    modifier: Modifier = Modifier,
) {
    val rangeKm = ACR_WINDOWS_REMAINING_DISTANCE_METERS_MAX / METERS_PER_KILOMETER
    Column(modifier = modifier.fillMaxWidth().clearAndSetSemantics {}) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(BAR_HEIGHT)
                    .clip(MaterialTheme.shapes.small)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
        ) {
            Box(
                modifier =
                    Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxWidth(remainingZoneFraction(thresholdMeters))
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.primary),
            )
        }
        BarLabels(
            start = stringResource(Res.string.stage_bar_goal_range).formatSliderLabel(rangeKm),
            end = stringResource(Res.string.stage_bar_goal),
        )
    }
}

/** コースを [divisions] 等分した位置に目印を置いた帯。装飾のため読み上げ対象にしない。 */
@Composable
internal fun StageDivisionBar(
    divisions: Int,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth().clearAndSetSemantics {}) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(BAR_HEIGHT)
                    .clip(MaterialTheme.shapes.small),
        ) {
            repeat(divisions) { index ->
                Box(
                    modifier =
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                )
                if (index < divisions - 1) {
                    Box(
                        modifier =
                            Modifier
                                .width(MARKER_WIDTH)
                                .fillMaxHeight()
                                .background(MaterialTheme.colorScheme.primary),
                    )
                }
            }
        }
        BarLabels(
            start = stringResource(Res.string.stage_bar_start),
            end = stringResource(Res.string.stage_bar_goal),
        )
    }
}

@Composable
private fun BarLabels(
    start: String,
    end: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = KoDriverSpacing.extraSmall),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        BarLabelText(start)
        BarLabelText(end)
    }
}

@Composable
private fun BarLabelText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
