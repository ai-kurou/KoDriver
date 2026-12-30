package kurou.kodriver.feature.iracingwindowsdebugstatedetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import kurou.kodriver.core.designsystem.DebugStateStatusChip
import kurou.kodriver.core.designsystem.DebugStateUnavailableContent
import kurou.kodriver.core.designsystem.KoDriverExtendedColors
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.koDriverNumericTextStyle
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsCarLeftRight
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsEngineWarningData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsEngineWarningType
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagType
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsSessionState
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsStatusData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsTelemetryData
import kurou.kodriver.domain.iracingwindows.model.isPitLimiterActive
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsFfbClippingReadoutUseCase
import kurou.kodriver.domain.util.formatBestLapTimeMsOrNull
import kurou.kodriver.domain.util.formatOneDecimal
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.Res
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_car_left_right_both
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_car_left_right_clear
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_car_left_right_left
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_car_left_right_off
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_car_left_right_right
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_car_left_right_two_left
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_car_left_right_two_right
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_car_left_right_unknown
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_connected
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_disconnected
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_engine_warning_fuel_pressure
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_engine_warning_none
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_engine_warning_oil_pressure
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_engine_warning_oil_temperature
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_engine_warning_water_temperature
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_ffb_clipping_active
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_ffb_clipping_inactive
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_ffb_clipping_strength
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_flag_black
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_flag_blue
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_flag_caution
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_flag_caution_waving
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_flag_checkered
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_flag_debris
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_flag_disqualify
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_flag_green
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_flag_none
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_flag_red
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_flag_repair
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_flag_white
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_flag_yellow
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_flag_yellow_waving
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_fuel_consumption_per_lap_liters
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_fuel_level
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_fuel_percent
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_fuel_remaining_laps
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_in_garage
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_incident_driver
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_incident_my
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_incident_team
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_lap_best
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_lap_completed
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_lap_current
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_lap_last
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_lap_time_unmeasured
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_no
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_on_pit_road
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_on_track
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_pit_limiter
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_session_flags
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_session_state
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_session_state_checkered
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_session_state_cool_down
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_session_state_get_in_car
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_session_state_invalid
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_session_state_parade_laps
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_session_state_racing
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_session_state_unknown
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_session_state_warmup
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_tick_count
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_vehicle_gear
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_vehicle_rpm
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_vehicle_speed
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.generated.resources.debug_state_yes
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToLong

private const val KMH_PER_METER_PER_SECOND = 3.6
private const val PERCENT = 100.0
private const val MILLIS_PER_SECOND = 1000.0
private const val HEX_RADIX = 16

@Composable
internal fun ConnectionSessionContent(status: IracingWindowsStatusData?) {
    if (status == null) {
        DebugStateUnavailableContent()
        return
    }
    Column {
        DebugStateStatusChip(
            text =
                stringResource(
                    if (status.isConnected) Res.string.debug_state_connected else Res.string.debug_state_disconnected,
                ),
        )
        NumericText(stringResource(Res.string.debug_state_tick_count, status.tickCount.toString()))
        NumericText(
            stringResource(
                Res.string.debug_state_session_state,
                stringResource(sessionStateLabel(status.sessionState)),
            ),
        )
    }
}

@Composable
internal fun FlagContent(flag: IracingWindowsFlagData?) {
    if (flag == null) {
        DebugStateUnavailableContent()
        return
    }
    if (flag.activeFlags.isEmpty()) {
        DebugStateStatusChip(text = stringResource(Res.string.debug_state_flag_none))
        return
    }
    // iRacing は複数のフラッグを同時に立てるため、立っているものをすべて列挙する。
    Column {
        flag.activeFlags.forEach { type ->
            DebugStateStatusChip(text = stringResource(flagLabel(type)), accent = flagAccent(type))
        }
    }
}

