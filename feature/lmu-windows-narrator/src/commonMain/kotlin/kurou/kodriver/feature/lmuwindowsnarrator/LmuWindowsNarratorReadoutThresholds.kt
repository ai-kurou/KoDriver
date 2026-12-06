package kurou.kodriver.feature.lmuwindowsnarrator

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_PIT_TIMING_FUEL_LAPS_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_PIT_TIMING_TYRE_WEAR_LAPS_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_PIT_TIMING_VIRTUAL_ENERGY_LAPS_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_REMAINING_FUEL_THRESHOLD_PERCENTAGE_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_REMAINING_VIRTUAL_ENERGY_THRESHOLD_PERCENTAGE_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_TYRE_WEAR_THRESHOLD_PERCENTAGE_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_APPROACH_SKIP_FIRST_LAP_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_APPROACH_SUSTAINED_DURATION_SECONDS_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_CLASS_UNKNOWN_KEY
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVehicleClassData
import kurou.kodriver.domain.lmuwindows.model.lmuWindowsTyreTemperatureLowWarningDefaultPhases
import kurou.kodriver.domain.lmuwindows.model.lmuWindowsVehicleClassBrakeTemperatureHighThresholdCelsiusDefault
import kurou.kodriver.domain.lmuwindows.model.lmuWindowsVehicleClassBrakeWearLowThresholdPercentDefault
import kurou.kodriver.domain.lmuwindows.usecase.LmuWindowsNarratorReadoutSettings
import kurou.kodriver.domain.model.Celsius
import kurou.kodriver.domain.model.ReadoutItemKey

/**
 * LMU Narrator の読み上げ判定に使う閾値・設定値を購読し、最新値を保持する。
 * 生成した時点で [scope] 上で購読を始める。
 */
