package kurou.kodriver.feature.acewindowsnarrator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kurou.kodriver.domain.acewindows.model.AceWindowsBrakeTemperatureData
import kurou.kodriver.domain.acewindows.model.AceWindowsCarGapData
import kurou.kodriver.domain.acewindows.model.AceWindowsFuelData
import kurou.kodriver.domain.acewindows.model.AceWindowsMyBestLapData
import kurou.kodriver.domain.acewindows.model.AceWindowsRemainingFuelLapsData
import kurou.kodriver.domain.acewindows.model.AceWindowsTyreCarcassTemperatureData
import kurou.kodriver.domain.acewindows.usecase.AceWindowsNarratorReadoutDecision
import kurou.kodriver.domain.acewindows.usecase.AceWindowsNarratorReadoutSettings
import kurou.kodriver.domain.acewindows.usecase.AceWindowsNarratorState
import kurou.kodriver.domain.acewindows.usecase.AceWindowsVehicleApproachThresholdsUseCases
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsBrakeTemperatureEnabledStatesUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsBrakeTemperatureHighThresholdUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsBrakeTemperatureUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsCarGapUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsFfbClippingUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsFlagEnabledStatesUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsFlagUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsFuelUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsMyBestLapUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsRemainingFuelLapsThresholdUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsRemainingFuelLapsUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsRemainingFuelThresholdPercentUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsTyreCarcassTemperatureUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsTyreTemperatureEnabledStatesUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsTyreTemperatureHighThresholdUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsVehicleApproachEnabledStatesUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsVehicleApproachUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveResolvedAutoReadoutOrderUseCase
import kurou.kodriver.domain.debug.usecase.ObserveDebugReadoutRequestUseCase
import kurou.kodriver.domain.engine.ReadoutTextEvent
import kurou.kodriver.domain.manualreadout.usecase.NotifyManualReadoutItemSpokenUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutHotkeyPressesUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutItemRequestsUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutRequestsUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutSetsUseCase
import kurou.kodriver.domain.manualreadout.usecase.mergeManualReadoutRequests
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.SELECTED_SIMULATOR_DEFAULT
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.onEachCapturingErrors
import kurou.kodriver.domain.telemetrylog.model.NarrationSource
import kurou.kodriver.domain.usecase.ObserveQueueEnabledStatesUseCase
import kurou.kodriver.domain.usecase.ObserveSelectedSimulatorUseCase
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

internal data class ManualReadoutUseCases(
    val observeRequests: ObserveManualReadoutRequestsUseCase,
    val observeHotkeyPresses: ObserveManualReadoutHotkeyPressesUseCase,
    val observeItemRequests: ObserveManualReadoutItemRequestsUseCase,
    val notifyItemSpoken: NotifyManualReadoutItemSpokenUseCase,
    val observeSets: ObserveManualReadoutSetsUseCase,
)

internal data class MyBestLapUseCases(
    val observeBestLapTime: ObserveAceWindowsMyBestLapUseCase,
)

internal data class RemainingFuelUseCases(
    val observeAceWindowsFuel: ObserveAceWindowsFuelUseCase,
    val observeThresholdPercent: ObserveAceWindowsRemainingFuelThresholdPercentUseCase,
)

internal data class RemainingFuelLapsUseCases(
    val observeAceWindowsRemainingFuelLaps: ObserveAceWindowsRemainingFuelLapsUseCase,
    val observeThreshold: ObserveAceWindowsRemainingFuelLapsThresholdUseCase,
)

internal data class FlagUseCases(
    val observeAceWindowsFlag: ObserveAceWindowsFlagUseCase,
    val observeFlagEnabledStates: ObserveAceWindowsFlagEnabledStatesUseCase,
)

internal data class TyreTemperatureUseCases(
    val observeAceWindowsTyreCarcassTemperature: ObserveAceWindowsTyreCarcassTemperatureUseCase,
    val observeHighThreshold: ObserveAceWindowsTyreTemperatureHighThresholdUseCase,
    val observeTyreTemperatureEnabledStates: ObserveAceWindowsTyreTemperatureEnabledStatesUseCase,
)

