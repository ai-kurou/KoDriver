package kurou.kodriver.feature.lmuwindowsdebugstatedetail

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import kurou.kodriver.core.designsystem.DebugStateUnavailableContent
import kurou.kodriver.core.designsystem.koDriverNumericTextStyle
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFfbData
import kurou.kodriver.feature.lmuwindowsdebugstatedetail.generated.resources.Res
import kurou.kodriver.feature.lmuwindowsdebugstatedetail.generated.resources.debug_state_ffb_torque_clipping_no
import kurou.kodriver.feature.lmuwindowsdebugstatedetail.generated.resources.debug_state_ffb_torque_clipping_yes
import kurou.kodriver.feature.lmuwindowsdebugstatedetail.generated.resources.debug_state_ffb_torque_normalized
import kurou.kodriver.feature.lmuwindowsdebugstatedetail.generated.resources.debug_state_ffb_torque_shaft
import org.jetbrains.compose.resources.stringResource

/**
 * FFBTorque を正規化値（-1〜1）として表示し、絶対値 1.0 以上ならクリッピングありとする（実機確認済み）。
 * Telemetry の `mSteeringShaftTorque`（N·m）も併記する。
 */
@Composable
internal fun FfbTorqueContent(ffb: LmuWindowsFfbData?) {
    if (ffb == null) {
        DebugStateUnavailableContent()
        return
    }
    // 非有限値は値の表示が `--` になるため、クリッピングの有無も判定せず `--` にする。
    val clipping =
        when {
            !ffb.ffbTorque.isFinite() -> "--"
            ffb.isClipping -> stringResource(Res.string.debug_state_ffb_torque_clipping_yes)
            else -> stringResource(Res.string.debug_state_ffb_torque_clipping_no)
        }
    Column {
        Text(
            text =
                stringResource(
                    Res.string.debug_state_ffb_torque_normalized,
                    formatFfbTorque(ffb.ffbTorque.toDouble()),
                    clipping,
                ),
            style = koDriverNumericTextStyle(),
        )
        Text(
            text = stringResource(Res.string.debug_state_ffb_torque_shaft, formatFfbTorque(ffb.steeringShaftTorque)),
            style = koDriverNumericTextStyle(),
        )
    }
}
