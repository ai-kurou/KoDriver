package kurou.kodriver.domain.lmuwindows.usecase

import kurou.kodriver.domain.lmuwindows.model.FinishStatus
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_TYRE_WEAR_THRESHOLD_PERCENT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsEnergySource
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsEngineData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFuelData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFuelUnit
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsInputsData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsRaceFlagsData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTelemetryData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTimingData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreCarcassTemperatureData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreWearData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreWearRatio
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVehicleApproachData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVehicleDamageData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVehicleData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVirtualEnergyData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVirtualEnergyRatio
import kurou.kodriver.domain.lmuwindows.model.PrimaryFlag
import kurou.kodriver.domain.lmuwindows.model.SectorFlagState
import kurou.kodriver.domain.lmuwindows.model.SessionPhase
import kurou.kodriver.domain.lmuwindows.model.SessionYellowFlagState
import kurou.kodriver.domain.model.Celsius
import kurou.kodriver.domain.model.CelsiusReading
import kurou.kodriver.domain.model.LateralDistanceMeters
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.WheelIndex

internal val allEnabledStates: Map<ReadoutItemKey, Boolean> =
    mapOf(
        LmuWindowsReadoutItemKey.MyBestLap.Root to true,
        LmuWindowsReadoutItemKey.MyBestLap.DetailEnabled to true,
        LmuWindowsReadoutItemKey.VehicleApproach.Root to true,
        LmuWindowsReadoutItemKey.VehicleApproach.StartReadout to true,
        LmuWindowsReadoutItemKey.VehicleApproach.Sustained to true,
        LmuWindowsReadoutItemKey.VehicleDamage.Root to true,
        LmuWindowsReadoutItemKey.VehicleDamage.Overheat to true,
        LmuWindowsReadoutItemKey.VehicleDamage.PartDetached to true,
        LmuWindowsReadoutItemKey.VehicleDamage.TyreDetached to true,
        LmuWindowsReadoutItemKey.TyreTemperature.Root to true,
        LmuWindowsReadoutItemKey.TyreTemperature.OverheatWarning to true,
        LmuWindowsReadoutItemKey.TyreTemperature.LowWarning to true,
        LmuWindowsReadoutItemKey.TyreWear.Root to true,
        LmuWindowsReadoutItemKey.TyreWear.WarningReadout to true,
        LmuWindowsReadoutItemKey.BrakeTemperature.Root to true,
        LmuWindowsReadoutItemKey.BrakeTemperature.WarningReadout to true,
        LmuWindowsReadoutItemKey.BrakeWear.Root to true,
        LmuWindowsReadoutItemKey.BrakeWear.WarningReadout to true,
        LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root to true,
        LmuWindowsReadoutItemKey.RemainingVirtualEnergy.WarningReadout to true,
        LmuWindowsReadoutItemKey.RemainingFuel.Root to true,
        LmuWindowsReadoutItemKey.RemainingFuel.WarningReadout to true,
        LmuWindowsReadoutItemKey.PitTiming.Root to true,
        LmuWindowsReadoutItemKey.Flag.Root to true,
        LmuWindowsReadoutItemKey.Flag.BlueFlag to true,
        LmuWindowsReadoutItemKey.Flag.SectorYellowFlag to true,
        LmuWindowsReadoutItemKey.Flag.FullCourseYellowFlag to true,
        LmuWindowsReadoutItemKey.Flag.RedFlag to true,
        LmuWindowsReadoutItemKey.Flag.CheckeredFlag to true,
    )

@Suppress("LongParameterList")
internal fun settings(
    enabledStates: Map<ReadoutItemKey, Boolean> = allEnabledStates,
    currentLap: Int = 1,
    skipFirstLap: Boolean = false,
    sustainedApproachDurationSeconds: Int = 7,
    tyreTemperatureHighThresholdCelsius: Int = 90,
    tyreWearThresholdPercent: Int = LMU_WINDOWS_TYRE_WEAR_THRESHOLD_PERCENT_DEFAULT,
    brakeTemperatureHighThresholdCelsius: Int = 700,
    brakeWearLowThresholdPercent: Int = 20,
    remainingVirtualEnergyThresholdPercent: Int = 30,
    pitTimingVirtualEnergyLapsThreshold: Int = 3,
    pitTimingTyreWearLapsThreshold: Int = 3,
    energySource: LmuWindowsEnergySource = LmuWindowsEnergySource.VirtualEnergy,
) = LmuWindowsNarratorReadoutSettings(
    enabledStates = enabledStates,
    currentLap = currentLap,
    skipFirstLap = skipFirstLap,
    vehicleApproachSustainedApproachDurationSeconds = sustainedApproachDurationSeconds,
    tyreTemperatureHighThresholdCelsius = Celsius(tyreTemperatureHighThresholdCelsius),
    tyreTemperatureLowWarningPhases =
        setOf(
            SessionPhase.GARAGE,
            SessionPhase.WARM_UP,
            SessionPhase.GRID_WALK,
            SessionPhase.FORMATION,
        ),
    tyreWearThresholdPercent = tyreWearThresholdPercent,
    brakeTemperatureHighThresholdCelsius = Celsius(brakeTemperatureHighThresholdCelsius),
    brakeWearLowThresholdPercent = brakeWearLowThresholdPercent,
    remainingVirtualEnergyThresholdPercent = remainingVirtualEnergyThresholdPercent,
    remainingFuelThresholdPercent = 30,
    pitTimingVirtualEnergyLapsThreshold = pitTimingVirtualEnergyLapsThreshold,
    pitTimingTyreWearLapsThreshold = pitTimingTyreWearLapsThreshold,
    energySource = energySource,
)

