package kurou.kodriver.core.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import kurou.kodriver.core.designsystem.generated.resources.Res
import kurou.kodriver.core.designsystem.generated.resources.lap_estimate_after_launch
import kurou.kodriver.core.designsystem.generated.resources.lap_estimate_excluding_pit
import org.jetbrains.compose.resources.stringResource

/** [LapEstimateNoteText] のテストタグ。 */
public const val LAP_ESTIMATE_NOTE_TEST_TAG: String = "lap_estimate_note"

private val NOTE_ICON_SIZE = 16.dp

/**
 * 残り周回数の項目に添える注記。起動後に周回を重ねるまで読み上げできないこと、値が推定であることを伝える。
 * 音声・手動・自動の各タブで文言を共有する。[excludingPit] が true のときは、補給・タイヤ交換をした周を計測に使わない旨を続ける。
 */
@Composable
public fun LapEstimateNoteText(
    excludingPit: Boolean,
    modifier: Modifier = Modifier,
) {
    val text =
        buildString {
            append(stringResource(Res.string.lap_estimate_after_launch))
            if (excludingPit) {
                append(stringResource(Res.string.lap_estimate_excluding_pit))
            }
        }
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(KoDriverSpacing.small),
        modifier = modifier.testTag(LAP_ESTIMATE_NOTE_TEST_TAG),
    ) {
        Icon(
            imageVector = Icons.Outlined.Info,
            contentDescription = null,
            modifier = Modifier.size(NOTE_ICON_SIZE),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
