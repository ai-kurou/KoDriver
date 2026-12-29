package kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail

import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.SaveAutoReadoutEnabledStateUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsIncidentPointReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsIncidentPointTargetUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsIncidentPointReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsIncidentPointTargetUseCase
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

/**
 * iRacing インシデントポイントアナウンス詳細設定（iracing-windows-auto-readout-incident-point-detail feature）の Koin モジュール。
 *
 * 提供: IracingWindowsAutoReadoutIncidentPointDetailViewModel。インシデントポイント加算の有効/無効・読み上げる対象・文言の永続化用 UseCase を解決する。
 * 試聴は iracing-windows-narrator が提供する iRacing 修飾子付き PlayStartSoundForKeyUseCase・SpeakTextUseCase・
 * CheckTextToSpeechAvailableUseCase を利用する。
 */
public val iracingWindowsAutoReadoutIncidentPointDetailModule: Module =
    module {
        viewModel {
            IracingWindowsAutoReadoutIncidentPointDetailViewModel(get(), get())
        }

        factory {
            IncidentPointReadoutUseCases(
                get(),
                get(),
                get(named(Simulator.IracingWindows.id)),
                get(named(Simulator.IracingWindows.id)),
                get(named(Simulator.IracingWindows.id)),
                get(),
            )
        }
        factoryOf(::ObserveIracingWindowsIncidentPointReadoutTextUseCase)
        factoryOf(::SaveIracingWindowsIncidentPointReadoutTextUseCase)
        factoryOf(::ObserveSoundVolumeUseCase)
        factory { IncidentPointUseCases(get(), get(), get(), get()) }
        factoryOf(::ObserveIracingWindowsIncidentPointTargetUseCase)
        factoryOf(::SaveIracingWindowsIncidentPointTargetUseCase)
        factoryOf(::ObserveAutoReadoutEnabledStatesUseCase)
        factoryOf(::SaveAutoReadoutEnabledStateUseCase)
    }
