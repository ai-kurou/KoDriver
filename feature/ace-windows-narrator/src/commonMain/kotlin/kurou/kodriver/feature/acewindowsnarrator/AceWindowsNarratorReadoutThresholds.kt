package kurou.kodriver.feature.acewindowsnarrator

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_BRAKE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_DEFAULT
import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_REMAINING_FUEL_LAPS_THRESHOLD_DEFAULT
import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_REMAINING_FUEL_THRESHOLD_PERCENTAGE_DEFAULT
import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_TYRE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_DEFAULT
import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_VEHICLE_APPROACH_THRESHOLD_METERS_DEFAULT
import kurou.kodriver.domain.acewindows.usecase.AceWindowsNarratorReadoutSettings
import kurou.kodriver.domain.model.ReadoutItemKey

/**
 * ACE Narrator の読み上げ判定に使う閾値を購読し、最新値を保持する。
 * 生成した時点で [scope] 上で購読を始める。
 */
@Suppress("LongParameterList")
internal class AceWindowsNarratorReadoutThresholds(
    scope: CoroutineScope,
    remainingFuelUseCases: RemainingFuelUseCases,
    remainingFuelLapsUseCases: RemainingFuelLapsUseCases,
    tyreTemperatureUseCases: TyreTemperatureUseCases,
    brakeTemperatureUseCases: BrakeTemperatureUseCases,
    vehicleApproachUseCases: VehicleApproachUseCases,
) {
    private val remainingFuelThreshold =
        remainingFuelUseCases
            .observeThresholdPercentage()
            .stateIn(scope, SharingStarted.Eagerly, ACE_WINDOWS_REMAINING_FUEL_THRESHOLD_PERCENTAGE_DEFAULT)

    private val remainingFuelLapsThreshold =
        remainingFuelLapsUseCases
            .observeThreshold()
            .stateIn(scope, SharingStarted.Eagerly, ACE_WINDOWS_REMAINING_FUEL_LAPS_THRESHOLD_DEFAULT)

    private val tyreTemperatureHighThreshold =
        tyreTemperatureUseCases
            .observeHighThreshold()
            .stateIn(
                scope,
                SharingStarted.Eagerly,
                ACE_WINDOWS_TYRE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_DEFAULT,
            )

    private val brakeTemperatureHighThreshold =
        brakeTemperatureUseCases
            .observeHighThreshold()
            .stateIn(
                scope,
                SharingStarted.Eagerly,
                ACE_WINDOWS_BRAKE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_DEFAULT,
            )

    private val vehicleApproachThreshold =
        vehicleApproachUseCases.thresholds
            .observeThresholdMeters()
            .stateIn(
                scope,
                SharingStarted.Eagerly,
                ACE_WINDOWS_VEHICLE_APPROACH_THRESHOLD_METERS_DEFAULT,
            )

    /** 保持している最新の閾値に、呼び出し時点の有効状態を合わせて読み上げ判定用の設定を作る。 */
    fun toSettings(enabledStates: Map<ReadoutItemKey, Boolean>): AceWindowsNarratorReadoutSettings =
        AceWindowsNarratorReadoutSettings(
            enabledStates = enabledStates,
            remainingFuelThresholdPercentage = remainingFuelThreshold.value,
            tyreTemperatureHighThresholdCelsius = tyreTemperatureHighThreshold.value,
            vehicleApproachThresholdMeters = vehicleApproachThreshold.value,
            remainingFuelLapsThreshold = remainingFuelLapsThreshold.value,
            brakeTemperatureHighThresholdCelsius = brakeTemperatureHighThreshold.value,
        )
}
