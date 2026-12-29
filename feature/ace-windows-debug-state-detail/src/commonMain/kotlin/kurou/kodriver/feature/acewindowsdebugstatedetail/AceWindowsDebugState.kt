package kurou.kodriver.feature.acewindowsdebugstatedetail

import androidx.compose.runtime.Immutable
import kurou.kodriver.domain.acewindows.model.AceWindowsBrakeTemperatureData
import kurou.kodriver.domain.acewindows.model.AceWindowsCarGapData
import kurou.kodriver.domain.acewindows.model.AceWindowsFfbClippingData
import kurou.kodriver.domain.acewindows.model.AceWindowsFlagData
import kurou.kodriver.domain.acewindows.model.AceWindowsFuelData
import kurou.kodriver.domain.acewindows.model.AceWindowsMyBestLapData
import kurou.kodriver.domain.acewindows.model.AceWindowsOverallPositionData
import kurou.kodriver.domain.acewindows.model.AceWindowsRemainingFuelLapsData
import kurou.kodriver.domain.acewindows.model.AceWindowsStatusData
import kurou.kodriver.domain.acewindows.model.AceWindowsTyreCarcassTemperatureData
import kurou.kodriver.domain.acewindows.model.AceWindowsVehicleApproachData

@Immutable
internal data class AceWindowsDebugState(
    val fuel: AceWindowsFuelData? = null,
    val flag: AceWindowsFlagData? = null,
    val status: AceWindowsStatusData? = null,
    val bestLapTime: AceWindowsMyBestLapData? = null,
    val remainingFuelLaps: AceWindowsRemainingFuelLapsData? = null,
    val vehicleApproach: AceWindowsVehicleApproachData? = null,
    val tyreCarcassTemperature: AceWindowsTyreCarcassTemperatureData? = null,
    val gap: AceWindowsCarGapData? = null,
    val overallPosition: AceWindowsOverallPositionData? = null,
    val brakeTemperature: AceWindowsBrakeTemperatureData? = null,
    val ffbClipping: AceWindowsFfbClippingData? = null,
)

internal val aceWindowsSupportedCardKeys =
    setOf(
        AceWindowsDebugStateCardKey.SIMULATOR,
        AceWindowsDebugStateCardKey.VEHICLE_LOCATION,
        AceWindowsDebugStateCardKey.FLAG_INFO,
        AceWindowsDebugStateCardKey.FUEL_CONSUMPTION,
        AceWindowsDebugStateCardKey.TYRE_CARCASS_TEMPERATURE,
        AceWindowsDebugStateCardKey.BRAKE_TEMPERATURE,
        AceWindowsDebugStateCardKey.SIDE_BY_SIDE_VEHICLES,
        AceWindowsDebugStateCardKey.BEST_LAP,
        AceWindowsDebugStateCardKey.CAR_GAP,
        AceWindowsDebugStateCardKey.FFB_CLIPPING,
    )