internal data class BrakeTemperatureUseCases(
    val observeAceWindowsBrakeTemperature: ObserveAceWindowsBrakeTemperatureUseCase,
    val observeHighThreshold: ObserveAceWindowsBrakeTemperatureHighThresholdUseCase,
    val observeBrakeTemperatureEnabledStates: ObserveAceWindowsBrakeTemperatureEnabledStatesUseCase,
)

internal data class VehicleApproachUseCases(
    val observeVehicleApproach: ObserveAceWindowsVehicleApproachUseCase,
    val observeEnabledStates: ObserveAceWindowsVehicleApproachEnabledStatesUseCase,
    val thresholds: AceWindowsVehicleApproachThresholdsUseCases,
)

internal data class FfbClippingUseCases(
    val observeAceWindowsFfbClipping: ObserveAceWindowsFfbClippingUseCase,
)

internal data class CarGapUseCases(
    val observeGap: ObserveAceWindowsCarGapUseCase,
)

internal data class SimulatorUseCases(
    val observeSelectedSimulator: ObserveSelectedSimulatorUseCase,
)

internal data class ReadoutListUseCases(
    val observeAutoReadoutEnabledStates: ObserveAutoReadoutEnabledStatesUseCase,
    val observeAutoReadoutOrder: ObserveResolvedAutoReadoutOrderUseCase,
    val observeQueueEnabledStates: ObserveQueueEnabledStatesUseCase,
)

