package kurou.kodriver.feature.acrwindowsnarrator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.stateIn
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_BRAKE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_REMAINING_DISTANCE_METERS_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_STAGE_PROGRESS_DIVISIONS_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_TYRE_PRESSURE_HIGH_THRESHOLD_KPA_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_TYRE_PRESSURE_LOW_THRESHOLD_KPA_DEFAULT
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStageProgressData
import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
import kurou.kodriver.domain.acrwindows.usecase.AcrWindowsNarratorReadoutDecision
import kurou.kodriver.domain.acrwindows.usecase.AcrWindowsNarratorReadoutSettings
import kurou.kodriver.domain.acrwindows.usecase.AcrWindowsNarratorState
import kurou.kodriver.domain.acrwindows.usecase.DetermineAcrWindowsBrakeTemperatureReadoutUseCase
import kurou.kodriver.domain.acrwindows.usecase.DetermineAcrWindowsManualReadoutUseCase
import kurou.kodriver.domain.acrwindows.usecase.DetermineAcrWindowsRemainingDistanceReadoutUseCase
import kurou.kodriver.domain.acrwindows.usecase.DetermineAcrWindowsStageProgressMilestoneUseCase
import kurou.kodriver.domain.acrwindows.usecase.DetermineAcrWindowsTyrePressureReadoutUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsBrakeTemperatureEnabledStatesUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsBrakeTemperatureHighThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsRemainingDistanceThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsStageProgressDivisionsUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsStageProgressUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsTyrePressureEnabledStatesUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsTyrePressureHighThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsTyrePressureLowThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsVehicleUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveResolvedAutoReadoutOrderUseCase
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

internal data class BrakeTemperatureUseCases(
    val observeVehicle: ObserveAcrWindowsVehicleUseCase,
    val observeHighThreshold: ObserveAcrWindowsBrakeTemperatureHighThresholdUseCase,
    val observeEnabledStates: ObserveAcrWindowsBrakeTemperatureEnabledStatesUseCase,
    val determineReadout: DetermineAcrWindowsBrakeTemperatureReadoutUseCase,
)

internal data class TyrePressureUseCases(
    val observeLowThreshold: ObserveAcrWindowsTyrePressureLowThresholdUseCase,
    val observeHighThreshold: ObserveAcrWindowsTyrePressureHighThresholdUseCase,
    val observeEnabledStates: ObserveAcrWindowsTyrePressureEnabledStatesUseCase,
    val determineReadout: DetermineAcrWindowsTyrePressureReadoutUseCase,
)

internal data class RemainingDistanceUseCases(
    val observeStageProgress: ObserveAcrWindowsStageProgressUseCase,
    val observeThreshold: ObserveAcrWindowsRemainingDistanceThresholdUseCase,
    val observeProgressDivisions: ObserveAcrWindowsStageProgressDivisionsUseCase,
    val determineReadout: DetermineAcrWindowsRemainingDistanceReadoutUseCase,
    val determineMilestone: DetermineAcrWindowsStageProgressMilestoneUseCase,
)

/** 自動読み上げ項目ごとの UseCase をまとめたもの。 */
internal data class ReadoutItemUseCases(
    val brakeTemperature: BrakeTemperatureUseCases,
    val tyrePressure: TyrePressureUseCases,
    val remainingDistance: RemainingDistanceUseCases,
)

internal data class ReadoutListUseCases(
    val observeAutoReadoutEnabledStates: ObserveAutoReadoutEnabledStatesUseCase,
    val observeAutoReadoutOrder: ObserveResolvedAutoReadoutOrderUseCase,
    val observeQueueEnabledStates: ObserveQueueEnabledStatesUseCase,
)

