package kurou.kodriver.feature.acewindowsdebugstatedetail

import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsBrakeTemperatureUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsCarGapUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsFfbClippingUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsFlagUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsFuelUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsMyBestLapUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsOverallPositionUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsRemainingFuelLapsUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsStatusUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsTyreCarcassTemperatureUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsVehicleApproachUseCase
import org.koin.core.module.Module

/**
 * ACE Windows のデバッグ状態用 UseCase 集約と、個別の Observe UseCase を登録する。
 * 各 UseCase が必要とする Repository は composition root で束ねたモジュールから解決する。
 */
internal fun Module.aceWindowsDebugStateDefinitions() {
    factory {
        AceWindowsDebugStateUseCases(
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
        )
    }
    factory { ObserveAceWindowsFuelUseCase(get()) }
    factory { ObserveAceWindowsFlagUseCase(get()) }
    factory { ObserveAceWindowsStatusUseCase(get()) }
    factory { ObserveAceWindowsTyreCarcassTemperatureUseCase(get()) }
    factory { ObserveAceWindowsVehicleApproachUseCase(get()) }
    factory { ObserveAceWindowsMyBestLapUseCase(get()) }
    factory { ObserveAceWindowsRemainingFuelLapsUseCase(get()) }
    factory { ObserveAceWindowsCarGapUseCase(get()) }
    factory { ObserveAceWindowsOverallPositionUseCase(get()) }
    factory { ObserveAceWindowsBrakeTemperatureUseCase(get()) }
    factory { ObserveAceWindowsFfbClippingUseCase(get()) }
}
