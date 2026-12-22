package kurou.kodriver.feature.manualreadoutlist

import kurou.kodriver.domain.manualreadout.usecase.AddManualReadoutSetUseCase
import kurou.kodriver.domain.manualreadout.usecase.DeleteManualReadoutSetUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutHotkeyRegistrationStateUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutPlayButtonLayoutEnabledUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutSetsUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutStartSoundEnabledUseCase
import kurou.kodriver.domain.manualreadout.usecase.RequestManualReadoutUseCase
import kurou.kodriver.domain.manualreadout.usecase.SaveManualReadoutPlayButtonLayoutEnabledUseCase
import kurou.kodriver.domain.manualreadout.usecase.SaveManualReadoutStartSoundEnabledUseCase
import kurou.kodriver.domain.model.Simulator
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

/** シミュレーター ID に対応する保存済みセットの Repository を使う Koin モジュール。 */
public val manualReadoutListModule: Module =
    module {
        viewModel { (simulatorId: String) ->
            val simulator = requireNotNull(Simulator.fromId(simulatorId)) { "未対応のsimulatorId: $simulatorId" }
            ManualReadoutListViewModel(
                simulator = simulator,
                requestManualReadout = RequestManualReadoutUseCase(get()),
                observeManualReadoutSets = ObserveManualReadoutSetsUseCase(get(named(simulator.id))),
                addManualReadoutSet = AddManualReadoutSetUseCase(get(named(simulator.id))),
                deleteManualReadoutSet = DeleteManualReadoutSetUseCase(get(named(simulator.id))),
                playButtonLayoutUseCases =
                    PlayButtonLayoutUseCases(
                        observe = ObserveManualReadoutPlayButtonLayoutEnabledUseCase(get()),
                        save = SaveManualReadoutPlayButtonLayoutEnabledUseCase(get()),
                    ),
                startSoundUseCases =
                    StartSoundUseCases(
                        observe = ObserveManualReadoutStartSoundEnabledUseCase(get()),
                        save = SaveManualReadoutStartSoundEnabledUseCase(get()),
                    ),
                observeHotkeyRegistrationState = ObserveManualReadoutHotkeyRegistrationStateUseCase(get()),
            )
        }
    }