internal data class ManualReadoutUseCases(
    val observeRequests: ObserveManualReadoutRequestsUseCase,
    val observeHotkeyPresses: ObserveManualReadoutHotkeyPressesUseCase,
    val observeSets: ObserveManualReadoutSetsUseCase,
    val observeItemRequests: ObserveManualReadoutItemRequestsUseCase,
    val notifyItemSpoken: NotifyManualReadoutItemSpokenUseCase,
    val determineReadout: DetermineAcrWindowsManualReadoutUseCase,
)

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalTime::class)
internal class AcrWindowsNarratorViewModel(
    observeSelectedSimulator: ObserveSelectedSimulatorUseCase,
    readoutListUseCases: ReadoutListUseCases,
    itemUseCases: ReadoutItemUseCases,
    private val manualReadoutUseCases: ManualReadoutUseCases,
    private val eventProcessor: AcrWindowsNarratorEventProcessor,
    private val currentTimeMs: () -> Long = { Clock.System.now().toEpochMilliseconds() },
) : ViewModel() {
    private val brakeTemperatureUseCases = itemUseCases.brakeTemperature
    private val tyrePressureUseCases = itemUseCases.tyrePressure
    private val remainingDistanceUseCases = itemUseCases.remainingDistance

    private val selectedSimulator =
        observeSelectedSimulator().stateIn(viewModelScope, SharingStarted.Eagerly, SELECTED_SIMULATOR_DEFAULT)

    // 一覧と詳細のスイッチを統合する。
    private val enabledStates =
        combine(
            selectedSimulator.flatMapLatest { readoutListUseCases.observeAutoReadoutEnabledStates(it.id) },
            brakeTemperatureUseCases.observeEnabledStates(),
            tyrePressureUseCases.observeEnabledStates(),
        ) { listStates, brakeTemperatureStates, tyrePressureStates ->
            listStates + brakeTemperatureStates + tyrePressureStates
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap<ReadoutItemKey, Boolean>())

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

    private val tyrePressureLowThreshold =
        tyrePressureUseCases
            .observeLowThreshold()
            .stateIn(viewModelScope, SharingStarted.Eagerly, ACR_WINDOWS_TYRE_PRESSURE_LOW_THRESHOLD_KPA_DEFAULT)

    private val tyrePressureHighThreshold =
        tyrePressureUseCases
            .observeHighThreshold()
            .stateIn(viewModelScope, SharingStarted.Eagerly, ACR_WINDOWS_TYRE_PRESSURE_HIGH_THRESHOLD_KPA_DEFAULT)

    private val remainingDistanceThreshold =
        remainingDistanceUseCases
            .observeThreshold()
            .stateIn(viewModelScope, SharingStarted.Eagerly, ACR_WINDOWS_REMAINING_DISTANCE_METERS_DEFAULT)

    private val stageProgressDivisions =
        remainingDistanceUseCases
            .observeProgressDivisions()
            .stateIn(viewModelScope, SharingStarted.Eagerly, ACR_WINDOWS_STAGE_PROGRESS_DIVISIONS_DEFAULT)

    private var narratorState = AcrWindowsNarratorState()

    private fun currentSettings() =
        AcrWindowsNarratorReadoutSettings(
            enabledStates = enabledStates.value,
            brakeTemperatureHighThresholdCelsius = brakeTemperatureHighThreshold.value,
            tyrePressureLowThreshold = tyrePressureLowThreshold.value,
            tyrePressureHighThreshold = tyrePressureHighThreshold.value,
            remainingDistanceMeters = remainingDistanceThreshold.value,
            stageProgressDivisions = stageProgressDivisions.value,
        )

    // 手動読み上げに使う最新の車両データと受信時刻。ACR を離れたら破棄する。
    private var latestVehicle: Pair<AcrWindowsVehicleData, Long>? = null

    // 手動読み上げの残り距離に使う最新のステージ進捗と受信時刻。ACR を離れたら破棄する。
    private var latestStageProgress: Pair<AcrWindowsStageProgressData, Long>? = null

    // シミュレーターの切り替えで処理中・処理待ちの車両データも取り消せるよう、判定と読み上げは flatMapLatest の内側で行う。
    // 参照しないが、初期化時に購読を開始するために保持している。ACR 非選択時はテレメトリを購読しない。
    @Suppress("UnusedPrivateProperty")
    private val vehicleJob =
        selectedSimulator
            .flatMapLatest { simulator ->
                latestVehicle = null
                if (simulator != Simulator.AcrWindows) {
                    // ACR の選択解除で自動読み上げの判定状態を破棄して別セッションへ持ち越さない。
                    narratorState = AcrWindowsNarratorState()
                    emptyFlow()
                } else {
                    brakeTemperatureUseCases.observeVehicle().onEachCapturingErrors { vehicle ->
                        val state = narratorState
                        val settings = currentSettings()
                        val brakeDecision =
                            brakeTemperatureUseCases.determineReadout.determineBrakeTemperatureOverheat(
                                state,
                                vehicle,
                                settings,
                            )
                        val tyreDecision =
                            tyrePressureUseCases.determineReadout
                                .determineTyrePressure(brakeDecision.state, vehicle, settings)
                        val decision = tyreDecision.copy(events = brakeDecision.events + tyreDecision.events)
                        narratorState = decision.state
                        val observedAtMs = currentTimeMs()
                        latestVehicle = vehicle to observedAtMs
                        eventProcessor.processVehicle(
                            vehicle = vehicle,
                            run = AcrWindowsReadoutRun(state, settings, decision, observedAtMs),
                            autoReadoutOrder = autoReadoutOrder.value,
                            queueEnabledStates = queueEnabledStates.value,
                        )
                    }
                }
            }.launchIn(viewModelScope)

    // ステージ進捗は車両データとは別のストリームで届くため、残り距離はここで判定する。ACR 非選択時は購読しない。
    // シミュレーターの切り替えで進行中の処理も取り消せるよう、判定と読み上げは flatMapLatest の内側で行う。
    @Suppress("UnusedPrivateProperty")
    private val stageProgressJob =
        selectedSimulator
            .flatMapLatest { simulator ->
                // 再び ACR を選んだとき、離れる前の進捗を基準にしない。
                eventProcessor.resetStageProgress()
                latestStageProgress = null
                if (simulator != Simulator.AcrWindows) {
                    emptyFlow()
                } else {
                    remainingDistanceUseCases.observeStageProgress().onEachCapturingErrors { progress ->
                        latestStageProgress = progress to currentTimeMs()
                        // メニュー・ポーズ中などの走行距離では判定せず、状態も変えない（走行に戻ると直前の状態から判定する）。
                        if (latestVehicle?.first?.isActive != true) return@onEachCapturingErrors
                        val state = narratorState
                        val settings = currentSettings()
                        // 区切りの判定は前回の走行距離を使うため、それを更新する残り距離の判定より先に行う。
                        val milestone =
                            remainingDistanceUseCases.determineMilestone.determineStageProgress(
                                state,
                                progress,
                                settings,
                            )
                        val remaining =
                            remainingDistanceUseCases.determineReadout.determineRemainingDistance(
                                milestone.state,
                                progress,
                                settings,
                            )
                        // 同じサンプルで両方が成立したときは、残り距離を先に読む（キューが無効だと後のイベントは捨てられるため）。
                        val decision =
                            AcrWindowsNarratorReadoutDecision(remaining.state, remaining.events + milestone.events)
                        narratorState = decision.state
                        eventProcessor.processStageProgress(
                            progress = progress,
                            run = AcrWindowsReadoutRun(state, settings, decision, currentTimeMs()),
                            autoReadoutOrder = autoReadoutOrder.value,
                            queueEnabledStates = queueEnabledStates.value,
                        )
                    }
                }
            }.launchIn(viewModelScope)

    // 一覧の再生ボタンとホットキーから届くセット単位の依頼。
    @Suppress("UnusedPrivateProperty")
    private val manualReadoutRequestJob =
        mergeManualReadoutRequests(
            manualReadoutUseCases.observeRequests(),
            manualReadoutUseCases.observeHotkeyPresses(),
        ).onEachCapturingErrors { request ->
            if (request.simulator == Simulator.AcrWindows) {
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
                if (request.simulator == Simulator.AcrWindows) {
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
        if (selectedSimulator.value != Simulator.AcrWindows) return false
        val observedAtMs = currentTimeMs()
        val vehicle =
            latestVehicle
                ?.takeIf { (_, receivedAtMs) -> observedAtMs - receivedAtMs <= NARRATOR_CURRENT_VALUE_MAX_AGE_MS }
                ?.first
        val stageProgress =
            latestStageProgress
                ?.takeIf { (_, receivedAtMs) -> observedAtMs - receivedAtMs <= NARRATOR_CURRENT_VALUE_MAX_AGE_MS }
                ?.first
        return eventProcessor.processManualReadout(
            event = manualReadoutUseCases.determineReadout.determineManualReadout(set, vehicle, stageProgress),
            vehicle = vehicle,
            stageProgress = stageProgress,
            observedAtMs = observedAtMs,
            playStartSound = playStartSound,
            narrationSource = narrationSource,
        )
    }
}
