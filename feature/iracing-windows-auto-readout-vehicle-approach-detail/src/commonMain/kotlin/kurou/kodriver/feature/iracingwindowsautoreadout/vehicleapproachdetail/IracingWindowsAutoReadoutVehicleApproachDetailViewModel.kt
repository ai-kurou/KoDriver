package kurou.kodriver.feature.iracingwindowsautoreadout.vehicleapproachdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_VEHICLE_APPROACH_SUSTAINED_DURATION_SECONDS_DEFAULT
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsVehicleApproachEnabledStatesUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsVehicleApproachReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsVehicleApproachSkipFirstLapUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsVehicleApproachSustainedDurationUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsVehicleApproachEnabledStateUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsVehicleApproachReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsVehicleApproachSkipFirstLapUseCase
import kurou.kodriver.domain.iracingwindows.usecase.SaveIracingWindowsVehicleApproachSustainedDurationUseCase
import kurou.kodriver.domain.launchCapturingErrors
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.preview.ReadoutTextPreviewHelper
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import kurou.kodriver.domain.usecase.PlayStartSoundForKeyUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase

/** 車両接近の有効状態・継続秒数・1周目スキップの Observe / Save UseCase をまとめたもの。 */
internal data class VehicleApproachSettingsUseCases(
    val observeEnabledStates: ObserveIracingWindowsVehicleApproachEnabledStatesUseCase,
    val saveEnabledState: SaveIracingWindowsVehicleApproachEnabledStateUseCase,
    val observeSustainedDuration: ObserveIracingWindowsVehicleApproachSustainedDurationUseCase,
    val saveSustainedDuration: SaveIracingWindowsVehicleApproachSustainedDurationUseCase,
    val observeSkipFirstLap: ObserveIracingWindowsVehicleApproachSkipFirstLapUseCase,
    val saveSkipFirstLap: SaveIracingWindowsVehicleApproachSkipFirstLapUseCase,
)

/** 車両接近の読み上げ文言の Observe / Save UseCase をまとめたもの。 */
internal data class VehicleApproachReadoutTextUseCases(
    val observeText: ObserveIracingWindowsVehicleApproachReadoutTextUseCase,
    val saveText: SaveIracingWindowsVehicleApproachReadoutTextUseCase,
)

internal class IracingWindowsAutoReadoutVehicleApproachDetailViewModel(
    private val settings: VehicleApproachSettingsUseCases,
    private val readoutTexts: VehicleApproachReadoutTextUseCases,
    speakText: SpeakTextUseCase,
    playStartSoundForKey: PlayStartSoundForKeyUseCase,
    checkTextToSpeechAvailable: CheckTextToSpeechAvailableUseCase,
    observeSoundVolume: ObserveSoundVolumeUseCase,
) : ViewModel() {
    private val preview =
        ReadoutTextPreviewHelper(
            viewModelScope,
            checkTextToSpeechAvailable,
            observeSoundVolume,
            playStartSoundForKey,
            speakText,
        )

    val uiState: StateFlow<IracingWindowsAutoReadoutVehicleApproachDetailUiState> =
        IracingWindowsAutoReadoutVehicleApproachDetailFlow(
            enabledStates = settings.observeEnabledStates(),
            sustainedDurationSeconds = settings.observeSustainedDuration(),
            textFlows = VehicleApproachReadoutItem.entries.associateWith { readoutTexts.observeText(it.textKey) },
            isTextToSpeechAvailable = preview.textToSpeechAvailable,
            skipFirstLap = settings.observeSkipFirstLap(),
        ).uiState.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            IracingWindowsAutoReadoutVehicleApproachDetailUiState(),
        )

    fun onSkipFirstLapChanged(skip: Boolean) {
        viewModelScope.launchCapturingErrors { settings.saveSkipFirstLap(skip) }
    }

    fun onStartReadoutEnabledChanged(enabled: Boolean) {
        viewModelScope.launchCapturingErrors {
            settings.saveEnabledState(IracingWindowsReadoutItemKey.VehicleApproach.StartReadout, enabled)
        }
    }

    fun onSustainedReadoutEnabledChanged(enabled: Boolean) {
        viewModelScope.launchCapturingErrors {
            settings.saveEnabledState(IracingWindowsReadoutItemKey.VehicleApproach.Sustained, enabled)
        }
    }

    fun onSustainedDurationSecondsChanged(seconds: Int) {
        viewModelScope.launchCapturingErrors { settings.saveSustainedDuration(seconds) }
    }

    fun onSustainedDurationSecondsReset() {
        onSustainedDurationSecondsChanged(IRACING_WINDOWS_VEHICLE_APPROACH_SUSTAINED_DURATION_SECONDS_DEFAULT)
    }

    fun onTextChanged(
        item: VehicleApproachReadoutItem,
        text: String,
    ) {
        viewModelScope.launchCapturingErrors { readoutTexts.saveText(item.textKey, text) }
    }

    fun onTextReset(item: VehicleApproachReadoutItem) {
        onTextChanged(item, item.defaultText)
    }

    /**
     * 空白文言・TTS利用不可時は試聴しない。開始音の有効設定は読み上げ一覧のトップレベル項目
     * [IracingWindowsReadoutItemKey.VehicleApproach.Root] に保存されるため、試聴でもそのキーを渡す。
     */
    fun onPreviewClicked(text: String) {
        preview.onPreviewClicked(text, IracingWindowsReadoutItemKey.VehicleApproach.Root)
    }

    /** ペインを離れるときに試聴を止める。 */
    fun onPreviewStopped() = preview.stop()
}
