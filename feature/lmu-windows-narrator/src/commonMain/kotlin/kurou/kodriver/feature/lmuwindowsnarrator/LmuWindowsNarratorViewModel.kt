package kurou.kodriver.feature.lmuwindowsnarrator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kurou.kodriver.domain.debug.usecase.ObserveDebugReadoutRequestUseCase
import kurou.kodriver.domain.engine.ReadoutTextEvent
import kurou.kodriver.domain.lmuwindows.usecase.LmuWindowsNarratorReadoutDecision
import kurou.kodriver.domain.lmuwindows.usecase.LmuWindowsNarratorReadoutSettings
import kurou.kodriver.domain.lmuwindows.usecase.LmuWindowsNarratorState
import kurou.kodriver.domain.lmuwindows.usecase.LmuWindowsPitTimingItemState
import kurou.kodriver.domain.lmuwindows.usecase.LmuWindowsPitTimingLapGateState
import kurou.kodriver.domain.lmuwindows.usecase.TyreTemperatureReadoutInput
import kurou.kodriver.domain.manualreadout.usecase.mergeManualReadoutRequests
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.NARRATOR_CURRENT_VALUE_MAX_AGE_MS
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.SELECTED_SIMULATOR_DEFAULT
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.onEachCapturingErrors
import kurou.kodriver.domain.telemetrylog.model.NarrationSource
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
@Suppress("LongParameterList")
internal class LmuWindowsNarratorViewModel(
    vehicleApproachUseCases: VehicleApproachUseCases,
    vehicleDamageUseCases: VehicleDamageUseCases,
    tyreDetachedUseCases: TyreDetachedUseCases,
    simulatorUseCases: SimulatorUseCases,
    readoutListUseCases: ReadoutListUseCases,
    flagUseCases: FlagUseCases,
    tyreTemperatureUseCases: TyreTemperatureUseCases,
    tyreWearUseCases: TyreWearUseCases,
    brakeTemperatureUseCases: BrakeTemperatureUseCases,
    brakeWearUseCases: BrakeWearUseCases,
    remainingVirtualEnergyUseCases: RemainingVirtualEnergyUseCases,
    remainingFuelUseCases: RemainingFuelUseCases,
    pitTimingUseCases: PitTimingUseCases,
    classCarGapUseCases: ClassCarGapUseCases,
    ffbClippingUseCases: FfbClippingUseCases,
    private val eventProcessor: LmuWindowsNarratorEventProcessor,
    private val narratorUseCases: NarratorUseCases,
    observeDebugReadoutRequest: ObserveDebugReadoutRequestUseCase,
    private val currentTimeMs: () -> Long = { Clock.System.now().toEpochMilliseconds() },
) : ViewModel() {
    private var narratorState = LmuWindowsNarratorState()
    private val manualReadoutComposer = LmuWindowsManualReadoutComposer(narratorUseCases.manualReadout)

    private val pitTimingDecider = LmuWindowsPitTimingDecider(narratorUseCases.pitTimingReadout)

    private val selectedSimulator =
        simulatorUseCases
            .observeSelectedSimulator()
            .stateIn(viewModelScope, SharingStarted.Eagerly, SELECTED_SIMULATOR_DEFAULT)

    private val narratorFlow = LmuWindowsNarratorFlow(selectedSimulator)

    // listPane（readoutStates）とdetailPane（flagStates・vehicleDamageStates）を統合した、
    // Narratorの読み上げ判定に実際に使う唯一のenabledStates。
    private val mergedEnabledStates =
        narratorFlow
            .mergedEnabledStates(
                readoutListUseCases.observeAutoReadoutEnabledStates::invoke,
                flagUseCases.observeFlagEnabledStates(),
                vehicleDamageUseCases.observeVehicleDamageEnabledStates(),
                tyreTemperatureUseCases.observeTyreTemperatureEnabledStates(),
                vehicleApproachUseCases.observeEnabledStates(),
                pitTimingUseCases.observeEnabledStates(),
            ).stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap<ReadoutItemKey, Boolean>())

    // index が小さいほど優先度が高い（リスト上位 = 高優先）
    private val autoReadoutOrder =
        narratorFlow
            .autoReadoutOrder(readoutListUseCases.observeAutoReadoutOrder::invoke)
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // キューに追加して読み上げるかどうか（ReadoutItemKey.TopLevel 単位）。
    private val queueEnabledStates =
        readoutListUseCases
            .observeQueueEnabledStates()
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap<ReadoutItemKey, Boolean>())

    // replay なしの共有 Flow を再購読せず、共有前に最新値と受信時刻を保持する。切り替え時は破棄する。
    private val latestTelemetry = LmuWindowsLatestTelemetry()

    private val lmuTelemetryFlow =
        narratorFlow
            .telemetry {
                vehicleApproachUseCases.observeLmuWindows().onEach {
                    latestTelemetry.bestLapTimeMs = LmuWindowsReceivedValue(it.timing.bestLapTimeMs, currentTimeMs())
                }
            }.shareIn(viewModelScope, SharingStarted.Eagerly)

    private val raceFlagsFlow =
        narratorFlow
            .telemetry {
                flagUseCases.observeRaceFlags()
            }.shareIn(viewModelScope, SharingStarted.Eagerly)

    private val currentLap =
        narratorFlow
            .currentLap(lmuTelemetryFlow)
            .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    private val vehicleClassFlow =
        narratorFlow
            .vehicleClass {
                tyreTemperatureUseCases.observeVehicleClass()
            }.shareIn(viewModelScope, SharingStarted.Eagerly, replay = 1)

    private val readoutThresholds =
        LmuWindowsNarratorReadoutThresholds(
            scope = viewModelScope,
            narratorFlow = narratorFlow,
            vehicleClassFlow = vehicleClassFlow,
            vehicleApproachUseCases = vehicleApproachUseCases,
            tyreTemperatureUseCases = tyreTemperatureUseCases,
            tyreWearUseCases = tyreWearUseCases,
            brakeTemperatureUseCases = brakeTemperatureUseCases,
            brakeWearUseCases = brakeWearUseCases,
            remainingVirtualEnergyUseCases = remainingVirtualEnergyUseCases,
            remainingFuelUseCases = remainingFuelUseCases,
            pitTimingUseCases = pitTimingUseCases,
        )

    // 以下の `...Job` は参照しないが、初期化時に `launchIn(viewModelScope)` で購読を開始するために保持している（削除すると購読が始まらない）。
    @Suppress("UnusedPrivateProperty")
    private val debugReadoutRequestJob =
        observeDebugReadoutRequest()
            .onEachCapturingErrors { request ->
                if (request.simulator == Simulator.LmuWindows) {
                    val state = narratorState
                    eventProcessor.processDebugReadout(
                        request = request,
                        autoReadoutOrder = autoReadoutOrder.value,
                        queueEnabledStates = queueEnabledStates.value,
                        observedAtMs = currentTimeMs(),
                        logContext = LmuWindowsTelemetryLogContext(state, currentSettings, state),
                    )
                }
            }.launchIn(viewModelScope)

    @Suppress("UnusedPrivateProperty")
    private val myBestLapJob =
        lmuTelemetryFlow
            .onEachCapturingErrors { telemetry ->
                runReadout(
                    decide = { state, settings, _ ->
                        narratorUseCases.myBestLapReadout.determineMyBestLap(state, telemetry, settings)
                    },
                ) {
                    eventProcessor.processMyBestLap(
                        telemetry = telemetry,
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
        narratorFlow
            .telemetry {
                vehicleApproachUseCases.observeVehicleApproach()
            }.onEachCapturingErrors { vehicleApproach ->
                runReadout(
                    decide = { state, settings, observedAtMs ->
                        narratorUseCases.vehicleReadout.determineVehicleApproach(
                            state = state,
                            vehicleApproach = vehicleApproach,
                            settings = settings,
                            observedAtMs = observedAtMs,
                        )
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
    private val vehicleDamageJob =
        narratorFlow
            .telemetry {
                vehicleDamageUseCases.observeVehicleDamage()
            }.onEachCapturingErrors { vehicleDamage ->
                runReadout(
                    decide = { state, settings, _ ->
                        narratorUseCases.vehicleReadout.determineVehicleDamage(state, vehicleDamage, settings)
                    },
                ) {
                    eventProcessor.processVehicleDamage(
                        vehicleDamage = vehicleDamage,
                        events = it.events,
                        autoReadoutOrder = it.autoReadoutOrder,
                        queueEnabledStates = it.queueEnabledStates,
                        observedAtMs = it.observedAtMs,
                        logContext = it.logContext,
                    )
                }
            }.launchIn(viewModelScope)

    @Suppress("UnusedPrivateProperty")
    private val tyreDetachedJob =
        narratorFlow
            .telemetry {
                tyreDetachedUseCases.observeTyreDetached()
            }.onEachCapturingErrors { tyreDetached ->
                runReadout(
                    decide = { state, settings, _ ->
                        narratorUseCases.vehicleReadout.determineTyreDetached(state, tyreDetached, settings)
                    },
                ) {
                    eventProcessor.processTyreDetached(
                        tyreDetached = tyreDetached,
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
        raceFlagsFlow
            .onEachCapturingErrors { raceFlags ->
                runReadout(
                    decide = { state, settings, _ ->
                        narratorUseCases.raceFlagReadout.determineRaceFlags(state, raceFlags, settings)
                    },
                ) {
                    eventProcessor.processRaceFlags(
                        raceFlags = raceFlags,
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
        narratorFlow
            .telemetry {
                narratorFlow.tyreTemperature(
                    tyreTemperatureUseCases
                        .observeTyreCarcassTemperature()
                        .onEach {
                            latestTelemetry.tyreTemperature = LmuWindowsReceivedValue(it, currentTimeMs())
                        },
                    raceFlagsFlow,
                )
            }.onEachCapturingErrors { (tyreCarcassTemperature, raceFlags) ->
                val observedAtMs = currentTimeMs()
                val state = narratorState
                val settings = currentSettings
                val input = TyreTemperatureReadoutInput(tyreCarcassTemperature, raceFlags)
                val overheatDecision =
                    narratorUseCases.tyreReadout.determineTyreTemperatureOverheat(
                        state = state,
                        input = input,
                        settings = settings,
                    )
                narratorState = overheatDecision.state
                val lowDecision =
                    narratorUseCases.tyreReadout.determineTyreTemperatureLow(
                        state = overheatDecision.state,
                        input = input,
                        settings = settings,
                    )
                narratorState = lowDecision.state
                eventProcessor.processTyreTemperature(
                    input = input,
                    events = overheatDecision.events + lowDecision.events,
                    autoReadoutOrder = autoReadoutOrder.value,
                    queueEnabledStates = queueEnabledStates.value,
                    observedAtMs = observedAtMs,
                    logContext =
                        LmuWindowsTyreTemperatureLogContext(
                            state = state,
                            settings = settings,
                            overheatState = overheatDecision.state,
                            finalState = lowDecision.state,
                        ),
                )
            }.launchIn(viewModelScope)

    private val ffbClippingFlow =
        narratorFlow
            .telemetry {
                ffbClippingUseCases.observeFfbClipping().onEach {
                    latestTelemetry.ffbClipping = LmuWindowsReceivedValue(it, currentTimeMs())
                }
            }.shareIn(viewModelScope, SharingStarted.Eagerly)

    private val tyreWearFlow =
        narratorFlow
            .telemetry {
                tyreWearUseCases.observeTyreWear().onEach {
                    latestTelemetry.tyreWear = LmuWindowsReceivedValue(it, currentTimeMs())
                }
            }.shareIn(viewModelScope, SharingStarted.Eagerly)

    private val brakeTemperatureFlow =
        narratorFlow
            .telemetry {
                brakeTemperatureUseCases.observeBrakeTemperature().onEach {
                    latestTelemetry.brakeTemperature = LmuWindowsReceivedValue(it, currentTimeMs())
                }
            }.shareIn(viewModelScope, SharingStarted.Eagerly)

    private val brakeWearFlow =
        narratorFlow
            .telemetry {
                brakeWearUseCases
                    .observeBrakeWear()
                    .onEach {
                        latestTelemetry.brakeWear = LmuWindowsReceivedValue(it, currentTimeMs())
                    }.filterNotNull()
            }.shareIn(viewModelScope, SharingStarted.Eagerly)

    @Suppress("UnusedPrivateProperty")
    private val resetLatestTelemetryJob =
        selectedSimulator
            .onEachCapturingErrors { simulator ->
                if (simulator != Simulator.LmuWindows) {
                    resetLatestTelemetry()
                }
            }.launchIn(viewModelScope)

    private fun resetLatestTelemetry() {
        latestTelemetry.reset()
        // LMU の選択解除で消費量と自動警告の評価状態を破棄して別セッションへ持ち越さない。
        narratorState =
            narratorState.copy(
                pitTimingVirtualEnergy = LmuWindowsPitTimingItemState(),
                pitTimingTyreWear = LmuWindowsPitTimingItemState(),
                pitTimingFuel = LmuWindowsPitTimingItemState(),
                pitTimingLapGate = LmuWindowsPitTimingLapGateState(),
            )
    }

    private val virtualEnergyFlow =
        narratorFlow
            .telemetry {
                remainingVirtualEnergyUseCases
                    .observeRemainingVirtualEnergy()
                    .onEach {
                        latestTelemetry.virtualEnergy = LmuWindowsReceivedValue(it, currentTimeMs())
                    }
            }.shareIn(viewModelScope, SharingStarted.Eagerly)

    private val fuelFlow =
        narratorFlow
            .telemetry {
                remainingFuelUseCases.observeFuel().onEach {
                    latestTelemetry.fuel = LmuWindowsReceivedValue(it, it.receivedAtMs ?: currentTimeMs())
                }
            }.shareIn(viewModelScope, SharingStarted.Eagerly)

    @Suppress("UnusedPrivateProperty")
    private val classCarGapFlow =
        narratorFlow
            .telemetry {
                classCarGapUseCases.observeClassCarGap().onEach {
                    latestTelemetry.classCarGap = LmuWindowsReceivedValue(it, currentTimeMs())
                }
            }.shareIn(viewModelScope, SharingStarted.Eagerly)

    @Suppress("UnusedPrivateProperty")
    private val remainingFuelJob =
        fuelFlow
            .onEachCapturingErrors { fuel ->
                val dropped =
                    runReadout(
                        decide = { state, settings, _ ->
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
    private val brakeTemperatureJob =
        brakeTemperatureFlow
            .onEachCapturingErrors { brakeTemperature ->
                runReadout(
                    decide = { state, settings, _ ->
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
    private val brakeWearJob =
        brakeWearFlow
            .onEachCapturingErrors { brakeWear ->
                val dropped =
                    runReadout(
                        decide = { state, settings, _ ->
                            narratorUseCases.brakeReadout.determineBrakeWearLow(state, brakeWear, settings)
                        },
                    ) {
                        eventProcessor.processBrakeWear(
                            brakeWear = brakeWear,
                            events = it.events,
                            autoReadoutOrder = it.autoReadoutOrder,
                            queueEnabledStates = it.queueEnabledStates,
                            observedAtMs = it.observedAtMs,
                            logContext = it.logContext,
                        )
                    }
                if (dropped) {
                    narratorState = narratorState.copy(brakeWearWarned = false)
                }
            }.launchIn(viewModelScope)

    @Suppress("UnusedPrivateProperty")
    private val ffbClippingJob =
        ffbClippingFlow
            .onEachCapturingErrors { ffbClipping ->
                runReadout(
                    decide = { state, settings, _ ->
                        narratorUseCases.ffbClippingReadout.determineFfbClipping(state, ffbClipping, settings)
                    },
                ) {
                    eventProcessor.processFfbClipping(
                        ffbClipping = ffbClipping,
                        events = it.events,
                        autoReadoutOrder = it.autoReadoutOrder,
                        queueEnabledStates = it.queueEnabledStates,
                        observedAtMs = it.observedAtMs,
                        logContext = it.logContext,
                    )
                }
            }.launchIn(viewModelScope)

    @Suppress("UnusedPrivateProperty")
    private val tyreWearJob =
        tyreWearFlow
            .onEachCapturingErrors { tyreWear ->
                val dropped =
                    runReadout(
                        decide = { state, settings, _ ->
                            narratorUseCases.tyreReadout.determineTyreWear(state, tyreWear, settings)
                        },
                    ) {
                        eventProcessor.processTyreWear(
                            tyreWear = tyreWear,
                            events = it.events,
                            autoReadoutOrder = it.autoReadoutOrder,
                            queueEnabledStates = it.queueEnabledStates,
                            observedAtMs = it.observedAtMs,
                            logContext = it.logContext,
                        )
                    }
                if (dropped) {
                    narratorState = narratorState.copy(tyreWearWarned = false)
                }
            }.launchIn(viewModelScope)

    @Suppress("UnusedPrivateProperty")
    private val remainingVirtualEnergyJob =
        virtualEnergyFlow
            .onEachCapturingErrors { remainingVirtualEnergy ->
                val dropped =
                    runReadout(
                        decide = { state, settings, _ ->
                            narratorUseCases.virtualEnergyReadout.determineRemainingVirtualEnergy(
                                state,
                                remainingVirtualEnergy,
                                settings,
                            )
                        },
                    ) {
                        eventProcessor.processRemainingVirtualEnergy(
                            remainingVirtualEnergy = remainingVirtualEnergy,
                            events = it.events,
                            autoReadoutOrder = it.autoReadoutOrder,
                            queueEnabledStates = it.queueEnabledStates,
                            observedAtMs = it.observedAtMs,
                            logContext = it.logContext,
                        )
                    }
                if (dropped) {
                    narratorState = narratorState.copy(remainingVirtualEnergyWarned = false)
                }
            }.launchIn(viewModelScope)

    @Suppress("UnusedPrivateProperty")
    private val manualReadoutRequestJob =
        mergeManualReadoutRequests(
            remainingVirtualEnergyUseCases.observeManualReadoutRequests(),
            remainingVirtualEnergyUseCases.observeManualReadoutHotkeyPresses(),
        ).onEachCapturingErrors { request ->
            if (request.simulator == Simulator.LmuWindows) {
                val set =
                    remainingVirtualEnergyUseCases
                        .observeManualReadoutSets()
                        .first()
                        .find { it.id == request.setId }
                if (set != null) {
                    readManualReadout(set)
                }
            }
        }.launchIn(viewModelScope)

    /** 音声認識の発話から届く項目単位の依頼。1項目だけの一時セットとして既存の手動読み上げに渡す（保存済みセットの編集文言は使わない）。 */
    @Suppress("UnusedPrivateProperty")
    private val manualReadoutItemRequestJob =
        remainingVirtualEnergyUseCases
            .observeManualReadoutItemRequests()
            .onEachCapturingErrors { request ->
                if (request.simulator == Simulator.LmuWindows) {
                    val spoken =
                        readManualReadout(
                            ManualReadoutSet(id = request.itemKey, itemKeys = listOf(request.itemKey)),
                            playStartSound = request.playStartSound,
                            narrationSource = NarrationSource.VOICE,
                        )
                    // 読み上げに至った場合だけ、音声タブが一致した語句を強調できるよう知らせる
                    if (spoken) remainingVirtualEnergyUseCases.notifyManualReadoutItemSpoken(request)
                }
            }.launchIn(viewModelScope)

    private suspend fun readManualReadout(
        set: ManualReadoutSet,
        playStartSound: Boolean = true,
        narrationSource: NarrationSource = NarrationSource.MANUAL,
    ): Boolean {
        if (selectedSimulator.value != Simulator.LmuWindows) return false
        val observedAtMs = currentTimeMs()
        val items = manualReadoutComposer.compose(set, manualReadoutSnapshot(), narratorState, observedAtMs)
        val state = narratorState
        val settings = currentSettings
        val decision = narratorUseCases.manualReadout.determineManualReadout(state, items)
        narratorState = decision.state
        return eventProcessor.processManualReadout(
            events = decision.events,
            observedAtMs = observedAtMs,
            logContext = LmuWindowsTelemetryLogContext(state, settings, decision.state),
            playStartSound = playStartSound,
            narrationSource = narrationSource,
        )
    }

    private fun manualReadoutSnapshot(): LmuWindowsManualReadoutSnapshot = latestTelemetry.snapshot()

    @Suppress("UnusedPrivateProperty")
    private val pitTimingJob =
        narratorFlow
            .pitTiming(
                lmuTelemetryFlow,
                virtualEnergyFlow,
                tyreWearFlow,
                fuelFlow,
            ).onEachCapturingErrors { receivedSnapshot ->
                val snapshot =
                    receivedSnapshot.copy(
                        fuel =
                            receivedSnapshot.fuel?.takeIf {
                                it.receivedAtMs?.let { receivedAt ->
                                    currentTimeMs() - receivedAt <= NARRATOR_CURRENT_VALUE_MAX_AGE_MS
                                } ?: true
                            },
                    )
                val observedAtMs = currentTimeMs()
                latestTelemetry.pitTimingUpdatedAtMs = observedAtMs
                val state = narratorState
                val settings = currentSettings
                val decision = pitTimingDecider.decide(state, snapshot, settings, observedAtMs)
                narratorState = decision.state
                eventProcessor.processPitTiming(
                    snapshot = snapshot,
                    events = decision.events,
                    autoReadoutOrder = autoReadoutOrder.value,
                    queueEnabledStates = queueEnabledStates.value,
                    observedAtMs = observedAtMs,
                    logContext =
                        LmuWindowsPitTimingLogContext(
                            state = state,
                            settings = settings,
                            finalState = decision.state,
                        ),
                )
            }.launchIn(viewModelScope)

    /**
     * 判定→状態の更新→イベント処理という各読み上げジョブ共通の手順を行う。
     * 時刻・状態・設定の取得順と、判定直後に narratorState を更新する順序は個別ジョブ時代から変えない。
     */
    private suspend inline fun <R> runReadout(
        decide: (LmuWindowsNarratorState, LmuWindowsNarratorReadoutSettings, Long) -> LmuWindowsNarratorReadoutDecision,
        process: suspend (LmuWindowsReadoutRun) -> R,
    ): R {
        val observedAtMs = currentTimeMs()
        val state = narratorState
        val settings = currentSettings
        val decision = decide(state, settings, observedAtMs)
        narratorState = decision.state
        return process(
            LmuWindowsReadoutRun(
                events = decision.events,
                autoReadoutOrder = autoReadoutOrder.value,
                queueEnabledStates = queueEnabledStates.value,
                observedAtMs = observedAtMs,
                logContext = LmuWindowsTelemetryLogContext(state, settings, decision.state),
            ),
        )
    }

    private val currentSettings: LmuWindowsNarratorReadoutSettings
        get() = readoutThresholds.toSettings(mergedEnabledStates.value, currentLap.value)
}

/** [LmuWindowsNarratorViewModel.runReadout] が eventProcessor へ渡す、1回分の判定結果と読み上げ文脈。 */
internal class LmuWindowsReadoutRun(
    val events: List<ReadoutTextEvent>,
    val autoReadoutOrder: List<ReadoutItemKey>,
    val queueEnabledStates: Map<ReadoutItemKey, Boolean>,
    val observedAtMs: Long,
    val logContext: LmuWindowsTelemetryLogContext,
)
