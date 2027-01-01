package kurou.kodriver.feature.iracingwindowsnarrator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveResolvedAutoReadoutOrderUseCase
import kurou.kodriver.domain.debug.usecase.ObserveDebugReadoutRequestUseCase
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_INCIDENT_POINT_TARGET_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_REMAINING_FUEL_LAPS_THRESHOLD_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_REMAINING_FUEL_THRESHOLD_PERCENT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_VEHICLE_APPROACH_SKIP_FIRST_LAP_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_VEHICLE_APPROACH_SUSTAINED_DURATION_SECONDS_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsEngineWarningData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsIncidentPointState
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsMyBestLapState
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsPitLimiterState
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsRemainingFuelLapsState
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsRemainingFuelState
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsStatusData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsTelemetryData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsVehicleApproachState
import kurou.kodriver.domain.iracingwindows.model.pointsFor
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsEngineWarningReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsFfbClippingReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsFlagReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsIncidentPointReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsManualReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsMyBestLapReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsPitLimiterReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsRemainingFuelLapsReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsRemainingFuelReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsVehicleApproachReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsEngineWarningEnabledStatesUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsEngineWarningUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsFlagEnabledStatesUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsFlagUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsIncidentCountUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsIncidentPointTargetUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsPitLimiterUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsRemainingFuelLapsThresholdLapsUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsRemainingFuelThresholdPercentUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsStatusUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsTelemetryUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsVehicleApproachEnabledStatesUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsVehicleApproachSkipFirstLapUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsVehicleApproachSustainedDurationUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsVehicleApproachUseCase
import kurou.kodriver.domain.manualreadout.usecase.NotifyManualReadoutItemSpokenUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutHotkeyPressesUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutItemRequestsUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutRequestsUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutSetsUseCase
import kurou.kodriver.domain.manualreadout.usecase.mergeManualReadoutRequests
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.NARRATOR_CURRENT_VALUE_MAX_AGE_MS
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.SELECTED_SIMULATOR_DEFAULT
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.onEachCapturingErrors
import kurou.kodriver.domain.telemetrylog.model.NarrationSource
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
    val observeSkipFirstLap: ObserveIracingWindowsVehicleApproachSkipFirstLapUseCase,
)

internal data class IracingWindowsEngineWarningUseCases(
    val observeEngineWarning: ObserveIracingWindowsEngineWarningUseCase,
    val observeEnabledStates: ObserveIracingWindowsEngineWarningEnabledStatesUseCase,
    val determineEngineWarning: DetermineIracingWindowsEngineWarningReadoutUseCase,
)

internal data class IracingWindowsIncidentPointUseCases(
    val observeIncidentCount: ObserveIracingWindowsIncidentCountUseCase,
    val determineIncidentPoint: DetermineIracingWindowsIncidentPointReadoutUseCase,
    val observeTarget: ObserveIracingWindowsIncidentPointTargetUseCase,
)

internal data class IracingWindowsRemainingFuelLapsUseCases(
    val observeStatus: ObserveIracingWindowsStatusUseCase,
    val observeThreshold: ObserveIracingWindowsRemainingFuelLapsThresholdLapsUseCase,
    val determineRemainingFuelLaps: DetermineIracingWindowsRemainingFuelLapsReadoutUseCase,
)

internal data class IracingWindowsPitLimiterUseCases(
    val observePitLimiter: ObserveIracingWindowsPitLimiterUseCase,
    val determinePitLimiter: DetermineIracingWindowsPitLimiterReadoutUseCase,
)

