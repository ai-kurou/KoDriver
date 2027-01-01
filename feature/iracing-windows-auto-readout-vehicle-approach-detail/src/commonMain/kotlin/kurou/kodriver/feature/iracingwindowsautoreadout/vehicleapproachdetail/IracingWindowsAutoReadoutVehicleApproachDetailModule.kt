package kurou.kodriver.feature.iracingwindowsautoreadout.vehicleapproachdetail

import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsVehicleApproachEnabledStatesUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsVehicleApproachReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsVehicleApproachSkipFirstLapUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsVehicleApproachSustainedDurationUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsVehicleApproachEnabledStateUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsVehicleApproachReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsVehicleApproachSkipFirstLapUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsVehicleApproachSustainedDurationUseCase
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

/**
 * iRacing車両接近詳細設定の Koin モジュール。
 * 提供: ViewModel・有効状態と継続秒数・1周目スキップ・文言のObserve/Save UseCase・設定UseCase集約・ObserveSoundVolumeUseCase。
 * 消費: IracingWindowsVehicleApproachPreferencesRepository・
 *   IracingWindowsVehicleApproachReadoutTextPreferencesRepository・SoundVolumePreferencesRepository（:core:data）、
 *   named(Simulator.IracingWindows.id) の PlayStartSoundForKeyUseCase・SpeakTextUseCase・
 *   CheckTextToSpeechAvailableUseCase（:feature:iracing-windows-narrator）。
 */
public val iracingWindowsAutoReadoutVehicleApproachDetailModule: Module =
    module {
        viewModel {
            IracingWindowsAutoReadoutVehicleApproachDetailViewModel(
                get(),
                get(),
                get(named(Simulator.IracingWindows.id)),
                get(named(Simulator.IracingWindows.id)),
                get(named(Simulator.IracingWindows.id)),
                get(),
            )
        }
        factory { VehicleApproachSettingsUseCases(get(), get(), get(), get(), get(), get()) }
        factory { VehicleApproachReadoutTextUseCases(get(), get()) }
        factory { ObserveIracingWindowsVehicleApproachEnabledStatesUseCase(get()) }
        factory { SaveIracingWindowsVehicleApproachEnabledStateUseCase(get()) }
        factory { ObserveIracingWindowsVehicleApproachSustainedDurationUseCase(get()) }
        factory { SaveIracingWindowsVehicleApproachSustainedDurationUseCase(get()) }
        factory { ObserveIracingWindowsVehicleApproachSkipFirstLapUseCase(get()) }
        factory { SaveIracingWindowsVehicleApproachSkipFirstLapUseCase(get()) }
        factory { ObserveIracingWindowsVehicleApproachReadoutTextUseCase(get()) }
        factory { SaveIracingWindowsVehicleApproachReadoutTextUseCase(get()) }
        factory { ObserveSoundVolumeUseCase(get()) }
    }
