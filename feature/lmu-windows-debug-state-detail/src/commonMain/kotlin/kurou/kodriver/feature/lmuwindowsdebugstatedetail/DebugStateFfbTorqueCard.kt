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
import kurou.kodriver.feature.lmuwindowsdebugstatedetail.generated.resources.debug_state_ffb_torque_newton_meter
import kurou.kodriver.feature.lmuwindowsdebugstatedetail.generated.resources.debug_state_ffb_torque_normalized
import kurou.kodriver.feature.lmuwindowsdebugstatedetail.generated.resources.debug_state_ffb_torque_raw
import kurou.kodriver.feature.lmuwindowsdebugstatedetail.generated.resources.debug_state_ffb_torque_shaft
import org.jetbrains.compose.resources.stringResource

/**
 * FFBTorque の単位が未確定のため、正規化値（-1〜1）とみなす場合と Nm とみなす場合を1枚に並べて表示する。
 * 実機で値の範囲を確認し、どちらの解釈が正しいかを判断するためのデバッグ用カード。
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
            isFfbNormalizedClipping(ffb.ffbTorque) -> stringResource(Res.string.debug_state_ffb_torque_clipping_yes)
            else -> stringResource(Res.string.debug_state_ffb_torque_clipping_no)
        }
    Column {
        Text(
            text = stringResource(Res.string.debug_state_ffb_torque_raw, formatFfbTorque(ffb.ffbTorque.toDouble())),
            style = koDriverNumericTextStyle(),
        )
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
            text =
                stringResource(
                    Res.string.debug_state_ffb_torque_newton_meter,
                    formatFfbTorque(ffb.ffbTorque.toDouble()),
                ),
            style = koDriverNumericTextStyle(),
        )
        Text(
            text = stringResource(Res.string.debug_state_ffb_torque_shaft, formatFfbTorque(ffb.steeringShaftTorque)),
            style = koDriverNumericTextStyle(),
        )
    }
}