@Suppress("LongParameterList")
@OptIn(ExperimentalTime::class)
internal class AceWindowsNarratorViewModel(
    myBestLapUseCases: MyBestLapUseCases,
    remainingFuelUseCases: RemainingFuelUseCases,
    remainingFuelLapsUseCases: RemainingFuelLapsUseCases,
    simulatorUseCases: SimulatorUseCases,
    readoutListUseCases: ReadoutListUseCases,
    flagUseCases: FlagUseCases,
    tyreTemperatureUseCases: TyreTemperatureUseCases,
    vehicleApproachUseCases: VehicleApproachUseCases,
    carGapUseCases: CarGapUseCases,
    brakeTemperatureUseCases: BrakeTemperatureUseCases,
    ffbClippingUseCases: FfbClippingUseCases,
    private val eventProcessor: AceWindowsNarratorEventProcessor,
    private val narratorUseCases: NarratorUseCases,
    manualReadoutUseCases: ManualReadoutUseCases,
    observeDebugReadoutRequest: ObserveDebugReadoutRequestUseCase,
    private val currentTimeMs: () -> Long = { Clock.System.now().toEpochMilliseconds() },
) : ViewModel() {
    private val manualReadoutComposer =
        AceWindowsManualReadoutComposer(
            fuelReadout = narratorUseCases.fuelReadout,
            tyreReadout = narratorUseCases.tyreReadout,
            brakeReadout = narratorUseCases.brakeReadout,
            myBestLapReadout = narratorUseCases.myBestLapReadout,
        )

    private val selectedSimulator =
        simulatorUseCases
            .observeSelectedSimulator()
            .stateIn(viewModelScope, SharingStarted.Eagerly, SELECTED_SIMULATOR_DEFAULT)

    private val narratorFlow = AceWindowsNarratorFlow(selectedSimulator)

    private val listEnabledStates =
        narratorFlow
            .listEnabledStates { simulatorId -> readoutListUseCases.observeAutoReadoutEnabledStates(simulatorId) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    private val mergedEnabledStates =
        narratorFlow
            .mergedEnabledStates(
                listEnabledStates,
                flagUseCases.observeFlagEnabledStates(),
                tyreTemperatureUseCases.observeTyreTemperatureEnabledStates(),
                vehicleApproachUseCases.observeEnabledStates(),
                brakeTemperatureUseCases.observeBrakeTemperatureEnabledStates(),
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

    private val readoutThresholds =
        AceWindowsNarratorReadoutThresholds(
            scope = viewModelScope,
            remainingFuelUseCases = remainingFuelUseCases,
            remainingFuelLapsUseCases = remainingFuelLapsUseCases,
            tyreTemperatureUseCases = tyreTemperatureUseCases,
            brakeTemperatureUseCases = brakeTemperatureUseCases,
            vehicleApproachUseCases = vehicleApproachUseCases,
        )

    private var narratorState = AceWindowsNarratorState()
    private var latestFuel = AceWindowsReceivedValue<AceWindowsFuelData>()
    private var latestFuelLaps = AceWindowsReceivedValue<AceWindowsRemainingFuelLapsData>()
    private var latestTyreTemperature = AceWindowsReceivedValue<AceWindowsTyreCarcassTemperatureData>()
    private var latestBrakeTemperature = AceWindowsReceivedValue<AceWindowsBrakeTemperatureData>()
    private var latestGap = AceWindowsReceivedValue<AceWindowsCarGapData>()
    private var latestBestLap: AceWindowsMyBestLapData? = null

    // 以下の `...Job` は参照しないが、初期化時に `launchIn(viewModelScope)` で購読を開始するために保持している（削除すると購読が始まらない）。
    @Suppress("UnusedPrivateProperty")
    private val resetLatestTelemetryJob =
        selectedSimulator
            .onEachCapturingErrors { simulator ->
                if (simulator != Simulator.AceWindows) {
                    resetLatestTelemetry()
                }
            }.launchIn(viewModelScope)

    private fun resetLatestTelemetry() {
        // ACE の選択解除で自動読み上げの判定状態を破棄して別セッションへ持ち越さない。
        narratorState = AceWindowsNarratorState()
        latestBestLap = null
        latestGap = AceWindowsReceivedValue()
        latestFuel = AceWindowsReceivedValue()
        latestFuelLaps = AceWindowsReceivedValue()
        latestTyreTemperature = AceWindowsReceivedValue()
        latestBrakeTemperature = AceWindowsReceivedValue()
    }

    private val currentSettings: AceWindowsNarratorReadoutSettings
        get() = readoutThresholds.toSettings(mergedEnabledStates.value)

    private val bestLapTimeFlow =
        narratorFlow
            .telemetry { myBestLapUseCases.observeBestLapTime() }
            .shareIn(viewModelScope, SharingStarted.Eagerly)

    private val fuelFlow =
        narratorFlow
            .telemetry { remainingFuelUseCases.observeAceWindowsFuel() }
            .shareIn(viewModelScope, SharingStarted.Eagerly)

    private val remainingFuelLapsFlow =
        narratorFlow
            .telemetry { remainingFuelLapsUseCases.observeAceWindowsRemainingFuelLaps() }
            .shareIn(viewModelScope, SharingStarted.Eagerly)

    private val flagFlow =
        narratorFlow
            .telemetry { flagUseCases.observeAceWindowsFlag() }
            .shareIn(viewModelScope, SharingStarted.Eagerly)

    private val tyreTemperatureFlow =
        narratorFlow
            .telemetry { tyreTemperatureUseCases.observeAceWindowsTyreCarcassTemperature() }
            .shareIn(viewModelScope, SharingStarted.Eagerly)

    private val brakeTemperatureFlow =
        narratorFlow
            .telemetry { brakeTemperatureUseCases.observeAceWindowsBrakeTemperature() }
            .shareIn(viewModelScope, SharingStarted.Eagerly)

    private val ffbClippingFlow =
        narratorFlow
            .telemetry { ffbClippingUseCases.observeAceWindowsFfbClipping() }
            .shareIn(viewModelScope, SharingStarted.Eagerly)

    private val gapFlow =
        narratorFlow
            .telemetry { carGapUseCases.observeGap() }
            .shareIn(viewModelScope, SharingStarted.Eagerly)

    private val vehicleApproachFlow =
        narratorFlow
            .telemetry { vehicleApproachUseCases.observeVehicleApproach() }
            .shareIn(viewModelScope, SharingStarted.Eagerly)

    @Suppress("UnusedPrivateProperty")
    private val debugReadoutRequestJob =
        observeDebugReadoutRequest()
            .onEachCapturingErrors { request ->
                if (request.simulator == Simulator.AceWindows) {
                    val state = narratorState
                    eventProcessor.processDebugReadout(
                        request = request,
                        autoReadoutOrder = autoReadoutOrder.value,
                        queueEnabledStates = queueEnabledStates.value,
                        observedAtMs = currentTimeMs(),
                        logContext = AceWindowsTelemetryLogContext(state, currentSettings, state),
                    )
                }
            }.launchIn(viewModelScope)

    @Suppress("UnusedPrivateProperty")
    private val manualReadoutRequestJob =
        mergeManualReadoutRequests(
            manualReadoutUseCases.observeRequests(),
            manualReadoutUseCases.observeHotkeyPresses(),
        ).onEachCapturingErrors { request ->
            if (request.simulator == Simulator.AceWindows) {
                val set = manualReadoutUseCases.observeSets().first().find { it.id == request.setId }
                readManualReadout(set)
            }
        }.launchIn(viewModelScope)

    /** 音声認識の発話から届く項目単位の依頼。1項目だけの一時セットとして既存の手動読み上げに渡す（保存済みセットの編集文言は使わない）。 */
    @Suppress("UnusedPrivateProperty")
    private val manualReadoutItemRequestJob =
        manualReadoutUseCases
            .observeItemRequests()
            .onEachCapturingErrors { request ->
                if (request.simulator == Simulator.AceWindows) {
                    val spoken =
                        readManualReadout(
                            ManualReadoutSet(id = request.itemKey, itemKeys = listOf(request.itemKey)),
                            playStartSound = request.playStartSound,
                            narrationSource = NarrationSource.VOICE,
                        )
                    // 読み上げに至った場合だけ、音声タブが一致した語句を強調できるよう知らせる
                    if (spoken) manualReadoutUseCases.notifyItemSpoken(request)
                }
            }.launchIn(viewModelScope)

    private suspend fun readManualReadout(
        set: ManualReadoutSet?,
        playStartSound: Boolean = true,
        narrationSource: NarrationSource = NarrationSource.MANUAL,
    ): Boolean {
        if (set == null || selectedSimulator.value != Simulator.AceWindows) return false
        val observedAtMs = currentTimeMs()
        val state = narratorState
        val settings = currentSettings
        val items =
            manualReadoutComposer.compose(
                set = set,
                snapshot =
                    AceWindowsManualReadoutSnapshot(
                        fuel = latestFuel,
                        fuelLaps = latestFuelLaps,
                        tyreTemperature = latestTyreTemperature,
                        brakeTemperature = latestBrakeTemperature,
                        gap = latestGap,
                        bestLap = latestBestLap,
                    ),
                observedAtMs = observedAtMs,
            )
        val decision = narratorUseCases.manualReadout.determineManualReadout(state, items)
        return eventProcessor.processManualReadout(
            events = decision.events,
            observedAtMs = observedAtMs,
            logContext = AceWindowsTelemetryLogContext(state, settings, decision.state),
            playStartSound = playStartSound,
            narrationSource = narrationSource,
        )
    }

    @Suppress("UnusedPrivateProperty")
    private val myBestLapJob =
        bestLapTimeFlow
            .onEachCapturingErrors { bestLapTime ->
                runReadout(
                    decide = { state, settings, observedAtMs ->
                        latestBestLap = bestLapTime
                        narratorUseCases.myBestLapReadout.determineMyBestLap(state, bestLapTime, settings)
                    },
                ) {
                    eventProcessor.processMyBestLap(
                        bestLapTime = bestLapTime,
                        events = it.events,
                        autoReadoutOrder = it.autoReadoutOrder,
                        queueEnabledStates = it.queueEnabledStates,
                        observedAtMs = it.observedAtMs,
                        logContext = it.logContext,
                    )
                }
            }.launchIn(viewModelScope)

    @Suppress("UnusedPrivateProperty")
    private val fuelJob =
        fuelFlow
            .onEachCapturingErrors { fuel ->
                val dropped =
                    runReadout(
                        decide = { state, settings, observedAtMs ->
                            latestFuel = AceWindowsReceivedValue(fuel, observedAtMs)
                            narratorUseCases.fuelReadout.determineRemainingFuel(state, fuel, settings)
                        },
                    ) {
                        eventProcessor.processRemainingFuel(
                            fuel = fuel,
                            events = it.events,
                            autoReadoutOrder = it.autoReadoutOrder,
                            queueEnabledStates = it.queueEnabledStates,
                            observedAtMs = it.observedAtMs,
                            logContext = it.logContext,
                        )
                    }
                if (dropped) {
                    narratorState = narratorState.copy(remainingFuelWarned = false)
                }
            }.launchIn(viewModelScope)

    @Suppress("UnusedPrivateProperty")
    private val remainingFuelLapsJob =
        remainingFuelLapsFlow
            .onEachCapturingErrors { remainingFuelLaps ->
                runReadout(
                    decide = { state, settings, observedAtMs ->
                        latestFuelLaps = AceWindowsReceivedValue(remainingFuelLaps, observedAtMs)
                        narratorUseCases.fuelReadout.determineRemainingFuelLaps(state, remainingFuelLaps, settings)
                    },
                ) {
                    eventProcessor.processRemainingFuelLaps(
                        remainingFuelLaps = remainingFuelLaps,
                        events = it.events,
                        autoReadoutOrder = it.autoReadoutOrder,
                        queueEnabledStates = it.queueEnabledStates,
                        observedAtMs = it.observedAtMs,
                        logContext = it.logContext,
                    )
                }
            }.launchIn(viewModelScope)

    @Suppress("UnusedPrivateProperty")
    private val flagJob =
        flagFlow
            .onEachCapturingErrors { flag ->
                runReadout(
                    decide = { state, settings, observedAtMs ->
                        narratorUseCases.raceFlagReadout.determineFlag(state, flag, settings)
                    },
                ) {
                    eventProcessor.processFlag(
                        flag = flag,
                        events = it.events,
                        autoReadoutOrder = it.autoReadoutOrder,
                        queueEnabledStates = it.queueEnabledStates,
                        observedAtMs = it.observedAtMs,
                        logContext = it.logContext,
                    )
                }
            }.launchIn(viewModelScope)

    @Suppress("UnusedPrivateProperty")
    private val tyreTemperatureJob =
        tyreTemperatureFlow
            .onEachCapturingErrors { tyreCarcassTemperature ->
                runReadout(
                    decide = { state, settings, observedAtMs ->
                        latestTyreTemperature = AceWindowsReceivedValue(tyreCarcassTemperature, observedAtMs)
                        narratorUseCases.tyreReadout.determineTyreTemperatureOverheat(
                            state,
                            tyreCarcassTemperature,
                            settings,
                        )
                    },
                ) {
                    eventProcessor.processTyreTemperature(
                        tyreCarcassTemperature = tyreCarcassTemperature,
                        events = it.events,
                        autoReadoutOrder = it.autoReadoutOrder,
                        queueEnabledStates = it.queueEnabledStates,
                        observedAtMs = it.observedAtMs,
                        logContext = it.logContext,
                    )
                }
            }.launchIn(viewModelScope)

    @Suppress("UnusedPrivateProperty")
    private val brakeTemperatureJob =
        brakeTemperatureFlow
            .onEachCapturingErrors { brakeTemperature ->
                runReadout(
                    decide = { state, settings, observedAtMs ->
                        latestBrakeTemperature = AceWindowsReceivedValue(brakeTemperature, observedAtMs)
                        narratorUseCases.brakeReadout.determineBrakeTemperatureOverheat(
                            state,
                            brakeTemperature,
                            settings,
                        )
                    },
                ) {
                    eventProcessor.processBrakeTemperature(
                        brakeTemperature = brakeTemperature,
                        events = it.events,
                        autoReadoutOrder = it.autoReadoutOrder,
                        queueEnabledStates = it.queueEnabledStates,
                        observedAtMs = it.observedAtMs,
                        logContext = it.logContext,
                    )
                }
            }.launchIn(viewModelScope)

    @Suppress("UnusedPrivateProperty")
    private val vehicleApproachJob =
        vehicleApproachFlow
            .onEachCapturingErrors { vehicleApproach ->
                runReadout(
                    decide = { state, settings, observedAtMs ->
                        narratorUseCases.vehicleReadout.determineVehicleApproach(state, vehicleApproach, settings)
                    },
                ) {
                    eventProcessor.processVehicleApproach(
                        vehicleApproach = vehicleApproach,
                        events = it.events,
                        autoReadoutOrder = it.autoReadoutOrder,
                        queueEnabledStates = it.queueEnabledStates,
                        observedAtMs = it.observedAtMs,
                        logContext = it.logContext,
                    )
                }
            }.launchIn(viewModelScope)

    @Suppress("UnusedPrivateProperty")
    private val ffbClippingJob =
        ffbClippingFlow
            .onEachCapturingErrors { ffbClipping ->
                val observedAtMs = currentTimeMs()
                val state = narratorState
                val settings = currentSettings
                val decision =
                    narratorUseCases.ffbClippingReadout.determineFfbClipping(
                        state = state,
                        data = ffbClipping,
                        settings = settings,
                    )
                narratorState = decision.state
                eventProcessor.processFfbClipping(
                    ffbClipping = ffbClipping,
                    events = decision.events,
                    autoReadoutOrder = autoReadoutOrder.value,
                    queueEnabledStates = queueEnabledStates.value,
                    observedAtMs = observedAtMs,
                    logContext =
                        AceWindowsTelemetryLogContext(
                            state = state,
                            settings = settings,
                            finalState = decision.state,
                        ),
                )
            }.launchIn(viewModelScope)

    @Suppress("UnusedPrivateProperty")
    private val gapJob =
        gapFlow
            .onEachCapturingErrors { gapData ->
                latestGap = AceWindowsReceivedValue(gapData, currentTimeMs())
            }.launchIn(viewModelScope)

    /**
     * 読み上げジョブ共通の手順。時刻・状態・設定を取得して判定し、判定後の状態を保存してから
     * 判定結果と読み上げ用の値を [process] に渡す。
     */
    private suspend inline fun <R> runReadout(
        decide: (AceWindowsNarratorState, AceWindowsNarratorReadoutSettings, Long) -> AceWindowsNarratorReadoutDecision,
        process: suspend (AceWindowsReadoutRun) -> R,
    ): R {
        val observedAtMs = currentTimeMs()
        val state = narratorState
        val settings = currentSettings
        val decision = decide(state, settings, observedAtMs)
        narratorState = decision.state
        return process(
            AceWindowsReadoutRun(
                events = decision.events,
                autoReadoutOrder = autoReadoutOrder.value,
                queueEnabledStates = queueEnabledStates.value,
                observedAtMs = observedAtMs,
                logContext = AceWindowsTelemetryLogContext(state, settings, decision.state),
            ),
        )
    }
}

/** [AceWindowsNarratorViewModel.runReadout] が処理側に渡す、1回分の判定結果と読み上げ用の値。 */
internal class AceWindowsReadoutRun(
    val events: List<ReadoutTextEvent>,
    val autoReadoutOrder: List<ReadoutItemKey>,
    val queueEnabledStates: Map<ReadoutItemKey, Boolean>,
    val observedAtMs: Long,
    val logContext: AceWindowsTelemetryLogContext,
)