@Composable
internal fun EngineWarningContent(engineWarning: IracingWindowsEngineWarningData?) {
    if (engineWarning == null) {
        DebugStateUnavailableContent()
        return
    }
    if (engineWarning.activeWarnings.isEmpty()) {
        DebugStateStatusChip(text = stringResource(Res.string.debug_state_engine_warning_none))
        return
    }
    Column {
        engineWarning.activeWarnings.sorted().forEach { type ->
            DebugStateStatusChip(
                text = stringResource(engineWarningLabel(type)),
                accent = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
internal fun VehicleContent(telemetry: IracingWindowsTelemetryData?) {
    if (telemetry == null) {
        DebugStateUnavailableContent()
        return
    }
    Column {
        NumericText(
            text =
                stringResource(
                    Res.string.debug_state_vehicle_speed,
                    formatOneDecimal(telemetry.speedMetersPerSecond * KMH_PER_METER_PER_SECOND),
                ),
            style = MaterialTheme.typography.titleLarge,
        )
        NumericText(stringResource(Res.string.debug_state_vehicle_rpm, formatOneDecimal(telemetry.rpm.toDouble())))
        NumericText(stringResource(Res.string.debug_state_vehicle_gear, gearLabel(telemetry.gear)))
    }
}

@Composable
internal fun LapContent(telemetry: IracingWindowsTelemetryData?) {
    if (telemetry == null) {
        DebugStateUnavailableContent()
        return
    }
    Column {
        NumericText(
            text = stringResource(Res.string.debug_state_lap_current, telemetry.lap.toString()),
            style = MaterialTheme.typography.titleLarge,
        )
        NumericText(stringResource(Res.string.debug_state_lap_completed, telemetry.lapCompleted.toString()))
        NumericText(stringResource(Res.string.debug_state_lap_last, lapTimeLabel(telemetry.lastLapTimeSeconds)))
        NumericText(stringResource(Res.string.debug_state_lap_best, lapTimeLabel(telemetry.bestLapTimeSeconds)))
    }
}

@Composable
internal fun FuelContent(
    telemetry: IracingWindowsTelemetryData?,
    consumptionLiters: Float?,
) {
    if (telemetry == null) {
        DebugStateUnavailableContent()
        return
    }
    Column {
        NumericText(
            text =
                stringResource(
                    Res.string.debug_state_fuel_level,
                    formatOneDecimal(telemetry.fuelLevelLiters.toDouble()),
                ),
            style = MaterialTheme.typography.titleLarge,
        )
        NumericText(
            stringResource(
                Res.string.debug_state_fuel_percent,
                formatOneDecimal(telemetry.fuelLevelPercent * PERCENT),
            ),
        )
        if (consumptionLiters != null) {
            NumericText(
                stringResource(
                    Res.string.debug_state_fuel_consumption_per_lap_liters,
                    formatOneDecimal(consumptionLiters.toDouble()),
                ),
            )
            NumericText(
                stringResource(
                    Res.string.debug_state_fuel_remaining_laps,
                    formatOneDecimal((telemetry.fuelLevelLiters / consumptionLiters).toDouble()),
                ),
            )
        }
    }
}

@Composable
internal fun TrackStateContent(status: IracingWindowsStatusData?) {
    if (status == null) {
        DebugStateUnavailableContent()
        return
    }
    Column {
        NumericText(stringResource(Res.string.debug_state_on_track, yesNo(status.isOnTrack)))
        NumericText(stringResource(Res.string.debug_state_in_garage, yesNo(status.isInGarage)))
        NumericText(stringResource(Res.string.debug_state_on_pit_road, yesNo(status.onPitRoad)))
        NumericText(stringResource(Res.string.debug_state_pit_limiter, yesNo(status.isPitLimiterActive)))
        NumericText(
            stringResource(
                Res.string.debug_state_session_flags,
                status.sessionFlags
                    .toUInt()
                    .toString(HEX_RADIX)
                    .uppercase(),
            ),
        )
    }
}

@Composable
internal fun CarLeftRightContent(status: IracingWindowsStatusData?) {
    if (status == null) {
        DebugStateUnavailableContent()
        return
    }
    DebugStateStatusChip(text = stringResource(carLeftRightLabel(status.carLeftRight)))
}

@Composable
internal fun IncidentContent(status: IracingWindowsStatusData?) {
    if (status == null) {
        DebugStateUnavailableContent()
        return
    }
    Column {
        NumericText(
            text = stringResource(Res.string.debug_state_incident_team, status.teamIncidentCount.toString()),
            style = MaterialTheme.typography.titleLarge,
        )
        NumericText(stringResource(Res.string.debug_state_incident_driver, status.driverIncidentCount.toString()))
        NumericText(stringResource(Res.string.debug_state_incident_my, status.myIncidentCount.toString()))
    }
}

/** FFB の出力割合（0〜1 を百分率で表示）と、クリッピング中かどうかを表示する。判定の下限は読み上げと同じ。 */
@Composable
internal fun FfbClippingContent(telemetry: IracingWindowsTelemetryData?) {
    if (telemetry == null) {
        DebugStateUnavailableContent()
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(KoDriverSpacing.small)) {
        val torque = telemetry.steeringWheelPctTorque
        if (torque >= DetermineIracingWindowsFfbClippingReadoutUseCase.CLIPPING_THRESHOLD) {
            DebugStateStatusChip(
                text = stringResource(Res.string.debug_state_ffb_clipping_active),
                accent = MaterialTheme.colorScheme.error,
            )
        } else {
            DebugStateStatusChip(text = stringResource(Res.string.debug_state_ffb_clipping_inactive))
        }
        NumericText(stringResource(Res.string.debug_state_ffb_clipping_strength, formatOneDecimal(torque * PERCENT)))
    }
}

@Composable
private fun NumericText(
    text: String,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
) {
    Text(text = text, style = koDriverNumericTextStyle(style))
}

@Composable
private fun yesNo(value: Boolean): String =
    stringResource(if (value) Res.string.debug_state_yes else Res.string.debug_state_no)

/** ラップタイム（秒）を表示用に整形する。iRacing は未計測のとき 0 以下を返すので、その場合は「-」にする。 */
@Composable
private fun lapTimeLabel(seconds: Float): String =
    formatBestLapTimeMsOrNull((seconds * MILLIS_PER_SECOND).roundToLong())
        ?: stringResource(Res.string.debug_state_lap_time_unmeasured)

internal fun gearLabel(gear: Int): String =
    when (gear) {
        -1 -> "R"
        0 -> "N"
        else -> gear.toString()
    }

private fun carLeftRightLabel(value: IracingWindowsCarLeftRight): StringResource =
    when (value) {
        IracingWindowsCarLeftRight.OFF -> Res.string.debug_state_car_left_right_off
        IracingWindowsCarLeftRight.CLEAR -> Res.string.debug_state_car_left_right_clear
        IracingWindowsCarLeftRight.CAR_LEFT -> Res.string.debug_state_car_left_right_left
        IracingWindowsCarLeftRight.CAR_RIGHT -> Res.string.debug_state_car_left_right_right
        IracingWindowsCarLeftRight.CAR_LEFT_RIGHT -> Res.string.debug_state_car_left_right_both
        IracingWindowsCarLeftRight.TWO_CARS_LEFT -> Res.string.debug_state_car_left_right_two_left
        IracingWindowsCarLeftRight.TWO_CARS_RIGHT -> Res.string.debug_state_car_left_right_two_right
        IracingWindowsCarLeftRight.UNKNOWN -> Res.string.debug_state_car_left_right_unknown
    }

private fun engineWarningLabel(type: IracingWindowsEngineWarningType): StringResource =
    when (type) {
        IracingWindowsEngineWarningType.WATER_TEMPERATURE -> Res.string.debug_state_engine_warning_water_temperature
        IracingWindowsEngineWarningType.FUEL_PRESSURE -> Res.string.debug_state_engine_warning_fuel_pressure
        IracingWindowsEngineWarningType.OIL_PRESSURE -> Res.string.debug_state_engine_warning_oil_pressure
        IracingWindowsEngineWarningType.OIL_TEMPERATURE -> Res.string.debug_state_engine_warning_oil_temperature
    }

private fun sessionStateLabel(state: IracingWindowsSessionState): StringResource =
    when (state) {
        IracingWindowsSessionState.INVALID -> Res.string.debug_state_session_state_invalid
        IracingWindowsSessionState.GET_IN_CAR -> Res.string.debug_state_session_state_get_in_car
        IracingWindowsSessionState.WARMUP -> Res.string.debug_state_session_state_warmup
        IracingWindowsSessionState.PARADE_LAPS -> Res.string.debug_state_session_state_parade_laps
        IracingWindowsSessionState.RACING -> Res.string.debug_state_session_state_racing
        IracingWindowsSessionState.CHECKERED -> Res.string.debug_state_session_state_checkered
        IracingWindowsSessionState.COOL_DOWN -> Res.string.debug_state_session_state_cool_down
        IracingWindowsSessionState.UNKNOWN -> Res.string.debug_state_session_state_unknown
    }

@Composable
private fun flagAccent(type: IracingWindowsFlagType): Color =
    when (type) {
        IracingWindowsFlagType.RED, IracingWindowsFlagType.DISQUALIFY -> MaterialTheme.colorScheme.error

        IracingWindowsFlagType.GREEN -> MaterialTheme.colorScheme.primary

        IracingWindowsFlagType.YELLOW,
        IracingWindowsFlagType.YELLOW_WAVING,
        IracingWindowsFlagType.CAUTION,
        IracingWindowsFlagType.CAUTION_WAVING,
        IracingWindowsFlagType.DEBRIS,
        -> KoDriverExtendedColors.current.onWarningContainer

        IracingWindowsFlagType.CHECKERED,
        IracingWindowsFlagType.WHITE,
        IracingWindowsFlagType.BLUE,
        IracingWindowsFlagType.BLACK,
        IracingWindowsFlagType.REPAIR,
        -> MaterialTheme.colorScheme.tertiary
    }

private fun flagLabel(type: IracingWindowsFlagType): StringResource =
    when (type) {
        IracingWindowsFlagType.CHECKERED -> Res.string.debug_state_flag_checkered
        IracingWindowsFlagType.WHITE -> Res.string.debug_state_flag_white
        IracingWindowsFlagType.GREEN -> Res.string.debug_state_flag_green
        IracingWindowsFlagType.YELLOW -> Res.string.debug_state_flag_yellow
        IracingWindowsFlagType.RED -> Res.string.debug_state_flag_red
        IracingWindowsFlagType.BLUE -> Res.string.debug_state_flag_blue
        IracingWindowsFlagType.DEBRIS -> Res.string.debug_state_flag_debris
        IracingWindowsFlagType.YELLOW_WAVING -> Res.string.debug_state_flag_yellow_waving
        IracingWindowsFlagType.CAUTION -> Res.string.debug_state_flag_caution
        IracingWindowsFlagType.CAUTION_WAVING -> Res.string.debug_state_flag_caution_waving
        IracingWindowsFlagType.BLACK -> Res.string.debug_state_flag_black
        IracingWindowsFlagType.DISQUALIFY -> Res.string.debug_state_flag_disqualify
        IracingWindowsFlagType.REPAIR -> Res.string.debug_state_flag_repair
    }