internal data class IracingWindowsDrivingUseCases(
    val observeTelemetry: ObserveIracingWindowsTelemetryUseCase,
    val determineMyBestLap: DetermineIracingWindowsMyBestLapReadoutUseCase,
    val observeRemainingFuelThreshold: ObserveIracingWindowsRemainingFuelThresholdPercentUseCase,
    val determineRemainingFuel: DetermineIracingWindowsRemainingFuelReadoutUseCase,
    val engineWarning: IracingWindowsEngineWarningUseCases,
    val incidentPoint: IracingWindowsIncidentPointUseCases,
    val remainingFuelLaps: IracingWindowsRemainingFuelLapsUseCases,
    val determineFfbClipping: DetermineIracingWindowsFfbClippingReadoutUseCase,
    val pitLimiter: IracingWindowsPitLimiterUseCases,
)

internal data class IracingWindowsManualReadoutUseCases(
    val observeRequests: ObserveManualReadoutRequestsUseCase,
    val observeHotkeyPresses: ObserveManualReadoutHotkeyPressesUseCase,
    val observeSets: ObserveManualReadoutSetsUseCase,
    val observeItemRequests: ObserveManualReadoutItemRequestsUseCase,
    val notifyItemSpoken: NotifyManualReadoutItemSpokenUseCase,
    val determineReadout: DetermineIracingWindowsManualReadoutUseCase,
    val observeDebugRequests: ObserveDebugReadoutRequestUseCase,
)

internal data class IracingWindowsReadoutListUseCases(
    val observeSelectedSimulator: ObserveSelectedSimulatorUseCase,
    val observeAutoReadoutEnabledStates: ObserveAutoReadoutEnabledStatesUseCase,
    val observeAutoReadoutOrder: ObserveResolvedAutoReadoutOrderUseCase,
    val observeQueueEnabledStates: ObserveQueueEnabledStatesUseCase,
)

/**
 * iRacing のフラッグ・並走車・自己ベストラップ・燃料残量・燃料残り周回数・エンジン警告・インシデントポイント・FFB クリッピング・ピットリミッターの入れ忘れの変化を購読して読み上げる。手動読み上げとデバッグ読み上げの依頼にも応える。
 * iRacing が選択されている間だけ購読し、選択が外れたら前回のフラッグ・車両接近・自己ベストラップ・燃料残量・エンジン警告・インシデントポイント・FFB クリッピング・ピットリミッターの状態を破棄する（再選択直後の誤読を防ぐ）。
 */
