package kurou.kodriver.feature.acewindowsnarrator

import kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsBrakeTemperatureReadoutUseCase
import kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsFfbClippingReadoutUseCase
import kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsFlagReadoutUseCase
import kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsFuelReadoutUseCase
import kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsManualReadoutUseCase
import kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsMyBestLapReadoutUseCase
import kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsTyreTemperatureReadoutUseCase
import kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsVehicleApproachReadoutUseCase

internal data class NarratorUseCases(
    val myBestLapReadout: DetermineAceWindowsMyBestLapReadoutUseCase,
    val fuelReadout: DetermineAceWindowsFuelReadoutUseCase,
    val raceFlagReadout: DetermineAceWindowsFlagReadoutUseCase,
    val tyreReadout: DetermineAceWindowsTyreTemperatureReadoutUseCase,
    val brakeReadout: DetermineAceWindowsBrakeTemperatureReadoutUseCase,
    val vehicleReadout: DetermineAceWindowsVehicleApproachReadoutUseCase,
    val ffbClippingReadout: DetermineAceWindowsFfbClippingReadoutUseCase,
    val manualReadout: DetermineAceWindowsManualReadoutUseCase,
)
