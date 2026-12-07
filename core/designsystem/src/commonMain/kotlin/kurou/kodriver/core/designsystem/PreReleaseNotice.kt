package kurou.kodriver.core.designsystem

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kurou.kodriver.core.designsystem.generated.resources.Res
import kurou.kodriver.core.designsystem.generated.resources.pre_release_notice
import org.jetbrains.compose.resources.stringResource

/**
 * [simulatorId] のシミュレーターが正式リリース前であることを伝える案内。自動・手動・音声の各タブで、正式リリース前のシミュレーターを選択しているときだけ最上部に置く。
 * [simulatorId] は `kurou.kodriver.domain.model.Simulator.id` の値と一致させる必要がある。
 */
@Composable
public fun PreReleaseNotice(
    simulatorId: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = stringResource(Res.string.pre_release_notice, simulatorDisplayName(simulatorId)),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.error,
        modifier = modifier.padding(bottom = KoDriverSpacing.medium),
    )
}
