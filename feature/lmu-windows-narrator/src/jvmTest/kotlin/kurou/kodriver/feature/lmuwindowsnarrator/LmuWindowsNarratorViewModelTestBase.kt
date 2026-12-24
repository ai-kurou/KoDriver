@file:Suppress("TooManyFunctions", "LargeClass")

package kurou.kodriver.feature.lmuwindowsnarrator

import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.consumeEach
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.autoreadout.repository.AutoReadoutPreferencesRepository
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutOrderUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveResolvedAutoReadoutOrderUseCase
import kurou.kodriver.domain.autoreadout.usecase.ResolveAutoReadoutOrderUseCase
import kurou.kodriver.domain.debug.model.DebugReadoutRequest
import kurou.kodriver.domain.debug.repository.DebugReadoutRequestRepository
import kurou.kodriver.domain.debug.usecase.ObserveDebugReadoutRequestUseCase
import kurou.kodriver.domain.engine.LmuWindowsMyBestLap
import kurou.kodriver.domain.engine.LmuWindowsOverheating
import kurou.kodriver.domain.engine.LmuWindowsPartDetached
import kurou.kodriver.domain.engine.LmuWindowsPitTimingWarning
import kurou.kodriver.domain.engine.LmuWindowsRemainingFuelWarning
import kurou.kodriver.domain.engine.LmuWindowsRemainingVirtualEnergyWarning
import kurou.kodriver.domain.engine.LmuWindowsTyreCold
import kurou.kodriver.domain.engine.LmuWindowsTyreDetached
import kurou.kodriver.domain.engine.LmuWindowsTyreOverheat
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.engine.TextToSpeechEngine
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_MY_BEST_LAP_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_TYRE_WEAR_THRESHOLD_PERCENTAGE_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_APPROACH_LATERAL_THRESHOLD_METERS_MAX
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_APPROACH_LONGITUDINAL_THRESHOLD_METERS_MAX
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_APPROACH_SUSTAINED_DURATION_SECONDS_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsBrakeTemperatureData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsBrakeWearData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsClassCarGapData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsEngineData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFfbClippingData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFuelData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFuelUnit
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsInputsData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsNearbyVehicleData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsNearbyVehiclesData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsRaceFlagsData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTelemetryData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTimingData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreCarcassTemperatureData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreDetachedData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreWearData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreWearRatio
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVehicleApproachData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVehicleClassData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVehicleDamageData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVehicleData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVirtualEnergyData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVirtualEnergyRatio
import kurou.kodriver.domain.lmuwindows.model.PitTimingSource
import kurou.kodriver.domain.lmuwindows.model.PrimaryFlag
import kurou.kodriver.domain.lmuwindows.model.SectorFlagState
import kurou.kodriver.domain.lmuwindows.model.SessionPhase
import kurou.kodriver.domain.lmuwindows.model.SessionYellowFlagState
import kurou.kodriver.domain.lmuwindows.model.formatLmuWindowsMyBestLapReadoutText
import kurou.kodriver.domain.lmuwindows.model.lmuWindowsAllVehicleClasses
import kurou.kodriver.domain.lmuwindows.model.lmuWindowsVehicleClassBrakeTemperatureHighThresholdCelsiusDefault
import kurou.kodriver.domain.lmuwindows.model.lmuWindowsVehicleClassBrakeWearLowThresholdPercentDefault
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsBrakeTemperatureRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsBrakeWearRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsClassCarGapRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsFfbClippingRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsFlagPreferencesRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsFlagRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsPitTimingPreferencesRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsRemainingFuelPreferencesRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsRemainingVirtualEnergyPreferencesRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsTyreCarcassTemperatureRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsTyreDetachedRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsTyreTemperaturePreferencesRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsTyreWearPreferencesRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsTyreWearRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsVehicleApproachPreferencesRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsVehicleApproachRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsVehicleApproachThresholdsPreferencesRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsVehicleClassBrakeTemperaturePreferencesRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsVehicleClassBrakeWearPreferencesRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsVehicleClassRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsVehicleClassTyreTemperaturePreferencesRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsVehicleDamagePreferencesRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsVehicleDamageRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsVirtualEnergyRepository
import kurou.kodriver.domain.lmuwindows.usecase.DetermineLmuWindowsBrakeReadoutUseCase
import kurou.kodriver.domain.lmuwindows.usecase.DetermineLmuWindowsFfbClippingReadoutUseCase
import kurou.kodriver.domain.lmuwindows.usecase.DetermineLmuWindowsFuelReadoutUseCase
import kurou.kodriver.domain.lmuwindows.usecase.DetermineLmuWindowsManualReadoutUseCase
import kurou.kodriver.domain.lmuwindows.usecase.DetermineLmuWindowsMyBestLapReadoutUseCase
import kurou.kodriver.domain.lmuwindows.usecase.DetermineLmuWindowsPitTimingReadoutUseCase
import kurou.kodriver.domain.lmuwindows.usecase.DetermineLmuWindowsRaceFlagReadoutUseCase
import kurou.kodriver.domain.lmuwindows.usecase.DetermineLmuWindowsTyreReadoutUseCase
import kurou.kodriver.domain.lmuwindows.usecase.DetermineLmuWindowsVehicleReadoutUseCase
import kurou.kodriver.domain.lmuwindows.usecase.DetermineLmuWindowsVirtualEnergyReadoutUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsBrakeTemperatureUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsBrakeWearRemainingUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsClassCarGapUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsFfbClippingUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsFlagEnabledStatesUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsFuelUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsPitTimingEnabledStatesUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsPitTimingFuelLapsUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsPitTimingTyreWearLapsUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsPitTimingVirtualEnergyLapsUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsRaceFlagsUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsRemainingFuelThresholdPercentageUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsRemainingVirtualEnergyThresholdPercentageUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsTyreCarcassTemperatureUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsTyreDetachedUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsTyreTemperatureEnabledStatesUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsTyreTemperatureLowWarningPhasesUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsTyreWearThresholdPercentageUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsTyreWearUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVehicleApproachEnabledStatesUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVehicleApproachSkipFirstLapUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVehicleApproachSustainedDurationUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVehicleApproachUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVehicleClassBrakeTemperatureHighThresholdUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVehicleClassBrakeWearLowThresholdUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVehicleClassTyreTemperatureHighThresholdUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVehicleClassUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVehicleDamageEnabledStatesUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVehicleDamageUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVirtualEnergyUseCase
import kurou.kodriver.domain.manualreadout.model.ManualReadoutItemRequest
import kurou.kodriver.domain.manualreadout.model.ManualReadoutRequest
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutHotkeyRepository
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutItemRequestRepository
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutItemSpokenRepository
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutRequestRepository
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutSetPreferencesRepository
import kurou.kodriver.domain.manualreadout.usecase.NotifyManualReadoutItemSpokenUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutHotkeyPressesUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutItemRequestsUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutRequestsUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutSetsUseCase
import kurou.kodriver.domain.model.BrakeThicknessMeters
import kurou.kodriver.domain.model.Celsius
import kurou.kodriver.domain.model.CelsiusReading
import kurou.kodriver.domain.model.LateralDistanceMeters
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.model.registerLmuWindowsReadoutItemKeys
import kurou.kodriver.domain.repository.QueuePreferencesRepository
import kurou.kodriver.domain.repository.SimulatorPreferencesRepository
import kurou.kodriver.domain.telemetrylog.model.NarrationOutcome
import kurou.kodriver.domain.telemetrylog.model.NarrationSource
import kurou.kodriver.domain.telemetrylog.model.NewTelemetryLog
import kurou.kodriver.domain.telemetrylog.model.TelemetryLog
import kurou.kodriver.domain.telemetrylog.repository.TelemetryLogRepository
import kurou.kodriver.domain.telemetrylog.usecase.SaveTelemetryLogUseCase
import kurou.kodriver.domain.usecase.ObserveQueueEnabledStatesUseCase
import kurou.kodriver.domain.usecase.ObserveSelectedSimulatorUseCase
import kotlin.test.AfterTest
import kotlin.test.BeforeTest

