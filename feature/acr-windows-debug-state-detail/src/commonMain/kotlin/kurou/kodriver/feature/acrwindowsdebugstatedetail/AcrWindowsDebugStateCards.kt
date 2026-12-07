package kurou.kodriver.feature.acrwindowsdebugstatedetail

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import kurou.kodriver.core.designsystem.DebugStateStatusChip
import kurou.kodriver.core.designsystem.DebugStateUnavailableContent
import kurou.kodriver.core.designsystem.koDriverNumericTextStyle
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStatusData
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStatusType
import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
import kurou.kodriver.domain.util.formatOneDecimal
import kurou.kodriver.feature.acrwindowsdebugstatedetail.generated.resources.Res
import kurou.kodriver.feature.acrwindowsdebugstatedetail.generated.resources.debug_state_status_live
import kurou.kodriver.feature.acrwindowsdebugstatedetail.generated.resources.debug_state_status_off
import kurou.kodriver.feature.acrwindowsdebugstatedetail.generated.resources.debug_state_status_pause
import kurou.kodriver.feature.acrwindowsdebugstatedetail.generated.resources.debug_state_status_replay
import kurou.kodriver.feature.acrwindowsdebugstatedetail.generated.resources.debug_state_status_unknown
import kurou.kodriver.feature.acrwindowsdebugstatedetail.generated.resources.debug_state_vehicle_active
import kurou.kodriver.feature.acrwindowsdebugstatedetail.generated.resources.debug_state_vehicle_gear
import kurou.kodriver.feature.acrwindowsdebugstatedetail.generated.resources.debug_state_vehicle_inactive
import kurou.kodriver.feature.acrwindowsdebugstatedetail.generated.resources.debug_state_vehicle_rpm
import kurou.kodriver.feature.acrwindowsdebugstatedetail.generated.resources.debug_state_vehicle_speed
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun VehicleContent(vehicle: AcrWindowsVehicleData?) {
    if (vehicle == null) {
        DebugStateUnavailableContent()
        return
    }
    if (!vehicle.isActive) {
        DebugStateStatusChip(text = stringResource(Res.string.debug_state_vehicle_inactive))
        return
    }
    Column {
        DebugStateStatusChip(text = stringResource(Res.string.debug_state_vehicle_active))
        Text(
            text =
                stringResource(
                    Res.string.debug_state_vehicle_speed,
                    formatOneDecimal(vehicle.speedKmh.toDouble()),
                ),
            style = koDriverNumericTextStyle(MaterialTheme.typography.headlineMedium),
        )
        Text(
            text = stringResource(Res.string.debug_state_vehicle_rpm, vehicle.engineRpm.toString()),
            style = koDriverNumericTextStyle(),
        )
        Text(
            text = stringResource(Res.string.debug_state_vehicle_gear, gearLabel(vehicle.gear)),
            style = koDriverNumericTextStyle(),
        )
    }
}

internal fun gearLabel(gear: Int): String =
    when (gear) {
        -1 -> "R"
        0 -> "N"
        else -> gear.toString()
    }

@Composable
internal fun StatusContent(status: AcrWindowsStatusData?) {
    if (status == null) {
        DebugStateUnavailableContent()
        return
    }
    val label =
        when (status.status) {
            AcrWindowsStatusType.OFF -> Res.string.debug_state_status_off
            AcrWindowsStatusType.REPLAY -> Res.string.debug_state_status_replay
            AcrWindowsStatusType.LIVE -> Res.string.debug_state_status_live
            AcrWindowsStatusType.PAUSE -> Res.string.debug_state_status_pause
            AcrWindowsStatusType.UNKNOWN -> Res.string.debug_state_status_unknown
        }
    DebugStateStatusChip(text = stringResource(label))
}
