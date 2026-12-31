package kurou.kodriver.feature.acrwindowsdebugstatedetail

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kurou.kodriver.core.designsystem.DebugStateHeatTile
import kurou.kodriver.core.designsystem.DebugStateUnavailableContent
import kurou.kodriver.core.designsystem.DebugStateWheelGrid
import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.model.formatPsi
import kurou.kodriver.domain.util.formatCelsius
import kurou.kodriver.domain.util.formatOneDecimal
import kurou.kodriver.feature.acrwindowsdebugstatedetail.generated.resources.Res
import kurou.kodriver.feature.acrwindowsdebugstatedetail.generated.resources.debug_state_brake_temperature_value
import kurou.kodriver.feature.acrwindowsdebugstatedetail.generated.resources.debug_state_tyre_pressure_value
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun BrakeTemperatureContent(vehicle: AcrWindowsVehicleData?) {
    WheelGrid(
        values = vehicle?.brakeTemperatures.orEmpty().mapValues { formatCelsius(it.value) },
        valueRes = Res.string.debug_state_brake_temperature_value,
    )
}

@Composable
internal fun TyrePressureContent(vehicle: AcrWindowsVehicleData?) {
    WheelGrid(
        values = vehicle?.tyrePressures.orEmpty().mapValues { it.value.formatPsi() },
        valueRes = Res.string.debug_state_tyre_pressure_value,
    )
}

// デバッグ表示専用の固定4輪分Mapのため、ImmutableMap化のコストに見合わない。
@Suppress("UnstableCollections")
@Composable
private fun WheelGrid(
    values: Map<WheelIndex, String>,
    valueRes: StringResource,
) {
    if (values.isEmpty()) {
        DebugStateUnavailableContent()
        return
    }
    DebugStateWheelGrid(
        frontLeft = { WheelValueTile(values, WheelIndex.FRONT_LEFT, valueRes, it) },
        frontRight = { WheelValueTile(values, WheelIndex.FRONT_RIGHT, valueRes, it) },
        rearLeft = { WheelValueTile(values, WheelIndex.REAR_LEFT, valueRes, it) },
        rearRight = { WheelValueTile(values, WheelIndex.REAR_RIGHT, valueRes, it) },
    )
}

// デバッグ表示専用の固定4輪分Mapのため、ImmutableMap化のコストに見合わない。
@Suppress("UnstableCollections")
@Composable
private fun WheelValueTile(
    values: Map<WheelIndex, String>,
    wheel: WheelIndex,
    valueRes: StringResource,
    modifier: Modifier,
) {
    DebugStateHeatTile(
        text = stringResource(valueRes, wheel.label(), values[wheel] ?: "-"),
        heatLevel = null,
        modifier = modifier,
    )
}

private fun WheelIndex.label(): String =
    when (this) {
        WheelIndex.FRONT_LEFT -> "FL"
        WheelIndex.FRONT_RIGHT -> "FR"
        WheelIndex.REAR_LEFT -> "RL"
        WheelIndex.REAR_RIGHT -> "RR"
    }
