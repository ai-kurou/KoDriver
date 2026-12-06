package kurou.kodriver.feature.acewindowsnarrator

import kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsBrakeReadoutUseCase
import kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsFfbClippingReadoutUseCase
import kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsFuelReadoutUseCase
import kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsManualReadoutUseCase
import kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsMyBestLapReadoutUseCase
import kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsRaceFlagReadoutUseCase
import kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsTyreReadoutUseCase
import kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsVehicleReadoutUseCase

internal data class NarratorUseCases(
    val myBestLapReadout: DetermineAceWindowsMyBestLapReadoutUseCase,
    val fuelReadout: DetermineAceWindowsFuelReadoutUseCase,
    val raceFlagReadout: DetermineAceWindowsRaceFlagReadoutUseCase,
    val tyreReadout: DetermineAceWindowsTyreReadoutUseCase,
    val brakeReadout: DetermineAceWindowsBrakeReadoutUseCase,
    val vehicleReadout: DetermineAceWindowsVehicleReadoutUseCase,
    val ffbClippingReadout: DetermineAceWindowsFfbClippingReadoutUseCase,
    val manualReadout: DetermineAceWindowsManualReadoutUseCase,
)