@OptIn(ExperimentalTime::class)
internal class IracingWindowsNarratorViewModel(
    flagUseCases: IracingWindowsFlagUseCases,
    vehicleApproachUseCases: IracingWindowsVehicleApproachUseCases,
    drivingUseCases: IracingWindowsDrivingUseCases,
    readoutListUseCases: IracingWindowsReadoutListUseCases,
    private val manualReadoutUseCases: IracingWindowsManualReadoutUseCases,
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
                drivingUseCases.engineWarning.observeEnabledStates(),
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

    private val skipFirstLap =
        vehicleApproachUseCases
            .observeSkipFirstLap()
            .stateIn(
                viewModelScope,
                SharingStarted.Eagerly,
                IRACING_WINDOWS_VEHICLE_APPROACH_SKIP_FIRST_LAP_DEFAULT,
            )

    private val remainingFuelThresholdPercent =
        drivingUseCases
            .observeRemainingFuelThreshold()
            .stateIn(
                viewModelScope,
                SharingStarted.Eagerly,
                IRACING_WINDOWS_REMAINING_FUEL_THRESHOLD_PERCENT_DEFAULT,
            )

    private val remainingFuelLapsThreshold =
        drivingUseCases.remainingFuelLaps
            .observeThreshold()
            .stateIn(viewModelScope, SharingStarted.Eagerly, IRACING_WINDOWS_REMAINING_FUEL_LAPS_THRESHOLD_DEFAULT)
    private val incidentPointTarget =
        drivingUseCases.incidentPoint
            .observeTarget()
            .stateIn(viewModelScope, SharingStarted.Eagerly, IRACING_WINDOWS_INCIDENT_POINT_TARGET_DEFAULT)

    private var previousFlag: IracingWindowsFlagData? = null
    private var previousEngineWarning: IracingWindowsEngineWarningData? = null
    private var vehicleApproachState = IracingWindowsVehicleApproachState()
    private var myBestLapState = IracingWindowsMyBestLapState()
    private var remainingFuelState = IracingWindowsRemainingFuelState()
    private var incidentPointState = IracingWindowsIncidentPointState()
    private var remainingFuelLapsState = IracingWindowsRemainingFuelLapsState()
    private var wasFfbClipping = false
    private var pitLimiterState = IracingWindowsPitLimiterState()

    // 燃料の消費量を計測する周から、コーション・ピットロードの周を除くために使う。
    private var latestStatus: IracingWindowsStatusData? = null
    private var latestStatusReceivedAtMs = 0L

    // 手動読み上げで現在値として読む、最後に受信したテレメトリ。
    private var latestTelemetry: IracingWindowsTelemetryData? = null
    private var latestTelemetryReceivedAtMs = 0L

    private val flagFlow =
        narratorFlow
            .telemetry { flagUseCases.observeFlag() }
            .shareIn(viewModelScope, SharingStarted.Eagerly)

    private val engineWarningFlow =
        narratorFlow
            .telemetry { drivingUseCases.engineWarning.observeEngineWarning() }
            .shareIn(viewModelScope, SharingStarted.Eagerly)

    private val incidentCountFlow =
        narratorFlow
            .telemetry { drivingUseCases.incidentPoint.observeIncidentCount() }
            .shareIn(viewModelScope, SharingStarted.Eagerly)

    private val vehicleApproachFlow =
        narratorFlow
            .telemetry { vehicleApproachUseCases.observeVehicleApproach() }
            .shareIn(viewModelScope, SharingStarted.Eagerly)

    private val telemetryFlow =
        narratorFlow
            .telemetry { drivingUseCases.observeTelemetry() }
            .shareIn(viewModelScope, SharingStarted.Eagerly)

    // 以下の `...Job` は参照しないが、初期化時に `launchIn(viewModelScope)` で購読を開始するために保持している（削除すると購読が始まらない）。
    @Suppress("UnusedPrivateProperty")
    private val resetStateJob =
        selectedSimulator
            .onEachCapturingErrors { simulator ->
                if (simulator != Simulator.IracingWindows) {
                    previousFlag = null
                    previousEngineWarning = null
                    vehicleApproachState = IracingWindowsVehicleApproachState()
                    myBestLapState = IracingWindowsMyBestLapState()
                    remainingFuelState = IracingWindowsRemainingFuelState()
                    incidentPointState = IracingWindowsIncidentPointState()
                    remainingFuelLapsState = IracingWindowsRemainingFuelLapsState()
                    wasFfbClipping = false
                    pitLimiterState = IracingWindowsPitLimiterState()
                    latestStatus = null
                    latestTelemetry = null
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
                        skipFirstLap = skipFirstLap.value,
                        currentLap =
                            latestTelemetry
                                ?.takeIf {
                                    observedAtMs - latestTelemetryReceivedAtMs <= NARRATOR_CURRENT_VALUE_MAX_AGE_MS
                                }?.lap,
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
                latestTelemetry = telemetry
                latestTelemetryReceivedAtMs = currentTimeMs()
                val decision =
                    drivingUseCases.determineMyBestLap.determineMyBestLap(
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
    private val remainingFuelJob =
        telemetryFlow
            .onEachCapturingErrors { telemetry ->
                val decision =
                    drivingUseCases.determineRemainingFuel.determineRemainingFuel(
                        state = remainingFuelState,
                        telemetry = telemetry,
                        thresholdPercent = remainingFuelThresholdPercent.value,
                        enabledStates = mergedEnabledStates.value,
                    )
                remainingFuelState = decision.state
                eventProcessor.processRemainingFuel(
                    current = telemetry,
                    events = decision.events,
                    autoReadoutOrder = autoReadoutOrder.value,
                    queueEnabledStates = queueEnabledStates.value,
                    observedAtMs = currentTimeMs(),
                )
            }.launchIn(viewModelScope)

    @Suppress("UnusedPrivateProperty")
    private val ffbClippingJob =
        telemetryFlow
            .onEachCapturingErrors { telemetry ->
                val decision =
                    drivingUseCases.determineFfbClipping.determineFfbClipping(
                        wasClipping = wasFfbClipping,
                        telemetry = telemetry,
                        enabledStates = mergedEnabledStates.value,
                    )
                wasFfbClipping = decision.isClipping
                // 毎ティック判定するため、読み上げがあるときだけ処理へ渡す。
                if (decision.events.isNotEmpty()) {
                    eventProcessor.processFfbClipping(
                        current = telemetry,
                        events = decision.events,
                        autoReadoutOrder = autoReadoutOrder.value,
                        queueEnabledStates = queueEnabledStates.value,
                        observedAtMs = currentTimeMs(),
                    )
                }
            }.launchIn(viewModelScope)

    @Suppress("UnusedPrivateProperty")
    private val pitLimiterJob =
        narratorFlow
            .telemetry { drivingUseCases.pitLimiter.observePitLimiter() }
            .onEachCapturingErrors { data ->
                val decision =
                    drivingUseCases.pitLimiter.determinePitLimiter.determinePitLimiter(
                        state = pitLimiterState,
                        data = data,
                        enabledStates = mergedEnabledStates.value,
                    )
                pitLimiterState = decision.state
                // 毎ティック判定するため、読み上げがあるときだけ処理へ渡す。
                if (decision.events.isNotEmpty()) {
                    eventProcessor.processPitLimiter(
                        current = data,
                        events = decision.events,
                        autoReadoutOrder = autoReadoutOrder.value,
                        queueEnabledStates = queueEnabledStates.value,
                        observedAtMs = currentTimeMs(),
                    )
                }
            }.launchIn(viewModelScope)

    @Suppress("UnusedPrivateProperty")
    private val statusJob =
        narratorFlow
            .telemetry { drivingUseCases.remainingFuelLaps.observeStatus() }
            .onEachCapturingErrors { status ->
                latestStatus = status
                latestStatusReceivedAtMs = currentTimeMs()
            }.launchIn(viewModelScope)

    @Suppress("UnusedPrivateProperty")
    private val remainingFuelLapsJob =
        telemetryFlow
            .onEachCapturingErrors { telemetry ->
                val observedAtMs = currentTimeMs()
                // 状態の受信が途絶えた場合は、コーションなどを判断できないため渡さない。
                val freshStatus =
                    latestStatus?.takeIf {
                        observedAtMs - latestStatusReceivedAtMs <= NARRATOR_CURRENT_VALUE_MAX_AGE_MS
                    }
                val decision =
                    drivingUseCases.remainingFuelLaps.determineRemainingFuelLaps.determineRemainingFuelLaps(
                        state = remainingFuelLapsState,
                        telemetry = telemetry,
                        status = freshStatus,
                        thresholdLaps = remainingFuelLapsThreshold.value,
                        enabledStates = mergedEnabledStates.value,
                        observedAtMs = observedAtMs,
                    )
                remainingFuelLapsState = decision.state
                // 毎ティック判定するため、読み上げがあるときだけ処理へ渡す。
                if (decision.events.isNotEmpty()) {
                    eventProcessor.processRemainingFuelLaps(
                        current = telemetry,
                        consumptionLiters = decision.state.consumptionLiters,
                        events = decision.events,
                        autoReadoutOrder = autoReadoutOrder.value,
                        queueEnabledStates = queueEnabledStates.value,
                        observedAtMs = observedAtMs,
                    )
                }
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

    @Suppress("UnusedPrivateProperty")
    private val engineWarningJob =
        engineWarningFlow
            .onEachCapturingErrors { engineWarning ->
                val previous = previousEngineWarning
                previousEngineWarning = engineWarning
                val events =
                    drivingUseCases.engineWarning.determineEngineWarning.determineEngineWarning(
                        previous,
                        engineWarning,
                        mergedEnabledStates.value,
                    )
                eventProcessor.processEngineWarning(
                    previous = previous,
                    current = engineWarning,
                    events = events,
                    autoReadoutOrder = autoReadoutOrder.value,
                    queueEnabledStates = queueEnabledStates.value,
                    observedAtMs = currentTimeMs(),
                )
            }.launchIn(viewModelScope)

    @Suppress("UnusedPrivateProperty")
    private val incidentPointJob =
        incidentCountFlow
            .onEachCapturingErrors { incidentCount ->
                val decision =
                    drivingUseCases.incidentPoint.determineIncidentPoint.determineIncidentPoint(
                        state = incidentPointState,
                        incidentCount = incidentCount,
                        enabledStates = mergedEnabledStates.value,
                        target = incidentPointTarget.value,
                    )
                incidentPointState = decision.state
                eventProcessor.processIncidentPoint(
                    current = incidentCount,
                    events = decision.events,
                    autoReadoutOrder = autoReadoutOrder.value,
                    queueEnabledStates = queueEnabledStates.value,
                    observedAtMs = currentTimeMs(),
                )
            }.launchIn(viewModelScope)

    // デバッグ状態画面から届く、入力した文言をそのまま読み上げる依頼。
    @Suppress("UnusedPrivateProperty")
    private val debugReadoutRequestJob =
        manualReadoutUseCases
            .observeDebugRequests()
            .onEachCapturingErrors { request ->
                if (request.simulator == Simulator.IracingWindows) {
                    eventProcessor.processDebugReadout(
                        request = request,
                        autoReadoutOrder = autoReadoutOrder.value,
                        queueEnabledStates = queueEnabledStates.value,
                        current = latestTelemetry,
                        observedAtMs = currentTimeMs(),
                    )
                }
            }.launchIn(viewModelScope)

    // 一覧の再生ボタンとホットキーから届くセット単位の依頼。
    @Suppress("UnusedPrivateProperty")
    private val manualReadoutRequestJob =
        mergeManualReadoutRequests(
            manualReadoutUseCases.observeRequests(),
            manualReadoutUseCases.observeHotkeyPresses(),
        ).onEachCapturingErrors { request ->
            // シミュレーターの切り替え直後に届いた依頼もあり得るため、非選択中は読まない。
            if (request.simulator == Simulator.IracingWindows && selectedSimulator.value == request.simulator) {
                val set = manualReadoutUseCases.observeSets().first().find { it.id == request.setId }
                if (set != null) readManualReadout(set)
            }
        }.launchIn(viewModelScope)

    // 音声認識の発話から届く項目単位の依頼。1項目だけの一時セットとして読む（保存済みセットの編集文言は使わない）。
    @Suppress("UnusedPrivateProperty")
    private val manualReadoutItemRequestJob =
        manualReadoutUseCases
            .observeItemRequests()
            .onEachCapturingErrors { request ->
                if (request.simulator == Simulator.IracingWindows && selectedSimulator.value == request.simulator) {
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
        set: ManualReadoutSet,
        playStartSound: Boolean = true,
        narrationSource: NarrationSource = NarrationSource.MANUAL,
    ): Boolean {
        val telemetry = latestTelemetry
        val observedAtMs = currentTimeMs()
        val freshTelemetry =
            telemetry?.takeIf { observedAtMs - latestTelemetryReceivedAtMs <= NARRATOR_CURRENT_VALUE_MAX_AGE_MS }
        return eventProcessor.processManualReadout(
            event =
                manualReadoutUseCases.determineReadout.determineManualReadout(
                    set,
                    telemetry,
                    freshTelemetry,
                    previousEngineWarning,
                    incidentPointState.previousCount?.pointsFor(incidentPointTarget.value),
                    remainingFuelLapsState.consumptionLiters,
                ),
            current = telemetry,
            observedAtMs = observedAtMs,
            playStartSound = playStartSound,
            narrationSource = narrationSource,
        )
    }
}
