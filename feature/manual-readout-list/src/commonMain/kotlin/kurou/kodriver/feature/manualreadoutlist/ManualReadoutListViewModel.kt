package kurou.kodriver.feature.manualreadoutlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kurou.kodriver.domain.launchCapturingErrors
import kurou.kodriver.domain.manualreadout.model.ManualReadoutRequest
import kurou.kodriver.domain.manualreadout.usecase.AddManualReadoutSetUseCase
import kurou.kodriver.domain.manualreadout.usecase.DeleteManualReadoutSetUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutHotkeyRegistrationStateUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutPlayButtonLayoutEnabledUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutSetsUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutStartSoundEnabledUseCase
import kurou.kodriver.domain.manualreadout.usecase.RequestManualReadoutUseCase
import kurou.kodriver.domain.manualreadout.usecase.SaveManualReadoutPlayButtonLayoutEnabledUseCase
import kurou.kodriver.domain.manualreadout.usecase.SaveManualReadoutStartSoundEnabledUseCase
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.Simulator
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

internal data class PlayButtonLayoutUseCases(
    val observe: ObserveManualReadoutPlayButtonLayoutEnabledUseCase,
    val save: SaveManualReadoutPlayButtonLayoutEnabledUseCase,
)

internal data class StartSoundUseCases(
    val observe: ObserveManualReadoutStartSoundEnabledUseCase,
    val save: SaveManualReadoutStartSoundEnabledUseCase,
)

/** 選択中シミュレーターの保存済みセット一覧を観測し、セットの追加と読み上げ依頼を行う。 */
@Suppress("LongParameterList")
@OptIn(ExperimentalUuidApi::class)
internal class ManualReadoutListViewModel(
    private val simulatorId: String,
    private val requestManualReadout: RequestManualReadoutUseCase,
    observeManualReadoutSets: ObserveManualReadoutSetsUseCase,
    private val addManualReadoutSet: AddManualReadoutSetUseCase,
    private val deleteManualReadoutSet: DeleteManualReadoutSetUseCase,
    private val playButtonLayoutUseCases: PlayButtonLayoutUseCases,
    private val startSoundUseCases: StartSoundUseCases,
    observeHotkeyRegistrationState: ObserveManualReadoutHotkeyRegistrationStateUseCase,
    private val generateSetId: () -> String = { Uuid.random().toString() },
) : ViewModel() {
    private val selectedSetId = MutableStateFlow<String?>(null)

    private val listFlow =
        ManualReadoutListFlow(
            sets = observeManualReadoutSets(),
            selectedSetId = selectedSetId,
            playButtonLayoutEnabled = playButtonLayoutUseCases.observe(),
            startSoundEnabled = startSoundUseCases.observe(),
            simulatorId = simulatorId,
            hotkeyRegistrationState = { setId -> observeHotkeyRegistrationState(simulatorId, setId) },
        )

    val uiState =
        listFlow.uiState.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            listFlow.initialUiState,
        )

    fun selectSet(setId: String) {
        selectedSetId.value = setId
    }

    fun onPlayButtonLayoutToggle() {
        viewModelScope.launchCapturingErrors { playButtonLayoutUseCases.save(!uiState.value.playButtonLayoutEnabled) }
    }

    fun onStartSoundToggle() {
        viewModelScope.launchCapturingErrors { startSoundUseCases.save(!uiState.value.startSoundEnabled) }
    }

    fun clearSelectedSet() {
        selectedSetId.value = null
    }

    fun readSet(setId: String) {
        val simulator = Simulator.fromId(simulatorId) ?: return
        viewModelScope.launchCapturingErrors { requestManualReadout(ManualReadoutRequest(simulator, setId)) }
    }

    fun deleteSet(setId: String) {
        viewModelScope.launchCapturingErrors { deleteManualReadoutSet(setId) }
    }

    fun addSet() {
        viewModelScope.launchCapturingErrors { addManualReadoutSet(ManualReadoutSet(id = generateSetId())) }
    }
}
