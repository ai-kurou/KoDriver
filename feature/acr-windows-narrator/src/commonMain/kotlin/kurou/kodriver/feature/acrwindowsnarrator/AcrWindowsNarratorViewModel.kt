package kurou.kodriver.feature.acrwindowsnarrator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.stateIn
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_BRAKE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_DEFAULT
import kurou.kodriver.domain.acrwindows.usecase.AcrWindowsNarratorReadoutSettings
import kurou.kodriver.domain.acrwindows.usecase.AcrWindowsNarratorState
import kurou.kodriver.domain.acrwindows.usecase.DetermineAcrWindowsBrakeReadoutUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsBrakeTemperatureEnabledStatesUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsBrakeTemperatureHighThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsVehicleUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveResolvedAutoReadoutOrderUseCase
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.SELECTED_SIMULATOR_DEFAULT
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.onEachCapturingErrors
import kurou.kodriver.domain.usecase.ObserveQueueEnabledStatesUseCase
import kurou.kodriver.domain.usecase.ObserveSelectedSimulatorUseCase
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

internal data class BrakeTemperatureUseCases(
    val observeVehicle: ObserveAcrWindowsVehicleUseCase,
    val observeHighThreshold: ObserveAcrWindowsBrakeTemperatureHighThresholdUseCase,
    val observeEnabledStates: ObserveAcrWindowsBrakeTemperatureEnabledStatesUseCase,
    val determineReadout: DetermineAcrWindowsBrakeReadoutUseCase,
)

internal data class ReadoutListUseCases(
    val observeAutoReadoutEnabledStates: ObserveAutoReadoutEnabledStatesUseCase,
    val observeAutoReadoutOrder: ObserveResolvedAutoReadoutOrderUseCase,
    val observeQueueEnabledStates: ObserveQueueEnabledStatesUseCase,
)

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalTime::class)
internal class AcrWindowsNarratorViewModel(
    observeSelectedSimulator: ObserveSelectedSimulatorUseCase,
    readoutListUseCases: ReadoutListUseCases,
    brakeTemperatureUseCases: BrakeTemperatureUseCases,
    eventProcessor: AcrWindowsNarratorEventProcessor,
    currentTimeMs: () -> Long = { Clock.System.now().toEpochMilliseconds() },
) : ViewModel() {
    private val selectedSimulator =
        observeSelectedSimulator().stateIn(viewModelScope, SharingStarted.Eagerly, SELECTED_SIMULATOR_DEFAULT)

    // 一覧と詳細のスイッチを統合する。
    private val enabledStates =
        combine(
            selectedSimulator.flatMapLatest { readoutListUseCases.observeAutoReadoutEnabledStates(it.id) },
            brakeTemperatureUseCases.observeEnabledStates(),
        ) { listStates, brakeTemperatureStates -> listStates + brakeTemperatureStates }
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap<ReadoutItemKey, Boolean>())

    private val autoReadoutOrder =
        selectedSimulator
            .flatMapLatest { readoutListUseCases.observeAutoReadoutOrder(it) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val queueEnabledStates =
        readoutListUseCases
            .observeQueueEnabledStates()
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap<ReadoutItemKey, Boolean>())

    private val brakeTemperatureHighThreshold =
        brakeTemperatureUseCases
            .observeHighThreshold()
            .stateIn(
                viewModelScope,
                SharingStarted.Eagerly,
                ACR_WINDOWS_BRAKE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_DEFAULT,
            )

    private var narratorState = AcrWindowsNarratorState()

    // 参照しないが、初期化時に購読を開始するために保持している。ACR 非選択時はテレメトリを購読しない。
    @Suppress("UnusedPrivateProperty")
    private val vehicleJob =
        selectedSimulator
            .flatMapLatest { simulator ->
                if (simulator !is Simulator.AcrWindows) emptyFlow() else brakeTemperatureUseCases.observeVehicle()
            }.onEachCapturingErrors { vehicle ->
                val state = narratorState
                val settings =
                    AcrWindowsNarratorReadoutSettings(enabledStates.value, brakeTemperatureHighThreshold.value)
                val decision =
                    brakeTemperatureUseCases.determineReadout.determineBrakeTemperatureOverheat(
                        state,
                        vehicle,
                        settings,
                    )
                narratorState = decision.state
                eventProcessor.processVehicle(
                    vehicle = vehicle,
                    run = AcrWindowsReadoutRun(state, settings, decision, currentTimeMs()),
                    autoReadoutOrder = autoReadoutOrder.value,
                    queueEnabledStates = queueEnabledStates.value,
                )
            }.launchIn(viewModelScope)
}
