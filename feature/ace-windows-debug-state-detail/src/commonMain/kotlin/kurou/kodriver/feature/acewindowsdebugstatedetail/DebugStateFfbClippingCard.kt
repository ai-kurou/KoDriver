package kurou.kodriver.feature.acewindowsdebugstatedetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import kurou.kodriver.core.designsystem.DebugStateStatusChip
import kurou.kodriver.core.designsystem.DebugStateUnavailableContent
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.koDriverNumericTextStyle
import kurou.kodriver.domain.acewindows.model.AceWindowsFfbClippingData
import kurou.kodriver.domain.util.formatOneDecimal
import kurou.kodriver.feature.acewindowsdebugstatedetail.generated.resources.Res
import kurou.kodriver.feature.acewindowsdebugstatedetail.generated.resources.debug_state_ffb_clipping_active
import kurou.kodriver.feature.acewindowsdebugstatedetail.generated.resources.debug_state_ffb_clipping_inactive
import kurou.kodriver.feature.acewindowsdebugstatedetail.generated.resources.debug_state_ffb_clipping_strength
import org.jetbrains.compose.resources.stringResource

/** FFB 強度（-1〜1 を百分率で表示）と、クリッピング中かどうかを表示する。 */
@Composable
internal fun FfbClippingContent(ffbClipping: AceWindowsFfbClippingData?) {
    if (ffbClipping == null) {
        DebugStateUnavailableContent()
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(KoDriverSpacing.small)) {
        if (ffbClipping.isClipping) {
            DebugStateStatusChip(
                text = stringResource(Res.string.debug_state_ffb_clipping_active),
                accent = MaterialTheme.colorScheme.error,
            )
        } else {
            DebugStateStatusChip(text = stringResource(Res.string.debug_state_ffb_clipping_inactive))
        }
        Text(
            text =
                stringResource(
                    Res.string.debug_state_ffb_clipping_strength,
                    formatOneDecimal(ffbClipping.ffbStrength * PERCENT_SCALE.toDouble()),
                ),
            style = koDriverNumericTextStyle(),
        )
    }
}

private const val PERCENT_SCALE: Float = 100f
