package kurou.kodriver.feature.iracingwindowsautoreadout.mybestlapdetail

import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.SaveAutoReadoutEnabledStateUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsMyBestLapReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsMyBestLapReadoutTextUseCase
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

/**
 * iRacing 自己ベストラップアナウンス詳細設定（iracing-windows-auto-readout-my-best-lap-detail feature）の Koin モジュール。
 *
 * 提供: IracingWindowsAutoReadoutMyBestLapDetailViewModel。自己ベストラップ更新の有効/無効・文言の永続化用 UseCase を解決する。
 * 試聴は iracing-windows-narrator が提供する iRacing 修飾子付き PlayStartSoundForKeyUseCase・SpeakTextUseCase・
 * CheckTextToSpeechAvailableUseCase を利用する。
 */
public val iracingWindowsAutoReadoutMyBestLapDetailModule: Module =
    module {
        viewModel {
            IracingWindowsAutoReadoutMyBestLapDetailViewModel(get(), get())
        }

        factory {
            MyBestLapReadoutUseCases(
                get(),
                get(),
                get(named(Simulator.IracingWindows.id)),
                get(named(Simulator.IracingWindows.id)),
                get(named(Simulator.IracingWindows.id)),
                get(),
            )
        }
        factoryOf(::ObserveIracingWindowsMyBestLapReadoutTextUseCase)
        factoryOf(::SaveIracingWindowsMyBestLapReadoutTextUseCase)
        factoryOf(::ObserveSoundVolumeUseCase)
        factory { MyBestLapUseCases(get(), get()) }
        factoryOf(::ObserveAutoReadoutEnabledStatesUseCase)
        factoryOf(::SaveAutoReadoutEnabledStateUseCase)
    }
