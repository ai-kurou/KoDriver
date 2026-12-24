package kurou.kodriver.feature.iracingwindowsnarrator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveResolvedAutoReadoutOrderUseCase
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_VEHICLE_APPROACH_SUSTAINED_DURATION_SECONDS_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsMyBestLapState
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsVehicleApproachState
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsFlagReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsMyBestLapReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsVehicleApproachReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsFlagEnabledStatesUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsFlagUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsTelemetryUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsVehicleApproachEnabledStatesUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsVehicleApproachSustainedDurationUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsVehicleApproachUseCase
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

internal data class IracingWindowsVehicleApproachUseCases(
    val observeVehicleApproach: ObserveIracingWindowsVehicleApproachUseCase,
    val observeEnabledStates: ObserveIracingWindowsVehicleApproachEnabledStatesUseCase,
    val observeSustainedDuration: ObserveIracingWindowsVehicleApproachSustainedDurationUseCase,
    val determineVehicleApproach: DetermineIracingWindowsVehicleApproachReadoutUseCase,
)

internal data class IracingWindowsMyBestLapUseCases(
    val observeTelemetry: ObserveIracingWindowsTelemetryUseCase,
    val determineMyBestLap: DetermineIracingWindowsMyBestLapReadoutUseCase,
)

internal data class IracingWindowsReadoutListUseCases(
    val observeSelectedSimulator: ObserveSelectedSimulatorUseCase,
    val observeAutoReadoutEnabledStates: ObserveAutoReadoutEnabledStatesUseCase,
    val observeAutoReadoutOrder: ObserveResolvedAutoReadoutOrderUseCase,
    val observeQueueEnabledStates: ObserveQueueEnabledStatesUseCase,
)

/**
 * iRacing のフラッグ・並走車・自己ベストラップの変化を購読して読み上げる。
 * iRacing が選択されている間だけ購読し、選択が外れたら前回のフラッグ・車両接近・自己ベストラップの状態を破棄する（再選択直後の誤読を防ぐ）。
 */
@OptIn(ExperimentalTime::class)
internal class IracingWindowsNarratorViewModel(
    flagUseCases: IracingWindowsFlagUseCases,
    vehicleApproachUseCases: IracingWindowsVehicleApproachUseCases,
    myBestLapUseCases: IracingWindowsMyBestLapUseCases,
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
            .mergedEnabledStates(
                listEnabledStates,
                flagUseCases.observeFlagEnabledStates(),
                vehicleApproachUseCases.observeEnabledStates(),
            ).stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap<ReadoutItemKey, Boolean>())

    private val autoReadoutOrder =
        narratorFlow
            .autoReadoutOrder { simulator -> readoutListUseCases.observeAutoReadoutOrder(simulator) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // キューに追加して読み上げるかどうか（ReadoutItemKey.TopLevel 単位）。
    private val queueEnabledStates =
        readoutListUseCases
            .observeQueueEnabledStates()
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap<ReadoutItemKey, Boolean>())

    private val sustainedDurationSeconds =
        vehicleApproachUseCases
            .observeSustainedDuration()
            .stateIn(
                viewModelScope,
                SharingStarted.Eagerly,
                IRACING_WINDOWS_VEHICLE_APPROACH_SUSTAINED_DURATION_SECONDS_DEFAULT,
            )

    private var previousFlag: IracingWindowsFlagData? = null
    private var vehicleApproachState = IracingWindowsVehicleApproachState()
    private var myBestLapState = IracingWindowsMyBestLapState()

    private val flagFlow =
        narratorFlow
            .telemetry { flagUseCases.observeFlag() }
            .shareIn(viewModelScope, SharingStarted.Eagerly)

    private val vehicleApproachFlow =
        narratorFlow
            .telemetry { vehicleApproachUseCases.observeVehicleApproach() }
            .shareIn(viewModelScope, SharingStarted.Eagerly)

    private val telemetryFlow =
        narratorFlow
            .telemetry { myBestLapUseCases.observeTelemetry() }
            .shareIn(viewModelScope, SharingStarted.Eagerly)

    // 以下の `...Job` は参照しないが、初期化時に `launchIn(viewModelScope)` で購読を開始するために保持している（削除すると購読が始まらない）。
    @Suppress("UnusedPrivateProperty")
    private val resetStateJob =
        selectedSimulator
            .onEachCapturingErrors { simulator ->
                if (simulator != Simulator.IracingWindows) {
                    previousFlag = null
                    vehicleApproachState = IracingWindowsVehicleApproachState()
                    myBestLapState = IracingWindowsMyBestLapState()
                }
            }.launchIn(viewModelScope)

    @Suppress("UnusedPrivateProperty")
    private val vehicleApproachJob =
        vehicleApproachFlow
            .onEachCapturingErrors { vehicleApproach ->
                val observedAtMs = currentTimeMs()
                val decision =
                    vehicleApproachUseCases.determineVehicleApproach.determineVehicleApproach(
                        state = vehicleApproachState,
                        vehicleApproach = vehicleApproach,
                        enabledStates = mergedEnabledStates.value,
                        sustainedDurationSeconds = sustainedDurationSeconds.value,
                        observedAtMs = observedAtMs,
                    )
                vehicleApproachState = decision.state
                eventProcessor.processVehicleApproach(
                    current = vehicleApproach,
                    events = decision.events,
                    autoReadoutOrder = autoReadoutOrder.value,
                    queueEnabledStates = queueEnabledStates.value,
                    observedAtMs = observedAtMs,
                )
            }.launchIn(viewModelScope)

    @Suppress("UnusedPrivateProperty")
    private val myBestLapJob =
        telemetryFlow
            .onEachCapturingErrors { telemetry ->
                val decision =
                    myBestLapUseCases.determineMyBestLap.determineMyBestLap(
                        state = myBestLapState,
                        telemetry = telemetry,
                        enabledStates = mergedEnabledStates.value,
                    )
                myBestLapState = decision.state
                eventProcessor.processMyBestLap(
                    current = telemetry,
                    events = decision.events,
                    autoReadoutOrder = autoReadoutOrder.value,
                    queueEnabledStates = queueEnabledStates.value,
                    observedAtMs = currentTimeMs(),
                )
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