@Suppress("LongParameterList")
internal class LmuWindowsNarratorReadoutThresholds(
    scope: CoroutineScope,
    narratorFlow: LmuWindowsNarratorFlow,
    vehicleClassFlow: Flow<LmuWindowsVehicleClassData?>,
    vehicleApproachUseCases: VehicleApproachUseCases,
    tyreTemperatureUseCases: TyreTemperatureUseCases,
    tyreWearUseCases: TyreWearUseCases,
    brakeTemperatureUseCases: BrakeTemperatureUseCases,
    brakeWearUseCases: BrakeWearUseCases,
    remainingVirtualEnergyUseCases: RemainingVirtualEnergyUseCases,
    remainingFuelUseCases: RemainingFuelUseCases,
    pitTimingUseCases: PitTimingUseCases,
) {
    private val energySource =
        narratorFlow
            .energySource(vehicleClassFlow)
            .stateIn(scope, SharingStarted.Eagerly, null)

    private val tyreHighThreshold =
        narratorFlow
            .tyreHighThreshold(
                vehicleClassFlow,
                tyreTemperatureUseCases.observeVehicleClassHighThreshold(),
            ).stateIn(scope, SharingStarted.Eagerly, null)

    private val tyreLowWarningPhases =
        tyreTemperatureUseCases
            .observeLowWarningPhases()
            .stateIn(scope, SharingStarted.Eagerly, lmuWindowsTyreTemperatureLowWarningDefaultPhases)

    private val tyreWearThresholdPercentage =
        tyreWearUseCases
            .observeThresholdPercentage()
            .stateIn(scope, SharingStarted.Eagerly, LMU_WINDOWS_TYRE_WEAR_THRESHOLD_PERCENTAGE_DEFAULT)

    private val brakeTemperatureHighThresholdCelsius =
        narratorFlow
            .brakeHighThreshold(
                vehicleClassFlow,
                brakeTemperatureUseCases.observeVehicleClassHighThreshold(),
            ).stateIn(
                scope,
                SharingStarted.Eagerly,
                Celsius(
                    lmuWindowsVehicleClassBrakeTemperatureHighThresholdCelsiusDefault(
                        LmuWindowsVehicleClassData.Unknown(LMU_WINDOWS_VEHICLE_CLASS_UNKNOWN_KEY),
                    ),
                ),
            )

    private val brakeWearLowThresholdPercent =
        narratorFlow
            .brakeLowThreshold(
                vehicleClassFlow,
                brakeWearUseCases.observeVehicleClassLowThreshold(),
            ).stateIn(
                scope,
                SharingStarted.Eagerly,
                lmuWindowsVehicleClassBrakeWearLowThresholdPercentDefault(
                    LmuWindowsVehicleClassData.Unknown(LMU_WINDOWS_VEHICLE_CLASS_UNKNOWN_KEY),
                ),
            )

    private val remainingVirtualEnergyThresholdPercentage =
        remainingVirtualEnergyUseCases
            .observeThresholdPercentage()
            .stateIn(
                scope,
                SharingStarted.Eagerly,
                LMU_WINDOWS_REMAINING_VIRTUAL_ENERGY_THRESHOLD_PERCENTAGE_DEFAULT,
            )

    private val remainingFuelThresholdPercentage =
        remainingFuelUseCases
            .observeThresholdPercentage()
            .stateIn(scope, SharingStarted.Eagerly, LMU_WINDOWS_REMAINING_FUEL_THRESHOLD_PERCENTAGE_DEFAULT)

    private val pitTimingVirtualEnergyLapsThreshold =
        pitTimingUseCases
            .observeVirtualEnergyLapsThreshold()
            .stateIn(scope, SharingStarted.Eagerly, LMU_WINDOWS_PIT_TIMING_VIRTUAL_ENERGY_LAPS_DEFAULT)

    private val pitTimingTyreWearLapsThreshold =
        pitTimingUseCases
            .observeTyreWearLapsThreshold()
            .stateIn(scope, SharingStarted.Eagerly, LMU_WINDOWS_PIT_TIMING_TYRE_WEAR_LAPS_DEFAULT)

    private val pitTimingFuelLapsThreshold =
        pitTimingUseCases
            .observeFuelLapsThreshold()
            .stateIn(scope, SharingStarted.Eagerly, LMU_WINDOWS_PIT_TIMING_FUEL_LAPS_DEFAULT)

    private val skipFirstLap =
        vehicleApproachUseCases
            .observeSkipFirstLap()
            .stateIn(scope, SharingStarted.Eagerly, LMU_WINDOWS_VEHICLE_APPROACH_SKIP_FIRST_LAP_DEFAULT)

    private val sustainedApproachDurationSeconds =
        vehicleApproachUseCases
            .observeSustainedApproachDuration()
            .stateIn(
                scope,
                SharingStarted.Eagerly,
                LMU_WINDOWS_VEHICLE_APPROACH_SUSTAINED_DURATION_SECONDS_DEFAULT,
            )

    /** 保持している最新の閾値に、呼び出し時点の有効状態と周回数を合わせて読み上げ判定用の設定を作る。 */
    fun toSettings(
        enabledStates: Map<ReadoutItemKey, Boolean>,
        currentLap: Int,
    ): LmuWindowsNarratorReadoutSettings =
        LmuWindowsNarratorReadoutSettings(
            enabledStates = enabledStates,
            currentLap = currentLap,
            skipFirstLap = skipFirstLap.value,
            vehicleApproachSustainedApproachDurationSeconds = sustainedApproachDurationSeconds.value,
            tyreTemperatureHighThresholdCelsius = tyreHighThreshold.value,
            tyreTemperatureLowWarningPhases = tyreLowWarningPhases.value,
            tyreWearThresholdPercentage = tyreWearThresholdPercentage.value,
            brakeTemperatureHighThresholdCelsius = brakeTemperatureHighThresholdCelsius.value,
            brakeWearLowThresholdPercent = brakeWearLowThresholdPercent.value,
            remainingVirtualEnergyThresholdPercentage = remainingVirtualEnergyThresholdPercentage.value,
            remainingFuelThresholdPercentage = remainingFuelThresholdPercentage.value,
            energySource = energySource.value,
            pitTimingVirtualEnergyLapsThreshold = pitTimingVirtualEnergyLapsThreshold.value,
            pitTimingTyreWearLapsThreshold = pitTimingTyreWearLapsThreshold.value,
            pitTimingFuelLapsThreshold = pitTimingFuelLapsThreshold.value,
        )
}
