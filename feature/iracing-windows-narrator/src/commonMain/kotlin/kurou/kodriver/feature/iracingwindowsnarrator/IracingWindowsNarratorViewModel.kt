package kurou.kodriver.feature.iracingwindowsnarrator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveResolvedAutoReadoutOrderUseCase
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagData
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsFlagReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsFlagEnabledStatesUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsFlagUseCase
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.SELECTED_SIMULATOR_DEFAULT
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.onEachCapturingErrors
import kurou.kodriver.domain.usecase.ObserveQueueEnabledStatesUseCase
import kurou.kodriver.domain.usecase.ObserveSelectedSimulatorUseCase
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

internal data class IracingWindowsFlagUseCases(
    val observeFlag: ObserveIracingWindowsFlagUseCase,
    val observeFlagEnabledStates: ObserveIracingWindowsFlagEnabledStatesUseCase,
    val determineFlag: DetermineIracingWindowsFlagReadoutUseCase,
)

internal data class IracingWindowsReadoutListUseCases(
    val observeSelectedSimulator: ObserveSelectedSimulatorUseCase,
    val observeAutoReadoutEnabledStates: ObserveAutoReadoutEnabledStatesUseCase,
    val observeAutoReadoutOrder: ObserveResolvedAutoReadoutOrderUseCase,
    val observeQueueEnabledStates: ObserveQueueEnabledStatesUseCase,
)

/**
 * iRacing のフラッグ変化を購読し、新しく立ったフラッグを読み上げる。
 * iRacing が選択されている間だけ購読し、選択が外れたら前回のフラッグを破棄する（再選択直後の誤読を防ぐ）。
 */
@OptIn(ExperimentalTime::class)
internal class IracingWindowsNarratorViewModel(
    flagUseCases: IracingWindowsFlagUseCases,
    readoutListUseCases: IracingWindowsReadoutListUseCases,
    private val eventProcessor: IracingWindowsNarratorEventProcessor,
    private val currentTimeMs: () -> Long = { Clock.System.now().toEpochMilliseconds() },
) : ViewModel() {
    private val selectedSimulator =
        readoutListUseCases
            .observeSelectedSimulator()
            .stateIn(viewModelScope, SharingStarted.Eagerly, SELECTED_SIMULATOR_DEFAULT)

    private val narratorFlow = IracingWindowsNarratorFlow(selectedSimulator)

    private val listEnabledStates =
        narratorFlow
            .listEnabledStates { simulatorId -> readoutListUseCases.observeAutoReadoutEnabledStates(simulatorId) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    private val mergedEnabledStates =
        narratorFlow
            .mergedEnabledStates(listEnabledStates, flagUseCases.observeFlagEnabledStates())
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap<ReadoutItemKey, Boolean>())

    private val autoReadoutOrder =
        narratorFlow
            .autoReadoutOrder { simulator -> readoutListUseCases.observeAutoReadoutOrder(simulator) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // キューに追加して読み上げるかどうか（ReadoutItemKey.TopLevel 単位）。
    private val queueEnabledStates =
        readoutListUseCases
            .observeQueueEnabledStates()
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap<ReadoutItemKey, Boolean>())

    private var previousFlag: IracingWindowsFlagData? = null

    private val flagFlow =
        narratorFlow
            .telemetry { flagUseCases.observeFlag() }
            .shareIn(viewModelScope, SharingStarted.Eagerly)

    // 以下の `...Job` は参照しないが、初期化時に `launchIn(viewModelScope)` で購読を開始するために保持している（削除すると購読が始まらない）。
    @Suppress("UnusedPrivateProperty")
    private val resetPreviousFlagJob =
        selectedSimulator
            .onEachCapturingErrors { simulator ->
                if (simulator != Simulator.IracingWindows) previousFlag = null
            }.launchIn(viewModelScope)

    @Suppress("UnusedPrivateProperty")
    private val flagJob =
        flagFlow
            .onEachCapturingErrors { flag ->
                val previous = previousFlag
                previousFlag = flag
                val events = flagUseCases.determineFlag.determineFlag(previous, flag, mergedEnabledStates.value)
                eventProcessor.processFlag(
                    previous = previous,
                    current = flag,
                    events = events,
                    autoReadoutOrder = autoReadoutOrder.value,
                    queueEnabledStates = queueEnabledStates.value,
                    observedAtMs = currentTimeMs(),
                )
            }.launchIn(viewModelScope)
}