private const val TELEMETRY_BUFFER_CAPACITY = 64

/** LMU Narrator の ViewModel テストが共有する準備処理（モック・スタブ・テストデータ生成）。 */
@OptIn(ExperimentalCoroutinesApi::class)
internal abstract class LmuWindowsNarratorViewModelTestBase {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerLmuWindowsReadoutItemKeys()
    }

    protected val debugRequests = MutableSharedFlow<DebugReadoutRequest>()
    protected val debugRequestRepository: DebugReadoutRequestRepository = mockk()

    protected val testDispatcher = UnconfinedTestDispatcher()

    // 本番の telemetryStream は共有メモリ由来で複数購読できるため、テストでもチャンネルの値を全購読者へ配る。
    protected val telemetryForwarderScope = CoroutineScope(SupervisorJob() + testDispatcher)

    /** 判定時に解決済みの文言を持つ状態で TTS エンジンへ渡される残量警告。 */
    protected val resolvedFuelWarning =
        LmuWindowsRemainingFuelWarning(
            percentage = 20,
            resolvedText = LmuWindowsRemainingFuelWarning(20).narratedText,
        )

    protected val resolvedWarning =
        LmuWindowsRemainingVirtualEnergyWarning(
            percentage = 50,
            resolvedText = LmuWindowsRemainingVirtualEnergyWarning(50).narratedText,
        )

    protected val vehicleApproachRepository: LmuWindowsVehicleApproachRepository = mockk(relaxUnitFun = true)

    protected val lmuWindowsRepository: LmuWindowsRepository = mockk(relaxUnitFun = true)

    protected val vehicleApproachPreferencesRepository: LmuWindowsVehicleApproachPreferencesRepository =
        mockk(relaxUnitFun = true)

    protected val vehicleApproachThresholdsPreferencesRepository:
        LmuWindowsVehicleApproachThresholdsPreferencesRepository = mockk(relaxUnitFun = true)

    protected val vehicleDamageRepository: LmuWindowsVehicleDamageRepository = mockk(relaxUnitFun = true)

    protected val vehicleDamagePreferencesRepository: LmuWindowsVehicleDamagePreferencesRepository =
        mockk(relaxUnitFun = true)

    protected val tyreDetachedRepository: LmuWindowsTyreDetachedRepository = mockk(relaxUnitFun = true)

    protected val simulatorPreferencesRepository: SimulatorPreferencesRepository = mockk(relaxUnitFun = true)

    protected val autoReadoutPreferencesRepository: AutoReadoutPreferencesRepository = mockk(relaxUnitFun = true)

    protected val flagRepository: LmuWindowsFlagRepository = mockk(relaxUnitFun = true)

    protected val flagPreferencesRepository: LmuWindowsFlagPreferencesRepository = mockk(relaxUnitFun = true)

    protected val tyreCarcassTemperatureRepository: LmuWindowsTyreCarcassTemperatureRepository =
        mockk(relaxUnitFun = true)

    protected val tyreTemperaturePreferencesRepository: LmuWindowsTyreTemperaturePreferencesRepository =
        mockk(relaxUnitFun = true)

    protected val vehicleClassTyreTemperaturePreferencesRepository:
        LmuWindowsVehicleClassTyreTemperaturePreferencesRepository = mockk(relaxUnitFun = true)

    protected val vehicleClassRepository: LmuWindowsVehicleClassRepository = mockk(relaxUnitFun = true)

    protected val tyreWearRepository: LmuWindowsTyreWearRepository = mockk(relaxUnitFun = true)

    protected val tyreWearPreferencesRepository: LmuWindowsTyreWearPreferencesRepository = mockk(relaxUnitFun = true)

    protected val brakeTemperatureRepository: LmuWindowsBrakeTemperatureRepository = mockk(relaxUnitFun = true)

    protected val vehicleClassBrakeTemperaturePreferencesRepository:
        LmuWindowsVehicleClassBrakeTemperaturePreferencesRepository = mockk(relaxUnitFun = true)

    protected val brakeWearRepository: LmuWindowsBrakeWearRepository = mockk(relaxUnitFun = true)

    protected val classCarGapRepository: LmuWindowsClassCarGapRepository = mockk(relaxUnitFun = true)

    protected val ffbClippingRepository: LmuWindowsFfbClippingRepository = mockk(relaxUnitFun = true)

    protected val vehicleClassBrakeWearPreferencesRepository:
        LmuWindowsVehicleClassBrakeWearPreferencesRepository = mockk(relaxUnitFun = true)

    protected val manualHotkeyRepository: ManualReadoutHotkeyRepository = mockk()
    protected val manualRequestRepository: ManualReadoutRequestRepository = mockk()
    protected val manualItemRequestRepository: ManualReadoutItemRequestRepository = mockk()
    protected val notifiedSpoken = mutableListOf<ManualReadoutItemRequest>()
    protected val manualItemSpokenRepository =
        object : ManualReadoutItemSpokenRepository {
            override fun observeSpoken(): Flow<ManualReadoutItemRequest> = emptyFlow()

            override suspend fun notifySpoken(request: ManualReadoutItemRequest) {
                notifiedSpoken.add(request)
            }
        }
    protected val manualSetRepository: ManualReadoutSetPreferencesRepository = mockk()

    protected val virtualEnergyRepository: LmuWindowsVirtualEnergyRepository = mockk(relaxUnitFun = true)

    protected val remainingVirtualEnergyPreferencesRepository: LmuWindowsRemainingVirtualEnergyPreferencesRepository =
        mockk(relaxUnitFun = true)

    protected val remainingFuelPreferencesRepository: LmuWindowsRemainingFuelPreferencesRepository =
        mockk(relaxUnitFun = true)

    protected val pitTimingPreferencesRepository: LmuWindowsPitTimingPreferencesRepository = mockk(relaxUnitFun = true)

    protected val telemetryLogRepository: TelemetryLogRepository = mockk(relaxUnitFun = true)

    protected val queuePreferencesRepository: QueuePreferencesRepository = mockk(relaxUnitFun = true)

    protected val ttsEngine: TextToSpeechEngine = mockk(relaxUnitFun = true)

    protected val priorityAwareTts: TextToSpeechEngine = mockk(relaxUnitFun = true)

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        telemetryForwarderScope.cancel()
        Dispatchers.resetMain()
    }

    @Suppress("LongParameterList")
    protected fun stubRepositories(
        vehicleApproachChannel: Channel<LmuWindowsVehicleApproachData>,
        flagChannel: Channel<LmuWindowsRaceFlagsData>,
        damageChannel: Channel<LmuWindowsVehicleDamageData>,
        tyreDetachedChannel: Channel<LmuWindowsTyreDetachedData>,
        telemetryChannel: Channel<LmuWindowsTelemetryData>,
        tyreTemperatureChannel: Channel<LmuWindowsTyreCarcassTemperatureData>,
        tyreWearChannel: Channel<LmuWindowsTyreWearData>,
        brakeTemperatureChannel: Channel<LmuWindowsBrakeTemperatureData>,
        brakeWearChannel: Channel<LmuWindowsBrakeWearData?>,
        classCarGapChannel: Channel<LmuWindowsClassCarGapData>,
        ffbClippingChannel: Channel<LmuWindowsFfbClippingData>,
        remainingVirtualEnergyChannel: Channel<LmuWindowsVirtualEnergyData>,
        enabledOverrides: Map<ReadoutItemKey, Boolean>,
        flagEnabledOverrides: Map<ReadoutItemKey, Boolean>,
        vehicleDamageEnabledOverrides: Map<ReadoutItemKey, Boolean>,
        orderOverride: List<ReadoutItemKey>,
        skipFirstLap: Boolean,
        startReadoutEnabled: Boolean,
        sustainedReadoutEnabled: Boolean,
        sustainedApproachDurationSeconds: Int,
        tyreTemperatureHighThreshold: Int,
        vehicleClass: LmuWindowsVehicleClassData,
        tyreTemperatureHighThresholdByVehicleClass: Map<LmuWindowsVehicleClassData, Int>?,
        tyreTemperatureOverheatWarningEnabled: Boolean,
        tyreTemperatureLowWarningEnabled: Boolean,
        tyreTemperatureLowWarningPhasesOverride: Map<SessionPhase, Boolean>,
        tyreWearThresholdPercentage: Int,
        remainingVirtualEnergyThresholdPercentage: Int,
        remainingFuelThresholdPercentage: Int,
        pitTimingVirtualEnergyLapsThreshold: Int,
        pitTimingTyreWearLapsThreshold: Int,
        simulator: Simulator,
        queueEnabledOverrides: Map<ReadoutItemKey, Boolean> = emptyMap(),
        pitTimingEnabledOverrides: Map<ReadoutItemKey, Boolean> = emptyMap(),
        vehicleClassStream: Flow<LmuWindowsVehicleClassData>? = null,
    ) {
        every { vehicleApproachRepository.nearbyVehiclesStream() } returns
            vehicleApproachChannel.receiveAsFlow().map { it.toNearbyVehicles() }
        every { vehicleApproachThresholdsPreferencesRepository.observeLongitudinalThresholdMeters() } returns
            flowOf(LMU_WINDOWS_VEHICLE_APPROACH_LONGITUDINAL_THRESHOLD_METERS_MAX)
        every { vehicleApproachThresholdsPreferencesRepository.observeLateralThresholdMeters() } returns
            flowOf(LMU_WINDOWS_VEHICLE_APPROACH_LATERAL_THRESHOLD_METERS_MAX)
        val telemetryShared =
            MutableSharedFlow<LmuWindowsTelemetryData>(extraBufferCapacity = TELEMETRY_BUFFER_CAPACITY)
        telemetryForwarderScope.launch { telemetryChannel.consumeEach { telemetryShared.emit(it) } }
        every { lmuWindowsRepository.telemetryStream() } returns telemetryShared
        every { vehicleApproachPreferencesRepository.observeSkipFirstLap() } returns MutableStateFlow(skipFirstLap)
        every { vehicleApproachPreferencesRepository.observeEnabledStates() } returns
            MutableStateFlow(
                mapOf(
                    LmuWindowsReadoutItemKey.VehicleApproach.StartReadout to startReadoutEnabled,
                    LmuWindowsReadoutItemKey.VehicleApproach.Sustained to sustainedReadoutEnabled,
                ),
            )
        every { vehicleApproachThresholdsPreferencesRepository.observeSustainedApproachDurationSeconds() } returns
            MutableStateFlow(sustainedApproachDurationSeconds)
        every { vehicleDamageRepository.vehicleDamageStream() } returns damageChannel.receiveAsFlow()
        every { vehicleDamagePreferencesRepository.observeEnabledStates() } returns
            MutableStateFlow(vehicleDamageEnabledOverrides)
        every { tyreDetachedRepository.tyreDetachedStream() } returns tyreDetachedChannel.receiveAsFlow()
        every { simulatorPreferencesRepository.selectedSimulator() } returns MutableStateFlow(simulator)
        every { autoReadoutPreferencesRepository.observeAutoReadoutEnabledStates(Simulator.LmuWindows.id) } returns
            MutableStateFlow(enabledOverrides)
        every { autoReadoutPreferencesRepository.observeAutoReadoutOrder(Simulator.LmuWindows.id) } returns
            MutableStateFlow(orderOverride)
        // シミュレーター切り替えのテスト用に、LMU 以外の購読も解決できるようにする
        every { autoReadoutPreferencesRepository.observeAutoReadoutEnabledStates(Simulator.Gt7Ps5.id) } returns
            MutableStateFlow(emptyMap())
        every { autoReadoutPreferencesRepository.observeAutoReadoutOrder(Simulator.Gt7Ps5.id) } returns
            MutableStateFlow(orderOverride)
        every { flagRepository.flagStream() } returns flagChannel.receiveAsFlow()
        every { flagPreferencesRepository.observeFlagEnabledStates() } returns MutableStateFlow(flagEnabledOverrides)
        every { tyreCarcassTemperatureRepository.tyreCarcassTemperatureStream() } returns
            tyreTemperatureChannel.receiveAsFlow()
        every { vehicleClassTyreTemperaturePreferencesRepository.observeHighThresholdCelsius() } returns
            MutableStateFlow(
                tyreTemperatureHighThresholdByVehicleClass?.mapValues { Celsius(it.value) }
                    ?: lmuWindowsAllVehicleClasses.associateWith { Celsius(tyreTemperatureHighThreshold) },
            )
        every { vehicleClassRepository.vehicleClassStream() } returns
            (vehicleClassStream ?: MutableStateFlow(vehicleClass))
        every { tyreTemperaturePreferencesRepository.observeEnabledStates() } returns
            MutableStateFlow(
                mapOf(
                    LmuWindowsReadoutItemKey.TyreTemperature.OverheatWarning to tyreTemperatureOverheatWarningEnabled,
                    LmuWindowsReadoutItemKey.TyreTemperature.LowWarning to tyreTemperatureLowWarningEnabled,
                ),
            )
        every { tyreTemperaturePreferencesRepository.observeLowWarningPhases() } returns
            MutableStateFlow(tyreTemperatureLowWarningPhasesOverride)
        every { tyreWearRepository.tyreWearStream() } returns tyreWearChannel.receiveAsFlow()
        every { tyreWearPreferencesRepository.observeThresholdPercentage() } returns
            MutableStateFlow(tyreWearThresholdPercentage)
        every { brakeTemperatureRepository.brakeTemperatureStream() } returns brakeTemperatureChannel.receiveAsFlow()
        every { vehicleClassBrakeTemperaturePreferencesRepository.observeHighThresholdCelsius() } returns
            MutableStateFlow(
                lmuWindowsAllVehicleClasses.associateWith {
                    lmuWindowsVehicleClassBrakeTemperatureHighThresholdCelsiusDefault(it)
                },
            )
        every { brakeWearRepository.brakeWearStream() } returns brakeWearChannel.receiveAsFlow()
        every { classCarGapRepository.classCarGapStream() } returns classCarGapChannel.receiveAsFlow()
        every { ffbClippingRepository.ffbClippingStream() } returns ffbClippingChannel.receiveAsFlow()
        every { vehicleClassBrakeWearPreferencesRepository.observeLowThresholdPercent() } returns
            MutableStateFlow(
                lmuWindowsAllVehicleClasses.associateWith {
                    lmuWindowsVehicleClassBrakeWearLowThresholdPercentDefault(it)
                },
            )
        every { virtualEnergyRepository.virtualEnergyStream() } returns
            remainingVirtualEnergyChannel.receiveAsFlow()
        every { remainingVirtualEnergyPreferencesRepository.observeThresholdPercentage() } returns
            MutableStateFlow(remainingVirtualEnergyThresholdPercentage)
        every { remainingFuelPreferencesRepository.observeThresholdPercentage() } returns
            MutableStateFlow(remainingFuelThresholdPercentage)
        every { pitTimingPreferencesRepository.observeVirtualEnergyLaps() } returns
            MutableStateFlow(pitTimingVirtualEnergyLapsThreshold)
        every { pitTimingPreferencesRepository.observeTyreWearLaps() } returns
            MutableStateFlow(pitTimingTyreWearLapsThreshold)
        every { pitTimingPreferencesRepository.observeFuelLaps() } returns MutableStateFlow(3)
        every { pitTimingPreferencesRepository.observeEnabledStates() } returns
            MutableStateFlow(pitTimingEnabledOverrides)
        every { queuePreferencesRepository.observeQueueEnabledStates() } returns
            MutableStateFlow(queueEnabledOverrides)
    }

    @Suppress("LongParameterList", "LongMethod")
    protected fun createViewModel(
        vehicleApproachChannel: Channel<LmuWindowsVehicleApproachData> = Channel(Channel.UNLIMITED),
        flagChannel: Channel<LmuWindowsRaceFlagsData> = Channel(Channel.UNLIMITED),
        damageChannel: Channel<LmuWindowsVehicleDamageData> = Channel(Channel.UNLIMITED),
        tyreDetachedChannel: Channel<LmuWindowsTyreDetachedData> = Channel(Channel.UNLIMITED),
        telemetryChannel: Channel<LmuWindowsTelemetryData> = Channel(Channel.UNLIMITED),
        tyreTemperatureChannel: Channel<LmuWindowsTyreCarcassTemperatureData> = Channel(Channel.UNLIMITED),
        tyreWearChannel: Channel<LmuWindowsTyreWearData> = Channel(Channel.UNLIMITED),
        brakeTemperatureChannel: Channel<LmuWindowsBrakeTemperatureData> = Channel(Channel.UNLIMITED),
        brakeWearChannel: Channel<LmuWindowsBrakeWearData?> = Channel(Channel.UNLIMITED),
        classCarGapChannel: Channel<LmuWindowsClassCarGapData> = Channel(Channel.UNLIMITED),
        ffbClippingChannel: Channel<LmuWindowsFfbClippingData> = Channel(Channel.UNLIMITED),
        remainingVirtualEnergyChannel: Channel<LmuWindowsVirtualEnergyData> = Channel(Channel.UNLIMITED),
        manualRequestChannel: Channel<ManualReadoutRequest> = Channel(Channel.UNLIMITED),
        manualItemRequestChannel: Channel<ManualReadoutItemRequest> = Channel(Channel.UNLIMITED),
        manualHotkeyChannel: Channel<ManualReadoutRequest> = Channel(Channel.UNLIMITED),
        manualSets: List<ManualReadoutSet> =
            listOf(ManualReadoutSet("set-1", listOf(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root.value))),
        ttsEngine: TextToSpeechEngine,
        enabledOverrides: Map<ReadoutItemKey, Boolean> = emptyMap(),
        flagEnabledOverrides: Map<ReadoutItemKey, Boolean> = emptyMap(),
        vehicleDamageEnabledOverrides: Map<ReadoutItemKey, Boolean> = emptyMap(),
        orderOverride: List<ReadoutItemKey> =
            listOf(
                LmuWindowsReadoutItemKey.Flag.Root,
                LmuWindowsReadoutItemKey.VehicleApproach.Root,
            ),
        skipFirstLap: Boolean = false,
        startReadoutEnabled: Boolean = true,
        sustainedReadoutEnabled: Boolean = true,
        sustainedApproachDurationSeconds: Int = LMU_WINDOWS_VEHICLE_APPROACH_SUSTAINED_DURATION_SECONDS_DEFAULT,
        tyreOverheatReadoutText: String? = "タイヤを冷やして",
        tyreColdReadoutText: String? = "タイヤを温めて",
        myBestLapReadoutText: String? = LMU_WINDOWS_MY_BEST_LAP_READOUT_TEXT_DEFAULT,
        overheatReadoutText: String? = "オーバーヒート",
        partDetachedReadoutText: String? = "部品脱落",
        tyreDetachedReadoutText: String? = "タイヤ脱落",
        tyreTemperatureHighThreshold: Int = 90,
        vehicleClass: LmuWindowsVehicleClassData = LmuWindowsVehicleClassData.Hypercar,
        tyreTemperatureHighThresholdByVehicleClass: Map<LmuWindowsVehicleClassData, Int>? = null,
        tyreTemperatureOverheatWarningEnabled: Boolean = true,
        tyreTemperatureLowWarningEnabled: Boolean = true,
        tyreTemperatureLowWarningPhasesOverride: Map<SessionPhase, Boolean> = emptyMap(),
        tyreWearThresholdPercentage: Int = LMU_WINDOWS_TYRE_WEAR_THRESHOLD_PERCENTAGE_DEFAULT,
        remainingVirtualEnergyThresholdPercentage: Int = 30,
        remainingFuelThresholdPercentage: Int = 20,
        pitTimingVirtualEnergyLapsThreshold: Int = 3,
        pitTimingTyreWearLapsThreshold: Int = 3,
        simulator: Simulator = Simulator.LmuWindows,
        selectedSimulatorFlow: MutableStateFlow<Simulator>? = null,
        currentTimeMs: () -> Long = { 0L },
        queueEnabledOverrides: Map<ReadoutItemKey, Boolean> = emptyMap(),
        pitTimingEnabledOverrides: Map<ReadoutItemKey, Boolean> = emptyMap(),
        readoutTextOverride: (suspend (SpeechEvent) -> String?)? = null,
        vehicleClassStream: Flow<LmuWindowsVehicleClassData>? = null,
    ): LmuWindowsNarratorViewModel {
        stubRepositories(
            vehicleApproachChannel = vehicleApproachChannel,
            flagChannel = flagChannel,
            damageChannel = damageChannel,
            tyreDetachedChannel = tyreDetachedChannel,
            telemetryChannel = telemetryChannel,
            tyreTemperatureChannel = tyreTemperatureChannel,
            tyreWearChannel = tyreWearChannel,
            brakeTemperatureChannel = brakeTemperatureChannel,
            brakeWearChannel = brakeWearChannel,
            classCarGapChannel = classCarGapChannel,
            ffbClippingChannel = ffbClippingChannel,
            remainingVirtualEnergyChannel = remainingVirtualEnergyChannel,
            enabledOverrides = enabledOverrides,
            flagEnabledOverrides = flagEnabledOverrides,
            vehicleDamageEnabledOverrides = vehicleDamageEnabledOverrides,
            orderOverride = orderOverride,
            skipFirstLap = skipFirstLap,
            startReadoutEnabled = startReadoutEnabled,
            sustainedReadoutEnabled = sustainedReadoutEnabled,
            sustainedApproachDurationSeconds = sustainedApproachDurationSeconds,
            tyreTemperatureHighThreshold = tyreTemperatureHighThreshold,
            vehicleClass = vehicleClass,
            tyreTemperatureHighThresholdByVehicleClass = tyreTemperatureHighThresholdByVehicleClass,
            tyreTemperatureOverheatWarningEnabled = tyreTemperatureOverheatWarningEnabled,
            tyreTemperatureLowWarningEnabled = tyreTemperatureLowWarningEnabled,
            tyreTemperatureLowWarningPhasesOverride = tyreTemperatureLowWarningPhasesOverride,
            tyreWearThresholdPercentage = tyreWearThresholdPercentage,
            remainingVirtualEnergyThresholdPercentage = remainingVirtualEnergyThresholdPercentage,
            remainingFuelThresholdPercentage = remainingFuelThresholdPercentage,
            pitTimingVirtualEnergyLapsThreshold = pitTimingVirtualEnergyLapsThreshold,
            pitTimingTyreWearLapsThreshold = pitTimingTyreWearLapsThreshold,
            simulator = simulator,
            queueEnabledOverrides = queueEnabledOverrides,
            pitTimingEnabledOverrides = pitTimingEnabledOverrides,
            vehicleClassStream = vehicleClassStream,
        )

        selectedSimulatorFlow?.let {
            every { simulatorPreferencesRepository.selectedSimulator() } returns it
        }
        every { manualHotkeyRepository.pressStream() } returns manualHotkeyChannel.receiveAsFlow()
        every { manualRequestRepository.observeRequests() } returns manualRequestChannel.receiveAsFlow()
        every { manualItemRequestRepository.observeRequests() } returns manualItemRequestChannel.receiveAsFlow()
        every { manualSetRepository.observeSets() } returns flowOf(manualSets)

        every { debugRequestRepository.observeRequests() } returns debugRequests
        return LmuWindowsNarratorViewModel(
            observeDebugReadoutRequest = ObserveDebugReadoutRequestUseCase(debugRequestRepository),
            vehicleApproachUseCases =
                VehicleApproachUseCases(
                    observeVehicleApproach =
                        ObserveLmuWindowsVehicleApproachUseCase(
                            vehicleApproachRepository,
                            vehicleApproachThresholdsPreferencesRepository,
                        ),
                    observeLmuWindows = ObserveLmuWindowsUseCase(lmuWindowsRepository),
                    observeSkipFirstLap =
                        ObserveLmuWindowsVehicleApproachSkipFirstLapUseCase(
                            vehicleApproachPreferencesRepository,
                        ),
                    observeEnabledStates =
                        ObserveLmuWindowsVehicleApproachEnabledStatesUseCase(
                            vehicleApproachPreferencesRepository,
                        ),
                    observeSustainedApproachDuration =
                        ObserveLmuWindowsVehicleApproachSustainedDurationUseCase(
                            vehicleApproachThresholdsPreferencesRepository,
                        ),
                ),
            vehicleDamageUseCases =
                VehicleDamageUseCases(
                    observeVehicleDamage = ObserveLmuWindowsVehicleDamageUseCase(vehicleDamageRepository),
                    observeVehicleDamageEnabledStates =
                        ObserveLmuWindowsVehicleDamageEnabledStatesUseCase(
                            vehicleDamagePreferencesRepository,
                        ),
                ),
            tyreDetachedUseCases =
                TyreDetachedUseCases(ObserveLmuWindowsTyreDetachedUseCase(tyreDetachedRepository)),
            simulatorUseCases =
                SimulatorUseCases(ObserveSelectedSimulatorUseCase(simulatorPreferencesRepository)),
            readoutListUseCases =
                ReadoutListUseCases(
                    observeAutoReadoutEnabledStates =
                        ObserveAutoReadoutEnabledStatesUseCase(autoReadoutPreferencesRepository),
                    observeAutoReadoutOrder =
                        ObserveResolvedAutoReadoutOrderUseCase(
                            ObserveAutoReadoutOrderUseCase(autoReadoutPreferencesRepository),
                            ResolveAutoReadoutOrderUseCase(),
                        ),
                    observeQueueEnabledStates = ObserveQueueEnabledStatesUseCase(queuePreferencesRepository),
                ),
            flagUseCases =
                FlagUseCases(
                    observeRaceFlags = ObserveLmuWindowsRaceFlagsUseCase(flagRepository),
                    observeFlagEnabledStates = ObserveLmuWindowsFlagEnabledStatesUseCase(flagPreferencesRepository),
                ),
            tyreTemperatureUseCases =
                TyreTemperatureUseCases(
                    observeTyreCarcassTemperature =
                        ObserveLmuWindowsTyreCarcassTemperatureUseCase(
                            tyreCarcassTemperatureRepository,
                        ),
                    observeVehicleClassHighThreshold =
                        ObserveLmuWindowsVehicleClassTyreTemperatureHighThresholdUseCase(
                            vehicleClassTyreTemperaturePreferencesRepository,
                        ),
                    observeVehicleClass = ObserveLmuWindowsVehicleClassUseCase(vehicleClassRepository),
                    observeTyreTemperatureEnabledStates =
                        ObserveLmuWindowsTyreTemperatureEnabledStatesUseCase(
                            tyreTemperaturePreferencesRepository,
                        ),
                    observeLowWarningPhases =
                        ObserveLmuWindowsTyreTemperatureLowWarningPhasesUseCase(
                            tyreTemperaturePreferencesRepository,
                        ),
                ),
            tyreWearUseCases =
                TyreWearUseCases(
                    observeTyreWear = ObserveLmuWindowsTyreWearUseCase(tyreWearRepository),
                    observeThresholdPercentage =
                        ObserveLmuWindowsTyreWearThresholdPercentageUseCase(
                            tyreWearPreferencesRepository,
                        ),
                ),
            brakeTemperatureUseCases =
                BrakeTemperatureUseCases(
                    observeBrakeTemperature = ObserveLmuWindowsBrakeTemperatureUseCase(brakeTemperatureRepository),
                    observeVehicleClassHighThreshold =
                        ObserveLmuWindowsVehicleClassBrakeTemperatureHighThresholdUseCase(
                            vehicleClassBrakeTemperaturePreferencesRepository,
                        ),
                ),
            brakeWearUseCases =
                BrakeWearUseCases(
                    observeBrakeWear =
                        ObserveLmuWindowsBrakeWearRemainingUseCase(brakeWearRepository, vehicleClassRepository),
                    observeVehicleClassLowThreshold =
                        ObserveLmuWindowsVehicleClassBrakeWearLowThresholdUseCase(
                            vehicleClassBrakeWearPreferencesRepository,
                        ),
                ),
            remainingVirtualEnergyUseCases =
                RemainingVirtualEnergyUseCases(
                    observeRemainingVirtualEnergy = ObserveLmuWindowsVirtualEnergyUseCase(virtualEnergyRepository),
                    observeManualReadoutHotkeyPresses =
                        ObserveManualReadoutHotkeyPressesUseCase(
                            manualHotkeyRepository,
                        ),
                    observeManualReadoutRequests = ObserveManualReadoutRequestsUseCase(manualRequestRepository),
                    observeManualReadoutItemRequests =
                        ObserveManualReadoutItemRequestsUseCase(
                            manualItemRequestRepository,
                        ),
                    notifyManualReadoutItemSpoken = NotifyManualReadoutItemSpokenUseCase(manualItemSpokenRepository),
                    observeManualReadoutSets = ObserveManualReadoutSetsUseCase(manualSetRepository),
                    observeThresholdPercentage =
                        ObserveLmuWindowsRemainingVirtualEnergyThresholdPercentageUseCase(
                            remainingVirtualEnergyPreferencesRepository,
                        ),
                ),
            remainingFuelUseCases =
                RemainingFuelUseCases(
                    ObserveLmuWindowsFuelUseCase(lmuWindowsRepository),
                    ObserveLmuWindowsRemainingFuelThresholdPercentageUseCase(remainingFuelPreferencesRepository),
                ),
            classCarGapUseCases = ClassCarGapUseCases(ObserveLmuWindowsClassCarGapUseCase(classCarGapRepository)),
            ffbClippingUseCases = FfbClippingUseCases(ObserveLmuWindowsFfbClippingUseCase(ffbClippingRepository)),
            pitTimingUseCases =
                PitTimingUseCases(
                    observeVirtualEnergyLapsThreshold =
                        ObserveLmuWindowsPitTimingVirtualEnergyLapsUseCase(
                            pitTimingPreferencesRepository,
                        ),
                    observeTyreWearLapsThreshold =
                        ObserveLmuWindowsPitTimingTyreWearLapsUseCase(
                            pitTimingPreferencesRepository,
                        ),
                    observeFuelLapsThreshold =
                        ObserveLmuWindowsPitTimingFuelLapsUseCase(
                            pitTimingPreferencesRepository,
                        ),
                    observeEnabledStates =
                        ObserveLmuWindowsPitTimingEnabledStatesUseCase(
                            pitTimingPreferencesRepository,
                        ),
                ),
            eventProcessor =
                LmuWindowsNarratorEventProcessor(
                    ttsEngine = ttsEngine,
                    saveTelemetryLog = SaveTelemetryLogUseCase(telemetryLogRepository),
                    readoutText =
                        readoutTextOverride ?: {
                            when (it) {
                                is LmuWindowsMyBestLap -> {
                                    myBestLapReadoutText?.let { template ->
                                        formatLmuWindowsMyBestLapReadoutText(template, it.lapTimeMs)
                                    }
                                }

                                is LmuWindowsOverheating -> {
                                    overheatReadoutText
                                }

                                is LmuWindowsPartDetached -> {
                                    partDetachedReadoutText
                                }

                                is LmuWindowsTyreDetached -> {
                                    tyreDetachedReadoutText
                                }

                                is LmuWindowsTyreOverheat -> {
                                    tyreOverheatReadoutText
                                }

                                is LmuWindowsTyreCold -> {
                                    tyreColdReadoutText
                                }

                                is LmuWindowsPitTimingWarning -> {
                                    if (it.source == PitTimingSource.TyreWear) "タイヤ交換へ" else it.narratedText
                                }

                                else -> {
                                    it.narratedText
                                }
                            }
                        },
                ),
            narratorUseCases =
                NarratorUseCases(
                    myBestLapReadout = DetermineLmuWindowsMyBestLapReadoutUseCase(),
                    ffbClippingReadout = DetermineLmuWindowsFfbClippingReadoutUseCase(),
                    vehicleReadout = DetermineLmuWindowsVehicleReadoutUseCase(),
                    tyreReadout = DetermineLmuWindowsTyreReadoutUseCase(),
                    brakeReadout = DetermineLmuWindowsBrakeReadoutUseCase(),
                    virtualEnergyReadout = DetermineLmuWindowsVirtualEnergyReadoutUseCase(),
                    fuelReadout = DetermineLmuWindowsFuelReadoutUseCase(),
                    manualReadout = DetermineLmuWindowsManualReadoutUseCase(),
                    pitTimingReadout = DetermineLmuWindowsPitTimingReadoutUseCase(),
                    raceFlagReadout = DetermineLmuWindowsRaceFlagReadoutUseCase(),
                ),
            currentTimeMs = currentTimeMs,
        )
    }

    protected fun mockTts(spokenTexts: MutableList<SpeechEvent>): TextToSpeechEngine {
        every { ttsEngine.currentReadoutItemKey } returns null
        every { ttsEngine.speak(capture(spokenTexts), queue = false) } just Runs
        every { ttsEngine.speak(capture(spokenTexts), queue = true) } just Runs
        every { ttsEngine.speak(capture(spokenTexts), queue = false, isManual = true) } just Runs
        every { ttsEngine.speak(capture(spokenTexts), queue = true, isManual = true) } just Runs
        every { ttsEngine.currentIsManual } returns false
        return ttsEngine
    }

    protected fun mockPriorityAwareTts(
        spokenTexts: MutableList<SpeechEvent>,
        initialKey: ReadoutItemKey?,
    ): TextToSpeechEngine {
        val currentKey = initialKey
        every { priorityAwareTts.currentReadoutItemKey } answers { currentKey }
        every { priorityAwareTts.speak(capture(spokenTexts), queue = false) } just Runs
        every { priorityAwareTts.speak(capture(spokenTexts), queue = true) } just Runs
        every { priorityAwareTts.speak(capture(spokenTexts), queue = false, isManual = true) } just Runs
        every { priorityAwareTts.speak(capture(spokenTexts), queue = true, isManual = true) } just Runs
        every { priorityAwareTts.currentIsManual } returns false
        return priorityAwareTts
    }

    protected fun stubTelemetryLogSave(
        logs: MutableList<TelemetryLog>,
        createdAt: Long,
        readoutItemKey: ReadoutItemKey,
    ) {
        val telemetryJsonSlot = slot<String>()
        val narratedTextSlot = slot<String>()
        val narrationOutcomeSlot = slot<NarrationOutcome>()
        val narrationSourceSlot = slot<NarrationSource>()
        coEvery {
            telemetryLogRepository.saveTelemetryLog(
                match {
                    it ==
                        NewTelemetryLog(
                            createdAt = createdAt,
                            simulator = Simulator.LmuWindows,
                            readoutItemKey = readoutItemKey,
                            narratedText = it.narratedText,
                            narrationOutcome = it.narrationOutcome,
                            narrationSource = it.narrationSource,
                            telemetryJson = it.telemetryJson,
                        )
                },
            )
        } answers {
            narratedTextSlot.captured = firstArg<NewTelemetryLog>().narratedText
            narrationOutcomeSlot.captured = firstArg<NewTelemetryLog>().narrationOutcome
            narrationSourceSlot.captured = firstArg<NewTelemetryLog>().narrationSource
            telemetryJsonSlot.captured = firstArg<NewTelemetryLog>().telemetryJson
            logs.add(
                TelemetryLog(
                    id = 0,
                    createdAt = createdAt,
                    simulator = Simulator.LmuWindows,
                    readoutItemKey = readoutItemKey,
                    narratedText = narratedTextSlot.captured,
                    narrationOutcome = narrationOutcomeSlot.captured,
                    narrationSource = narrationSourceSlot.captured,
                    telemetryJson = telemetryJsonSlot.captured,
                ),
            )
        }
    }

    protected fun noVehicleApproach() =
        LmuWindowsVehicleApproachData(
            sideBySideLeftVehicleIds = emptySet(),
            sideBySideRightVehicleIds = emptySet(),
            lateralDistanceLeftMeters = LateralDistanceMeters(Double.MAX_VALUE),
            lateralDistanceRightMeters = LateralDistanceMeters(Double.MAX_VALUE),
        )

    protected fun leftVehicleApproach(vehicleId: Int) =
        LmuWindowsVehicleApproachData(
            sideBySideLeftVehicleIds = setOf(vehicleId),
            sideBySideRightVehicleIds = emptySet(),
            lateralDistanceLeftMeters = LateralDistanceMeters(3.0),
            lateralDistanceRightMeters = LateralDistanceMeters(Double.MAX_VALUE),
        )

    protected fun clearFlags(
        gamePhase: SessionPhase = SessionPhase.GREEN_FLAG,
        playerFlag: PrimaryFlag = PrimaryFlag.GREEN,
        sectorFlags: List<SectorFlagState> =
            listOf(
                SectorFlagState.CLEAR,
                SectorFlagState.CLEAR,
                SectorFlagState.CLEAR,
            ),
    ) = LmuWindowsRaceFlagsData(
        gamePhase = gamePhase,
        yellowFlagState = SessionYellowFlagState.NONE,
        sectorFlags = sectorFlags,
        playerFlag = playerFlag,
        playerUnderYellow = false,
    )

    protected fun noDamage(
        overheating: Boolean = false,
        partDetached: Boolean = false,
    ) = LmuWindowsVehicleDamageData(
        overheating = overheating,
        partDetached = partDetached,
        lastImpactMagnitude = 0.0,
    )

    protected fun noTyreDetached(vararg detachedWheels: WheelIndex) =
        LmuWindowsTyreDetachedData(
            wheels = WheelIndex.entries.associateWith { it in detachedWheels },
        )

    protected fun fakeTelemetryData(
        currentLap: Int = 0,
        bestLapTimeMs: Long = 0L,
        fuelCurrentLiters: Double = 0.0,
        fuelCapacityLiters: Double = 0.0,
    ) = LmuWindowsTelemetryData(
        timestampMs = 0L,
        engine = LmuWindowsEngineData(rpm = 0.0, maxRpm = 0.0, gear = 0),
        inputs = LmuWindowsInputsData(throttle = 0.0, brake = 0.0, clutch = 0.0, steering = 0.0),
        tyres = LmuWindowsTyreData(wheels = emptyMap()),
        fuel =
            LmuWindowsFuelData(
                currentLiters = LmuWindowsFuelUnit(fuelCurrentLiters),
                capacityLiters = LmuWindowsFuelUnit(fuelCapacityLiters),
            ),
        timing =
            LmuWindowsTimingData(
                currentLapTimeMs = 0L,
                lastLapTimeMs = 0L,
                bestLapTimeMs = bestLapTimeMs,
                sector1Ms = 0L,
                sector1And2Ms = 0L,
                currentLap = currentLap,
                maxLaps = 0,
            ),
        vehicle =
            LmuWindowsVehicleData(
                localVelocityX = 0.0,
                localVelocityY = 0.0,
                localVelocityZ = 0.0,
                positionX = 0.0,
                positionY = 0.0,
                positionZ = 0.0,
            ),
    )

    protected fun telemetryWithFuel(
        currentLiters: Double,
        capacityLiters: Double,
    ) = fakeTelemetryData(fuelCurrentLiters = currentLiters, fuelCapacityLiters = capacityLiters)

    protected fun tyreTemperature(
        fl: Double = 20.0,
        fr: Double = 20.0,
        rl: Double = 20.0,
        rr: Double = 20.0,
    ) = LmuWindowsTyreCarcassTemperatureData(
        wheels =
            mapOf(
                WheelIndex.FRONT_LEFT to CelsiusReading(fl.toFloat()),
                WheelIndex.FRONT_RIGHT to CelsiusReading(fr.toFloat()),
                WheelIndex.REAR_LEFT to CelsiusReading(rl.toFloat()),
                WheelIndex.REAR_RIGHT to CelsiusReading(rr.toFloat()),
            ),
    )

    protected fun tyreWear(
        fl: Double = 1.0,
        fr: Double = 1.0,
        rl: Double = 1.0,
        rr: Double = 1.0,
    ) = LmuWindowsTyreWearData(
        wheels =
            mapOf(
                WheelIndex.FRONT_LEFT to LmuWindowsTyreWearRatio(fl),
                WheelIndex.FRONT_RIGHT to LmuWindowsTyreWearRatio(fr),
                WheelIndex.REAR_LEFT to LmuWindowsTyreWearRatio(rl),
                WheelIndex.REAR_RIGHT to LmuWindowsTyreWearRatio(rr),
            ),
    )

    protected fun brakeWearData(thickness: Float) =
        LmuWindowsBrakeWearData(
            wheels = WheelIndex.entries.associateWith { BrakeThicknessMeters(thickness) },
        )

    protected fun brakeTemperature(
        fl: Double = 20.0,
        fr: Double = 20.0,
        rl: Double = 20.0,
        rr: Double = 20.0,
    ) = LmuWindowsBrakeTemperatureData(
        wheels =
            mapOf(
                WheelIndex.FRONT_LEFT to CelsiusReading(fl.toFloat()),
                WheelIndex.FRONT_RIGHT to CelsiusReading(fr.toFloat()),
                WheelIndex.REAR_LEFT to CelsiusReading(rl.toFloat()),
                WheelIndex.REAR_RIGHT to CelsiusReading(rr.toFloat()),
            ),
    )

    protected fun remainingVirtualEnergy(
        remainingRatio: Double = 1.0,
        session: Int = 0,
    ) = LmuWindowsVirtualEnergyData(
        remainingRatio = LmuWindowsVirtualEnergyRatio(remainingRatio),
        session = session,
    )

    /** 期待する並走状態になる周辺車両の位置へ変換する。距離の指定がない車両は閾値内の2mに置く。 */
    protected fun LmuWindowsVehicleApproachData.toNearbyVehicles(): LmuWindowsNearbyVehiclesData {
        fun side(
            ids: Set<Int>,
            distance: Double,
            sign: Int,
        ) = ids.map {
            LmuWindowsNearbyVehicleData(
                vehicleId = it,
                lateralMeters = sign * if (distance == Double.MAX_VALUE) 2.0 else distance,
                longitudinalMeters = 0.0,
            )
        }
        return LmuWindowsNearbyVehiclesData(
            side(sideBySideLeftVehicleIds, lateralDistanceLeftMeters.value, -1) +
                side(sideBySideRightVehicleIds, lateralDistanceRightMeters.value, 1),
        )
    }
}
