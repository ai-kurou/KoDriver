package kurou.kodriver.feature.manualreadoutdetail

import kurou.kodriver.domain.manualreadout.usecase.DeleteManualReadoutSetUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutHotkeyRegistrationStateUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutSetsUseCase
import kurou.kodriver.domain.manualreadout.usecase.RetryManualReadoutHotkeyRegistrationUseCase
import kurou.kodriver.domain.manualreadout.usecase.UpdateManualReadoutSetUseCase
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.speechrecognition.usecase.ObserveWakeWordHotkeyUseCase
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

/**
 * 手動読み上げセット詳細の ViewModel を提供する。
 * 消費: 各シミュレーターの ManualReadoutSetPreferencesRepository、ホットキー関連 Repository、
 * WakeWordHotkeyPreferencesRepository、TextToSpeechRepository、SoundVolumePreferencesRepository、および Narrator が登録する
 * named(simulatorId) の PlayStartSoundForKeyUseCase・SpeakTextUseCase。
 */
public val manualReadoutSetDetailModule: Module =
    module {
        viewModel { (simulatorId: String, setId: String) ->
            val simulator = requireNotNull(Simulator.fromId(simulatorId)) { "未対応のsimulatorId: $simulatorId" }
            ManualReadoutSetDetailViewModel(
                simulator = simulator,
                setId = setId,
                checkTextToSpeechAvailable = CheckTextToSpeechAvailableUseCase(get()),
                observeSoundVolume = ObserveSoundVolumeUseCase(get()),
                playStartSoundForKey = get(named(simulator.id)),
                speakText = get(named(simulator.id)),
                observeSets = ObserveManualReadoutSetsUseCase(get(named(simulator.id))),
                updateSet = UpdateManualReadoutSetUseCase(get(named(simulator.id))),
                observeHotkeyRegistrationState = ObserveManualReadoutHotkeyRegistrationStateUseCase(get()),
                retryHotkeyRegistration = RetryManualReadoutHotkeyRegistrationUseCase(get()),
                observeWakeWordHotkey = ObserveWakeWordHotkeyUseCase(get()),
                deleteSet = DeleteManualReadoutSetUseCase(get(named(simulator.id))),
                observeOtherSimulatorSets =
                    Simulator.entries
                        .filter { it.id != simulator.id }
                        .associateWith { ObserveManualReadoutSetsUseCase(get(named(it.id))) },
            )
        }
    }
