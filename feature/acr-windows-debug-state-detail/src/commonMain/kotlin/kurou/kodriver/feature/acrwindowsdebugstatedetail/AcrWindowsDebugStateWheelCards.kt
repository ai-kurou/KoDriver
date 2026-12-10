package kurou.kodriver.feature.acrwindowsdebugstatedetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kurou.kodriver.core.designsystem.DebugStateHeatTile
import kurou.kodriver.core.designsystem.DebugStateUnavailableContent
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
import kurou.kodriver.domain.model.WheelIndex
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
        values = vehicle?.tyrePressures.orEmpty().mapValues { formatOneDecimal(it.value.value) },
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
    Column(verticalArrangement = Arrangement.spacedBy(KoDriverSpacing.small)) {
        // WheelIndex は FL, FR, RL, RR の順なので、2 個ずつで前輪と後輪の行になる。
        WheelIndex.entries.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(KoDriverSpacing.small)) {
                row.forEach { wheel ->
                    DebugStateHeatTile(
                        text = stringResource(valueRes, wheel.label(), values[wheel] ?: "-"),
                        heatLevel = null,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

private fun WheelIndex.label(): String =
    when (this) {
        WheelIndex.FRONT_LEFT -> "FL"
        WheelIndex.FRONT_RIGHT -> "FR"
        WheelIndex.REAR_LEFT -> "RL"
        WheelIndex.REAR_RIGHT -> "RR"
    }
