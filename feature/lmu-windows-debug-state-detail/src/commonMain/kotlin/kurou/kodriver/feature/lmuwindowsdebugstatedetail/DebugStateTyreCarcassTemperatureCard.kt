package kurou.kodriver.feature.lmuwindowsdebugstatedetail

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kurou.kodriver.core.designsystem.DebugStateHeatTile
import kurou.kodriver.core.designsystem.DebugStateUnavailableContent
import kurou.kodriver.core.designsystem.DebugStateWheelGrid
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreCarcassTemperatureData
import kurou.kodriver.domain.model.CelsiusReading
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.util.wheelCarcassTemperatureText
import kurou.kodriver.feature.lmuwindowsdebugstatedetail.generated.resources.Res
import kurou.kodriver.feature.lmuwindowsdebugstatedetail.generated.resources.debug_state_wheel_temperature_fl
import kurou.kodriver.feature.lmuwindowsdebugstatedetail.generated.resources.debug_state_wheel_temperature_fr
import kurou.kodriver.feature.lmuwindowsdebugstatedetail.generated.resources.debug_state_wheel_temperature_rl
import kurou.kodriver.feature.lmuwindowsdebugstatedetail.generated.resources.debug_state_wheel_temperature_rr
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun TyreCarcassTemperatureContent(tyreCarcassTemperature: LmuWindowsTyreCarcassTemperatureData?) {
    val wheels = tyreCarcassTemperature?.wheels
    if (wheels == null) {
        DebugStateUnavailableContent()
        return
    }
    DebugStateWheelGrid(
        frontLeft = {
            WheelCarcassTemperatureText(wheels, WheelIndex.FRONT_LEFT, Res.string.debug_state_wheel_temperature_fl, it)
        },
        frontRight = {
            WheelCarcassTemperatureText(wheels, WheelIndex.FRONT_RIGHT, Res.string.debug_state_wheel_temperature_fr, it)
        },
        rearLeft = {
            WheelCarcassTemperatureText(wheels, WheelIndex.REAR_LEFT, Res.string.debug_state_wheel_temperature_rl, it)
        },
        rearRight = {
            WheelCarcassTemperatureText(wheels, WheelIndex.REAR_RIGHT, Res.string.debug_state_wheel_temperature_rr, it)
        },
    )
}

// デバッグ表示専用の固定4輪分Mapのため、ImmutableMap化のコストに見合わない。
@Suppress("UnstableCollections")
@Composable
private fun WheelCarcassTemperatureText(
    wheels: Map<WheelIndex, CelsiusReading>,
    wheelIndex: WheelIndex,
    labelRes: StringResource,
    modifier: Modifier = Modifier,
) {
    DebugStateHeatTile(
        text = stringResource(labelRes, wheelCarcassTemperatureText(wheels, wheelIndex)),
        modifier = modifier,
        heatLevel = wheels[wheelIndex]?.value?.toDouble()?.let { temperatureHeatLevel(it) },
    )
}