internal fun telemetry(bestLapTimeMs: Long) =
    LmuWindowsTelemetryData(
        timestampMs = 0L,
        engine = LmuWindowsEngineData(rpm = 0.0, maxRpm = 0.0, gear = 0),
        inputs = LmuWindowsInputsData(throttle = 0.0, brake = 0.0, clutch = 0.0, steering = 0.0),
        tyres = LmuWindowsTyreData(wheels = emptyMap()),
        fuel = LmuWindowsFuelData(currentLiters = LmuWindowsFuelUnit(0.0), capacityLiters = LmuWindowsFuelUnit(0.0)),
        timing =
            LmuWindowsTimingData(
                currentLapTimeMs = 0L,
                lastLapTimeMs = 0L,
                bestLapTimeMs = bestLapTimeMs,
                sector1Ms = 0L,
                sector1And2Ms = 0L,
                currentLap = 0,
                maxLaps = 0,
            ),
        vehicle =
            LmuWindowsVehicleData(
                localVelocityX = 0.0,
                localVelocityY = 0.0,
                localVelocityZ = 0.0,
                positionX = 0.0,
                positionY = 0.0,
                positionZ = 0.0,
            ),
    )

internal fun lapTelemetry(
    currentLap: Int,
    bestLapTimeMs: Long,
) = LmuWindowsTelemetryData(
    timestampMs = 0L,
    engine = LmuWindowsEngineData(rpm = 0.0, maxRpm = 0.0, gear = 0),
    inputs = LmuWindowsInputsData(throttle = 0.0, brake = 0.0, clutch = 0.0, steering = 0.0),
    tyres = LmuWindowsTyreData(wheels = emptyMap()),
    fuel = LmuWindowsFuelData(currentLiters = LmuWindowsFuelUnit(0.0), capacityLiters = LmuWindowsFuelUnit(0.0)),
    timing =
        LmuWindowsTimingData(
            currentLapTimeMs = 0L,
            lastLapTimeMs = 0L,
            bestLapTimeMs = bestLapTimeMs,
            sector1Ms = 0L,
            sector1And2Ms = 0L,
            currentLap = currentLap,
            maxLaps = 0,
        ),
    vehicle =
        LmuWindowsVehicleData(
            localVelocityX = 0.0,
            localVelocityY = 0.0,
            localVelocityZ = 0.0,
            positionX = 0.0,
            positionY = 0.0,
            positionZ = 0.0,
        ),
)

internal fun leftVehicleApproach(vehicleId: Int) =
    LmuWindowsVehicleApproachData(
        sideBySideLeftVehicleIds = setOf(vehicleId),
        sideBySideRightVehicleIds = emptySet(),
        lateralDistanceLeftMeters = LateralDistanceMeters(3.0),
        lateralDistanceRightMeters = LateralDistanceMeters(Double.MAX_VALUE),
    )

internal fun clearFlags(
    gamePhase: SessionPhase = SessionPhase.GREEN_FLAG,
    playerFlag: PrimaryFlag = PrimaryFlag.GREEN,
    playerFinishStatus: FinishStatus = FinishStatus.NONE,
    sectorFlags: List<SectorFlagState> = listOf(SectorFlagState.CLEAR, SectorFlagState.CLEAR, SectorFlagState.CLEAR),
) = LmuWindowsRaceFlagsData(
    gamePhase = gamePhase,
    yellowFlagState = SessionYellowFlagState.NONE,
    sectorFlags = sectorFlags,
    playerFlag = playerFlag,
    playerFinishStatus = playerFinishStatus,
    playerUnderYellow = false,
)

internal fun damage(
    overheating: Boolean = false,
    partDetached: Boolean = false,
) = LmuWindowsVehicleDamageData(
    overheating = overheating,
    partDetached = partDetached,
    lastImpactMagnitude = 0.0,
)

internal fun tyreTemperatureInput(
    fl: Double = 20.0,
    fr: Double = 20.0,
    rl: Double = 20.0,
    rr: Double = 20.0,
    raceFlags: LmuWindowsRaceFlagsData = clearFlags(),
) = TyreTemperatureReadoutInput(
    tyreCarcassTemperature = tyreTemperature(fl, fr, rl, rr),
    raceFlags = raceFlags,
)

internal fun tyreTemperature(
    fl: Double = 20.0,
    fr: Double = 20.0,
    rl: Double = 20.0,
    rr: Double = 20.0,
) = LmuWindowsTyreCarcassTemperatureData(
    wheels =
        mapOf(
            WheelIndex.FRONT_LEFT to CelsiusReading(fl.toFloat()),
            WheelIndex.FRONT_RIGHT to CelsiusReading(fr.toFloat()),
            WheelIndex.REAR_LEFT to CelsiusReading(rl.toFloat()),
            WheelIndex.REAR_RIGHT to CelsiusReading(rr.toFloat()),
        ),
)

internal fun tyreWear(
    fl: Double = 1.0,
    fr: Double = 1.0,
    rl: Double = 1.0,
    rr: Double = 1.0,
) = LmuWindowsTyreWearData(
    wheels =
        mapOf(
            WheelIndex.FRONT_LEFT to LmuWindowsTyreWearRatio(fl),
            WheelIndex.FRONT_RIGHT to LmuWindowsTyreWearRatio(fr),
            WheelIndex.REAR_LEFT to LmuWindowsTyreWearRatio(rl),
            WheelIndex.REAR_RIGHT to LmuWindowsTyreWearRatio(rr),
        ),
)

internal fun remainingVirtualEnergy(
    remainingRatio: Double = 1.0,
    session: Int = 0,
) = LmuWindowsVirtualEnergyData(
    remainingRatio = LmuWindowsVirtualEnergyRatio(remainingRatio),
    session = session,
)
