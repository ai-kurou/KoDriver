package kurou.kodriver.domain.lmuwindows.usecase

import kurou.kodriver.domain.engine.LmuWindowsBlueFlag
import kurou.kodriver.domain.engine.LmuWindowsBrakeOverheat
import kurou.kodriver.domain.engine.LmuWindowsBrakeWearLow
import kurou.kodriver.domain.engine.LmuWindowsCarLeft
import kurou.kodriver.domain.engine.LmuWindowsCarLeftSustained
import kurou.kodriver.domain.engine.LmuWindowsCarRight
import kurou.kodriver.domain.engine.LmuWindowsCarRightSustained
import kurou.kodriver.domain.engine.LmuWindowsFullCourseYellow
import kurou.kodriver.domain.engine.LmuWindowsManualReadoutText
import kurou.kodriver.domain.engine.LmuWindowsMyBestLap
import kurou.kodriver.domain.engine.LmuWindowsOverheating
import kurou.kodriver.domain.engine.LmuWindowsPartDetached
import kurou.kodriver.domain.engine.LmuWindowsPitTimingWarning
import kurou.kodriver.domain.engine.LmuWindowsRedFlag
import kurou.kodriver.domain.engine.LmuWindowsRemainingVirtualEnergyWarning
import kurou.kodriver.domain.engine.LmuWindowsTyreCold
import kurou.kodriver.domain.engine.LmuWindowsTyreDetached
import kurou.kodriver.domain.engine.LmuWindowsTyreOverheat
import kurou.kodriver.domain.engine.LmuWindowsTyreWearWarning
import kurou.kodriver.domain.engine.LmuWindowsYellowFlag
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_MANUAL_READOUT_REMAINING_LAPS_MAX
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_MANUAL_READOUT_REMAINING_LAPS_MAX_ROUNDING_TOLERANCE
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_MANUAL_READOUT_VIRTUAL_ENERGY_LAPS_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_TYRE_WEAR_THRESHOLD_PERCENTAGE_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsBrakeTemperatureData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsBrakeWearRemainingData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsBrakeWearWheelRemaining
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsClassCarGapData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsEnergySource
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsEngineData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFuelData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFuelUnit
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsInputsData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsRaceFlagsData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsRemainingFuelData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTelemetryData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTimingData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreCarcassTemperatureData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreDetachedData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreWearData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreWearRatio
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVehicleApproachData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVehicleDamageData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVehicleData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVirtualEnergyData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVirtualEnergyRatio
import kurou.kodriver.domain.lmuwindows.model.PitTimingSource
import kurou.kodriver.domain.lmuwindows.model.PrimaryFlag
import kurou.kodriver.domain.lmuwindows.model.SectorFlagState
import kurou.kodriver.domain.lmuwindows.model.SessionPhase
import kurou.kodriver.domain.lmuwindows.model.SessionYellowFlagState
import kurou.kodriver.domain.lmuwindows.model.lmuWindowsManualReadoutItemKeys
import kurou.kodriver.domain.lmuwindows.model.lmuWindowsManualReadoutItemName
import kurou.kodriver.domain.model.BrakeThicknessMeters
import kurou.kodriver.domain.model.Celsius
import kurou.kodriver.domain.model.CelsiusReading
import kurou.kodriver.domain.model.LateralDistanceMeters
import kurou.kodriver.domain.model.LmuWindowsManualReadoutItem
import kurou.kodriver.domain.model.LmuWindowsManualReadoutValue
import kurou.kodriver.domain.model.LmuWindowsManualReadoutValue.ClassCarGap
import kurou.kodriver.domain.model.LmuWindowsManualReadoutValue.LapTimeMs
import kurou.kodriver.domain.model.LmuWindowsManualReadoutValue.Ratio
import kurou.kodriver.domain.model.LmuWindowsManualReadoutValue.RemainingLaps
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.MANUAL_READOUT_NO_ITEMS_TEXT
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.model.registerLmuWindowsReadoutItemKeys
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@Suppress("TooManyFunctions")
class DetermineLmuWindowsNarratorReadoutUseCaseTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerLmuWindowsReadoutItemKeys()
    }

    private val myBestLapUseCase = DetermineLmuWindowsMyBestLapReadoutUseCase()
    private val vehicleUseCase = DetermineLmuWindowsVehicleReadoutUseCase()
    private val tyreUseCase = DetermineLmuWindowsTyreReadoutUseCase()
    private val brakeUseCase = DetermineLmuWindowsBrakeReadoutUseCase()
    private val virtualEnergyUseCase = DetermineLmuWindowsVirtualEnergyReadoutUseCase()
    private val manualUseCase = DetermineLmuWindowsManualReadoutUseCase()
    private val pitTimingUseCase = DetermineLmuWindowsPitTimingReadoutUseCase()
    private val raceFlagUseCase = DetermineLmuWindowsRaceFlagReadoutUseCase()

    @Test
    fun `燃料追跡は初回の精密な割合と周回情報を保持し他の状態を変更しない`() {
        val state =
            LmuWindowsNarratorState(
                remainingFuelWarned = true,
                pitTimingTyreWear = LmuWindowsPitTimingItemState(lastAnnouncedLaps = 3),
            )
        val updated =
            pitTimingUseCase.trackFuelLaps(
                state,
                lapTelemetry(currentLap = 2, bestLapTimeMs = 90_000L),
                LmuWindowsRemainingFuelData(75, exactPercent = 75.25),
                observedAtMs = 123L,
            )
        val tracking =
            LmuWindowsPitTimingTrackingState(
                currentLap = 2,
                currentLapStartedAtMs = 123L,
                currentLapStartValue = 0.7525,
                currentValue = 0.7525,
                refillBaselineValue = 0.7525,
                bestLapTimeMs = 90_000L,
                observedAtMs = 123L,
            )
        assertEquals(state.copy(pitTimingFuel = LmuWindowsPitTimingItemState(trackingState = tracking)), updated)
    }

    @Test
    fun `燃料追跡は境界から完走した周の消費量を採用し補充周を除外して新セッションで破棄する`() {
        var state = LmuWindowsNarratorState()
        val samples = listOf(Triple(0, 100, 0L), Triple(1, 90, 100L), Triple(1, 80, 200L), Triple(2, 75, 300L))
        samples.forEach { (lap, percent, time) ->
            state =
                pitTimingUseCase.trackFuelLaps(
                    state,
                    lapTelemetry(lap, 90_000L),
                    LmuWindowsRemainingFuelData(percent),
                    time,
                )
            if (lap < 2) assertEquals(null, state.pitTimingFuel.trackingState.lastValidLapConsumption)
        }
        assertEquals(0.1, assertNotNull(state.pitTimingFuel.trackingState.lastValidLapConsumption), 1e-10)
        val validConsumption = state.pitTimingFuel.trackingState.lastValidLapConsumption
        state = pitTimingUseCase.trackFuelLaps(state, lapTelemetry(2, 90_000L), LmuWindowsRemainingFuelData(90), 400L)
        assertEquals(true, state.pitTimingFuel.trackingState.currentLapHasRefilled)
        state = pitTimingUseCase.trackFuelLaps(state, lapTelemetry(2, 90_000L), LmuWindowsRemainingFuelData(50), 500L)
        state = pitTimingUseCase.trackFuelLaps(state, lapTelemetry(3, 90_000L), LmuWindowsRemainingFuelData(45), 600L)
        assertEquals(validConsumption, state.pitTimingFuel.trackingState.lastValidLapConsumption)
        state = pitTimingUseCase.trackFuelLaps(state, lapTelemetry(0, 80_000L), LmuWindowsRemainingFuelData(100), 700L)
        assertEquals(true, state.pitTimingFuel.trackingState.isNewSession)
        assertEquals(null, state.pitTimingFuel.trackingState.lastValidLapConsumption)
        assertEquals(0, state.pitTimingFuel.trackingState.currentLap)
        assertEquals(1.0, state.pitTimingFuel.trackingState.currentValue)
        assertEquals(null, state.pitTimingFuel.trackingState.session)
    }

    @Test
    fun `観測が5秒を超えて途切れて周回が変わると前周と復帰した周を消費量に採用しない`() {
        var state = LmuWindowsNarratorState()

        fun track(
            lap: Int,
            percent: Int,
            observedAtMs: Long,
        ): LmuWindowsPitTimingTrackingState {
            state =
                pitTimingUseCase.trackFuelLaps(
                    state,
                    lapTelemetry(lap, 90_000L),
                    LmuWindowsRemainingFuelData(percent),
                    observedAtMs,
                )
            return state.pitTimingFuel.trackingState
        }

        track(0, 100, 0L)
        track(1, 90, 5_000L)
        track(1, 88, 6_000L)
        val resumed = track(2, 70, 11_001L)
        assertEquals(null, resumed.lastValidLapConsumption)
        assertEquals(false, resumed.currentLapStartedAtBoundary)
        track(2, 65, 12_000L)
        val afterResumedLap = track(3, 60, 13_000L)
        assertEquals(null, afterResumedLap.lastValidLapConsumption)
        assertEquals(true, afterResumedLap.currentLapStartedAtBoundary)
        track(3, 50, 14_000L)
        val completed = track(4, 49, 19_000L)
        assertEquals(0.1, assertNotNull(completed.lastValidLapConsumption), 1e-10)
    }

    @Test
    fun `同じ周の中で観測が途切れても周の消費量は採用する`() {
        var state = LmuWindowsNarratorState()
        listOf(Triple(0, 100, 0L), Triple(1, 90, 100L), Triple(1, 80, 60_000L), Triple(2, 79, 60_100L))
            .forEach { (lap, percent, observedAtMs) ->
                state =
                    pitTimingUseCase.trackFuelLaps(
                        state,
                        lapTelemetry(lap, 90_000L),
                        LmuWindowsRemainingFuelData(percent),
                        observedAtMs,
                    )
            }
        assertEquals(0.1, assertNotNull(state.pitTimingFuel.trackingState.lastValidLapConsumption), 1e-10)
    }

    @Test
    fun `燃料追跡は非有限と範囲外の精密割合を無視し両端は受け入れる`() {
        val state =
            LmuWindowsNarratorState(
                pitTimingFuel =
                    LmuWindowsPitTimingItemState(
                        trackingState =
                            LmuWindowsPitTimingTrackingState(
                                currentLap = 2,
                                currentValue = 0.75,
                                lastValidLapConsumption = 0.1,
                            ),
                    ),
            )
        listOf(Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, -0.01, 100.01).forEach { percent ->
            assertEquals(
                state,
                pitTimingUseCase.trackFuelLaps(
                    state,
                    lapTelemetry(3, 90_000L),
                    LmuWindowsRemainingFuelData(50, percent),
                    123L,
                ),
            )
        }
        listOf(0.0, 100.0).forEach { percent ->
            val updated =
                pitTimingUseCase.trackFuelLaps(
                    state,
                    lapTelemetry(3, 90_000L),
                    LmuWindowsRemainingFuelData(50, percent),
                    123L,
                )
            assertEquals(percent / 100.0, updated.pitTimingFuel.trackingState.currentValue)
        }
    }

    @Test
    fun `手動燃料周回数は蓄積値だけを読み自動条件と状態を変更しない`() {
        val tracking =
            LmuWindowsPitTimingTrackingState(currentLap = 2, currentValue = 0.75, lastValidLapConsumption = 0.1)
        val state = LmuWindowsNarratorState(pitTimingFuel = LmuWindowsPitTimingItemState(trackingState = tracking))
        assertEquals(7, manualUseCase.manualFuelRemainingLaps(state))
        listOf(
            tracking.copy(currentLap = -1),
            tracking.copy(lastValidLapConsumption = null),
            tracking.copy(lastValidLapConsumption = 0.0),
            tracking.copy(lastValidLapConsumption = -0.1),
            tracking.copy(currentValue = -0.2),
            tracking.copy(currentValue = Double.NaN),
            tracking.copy(currentValue = Double.POSITIVE_INFINITY),
            tracking.copy(currentValue = Double.MAX_VALUE, lastValidLapConsumption = Double.MIN_VALUE),
            tracking.copy(lastValidLapConsumption = Double.NaN),
            tracking.copy(lastValidLapConsumption = Double.POSITIVE_INFINITY),
            tracking.copy(lastValidLapConsumption = 1e-10),
        ).forEach {
            val invalidState = state.copy(pitTimingFuel = LmuWindowsPitTimingItemState(trackingState = it))
            assertEquals(null, manualUseCase.manualFuelRemainingLaps(invalidState))
        }
        val lessThanOneLap =
            state.copy(
                pitTimingFuel = LmuWindowsPitTimingItemState(trackingState = tracking.copy(currentValue = 0.05)),
            )
        assertEquals(0, manualUseCase.manualFuelRemainingLaps(lessThanOneLap))
        val maximumLapsTracking =
            tracking.copy(currentValue = 0.001, lastValidLapConsumption = 0.000001)
        val maximumLaps = state.copy(pitTimingFuel = LmuWindowsPitTimingItemState(trackingState = maximumLapsTracking))
        assertEquals(
            LMU_WINDOWS_MANUAL_READOUT_REMAINING_LAPS_MAX,
            manualUseCase.manualFuelRemainingLaps(maximumLaps),
        )
        val excessiveLapsTracking =
            tracking.copy(
                currentValue =
                    (LMU_WINDOWS_MANUAL_READOUT_REMAINING_LAPS_MAX + 1) * 0.1 +
                        LMU_WINDOWS_MANUAL_READOUT_REMAINING_LAPS_MAX_ROUNDING_TOLERANCE,
            )
        val excessiveLaps =
            state.copy(
                pitTimingFuel = LmuWindowsPitTimingItemState(trackingState = excessiveLapsTracking),
            )
        assertEquals(null, manualUseCase.manualFuelRemainingLaps(excessiveLaps))
        assertEquals(tracking, state.pitTimingFuel.trackingState)
    }

    @Test
    fun `手動エネルギー周回数は蓄積値だけを読み自動条件と状態を変更しない`() {
        val tracking =
            LmuWindowsPitTimingTrackingState(currentLap = 2, currentValue = 0.75, lastValidLapConsumption = 0.1)
        val state =
            LmuWindowsNarratorState(pitTimingVirtualEnergy = LmuWindowsPitTimingItemState(trackingState = tracking))
        assertEquals(7, manualUseCase.manualPitTimingVirtualEnergyRemainingLaps(state))
        listOf(
            tracking.copy(currentLap = -1),
            tracking.copy(lastValidLapConsumption = null),
            tracking.copy(lastValidLapConsumption = 0.0),
            tracking.copy(lastValidLapConsumption = -0.1),
            tracking.copy(currentValue = -0.2),
            tracking.copy(currentValue = Double.NaN),
            tracking.copy(currentValue = Double.POSITIVE_INFINITY),
            tracking.copy(currentValue = Double.MAX_VALUE, lastValidLapConsumption = Double.MIN_VALUE),
            tracking.copy(lastValidLapConsumption = Double.NaN),
            tracking.copy(lastValidLapConsumption = Double.POSITIVE_INFINITY),
            tracking.copy(lastValidLapConsumption = 1e-10),
        ).forEach {
            val invalidState = state.copy(pitTimingVirtualEnergy = LmuWindowsPitTimingItemState(trackingState = it))
            assertEquals(null, manualUseCase.manualPitTimingVirtualEnergyRemainingLaps(invalidState))
        }
        val lessThanOneLap =
            state.copy(
                pitTimingVirtualEnergy =
                    LmuWindowsPitTimingItemState(
                        trackingState = tracking.copy(currentValue = 0.05),
                    ),
            )
        assertEquals(0, manualUseCase.manualPitTimingVirtualEnergyRemainingLaps(lessThanOneLap))
        val maximumLapsTracking =
            tracking.copy(currentValue = 0.001, lastValidLapConsumption = 0.000001)
        val maximumLaps =
            state.copy(
                pitTimingVirtualEnergy = LmuWindowsPitTimingItemState(trackingState = maximumLapsTracking),
            )
        assertEquals(
            LMU_WINDOWS_MANUAL_READOUT_REMAINING_LAPS_MAX,
            manualUseCase.manualPitTimingVirtualEnergyRemainingLaps(maximumLaps),
        )
        val excessiveLapsTracking =
            tracking.copy(
                currentValue =
                    (LMU_WINDOWS_MANUAL_READOUT_REMAINING_LAPS_MAX + 1) * 0.1 +
                        LMU_WINDOWS_MANUAL_READOUT_REMAINING_LAPS_MAX_ROUNDING_TOLERANCE,
            )
        val excessiveLaps =
            state.copy(
                pitTimingVirtualEnergy = LmuWindowsPitTimingItemState(trackingState = excessiveLapsTracking),
            )
        assertEquals(null, manualUseCase.manualPitTimingVirtualEnergyRemainingLaps(excessiveLaps))
        assertEquals(tracking, state.pitTimingVirtualEnergy.trackingState)
    }

    @Test
    fun `手動エネルギー周回数は文言と欠損と保存順を反映しPitTimingのRootを使う`() {
        val key = LmuWindowsReadoutItemKey.PitTiming.VirtualEnergy.value
        val root = LmuWindowsReadoutItemKey.PitTiming.Root
        val tyre = LmuWindowsReadoutItemKey.TyreWear.Root
        val state =
            LmuWindowsNarratorState(pitTimingVirtualEnergy = LmuWindowsPitTimingItemState(lastAnnouncedLaps = 2))
        val energy = LmuWindowsManualReadoutItem(key, "あと{laps}周 {unknown}", RemainingLaps(3))
        val wear = LmuWindowsManualReadoutItem(tyre.value, "タイヤ{percent}%", Ratio(0.8))
        listOf(
            Triple(listOf(energy), root, "あと3周 {unknown}"),
            Triple(listOf(energy.copy(value = RemainingLaps(0))), root, "バーチャルエネルギーは残り1周未満"),
            Triple(listOf(energy, wear), root, "あと3周 {unknown}、タイヤ80%"),
            Triple(listOf(wear, energy), tyre, "タイヤ80%、あと3周 {unknown}"),
            Triple(
                listOf(energy.copy(value = Ratio(1.0)), wear),
                root,
                "バーチャルエネルギーの残り周回数はデータがありません、タイヤ80%",
            ),
            Triple(
                listOf(energy.copy(value = RemainingLaps(-1)), wear),
                root,
                "バーチャルエネルギーの残り周回数はデータがありません、タイヤ80%",
            ),
            Triple(listOf(energy.copy(value = null)), root, "バーチャルエネルギーの残り周回数はデータがありません"),
            Triple(
                listOf(energy.copy(value = RemainingLaps(-1)), wear.copy(value = null)),
                root,
                "バーチャルエネルギーの残り周回数はデータがありません、タイヤ摩耗はデータがありません",
            ),
            Triple(listOf(energy.copy(textTemplate = "")), root, ""),
            Triple(listOf(energy.copy(textTemplate = "", value = RemainingLaps(0))), root, ""),
            Triple(listOf(energy, wear.copy(value = null)), root, "あと3周 {unknown}、タイヤ摩耗はデータがありません"),
            Triple(listOf(energy.copy(textTemplate = "エネルギーは残り約{laps}周")), root, "エネルギーは残り約3周"),
            Triple(
                listOf(energy.copy(textTemplate = LMU_WINDOWS_MANUAL_READOUT_VIRTUAL_ENERGY_LAPS_TEXT_DEFAULT)),
                root,
                "バーチャルエネルギーは残り約3周",
            ),
        ).forEach { (items, firstKey, text) ->
            val decision = manualUseCase.determineManualReadout(state, items)
            assertEquals(state, decision.state)
            assertEquals(firstKey, decision.events.single().readoutItemKey)
            assertEquals(text, decision.events.single().narratedText)
        }
    }

    @Test
    fun `手動タイヤ摩耗周回数は蓄積値だけを読み自動条件と状態を変更しない`() {
        val tracking =
            LmuWindowsPitTimingTrackingState(currentLap = 2, currentValue = 0.75, lastValidLapConsumption = 0.1)
        val state = LmuWindowsNarratorState(pitTimingTyreWear = LmuWindowsPitTimingItemState(trackingState = tracking))
        assertEquals(7, manualUseCase.manualPitTimingTyreWearRemainingLaps(state))
        listOf(
            tracking.copy(currentLap = -1),
            tracking.copy(lastValidLapConsumption = null),
            tracking.copy(lastValidLapConsumption = 0.0),
            tracking.copy(lastValidLapConsumption = -0.1),
            tracking.copy(currentValue = -0.2),
            tracking.copy(currentValue = Double.NaN),
            tracking.copy(currentValue = Double.POSITIVE_INFINITY),
            tracking.copy(lastValidLapConsumption = Double.NaN),
            tracking.copy(lastValidLapConsumption = Double.POSITIVE_INFINITY),
        ).forEach {
            val invalidState = state.copy(pitTimingTyreWear = LmuWindowsPitTimingItemState(trackingState = it))
            assertEquals(null, manualUseCase.manualPitTimingTyreWearRemainingLaps(invalidState))
        }
        val lessThanOneLap =
            state.copy(
                pitTimingTyreWear = LmuWindowsPitTimingItemState(trackingState = tracking.copy(currentValue = 0.05)),
            )
        assertEquals(0, manualUseCase.manualPitTimingTyreWearRemainingLaps(lessThanOneLap))
        assertEquals(tracking, state.pitTimingTyreWear.trackingState)
        val energyOnly =
            LmuWindowsNarratorState(pitTimingVirtualEnergy = LmuWindowsPitTimingItemState(trackingState = tracking))
        assertEquals(null, manualUseCase.manualPitTimingTyreWearRemainingLaps(energyOnly))
    }

    @Test
    fun `手動タイヤ摩耗周回数は文言と欠損と保存順を反映しPitTimingのRootを使う`() {
        val key = LmuWindowsReadoutItemKey.PitTiming.TyreWear.value
        val root = LmuWindowsReadoutItemKey.PitTiming.Root
        val tyre = LmuWindowsReadoutItemKey.TyreWear.Root
        val state = LmuWindowsNarratorState(pitTimingTyreWear = LmuWindowsPitTimingItemState(lastAnnouncedLaps = 2))
        val laps = LmuWindowsManualReadoutItem(key, "あと{laps}周 {unknown}", RemainingLaps(3))
        val wear = LmuWindowsManualReadoutItem(tyre.value, "タイヤ{percent}%", Ratio(0.8))
        listOf(
            Triple(listOf(laps), root, "あと3周 {unknown}"),
            Triple(listOf(laps.copy(value = RemainingLaps(0))), root, "タイヤは残り1周未満"),
            Triple(listOf(laps, wear), root, "あと3周 {unknown}、タイヤ80%"),
            Triple(listOf(wear, laps), tyre, "タイヤ80%、あと3周 {unknown}"),
            Triple(
                listOf(laps.copy(value = Ratio(1.0)), wear),
                root,
                "タイヤ摩耗の残り周回数はデータがありません、タイヤ80%",
            ),
            Triple(
                listOf(laps.copy(value = RemainingLaps(-1)), wear),
                root,
                "タイヤ摩耗の残り周回数はデータがありません、タイヤ80%",
            ),
            Triple(listOf(laps.copy(value = null)), root, "タイヤ摩耗の残り周回数はデータがありません"),
            Triple(
                listOf(laps.copy(value = RemainingLaps(-1)), wear.copy(value = null)),
                root,
                "タイヤ摩耗の残り周回数はデータがありません、タイヤ摩耗はデータがありません",
            ),
            Triple(listOf(laps.copy(textTemplate = "")), root, ""),
            Triple(listOf(laps.copy(textTemplate = "", value = RemainingLaps(0))), root, ""),
            Triple(listOf(laps, wear.copy(value = null)), root, "あと3周 {unknown}、タイヤ摩耗はデータがありません"),
            Triple(listOf(laps.copy(textTemplate = "タイヤは残り約{laps}周")), root, "タイヤは残り約3周"),
        ).forEach { (items, firstKey, text) ->
            val decision = manualUseCase.determineManualReadout(state, items)
            assertEquals(state, decision.state)
            assertEquals(firstKey, decision.events.single().readoutItemKey)
            assertEquals(text, decision.events.single().narratedText)
        }
    }

    @Test
    fun `手動燃料周回数は文言と欠損と保存順を反映しRemainingFuelのRootを使う`() {
        val key = LmuWindowsReadoutItemKey.RemainingFuel.Laps.value
        val root = LmuWindowsReadoutItemKey.RemainingFuel.Root
        val tyre = LmuWindowsReadoutItemKey.TyreWear.Root
        val state = LmuWindowsNarratorState(remainingFuelWarned = true)
        val laps = LmuWindowsManualReadoutItem(key, "あと{laps}周 {unknown}", RemainingLaps(3))
        val wear = LmuWindowsManualReadoutItem(tyre.value, "タイヤ{percent}%", Ratio(0.8))
        listOf(
            Triple(listOf(laps), root, "あと3周 {unknown}"),
            Triple(listOf(laps.copy(value = RemainingLaps(0))), root, "燃料は残り1周未満"),
            Triple(listOf(laps, wear), root, "あと3周 {unknown}、タイヤ80%"),
            Triple(listOf(wear, laps), tyre, "タイヤ80%、あと3周 {unknown}"),
            Triple(
                listOf(laps.copy(value = Ratio(1.0)), wear),
                root,
                "燃料残り周回数はデータがありません、タイヤ80%",
            ),
            Triple(
                listOf(laps.copy(value = RemainingLaps(-1)), wear),
                root,
                "燃料残り周回数はデータがありません、タイヤ80%",
            ),
            Triple(listOf(laps.copy(value = null)), root, "燃料残り周回数はデータがありません"),
            Triple(
                listOf(laps.copy(value = RemainingLaps(-1)), wear.copy(value = null)),
                root,
                "燃料残り周回数はデータがありません、タイヤ摩耗はデータがありません",
            ),
            Triple(listOf(laps.copy(textTemplate = "")), root, ""),
            Triple(listOf(laps.copy(textTemplate = "", value = RemainingLaps(0))), root, ""),
            Triple(listOf(laps, wear.copy(value = null)), root, "あと3周 {unknown}、タイヤ摩耗はデータがありません"),
            Triple(listOf(laps.copy(textTemplate = "燃料は残り約{laps}周")), root, "燃料は残り約3周"),
        ).forEach { (items, firstKey, text) ->
            val decision = manualUseCase.determineManualReadout(state, items)
            assertEquals(state, decision.state)
            assertEquals(firstKey, decision.events.single().readoutItemKey)
            assertEquals(text, decision.events.single().narratedText)
        }
    }

    @Test
    fun `手動クラス内ギャップは前方の後に後方の秒差をVehicleApproachのRootで読む`() {
        val key = LmuWindowsReadoutItemKey.ClassCarGap.Root.value
        val root = LmuWindowsReadoutItemKey.VehicleApproach.Root
        val state = LmuWindowsNarratorState()
        val gap =
            LmuWindowsClassCarGapData(
                gapAheadSeconds = 1.26,
                gapBehindSeconds = 3.04,
                classPosition = 2,
                classVehicleCount = 5,
            )
        val item = LmuWindowsManualReadoutItem(key, "前方{ahead}秒、後方{behind}秒", ClassCarGap(gap))
        listOf(
            Triple(listOf(item), root, "前方1.3秒、後方3.0秒"),
            Triple(
                listOf(item.copy(textTemplate = "後方{behind}秒 / 前方{ahead}秒 {unknown}")),
                root,
                "後方3.0秒 / 前方1.3秒 {unknown}",
            ),
            Triple(listOf(item.copy(textTemplate = "{ahead}")), root, "1.3"),
            Triple(
                listOf(item.copy(value = ClassCarGap(gap.copy(gapAheadSeconds = 0.0, gapBehindSeconds = 0.0)))),
                root,
                "前方0.0秒、後方0.0秒",
            ),
            Triple(listOf(item.copy(textTemplate = "")), root, ""),
        ).forEach { (items, firstKey, text) ->
            val decision = manualUseCase.determineManualReadout(state, items)
            assertEquals(state, decision.state)
            assertEquals(firstKey, decision.events.single().readoutItemKey)
            assertEquals(text, decision.events.single().narratedText)
        }
    }

    @Test
    fun `手動クラス内ギャップはトップと最後尾で固定文言を読みデータありとして扱う`() {
        val key = LmuWindowsReadoutItemKey.ClassCarGap.Root.value
        val state = LmuWindowsNarratorState()
        val top = LmuWindowsClassCarGapData(null, 2.0, classPosition = 1, classVehicleCount = 4)
        val last = LmuWindowsClassCarGapData(2.0, null, classPosition = 4, classVehicleCount = 4)
        val alone = LmuWindowsClassCarGapData(null, null, classPosition = 1, classVehicleCount = 1)
        val unknownPosition = LmuWindowsClassCarGapData(null, null, classPosition = null, classVehicleCount = 4)
        val unknownCount = LmuWindowsClassCarGapData(null, null, classPosition = 4, classVehicleCount = null)
        val template = "前方{ahead}秒、後方{behind}秒"
        listOf(
            LmuWindowsManualReadoutItem(key, template, ClassCarGap(top)) to "クラス内先頭です、後方2.0秒",
            LmuWindowsManualReadoutItem(key, template, ClassCarGap(last)) to "前方2.0秒、クラス内最後尾です",
            LmuWindowsManualReadoutItem(key, "{ahead}、{behind}", ClassCarGap(top)) to "なし、2.0",
            LmuWindowsManualReadoutItem(key, "{ahead}、{behind}", ClassCarGap(last)) to "2.0、なし",
            LmuWindowsManualReadoutItem(key, template, ClassCarGap(alone)) to "クラス内先頭です、クラス内最後尾です",
            LmuWindowsManualReadoutItem(key, " ", ClassCarGap(top)) to "",
            LmuWindowsManualReadoutItem(key, "", ClassCarGap(last)) to "",
            LmuWindowsManualReadoutItem(key, template, ClassCarGap(unknownCount)) to
                "クラス内前後車とのギャップはデータがありません",
            LmuWindowsManualReadoutItem(key, template, ClassCarGap(unknownPosition)) to
                "クラス内前後車とのギャップはデータがありません",
        ).forEach { (item, text) ->
            val decision = manualUseCase.determineManualReadout(state, listOf(item))
            assertEquals(text, decision.events.single().narratedText)
        }
    }

    @Test
    fun `手動クラス内ギャップは欠損や不正な秒差をデータ無しとして扱う`() {
        val key = LmuWindowsReadoutItemKey.ClassCarGap.Root.value
        val state = LmuWindowsNarratorState()
        val tyre =
            LmuWindowsManualReadoutItem(LmuWindowsReadoutItemKey.TyreWear.Root.value, "タイヤ{percent}%", Ratio(0.8))
        val valid = LmuWindowsClassCarGapData(1.0, 1.0, classPosition = 2, classVehicleCount = 3)
        val name = "クラス内前後車とのギャップ"
        listOf(
            null,
            valid.copy(gapAheadSeconds = null, gapBehindSeconds = null),
            valid.copy(gapAheadSeconds = null),
            valid.copy(gapBehindSeconds = null),
            valid.copy(gapAheadSeconds = -0.1),
            valid.copy(gapBehindSeconds = -0.1),
            valid.copy(gapAheadSeconds = Double.NaN),
            valid.copy(gapBehindSeconds = Double.NaN),
            valid.copy(gapAheadSeconds = Double.POSITIVE_INFINITY),
            valid.copy(gapBehindSeconds = Double.NEGATIVE_INFINITY),
        ).forEach { data ->
            val item = LmuWindowsManualReadoutItem(key, "{ahead}、{behind}", data?.let { ClassCarGap(it) })
            val single = manualUseCase.determineManualReadout(state, listOf(item))
            assertEquals("${name}はデータがありません", single.events.single().narratedText)
            assertEquals(LmuWindowsReadoutItemKey.VehicleApproach.Root, single.events.single().readoutItemKey)
            val combined = manualUseCase.determineManualReadout(state, listOf(item, tyre))
            assertEquals("${name}はデータがありません、タイヤ80%", combined.events.single().narratedText)
        }
        val topWithoutBehind = LmuWindowsClassCarGapData(null, null, classPosition = 1, classVehicleCount = 3)
        assertEquals(
            "${name}はデータがありません",
            manualUseCase
                .determineManualReadout(
                    state,
                    listOf(LmuWindowsManualReadoutItem(key, "{ahead}、{behind}", ClassCarGap(topWithoutBehind))),
                ).events
                .single()
                .narratedText,
        )
    }

    @Test
    fun `手動自己ベストは正のラップタイムを読み欠損と保存順を反映し自動状態を維持する`() {
        val key = LmuWindowsReadoutItemKey.MyBestLap.Root
        val tyre = LmuWindowsReadoutItemKey.TyreWear.Root
        val state = LmuWindowsNarratorState(personalBestMs = 80_000L)
        val best = LmuWindowsManualReadoutItem(key.value, "自己ベストラップ {laptime}", LapTimeMs(83_456L))
        val wear = LmuWindowsManualReadoutItem(tyre.value, "タイヤ{percent}%", Ratio(0.8))
        val cases =
            listOf(
                Triple(listOf(best), key, "自己ベストラップ 1分23秒456"),
                Triple(listOf(best, wear), key, "自己ベストラップ 1分23秒456、タイヤ80%"),
                Triple(listOf(wear, best), tyre, "タイヤ80%、自己ベストラップ 1分23秒456"),
                Triple(listOf(best.copy(value = Ratio(1.0)), wear), key, "自己ベストラップはデータがありません、タイヤ80%"),
                Triple(listOf(best.copy(value = LapTimeMs(0L)), wear), key, "自己ベストラップはデータがありません、タイヤ80%"),
                Triple(listOf(best.copy(value = LapTimeMs(-1L)), wear), key, "自己ベストラップはデータがありません、タイヤ80%"),
                Triple(listOf(best, wear.copy(value = null)), key, "自己ベストラップ 1分23秒456、タイヤ摩耗はデータがありません"),
                Triple(listOf(best.copy(value = null)), key, "自己ベストラップはデータがありません"),
                Triple(listOf(best.copy(value = LapTimeMs(0L))), key, "自己ベストラップはデータがありません"),
                Triple(
                    listOf(best.copy(value = LapTimeMs(-1L)), wear.copy(value = null)),
                    key,
                    "自己ベストラップはデータがありません、タイヤ摩耗はデータがありません",
                ),
                Triple(listOf(best.copy(textTemplate = "")), key, ""),
                Triple(listOf(best.copy(textTemplate = "記録{laptime} {unknown}")), key, "記録1分23秒456 {unknown}"),
            )
        cases.forEach { (items, firstKey, text) ->
            val decision = manualUseCase.determineManualReadout(state, items)
            assertEquals(state, decision.state)
            assertEquals(firstKey, decision.events.single().readoutItemKey)
            assertEquals(text, decision.events.single().narratedText)
        }
    }

    @Test
    fun `手動判定の先頭キーは全対応キーを既存のイベントキーへ対応付け空リストは仮想エネルギーのRootを使う`() {
        val state = LmuWindowsNarratorState()
        val expected: Map<String, LmuWindowsReadoutItemKey> =
            mapOf(
                LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root.value to
                    LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root,
                LmuWindowsReadoutItemKey.PitTiming.VirtualEnergy.value to LmuWindowsReadoutItemKey.PitTiming.Root,
                LmuWindowsReadoutItemKey.PitTiming.TyreWear.value to LmuWindowsReadoutItemKey.PitTiming.Root,
                LmuWindowsReadoutItemKey.RemainingFuel.Laps.value to LmuWindowsReadoutItemKey.RemainingFuel.Root,
                LmuWindowsReadoutItemKey.RemainingFuel.Root.value to LmuWindowsReadoutItemKey.RemainingFuel.Root,
                LmuWindowsReadoutItemKey.ClassCarGap.Root.value to LmuWindowsReadoutItemKey.VehicleApproach.Root,
                LmuWindowsReadoutItemKey.TyreWear.Root.value to LmuWindowsReadoutItemKey.TyreWear.Root,
                LmuWindowsReadoutItemKey.BrakeWear.Root.value to LmuWindowsReadoutItemKey.BrakeWear.Root,
                LmuWindowsReadoutItemKey.BrakeTemperature.Root.value to LmuWindowsReadoutItemKey.BrakeTemperature.Root,
                LmuWindowsReadoutItemKey.MyBestLap.Root.value to LmuWindowsReadoutItemKey.MyBestLap.Root,
                LmuWindowsReadoutItemKey.TyreTemperature.Root.value to LmuWindowsReadoutItemKey.TyreTemperature.Root,
            )
        assertEquals(lmuWindowsManualReadoutItemKeys().toSet(), expected.keys)
        expected.forEach { (key, eventKey) ->
            val item = LmuWindowsManualReadoutItem(key, "", null)
            val decision = manualUseCase.determineManualReadout(state, listOf(item))
            assertEquals(eventKey, decision.events.single().readoutItemKey)
        }
        val empty = manualUseCase.determineManualReadout(state, emptyList())
        assertEquals(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root, empty.events.single().readoutItemKey)
        assertEquals(MANUAL_READOUT_NO_ITEMS_TEXT, empty.events.single().narratedText)
    }

    @Test
    fun `LMUの手動判定はGT7の残り燃料キーを読み上げ対象にしない`() {
        val state = LmuWindowsNarratorState()
        val decision =
            manualUseCase.determineManualReadout(
                state,
                listOf(LmuWindowsManualReadoutItem("gt7_ps5_auto_remaining_fuel", "読まない", Ratio(0.5))),
            )
        assertEquals(state, decision.state)
        assertEquals(
            listOf(
                LmuWindowsManualReadoutText(
                    LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root,
                    "読み上げる項目がありません",
                ),
            ),
            decision.events,
        )
    }

    @Test
    fun `項目キーに対応しない種別の値はデータなしとして読む`() {
        val state = LmuWindowsNarratorState()
        val gap = LmuWindowsClassCarGapData(1.0, 2.0)
        val cases =
            listOf(
                LmuWindowsReadoutItemKey.MyBestLap.Root to Ratio(0.5),
                LmuWindowsReadoutItemKey.TyreWear.Root to LmuWindowsManualReadoutValue.Celsius(90f),
                LmuWindowsReadoutItemKey.TyreWear.Root to LapTimeMs(83_456L),
                LmuWindowsReadoutItemKey.MyBestLap.Root to LapTimeMs(0L),
                LmuWindowsReadoutItemKey.TyreWear.Root to RemainingLaps(3),
                LmuWindowsReadoutItemKey.TyreWear.Root to ClassCarGap(gap),
                LmuWindowsReadoutItemKey.BrakeWear.Root to ClassCarGap(gap),
            )
        cases.forEach { (key, value) ->
            val decision =
                manualUseCase.determineManualReadout(state, listOf(LmuWindowsManualReadoutItem(key.value, "x", value)))
            val name = lmuWindowsManualReadoutItemName(key.value)
            assertEquals("${name}はデータがありません", decision.events.single().narratedText)
        }
    }

    @Test
    fun `ブレーキとタイヤの温度はそれぞれ摂氏の有無で欠損判定し保存順に連結する`() {
        val brake = LmuWindowsReadoutItemKey.BrakeTemperature.Root
        val tyre = LmuWindowsReadoutItemKey.TyreTemperature.Root
        val brakeItem =
            LmuWindowsManualReadoutItem(brake.value, "ブレーキ{celsius}℃", LmuWindowsManualReadoutValue.Celsius(500.5f))
        val tyreItem =
            LmuWindowsManualReadoutItem(tyre.value, "タイヤ{celsius}℃", LmuWindowsManualReadoutValue.Celsius(90.5f))
        val state = LmuWindowsNarratorState()
        val cases =
            listOf(
                listOf(brakeItem, tyreItem) to "ブレーキ501℃、タイヤ91℃",
                listOf(tyreItem, brakeItem) to "タイヤ91℃、ブレーキ501℃",
                listOf(brakeItem, tyreItem.copy(value = Ratio(1.0))) to "ブレーキ501℃、タイヤ温度はデータがありません",
                listOf(brakeItem.copy(value = null), tyreItem) to "ブレーキ温度はデータがありません、タイヤ91℃",
                listOf(brakeItem.copy(value = null), tyreItem.copy(value = Ratio(1.0))) to
                    "ブレーキ温度はデータがありません、タイヤ温度はデータがありません",
            )
        cases.forEach { (items, text) ->
            val decision = manualUseCase.determineManualReadout(state, items)
            assertEquals(state, decision.state)
            assertEquals(text, decision.events.single().narratedText)
        }
    }

    @Test
    fun `手動タイヤ温度は四捨五入と欠損と保存順を反映し警告状態を維持する`() {
        val key = LmuWindowsReadoutItemKey.TyreTemperature.Root
        val tyre = LmuWindowsReadoutItemKey.TyreWear.Root
        val state =
            LmuWindowsNarratorState(
                tyreOverheating = true,
                previousGamePhaseForTyreLowWarning = SessionPhase.GARAGE,
            )
        val temperature =
            LmuWindowsManualReadoutItem(key.value, "タイヤ温度は{celsius}℃", LmuWindowsManualReadoutValue.Celsius(90.5f))
        val tyreItem = LmuWindowsManualReadoutItem(tyre.value, "タイヤ{percent}%", Ratio(0.8))
        val cases =
            listOf(
                Triple(listOf(temperature), key, "タイヤ温度は91℃"),
                Triple(listOf(temperature.copy(value = LmuWindowsManualReadoutValue.Celsius(90.4f))), key, "タイヤ温度は90℃"),
                Triple(listOf(temperature, tyreItem), key, "タイヤ温度は91℃、タイヤ80%"),
                Triple(listOf(tyreItem, temperature), tyre, "タイヤ80%、タイヤ温度は91℃"),
                Triple(listOf(temperature.copy(value = null), tyreItem), key, "タイヤ温度はデータがありません、タイヤ80%"),
                Triple(listOf(temperature, tyreItem.copy(value = null)), key, "タイヤ温度は91℃、タイヤ摩耗はデータがありません"),
                Triple(listOf(temperature.copy(value = null)), key, "タイヤ温度はデータがありません"),
                Triple(
                    listOf(temperature.copy(value = null), tyreItem.copy(value = null)),
                    key,
                    "タイヤ温度はデータがありません、タイヤ摩耗はデータがありません",
                ),
                Triple(listOf(temperature.copy(textTemplate = "")), key, ""),
                Triple(listOf(temperature.copy(textTemplate = "温度{celsius}℃ {unknown}")), key, "温度91℃ {unknown}"),
            )
        cases.forEach { (items, firstKey, text) ->
            val decision = manualUseCase.determineManualReadout(state, items)
            assertEquals(state, decision.state)
            assertEquals(firstKey, decision.events.single().readoutItemKey)
            assertEquals(text, decision.events.single().narratedText)
        }
    }

    @Test
    fun `手動ブレーキ温度は四捨五入と欠損と保存順を反映し警告状態を維持する`() {
        val key = LmuWindowsReadoutItemKey.BrakeTemperature.Root
        val tyre = LmuWindowsReadoutItemKey.TyreWear.Root
        val state = LmuWindowsNarratorState(brakeOverheating = true)
        val temperature =
            LmuWindowsManualReadoutItem(key.value, "ブレーキ温度は{celsius}℃", LmuWindowsManualReadoutValue.Celsius(500.5f))
        val tyreItem = LmuWindowsManualReadoutItem(tyre.value, "タイヤ{percent}%", Ratio(0.8))
        val cases =
            listOf(
                Triple(listOf(temperature), key, "ブレーキ温度は501℃"),
                Triple(
                    listOf(temperature.copy(value = LmuWindowsManualReadoutValue.Celsius(500.4f))),
                    key,
                    "ブレーキ温度は500℃",
                ),
                Triple(listOf(temperature, tyreItem), key, "ブレーキ温度は501℃、タイヤ80%"),
                Triple(listOf(tyreItem, temperature), tyre, "タイヤ80%、ブレーキ温度は501℃"),
                Triple(listOf(temperature.copy(value = null), tyreItem), key, "ブレーキ温度はデータがありません、タイヤ80%"),
                Triple(listOf(temperature, tyreItem.copy(value = null)), key, "ブレーキ温度は501℃、タイヤ摩耗はデータがありません"),
                Triple(listOf(temperature.copy(value = null)), key, "ブレーキ温度はデータがありません"),
                Triple(
                    listOf(temperature.copy(value = null), tyreItem.copy(value = null)),
                    key,
                    "ブレーキ温度はデータがありません、タイヤ摩耗はデータがありません",
                ),
                Triple(listOf(temperature.copy(textTemplate = "")), key, ""),
                Triple(listOf(temperature.copy(textTemplate = "温度{celsius}℃ {unknown}")), key, "温度501℃ {unknown}"),
            )
        cases.forEach { (items, firstKey, text) ->
            val decision = manualUseCase.determineManualReadout(state, items)
            assertEquals(state, decision.state)
            assertEquals(firstKey, decision.events.single().readoutItemKey)
            assertEquals(text, decision.events.single().narratedText)
        }
    }

    @Test
    fun `手動ブレーキ残量を含むセットは欠損名と空文言と保存順を反映する`() {
        val brake = LmuWindowsReadoutItemKey.BrakeWear.Root
        val tyre = LmuWindowsReadoutItemKey.TyreWear.Root
        val state = LmuWindowsNarratorState(brakeWearWarned = true)
        val brakeItem = LmuWindowsManualReadoutItem(brake.value, "ブレーキ{percent}%", Ratio(0.425))
        val tyreItem = LmuWindowsManualReadoutItem(tyre.value, "タイヤ{percent}%", Ratio(0.8))
        val cases =
            listOf(
                Triple(listOf(brakeItem, tyreItem), brake, "ブレーキ43%、タイヤ80%"),
                Triple(listOf(tyreItem, brakeItem), tyre, "タイヤ80%、ブレーキ43%"),
                Triple(listOf(brakeItem.copy(value = null), tyreItem), brake, "ブレーキ残量はデータがありません、タイヤ80%"),
                Triple(listOf(brakeItem.copy(value = null)), brake, "ブレーキ残量はデータがありません"),
                Triple(listOf(brakeItem.copy(textTemplate = "")), brake, ""),
            )
        cases.forEach { (items, key, text) ->
            val decision = manualUseCase.determineManualReadout(state, items)
            assertEquals(state, decision.state)
            assertEquals(key, decision.events.single().readoutItemKey)
            assertEquals(text, decision.events.single().narratedText)
        }
    }

    @Test
    fun `手動燃料は保存順と欠損を反映し先頭のキーと警告済み状態を維持する`() {
        val fuel = LmuWindowsReadoutItemKey.RemainingFuel.Root
        val energy = LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root
        val fuelItem = LmuWindowsManualReadoutItem(fuel.value, "燃料は残り{percent}%", Ratio(0.425))
        val energyItem = LmuWindowsManualReadoutItem(energy.value, "VE{percent}%", Ratio(0.8))
        val state = LmuWindowsNarratorState(remainingFuelWarned = true, remainingVirtualEnergyWarned = true)
        val cases =
            listOf(
                Triple(listOf(fuelItem), fuel, "燃料は残り43%"),
                Triple(listOf(fuelItem, energyItem), fuel, "燃料は残り43%、VE80%"),
                Triple(listOf(energyItem, fuelItem), energy, "VE80%、燃料は残り43%"),
                Triple(listOf(fuelItem.copy(value = null), energyItem), fuel, "燃料残量はデータがありません、VE80%"),
                Triple(listOf(fuelItem.copy(value = null)), fuel, "燃料残量はデータがありません"),
                Triple(
                    listOf(fuelItem.copy(value = null), energyItem.copy(value = null)),
                    fuel,
                    "燃料残量はデータがありません、バーチャルエネルギー残量はデータがありません",
                ),
                Triple(listOf(fuelItem.copy(textTemplate = "")), fuel, ""),
            )
        cases.forEach { (items, key, text) ->
            val decision = manualUseCase.determineManualReadout(state, items)
            assertEquals(state, decision.state)
            assertEquals(listOf(LmuWindowsManualReadoutText(key, text)), decision.events)
        }
    }

    @Test
    fun `手動セットは比率を整数パーセントへ四捨五入して警告状態を維持する`() {
        val state = LmuWindowsNarratorState(tyreWearWarned = true, remainingVirtualEnergyWarned = true)
        val keys =
            listOf(
                LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root,
                LmuWindowsReadoutItemKey.RemainingFuel.Root,
                LmuWindowsReadoutItemKey.TyreWear.Root,
                LmuWindowsReadoutItemKey.BrakeWear.Root,
            )
        keys.forEach { key ->
            listOf(0.0 to "0", 0.424 to "42", 0.425 to "43", 1.0 to "100").forEach { (ratio, percent) ->
                val decision =
                    manualUseCase.determineManualReadout(
                        state,
                        listOf(LmuWindowsManualReadoutItem(key.value, "残り{percent}%", Ratio(ratio))),
                    )
                assertEquals(state, decision.state)
                assertEquals("残り$percent%", decision.events.single().narratedText)
                assertEquals(key, decision.events.single().readoutItemKey)
            }
        }
    }

    @Test
    fun `手動セットは順序と文言を維持して一イベントへ連結し欠損は項目名で伝える`() {
        val energy = LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root
        val tyre = LmuWindowsReadoutItemKey.TyreWear.Root
        val energyItem = LmuWindowsManualReadoutItem(energy.value, "VE{percent}%", Ratio(0.5))
        val tyreItem = LmuWindowsManualReadoutItem(tyre.value, "タイヤ{percent}%", Ratio(0.8))
        val state = LmuWindowsNarratorState(remainingVirtualEnergyWarned = true, tyreWearWarned = true)
        val cases =
            listOf(
                Triple(listOf(energyItem, tyreItem), energy, "VE50%、タイヤ80%"),
                Triple(listOf(tyreItem, energyItem), tyre, "タイヤ80%、VE50%"),
                Triple(listOf(energyItem.copy(value = null), tyreItem), energy, "バーチャルエネルギー残量はデータがありません、タイヤ80%"),
                Triple(listOf(tyreItem.copy(value = null), energyItem), tyre, "タイヤ摩耗はデータがありません、VE50%"),
                Triple(
                    listOf(energyItem.copy(value = null), tyreItem.copy(value = null)),
                    energy,
                    "バーチャルエネルギー残量はデータがありません、タイヤ摩耗はデータがありません",
                ),
                Triple(listOf(tyreItem.copy(value = null)), tyre, "タイヤ摩耗はデータがありません"),
                Triple(emptyList(), energy, "読み上げる項目がありません"),
                Triple(listOf(LmuWindowsManualReadoutItem("unknown", "無視", Ratio(1.0))), energy, "読み上げる項目がありません"),
                Triple(listOf(energyItem.copy(textTemplate = "")), energy, ""),
                Triple(listOf(energyItem.copy(textTemplate = " "), tyreItem), energy, "タイヤ80%"),
                Triple(listOf(energyItem.copy(textTemplate = ""), tyreItem.copy(textTemplate = " ")), energy, ""),
            )
        cases.forEach { (items, key, text) ->
            val decision = manualUseCase.determineManualReadout(state, items)
            assertEquals(state, decision.state)
            val event = LmuWindowsManualReadoutText(key, text)
            assertEquals(listOf(event), decision.events)
            assertEquals(text, event.narratedText)
            assertEquals(event.copy(resolvedText = "解決済み"), event.withResolvedText("解決済み"))
        }
    }

    @Test
    fun `手動セットは対応項目を先頭の上限件数までに切り詰めて開始音のキーも切り詰め後の先頭を使う`() {
        val energy = LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root
        val tyre = LmuWindowsReadoutItemKey.TyreWear.Root
        val fuel = LmuWindowsReadoutItemKey.RemainingFuel.Root
        val brake = LmuWindowsReadoutItemKey.BrakeWear.Root
        val state = LmuWindowsNarratorState()
        val items =
            listOf(
                LmuWindowsManualReadoutItem(energy.value, "VE{percent}%", Ratio(0.5)),
                LmuWindowsManualReadoutItem("unknown", "無視", Ratio(1.0)),
                LmuWindowsManualReadoutItem(tyre.value, "タイヤ{percent}%", Ratio(0.8)),
                LmuWindowsManualReadoutItem(fuel.value, "燃料{percent}%", Ratio(0.4)),
                LmuWindowsManualReadoutItem(brake.value, "ブレーキ{percent}%", Ratio(0.3)),
            )

        val decision = manualUseCase.determineManualReadout(state, items)

        assertEquals(listOf(LmuWindowsManualReadoutText(energy, "VE50%、タイヤ80%、燃料40%")), decision.events)
    }

    @Test
    fun `周回数が減少したら自己ベストをリセットして新セッションの更新を読み上げる`() {
        val first =
            myBestLapUseCase.determineMyBestLap(
                state =
                    LmuWindowsNarratorState(
                        personalBestMs = 59_000L,
                        previousBestLapTimeMs = 59_000L,
                        previousLapCount = 5,
                    ),
                telemetry = lapTelemetry(currentLap = 1, bestLapTimeMs = 69_000L),
                settings = settings(),
            )

        assertEquals(emptyList<SpeechEvent>(), first.events)
        assertEquals(69_000L, first.state.personalBestMs)
        assertEquals(69_000L, first.state.previousBestLapTimeMs)
        assertEquals(1, first.state.previousLapCount)

        val second =
            myBestLapUseCase.determineMyBestLap(
                state = first.state,
                telemetry = lapTelemetry(currentLap = 2, bestLapTimeMs = 68_000L),
                settings = settings(),
            )

        assertEquals(listOf(LmuWindowsMyBestLap(68_000L)), second.events)
        assertEquals(68_000L, second.state.personalBestMs)
        assertEquals(2, second.state.previousLapCount)
    }

    @Test
    fun `周回数が同じか増加した場合は自己ベストをリセットしない`() {
        for (currentLap in listOf(5, 6)) {
            val decision =
                myBestLapUseCase.determineMyBestLap(
                    state =
                        LmuWindowsNarratorState(
                            personalBestMs = 59_000L,
                            previousBestLapTimeMs = 69_000L,
                            previousLapCount = 5,
                        ),
                    telemetry = lapTelemetry(currentLap = currentLap, bestLapTimeMs = 68_000L),
                    settings = settings(),
                )

            assertEquals(emptyList<SpeechEvent>(), decision.events)
            assertEquals(59_000L, decision.state.personalBestMs)
            assertEquals(68_000L, decision.state.previousBestLapTimeMs)
            assertEquals(currentLap, decision.state.previousLapCount)
        }
    }

    @Test
    fun `自己ベスト判定の各経路で現在の周回数を記録する`() {
        val initialState = LmuWindowsNarratorState(previousBestLapTimeMs = 60_000L, previousLapCount = 1)
        val cases =
            listOf<Triple<LmuWindowsNarratorState, Long, Map<ReadoutItemKey, Boolean>>>(
                Triple(LmuWindowsNarratorState(), 59_000L, emptyMap()),
                Triple(initialState, 0L, emptyMap()),
                Triple(initialState, 60_000L, emptyMap()),
                Triple(initialState.copy(personalBestMs = 58_000L), 59_000L, emptyMap()),
                Triple(initialState, 59_000L, mapOf(LmuWindowsReadoutItemKey.MyBestLap.Root to false)),
                Triple(initialState, 59_000L, mapOf(LmuWindowsReadoutItemKey.MyBestLap.DetailEnabled to false)),
                Triple(initialState, 59_000L, emptyMap()),
            )
        for ((state, current, enabledStates) in cases) {
            val decision =
                myBestLapUseCase.determineMyBestLap(
                    state = state,
                    telemetry = lapTelemetry(currentLap = 2, bestLapTimeMs = current),
                    settings = settings(enabledStates = enabledStates),
                )

            assertEquals(current, decision.state.previousBestLapTimeMs)
            assertEquals(2, decision.state.previousLapCount)
        }
    }

    @Test
    fun `enabledStatesが空でも例外にならずデフォルト値で判定する`() {
        val emptySettings = settings(enabledStates = emptyMap())

        val myBestLap =
            myBestLapUseCase.determineMyBestLap(
                state = LmuWindowsNarratorState(previousBestLapTimeMs = 60_000L),
                telemetry = telemetry(bestLapTimeMs = 59_000L),
                settings = emptySettings,
            )
        val vehicleApproach =
            vehicleUseCase.determineVehicleApproach(
                state = LmuWindowsNarratorState(),
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings = emptySettings,
                observedAtMs = 0L,
            )
        val vehicleDamage =
            vehicleUseCase.determineVehicleDamage(
                state = LmuWindowsNarratorState(previousVehicleDamage = damage(overheating = false)),
                vehicleDamage = damage(overheating = true),
                settings = emptySettings,
            )
        val tyreTemperatureOverheat =
            tyreUseCase.determineTyreTemperatureOverheat(
                state = LmuWindowsNarratorState(),
                input = tyreTemperatureInput(fl = 95.0),
                settings = emptySettings.copy(tyreTemperatureHighThresholdCelsius = Celsius(90)),
            )
        val tyreTemperatureLow =
            tyreUseCase.determineTyreTemperatureLow(
                state = LmuWindowsNarratorState(previousGamePhaseForTyreLowWarning = SessionPhase.GREEN_FLAG),
                input = tyreTemperatureInput(fl = 55.0, raceFlags = clearFlags(gamePhase = SessionPhase.GARAGE)),
                settings = emptySettings,
            )
        val tyreWear =
            tyreUseCase.determineTyreWear(
                state = LmuWindowsNarratorState(),
                data = tyreWear(fl = 0.4),
                settings = emptySettings.copy(tyreWearThresholdPercentage = 50),
            )
        val remainingVirtualEnergy =
            virtualEnergyUseCase.determineRemainingVirtualEnergy(
                state = LmuWindowsNarratorState(),
                data = remainingVirtualEnergy(remainingRatio = 0.4),
                settings = emptySettings.copy(remainingVirtualEnergyThresholdPercentage = 50),
            )
        val pitTimingVirtualEnergy =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                state = LmuWindowsNarratorState(),
                telemetry = lapTelemetry(currentLap = 1, bestLapTimeMs = 90_000L),
                virtualEnergy = remainingVirtualEnergy(remainingRatio = 1.0),
                settings = emptySettings,
                observedAtMs = 0L,
            )
        val pitTimingTyreWear =
            pitTimingUseCase.determinePitTimingTyreWear(
                state = LmuWindowsNarratorState(),
                telemetry = lapTelemetry(currentLap = 1, bestLapTimeMs = 90_000L),
                tyreWear = tyreWear(fl = 1.0),
                settings = emptySettings,
                observedAtMs = 0L,
            )
        val raceFlags =
            raceFlagUseCase.determineRaceFlags(
                state = LmuWindowsNarratorState(previousRaceFlags = clearFlags()),
                raceFlags = clearFlags(gamePhase = SessionPhase.RED_FLAG),
                settings = emptySettings,
            )

        // LmuWindows.VehicleDamage.RootはREADOUT_ENABLED_STATE_DEFAULTでfalseのため読み上げない。
        assertEquals(emptyList<SpeechEvent>(), vehicleDamage.events)
        // それ以外の項目はデフォルトtrue/READOUT_ENABLED_STATE_DEFAULT準拠で判定され、例外は投げない。
        assertNotNull(myBestLap)
        assertNotNull(vehicleApproach)
        assertNotNull(tyreTemperatureOverheat)
        assertNotNull(tyreTemperatureLow)
        assertNotNull(tyreWear)
        assertNotNull(remainingVirtualEnergy)
        assertNotNull(pitTimingVirtualEnergy)
        assertNotNull(pitTimingTyreWear)
        assertNotNull(raceFlags)
    }

    @Test
    fun `初回の自己ベストラップは状態だけ更新する`() {
        val decision =
            myBestLapUseCase.determineMyBestLap(
                state = LmuWindowsNarratorState(),
                telemetry = telemetry(bestLapTimeMs = 60_000L),
                settings = settings(),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(60_000L, decision.state.previousBestLapTimeMs)
    }

    @Test
    fun `自己ベストラップが更新されると更新後のタイムを持つイベントを返す`() {
        val first =
            myBestLapUseCase.determineMyBestLap(
                state = LmuWindowsNarratorState(),
                telemetry = telemetry(bestLapTimeMs = 60_000L),
                settings = settings(),
            )

        val second =
            myBestLapUseCase.determineMyBestLap(
                state = first.state,
                telemetry = telemetry(bestLapTimeMs = 59_000L),
                settings = settings(),
            )

        assertEquals(listOf(LmuWindowsMyBestLap(59_000L)), second.events)
        assertEquals(59_000L, second.state.personalBestMs)
    }

    @Test
    fun `ベストラップタイムが0以下なら自己ベストラップを読み上げない`() {
        val first =
            myBestLapUseCase.determineMyBestLap(
                state = LmuWindowsNarratorState(),
                telemetry = telemetry(bestLapTimeMs = 60_000L),
                settings = settings(),
            )

        val second =
            myBestLapUseCase.determineMyBestLap(
                state = first.state,
                telemetry = telemetry(bestLapTimeMs = 0L),
                settings = settings(),
            )

        assertEquals(emptyList<SpeechEvent>(), second.events)
    }

    @Test
    fun `前回のベストラップタイムが0以下でも更新条件を満たせば自己ベストラップを読み上げる`() {
        val first =
            myBestLapUseCase.determineMyBestLap(
                state = LmuWindowsNarratorState(),
                telemetry = telemetry(bestLapTimeMs = 0L),
                settings = settings(),
            )

        val second =
            myBestLapUseCase.determineMyBestLap(
                state = first.state,
                telemetry = telemetry(bestLapTimeMs = 59_000L),
                settings = settings(),
            )

        assertEquals(listOf(LmuWindowsMyBestLap(59_000L)), second.events)
    }

    @Test
    fun `初回に観測したベストが0を挟んで復帰しても読み上げず更新したら読み上げる`() {
        val first =
            myBestLapUseCase.determineMyBestLap(
                state = LmuWindowsNarratorState(),
                telemetry = telemetry(bestLapTimeMs = 110_000L),
                settings = settings(),
            )
        val missing =
            myBestLapUseCase.determineMyBestLap(
                state = first.state,
                telemetry = telemetry(bestLapTimeMs = 0L),
                settings = settings(),
            )
        val recovered =
            myBestLapUseCase.determineMyBestLap(
                state = missing.state,
                telemetry = telemetry(bestLapTimeMs = 110_000L),
                settings = settings(),
            )
        val improved =
            myBestLapUseCase.determineMyBestLap(
                state = recovered.state,
                telemetry = telemetry(bestLapTimeMs = 109_000L),
                settings = settings(),
            )

        assertEquals(110_000L, missing.state.personalBestMs)
        assertEquals(emptyList<SpeechEvent>(), recovered.events)
        assertEquals(listOf(LmuWindowsMyBestLap(109_000L)), improved.events)
    }

    @Test
    fun `項目が無効の間に更新したベストは有効化後に0から復帰しても読み上げない`() {
        for (disabledKey in listOf(
            LmuWindowsReadoutItemKey.MyBestLap.Root,
            LmuWindowsReadoutItemKey.MyBestLap.DetailEnabled,
        )) {
            val disabled =
                myBestLapUseCase.determineMyBestLap(
                    state = LmuWindowsNarratorState(previousBestLapTimeMs = 60_000L),
                    telemetry = telemetry(bestLapTimeMs = 59_000L),
                    settings = settings(enabledStates = allEnabledStates + mapOf(disabledKey to false)),
                )
            val missing =
                myBestLapUseCase.determineMyBestLap(
                    state = disabled.state,
                    telemetry = telemetry(bestLapTimeMs = 0L),
                    settings = settings(),
                )
            val recovered =
                myBestLapUseCase.determineMyBestLap(
                    state = missing.state,
                    telemetry = telemetry(bestLapTimeMs = 59_000L),
                    settings = settings(),
                )

            assertEquals(59_000L, disabled.state.personalBestMs)
            assertEquals(emptyList<SpeechEvent>(), recovered.events)
        }
    }

    @Test
    fun `前回より遅いラップタイムでは読み上げない`() {
        val first =
            myBestLapUseCase.determineMyBestLap(
                state = LmuWindowsNarratorState(),
                telemetry = telemetry(bestLapTimeMs = 60_000L),
                settings = settings(),
            )

        val second =
            myBestLapUseCase.determineMyBestLap(
                state = first.state,
                telemetry = telemetry(bestLapTimeMs = 61_000L),
                settings = settings(),
            )

        assertEquals(emptyList<SpeechEvent>(), second.events)
    }

    @Test
    fun `既に記録している自己ベストより遅ければ読み上げない`() {
        val first =
            myBestLapUseCase.determineMyBestLap(
                state = LmuWindowsNarratorState(),
                telemetry = telemetry(bestLapTimeMs = 60_000L),
                settings = settings(),
            )
        val second =
            myBestLapUseCase.determineMyBestLap(
                state = first.state,
                telemetry = telemetry(bestLapTimeMs = 59_000L),
                settings = settings(),
            )

        val third =
            myBestLapUseCase.determineMyBestLap(
                state = second.state.copy(previousBestLapTimeMs = 65_000L),
                telemetry = telemetry(bestLapTimeMs = 60_000L),
                settings = settings(),
            )

        assertEquals(emptyList<SpeechEvent>(), third.events)
    }

    @Test
    fun `自己ベストラップ項目が無効なら読み上げない`() {
        val first =
            myBestLapUseCase.determineMyBestLap(
                state = LmuWindowsNarratorState(),
                telemetry = telemetry(bestLapTimeMs = 60_000L),
                settings =
                    settings(
                        enabledStates = allEnabledStates + mapOf(LmuWindowsReadoutItemKey.MyBestLap.Root to false),
                    ),
            )

        val second =
            myBestLapUseCase.determineMyBestLap(
                state = first.state,
                telemetry = telemetry(bestLapTimeMs = 59_000L),
                settings =
                    settings(
                        enabledStates = allEnabledStates + mapOf(LmuWindowsReadoutItemKey.MyBestLap.Root to false),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), second.events)
    }

    @Test
    fun `自己ベストラップの読み上げはRootが有効でもdetailPane側のスイッチが無効なら読み上げない`() {
        val first =
            myBestLapUseCase.determineMyBestLap(
                state = LmuWindowsNarratorState(),
                telemetry = telemetry(bestLapTimeMs = 60_000L),
                settings =
                    settings(
                        enabledStates =
                            allEnabledStates + mapOf(LmuWindowsReadoutItemKey.MyBestLap.DetailEnabled to false),
                    ),
            )

        val second =
            myBestLapUseCase.determineMyBestLap(
                state = first.state,
                telemetry = telemetry(bestLapTimeMs = 59_000L),
                settings =
                    settings(
                        enabledStates =
                            allEnabledStates + mapOf(LmuWindowsReadoutItemKey.MyBestLap.DetailEnabled to false),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), second.events)
    }

    @Test
    fun `左接近が50ms継続するとCarLeftを返す`() {
        val first =
            vehicleUseCase.determineVehicleApproach(
                state = LmuWindowsNarratorState(),
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings = settings(),
                observedAtMs = 0L,
            )

        val second =
            vehicleUseCase.determineVehicleApproach(
                state = first.state,
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings = settings(),
                observedAtMs = 50L,
            )

        assertEquals(emptyList<SpeechEvent>(), first.events)
        assertEquals(listOf(LmuWindowsCarLeft()), second.events)
    }

    @Test
    fun `右接近の開始時はCarRightを返す`() {
        val first =
            vehicleUseCase.determineVehicleApproach(
                state = LmuWindowsNarratorState(),
                vehicleApproach = rightVehicleApproach(vehicleId = 1),
                settings = settings(),
                observedAtMs = 0L,
            )

        val second =
            vehicleUseCase.determineVehicleApproach(
                state = first.state,
                vehicleApproach = rightVehicleApproach(vehicleId = 1),
                settings = settings(),
                observedAtMs = 50L,
            )

        assertEquals(listOf(LmuWindowsCarRight()), second.events)
    }

    @Test
    fun `50ms未満の接近では読み上げない`() {
        val first =
            vehicleUseCase.determineVehicleApproach(
                state = LmuWindowsNarratorState(),
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings = settings(),
                observedAtMs = 0L,
            )

        val second =
            vehicleUseCase.determineVehicleApproach(
                state = first.state,
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings = settings(),
                observedAtMs = 49L,
            )

        assertEquals(emptyList<SpeechEvent>(), second.events)
    }

    @Test
    fun `左右同時接近は読み上げない`() {
        val first =
            vehicleUseCase.determineVehicleApproach(
                state = LmuWindowsNarratorState(),
                vehicleApproach = leftAndRightVehicleApproach(),
                settings = settings(),
                observedAtMs = 0L,
            )

        val second =
            vehicleUseCase.determineVehicleApproach(
                state = first.state,
                vehicleApproach = leftAndRightVehicleApproach(),
                settings = settings(),
                observedAtMs = 50L,
            )

        assertEquals(emptyList<SpeechEvent>(), second.events)
    }

    @Test
    fun `接近読み上げ無効時は状態だけ更新する`() {
        val decision =
            vehicleUseCase.determineVehicleApproach(
                state = LmuWindowsNarratorState(),
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings =
                    settings(
                        enabledStates =
                            allEnabledStates +
                                mapOf(
                                    LmuWindowsReadoutItemKey.VehicleApproach.StartReadout to false,
                                ),
                    ),
                observedAtMs = 0L,
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertNotNull(decision.state.vehicleApproachState.left[1])
    }

    @Test
    fun `1周目スキップ中の0周目は接近を読み上げない`() {
        val first =
            vehicleUseCase.determineVehicleApproach(
                state = LmuWindowsNarratorState(),
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings = settings(skipFirstLap = true, currentLap = 0),
                observedAtMs = 0L,
            )

        val second =
            vehicleUseCase.determineVehicleApproach(
                state = first.state,
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings = settings(skipFirstLap = true, currentLap = 0),
                observedAtMs = 50L,
            )

        assertEquals(emptyList<SpeechEvent>(), second.events)
    }

    @Test
    fun `車両接近項目が無効なら接近を読み上げない`() {
        val first =
            vehicleUseCase.determineVehicleApproach(
                state = LmuWindowsNarratorState(),
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings =
                    settings(
                        enabledStates =
                            allEnabledStates + mapOf(LmuWindowsReadoutItemKey.VehicleApproach.Root to false),
                    ),
                observedAtMs = 0L,
            )

        val second =
            vehicleUseCase.determineVehicleApproach(
                state = first.state,
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings =
                    settings(
                        enabledStates =
                            allEnabledStates + mapOf(LmuWindowsReadoutItemKey.VehicleApproach.Root to false),
                    ),
                observedAtMs = 50L,
            )

        assertEquals(emptyList<SpeechEvent>(), second.events)
    }

    @Test
    fun `左接近が閾値秒数継続するとCarLeftSustainedを返す`() {
        val first =
            vehicleUseCase.determineVehicleApproach(
                state = LmuWindowsNarratorState(),
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings = settings(sustainedApproachDurationSeconds = 7),
                observedAtMs = 0L,
            )

        val second =
            vehicleUseCase.determineVehicleApproach(
                state = first.state,
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings = settings(sustainedApproachDurationSeconds = 7),
                observedAtMs = 7_000L,
            )

        assertEquals(listOf(LmuWindowsCarLeft(), LmuWindowsCarLeftSustained()), second.events)
    }

    @Test
    fun `右接近が閾値秒数継続するとCarRightSustainedを返す`() {
        val first =
            vehicleUseCase.determineVehicleApproach(
                state = LmuWindowsNarratorState(),
                vehicleApproach = rightVehicleApproach(vehicleId = 1),
                settings = settings(sustainedApproachDurationSeconds = 7),
                observedAtMs = 0L,
            )

        val second =
            vehicleUseCase.determineVehicleApproach(
                state = first.state,
                vehicleApproach = rightVehicleApproach(vehicleId = 1),
                settings = settings(sustainedApproachDurationSeconds = 7),
                observedAtMs = 7_000L,
            )

        assertEquals(listOf(LmuWindowsCarRight(), LmuWindowsCarRightSustained()), second.events)
    }

    @Test
    fun `左右同時に継続接近しても読み上げない`() {
        val first =
            vehicleUseCase.determineVehicleApproach(
                state = LmuWindowsNarratorState(),
                vehicleApproach = leftAndRightVehicleApproach(),
                settings = settings(sustainedApproachDurationSeconds = 7),
                observedAtMs = 0L,
            )

        val second =
            vehicleUseCase.determineVehicleApproach(
                state = first.state,
                vehicleApproach = leftAndRightVehicleApproach(),
                settings = settings(sustainedApproachDurationSeconds = 7),
                observedAtMs = 7_000L,
            )

        assertEquals(emptyList<SpeechEvent>(), second.events)
    }

    @Test
    fun `閾値秒数未満では継続接近を読み上げない`() {
        val first =
            vehicleUseCase.determineVehicleApproach(
                state = LmuWindowsNarratorState(),
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings = settings(sustainedApproachDurationSeconds = 7),
                observedAtMs = 0L,
            )

        val second =
            vehicleUseCase.determineVehicleApproach(
                state = first.state,
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings = settings(sustainedApproachDurationSeconds = 7),
                observedAtMs = 6_999L,
            )

        assertEquals(listOf(LmuWindowsCarLeft()), second.events)
    }

    @Test
    fun `接近継続時の読み上げが無効なら継続接近を読み上げない`() {
        val disabledStates =
            allEnabledStates +
                mapOf(
                    LmuWindowsReadoutItemKey.VehicleApproach.Sustained to false,
                )
        val first =
            vehicleUseCase.determineVehicleApproach(
                state = LmuWindowsNarratorState(),
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings = settings(enabledStates = disabledStates, sustainedApproachDurationSeconds = 7),
                observedAtMs = 0L,
            )

        val second =
            vehicleUseCase.determineVehicleApproach(
                state = first.state,
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings = settings(enabledStates = disabledStates, sustainedApproachDurationSeconds = 7),
                observedAtMs = 7_000L,
            )

        assertEquals(listOf(LmuWindowsCarLeft()), second.events)
    }

    @Test
    fun `車両接近項目が無効なら継続接近も読み上げない`() {
        val disabledStates =
            allEnabledStates +
                mapOf(
                    LmuWindowsReadoutItemKey.VehicleApproach.Root to false,
                )
        val first =
            vehicleUseCase.determineVehicleApproach(
                state = LmuWindowsNarratorState(),
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings = settings(enabledStates = disabledStates, sustainedApproachDurationSeconds = 7),
                observedAtMs = 0L,
            )

        val second =
            vehicleUseCase.determineVehicleApproach(
                state = first.state,
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings = settings(enabledStates = disabledStates, sustainedApproachDurationSeconds = 7),
                observedAtMs = 7_000L,
            )

        assertEquals(emptyList<SpeechEvent>(), second.events)
    }

    @Test
    fun `一度読み上げた継続接近は同じ側の接近が続いても再度読み上げない`() {
        val first =
            vehicleUseCase.determineVehicleApproach(
                state = LmuWindowsNarratorState(),
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings = settings(sustainedApproachDurationSeconds = 7),
                observedAtMs = 0L,
            )
        val second =
            vehicleUseCase.determineVehicleApproach(
                state = first.state,
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings = settings(sustainedApproachDurationSeconds = 7),
                observedAtMs = 7_000L,
            )

        val third =
            vehicleUseCase.determineVehicleApproach(
                state = second.state,
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings = settings(sustainedApproachDurationSeconds = 7),
                observedAtMs = 14_000L,
            )

        assertEquals(emptyList<SpeechEvent>(), third.events)
    }

    @Test
    fun `初回のフラッグ情報は状態だけ更新する`() {
        val decision =
            raceFlagUseCase.determineRaceFlags(
                state = LmuWindowsNarratorState(),
                raceFlags = clearFlags(playerFlag = PrimaryFlag.BLUE),
                settings = settings(),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(PrimaryFlag.BLUE, decision.state.previousRaceFlags?.playerFlag)
    }

    @Test
    fun `フラッグの変化を読み上げイベントに変換する`() {
        val first =
            raceFlagUseCase.determineRaceFlags(
                state = LmuWindowsNarratorState(),
                raceFlags = clearFlags(),
                settings = settings(),
            )

        val second =
            raceFlagUseCase.determineRaceFlags(
                state = first.state,
                raceFlags =
                    clearFlags(
                        gamePhase = SessionPhase.FULL_COURSE_YELLOW,
                        playerFlag = PrimaryFlag.BLUE,
                        sectorFlags = listOf(SectorFlagState.CLEAR, SectorFlagState.YELLOW, SectorFlagState.CLEAR),
                    ),
                settings = settings(),
            )

        assertEquals(
            listOf(
                LmuWindowsBlueFlag(),
                LmuWindowsYellowFlag(),
                LmuWindowsFullCourseYellow(),
            ),
            second.events,
        )
    }

    @Test
    fun `レッドフラッグの変化をRedFlagイベントに変換する`() {
        val first =
            raceFlagUseCase.determineRaceFlags(
                state = LmuWindowsNarratorState(),
                raceFlags = clearFlags(),
                settings = settings(),
            )

        val second =
            raceFlagUseCase.determineRaceFlags(
                state = first.state,
                raceFlags = clearFlags(gamePhase = SessionPhase.RED_FLAG),
                settings = settings(),
            )

        assertEquals(listOf(LmuWindowsRedFlag()), second.events)
    }

    @Test
    fun `フラッグが継続しても再度読み上げない`() {
        listOf(
            "ブルーフラッグ" to { clearFlags(playerFlag = PrimaryFlag.BLUE) },
            "イエローセクター" to {
                clearFlags(sectorFlags = listOf(SectorFlagState.YELLOW, SectorFlagState.CLEAR, SectorFlagState.CLEAR))
            },
            "フルコースイエロー" to { clearFlags(gamePhase = SessionPhase.FULL_COURSE_YELLOW) },
            "レッドフラッグ" to { clearFlags(gamePhase = SessionPhase.RED_FLAG) },
        ).forEach { (name, flags) ->
            val first =
                raceFlagUseCase.determineRaceFlags(
                    state = LmuWindowsNarratorState(),
                    raceFlags = flags(),
                    settings = settings(),
                )

            val second =
                raceFlagUseCase.determineRaceFlags(
                    state = first.state,
                    raceFlags = flags(),
                    settings = settings(),
                )

            assertEquals(emptyList<SpeechEvent>(), second.events, name)
        }
    }

    @Test
    fun `フルコースイエロー項目が無効なら読み上げない`() {
        val first =
            raceFlagUseCase.determineRaceFlags(
                state = LmuWindowsNarratorState(),
                raceFlags = clearFlags(),
                settings =
                    settings(
                        enabledStates =
                            allEnabledStates + mapOf(LmuWindowsReadoutItemKey.Flag.FullCourseYellow to false),
                    ),
            )

        val second =
            raceFlagUseCase.determineRaceFlags(
                state = first.state,
                raceFlags = clearFlags(gamePhase = SessionPhase.FULL_COURSE_YELLOW),
                settings =
                    settings(
                        enabledStates =
                            allEnabledStates + mapOf(LmuWindowsReadoutItemKey.Flag.FullCourseYellow to false),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), second.events)
    }

    @Test
    fun `無効なフラッグ項目は読み上げない`() {
        val first =
            raceFlagUseCase.determineRaceFlags(
                state = LmuWindowsNarratorState(),
                raceFlags = clearFlags(),
                settings = settings(),
            )

        val second =
            raceFlagUseCase.determineRaceFlags(
                state = first.state,
                raceFlags =
                    clearFlags(
                        gamePhase = SessionPhase.RED_FLAG,
                        playerFlag = PrimaryFlag.BLUE,
                        sectorFlags = listOf(SectorFlagState.YELLOW, SectorFlagState.CLEAR, SectorFlagState.CLEAR),
                    ),
                settings =
                    settings(
                        enabledStates =
                            allEnabledStates +
                                mapOf(
                                    LmuWindowsReadoutItemKey.Flag.BlueFlag to false,
                                    LmuWindowsReadoutItemKey.Flag.SectorYellowFlag to false,
                                    LmuWindowsReadoutItemKey.Flag.RedFlag to false,
                                ),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), second.events)
    }

    @Test
    fun `フラッグ項目が無効なら詳細フラッグ項目が有効でも読み上げない`() {
        val first =
            raceFlagUseCase.determineRaceFlags(
                state = LmuWindowsNarratorState(),
                raceFlags = clearFlags(),
                settings = settings(),
            )

        val second =
            raceFlagUseCase.determineRaceFlags(
                state = first.state,
                raceFlags =
                    clearFlags(
                        gamePhase = SessionPhase.FULL_COURSE_YELLOW,
                        playerFlag = PrimaryFlag.BLUE,
                        sectorFlags = listOf(SectorFlagState.YELLOW, SectorFlagState.CLEAR, SectorFlagState.CLEAR),
                    ),
                settings =
                    settings(
                        enabledStates =
                            allEnabledStates +
                                mapOf(
                                    LmuWindowsReadoutItemKey.Flag.Root to false,
                                ),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), second.events)
        assertEquals(SessionPhase.FULL_COURSE_YELLOW, second.state.previousRaceFlags?.gamePhase)
    }

    @Test
    fun `初回の車両故障情報は状態だけ更新する`() {
        val decision =
            vehicleUseCase.determineVehicleDamage(
                state = LmuWindowsNarratorState(),
                vehicleDamage = damage(overheating = true),
                settings = settings(),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(true, decision.state.previousVehicleDamage?.overheating)
    }

    @Test
    fun `オーバーヒートがfalseからtrueに変化するとOverheatingを返す`() {
        val first =
            vehicleUseCase.determineVehicleDamage(
                state = LmuWindowsNarratorState(),
                vehicleDamage = damage(overheating = false),
                settings = settings(),
            )

        val second =
            vehicleUseCase.determineVehicleDamage(
                state = first.state,
                vehicleDamage = damage(overheating = true),
                settings = settings(),
            )

        assertEquals(listOf(LmuWindowsOverheating()), second.events)
    }

    @Test
    fun `オーバーヒート・部品脱落・タイヤ脱落が継続しても再度読み上げない`() {
        val overheating = damage(overheating = true)
        val partDetached = damage(partDetached = true)
        val tyreDetached = tyreDetached(WheelIndex.FRONT_LEFT)
        listOf(
            "オーバーヒート" to
                vehicleUseCase.determineVehicleDamage(
                    state = LmuWindowsNarratorState(previousVehicleDamage = overheating),
                    vehicleDamage = overheating,
                    settings = settings(),
                ),
            "部品脱落" to
                vehicleUseCase.determineVehicleDamage(
                    state = LmuWindowsNarratorState(previousVehicleDamage = partDetached),
                    vehicleDamage = partDetached,
                    settings = settings(),
                ),
            "タイヤ脱落" to
                vehicleUseCase.determineTyreDetached(
                    state = LmuWindowsNarratorState(previousTyreDetached = tyreDetached),
                    tyreDetached = tyreDetached,
                    settings = settings(),
                ),
        ).forEach { (name, decision) ->
            assertEquals(emptyList<SpeechEvent>(), decision.events, name)
        }
    }

    @Test
    fun `オーバーヒートしていない状態が継続しても読み上げない`() {
        val first =
            vehicleUseCase.determineVehicleDamage(
                state = LmuWindowsNarratorState(),
                vehicleDamage = damage(overheating = false),
                settings = settings(),
            )

        val second =
            vehicleUseCase.determineVehicleDamage(
                state = first.state,
                vehicleDamage = damage(overheating = false),
                settings = settings(),
            )

        assertEquals(emptyList<SpeechEvent>(), second.events)
    }

    @Test
    fun `オーバーヒート項目が無効なら読み上げない`() {
        val decision =
            vehicleUseCase.determineVehicleDamage(
                state = LmuWindowsNarratorState(previousVehicleDamage = damage(overheating = false)),
                vehicleDamage = damage(overheating = true),
                settings =
                    settings(
                        enabledStates =
                            allEnabledStates + mapOf(LmuWindowsReadoutItemKey.VehicleDamage.Overheat to false),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
    }

    @Test
    fun `車両故障項目が無効なら読み上げない`() {
        val decision =
            vehicleUseCase.determineVehicleDamage(
                state = LmuWindowsNarratorState(previousVehicleDamage = damage(overheating = false)),
                vehicleDamage = damage(overheating = true),
                settings =
                    settings(
                        enabledStates = allEnabledStates + mapOf(LmuWindowsReadoutItemKey.VehicleDamage.Root to false),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
    }

    @Test
    fun `部品脱落がfalseからtrueに変化するとPartDetachedを返す`() {
        val first =
            vehicleUseCase.determineVehicleDamage(
                state = LmuWindowsNarratorState(),
                vehicleDamage = damage(partDetached = false),
                settings = settings(),
            )

        val second =
            vehicleUseCase.determineVehicleDamage(
                state = first.state,
                vehicleDamage = damage(partDetached = true),
                settings = settings(),
            )

        assertEquals(listOf(LmuWindowsPartDetached()), second.events)
    }

    @Test
    fun `部品脱落項目が無効なら読み上げない`() {
        val decision =
            vehicleUseCase.determineVehicleDamage(
                state = LmuWindowsNarratorState(previousVehicleDamage = damage(partDetached = false)),
                vehicleDamage = damage(partDetached = true),
                settings =
                    settings(
                        enabledStates =
                            allEnabledStates + mapOf(LmuWindowsReadoutItemKey.VehicleDamage.PartDetached to false),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
    }

    @Test
    fun `オーバーヒートと部品脱落が同時にtrueへ変化すると両方読み上げる`() {
        val first =
            vehicleUseCase.determineVehicleDamage(
                state = LmuWindowsNarratorState(),
                vehicleDamage = damage(overheating = false, partDetached = false),
                settings = settings(),
            )

        val second =
            vehicleUseCase.determineVehicleDamage(
                state = first.state,
                vehicleDamage = damage(overheating = true, partDetached = true),
                settings = settings(),
            )

        assertEquals(listOf(LmuWindowsOverheating(), LmuWindowsPartDetached()), second.events)
    }

    @Test
    fun `初回のデータでは読み上げず previousTyreDetached を保存する`() {
        val decision =
            vehicleUseCase.determineTyreDetached(
                state = LmuWindowsNarratorState(),
                tyreDetached = tyreDetached(WheelIndex.FRONT_LEFT),
                settings = settings(),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(tyreDetached(WheelIndex.FRONT_LEFT), decision.state.previousTyreDetached)
    }

    @Test
    fun `タイヤ脱落がfalseからtrueに変化するとTyreDetachedを返す`() {
        val first =
            vehicleUseCase.determineTyreDetached(
                state = LmuWindowsNarratorState(),
                tyreDetached = tyreDetached(),
                settings = settings(),
            )

        val second =
            vehicleUseCase.determineTyreDetached(
                state = first.state,
                tyreDetached = tyreDetached(WheelIndex.FRONT_LEFT),
                settings = settings(),
            )

        assertEquals(listOf(LmuWindowsTyreDetached()), second.events)
    }

    @Test
    fun `タイヤ脱落項目が無効なら読み上げない`() {
        val decision =
            vehicleUseCase.determineTyreDetached(
                state = LmuWindowsNarratorState(previousTyreDetached = tyreDetached()),
                tyreDetached = tyreDetached(WheelIndex.FRONT_LEFT),
                settings =
                    settings(
                        enabledStates =
                            allEnabledStates + mapOf(LmuWindowsReadoutItemKey.VehicleDamage.TyreDetached to false),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
    }

    @Test
    fun `VehicleDamage項目全体が無効なら読み上げない`() {
        val decision =
            vehicleUseCase.determineTyreDetached(
                state = LmuWindowsNarratorState(previousTyreDetached = tyreDetached()),
                tyreDetached = tyreDetached(WheelIndex.FRONT_LEFT),
                settings =
                    settings(
                        enabledStates = allEnabledStates + mapOf(LmuWindowsReadoutItemKey.VehicleDamage.Root to false),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
    }

    @Test
    fun `別のタイヤが新たに脱落しても再度読み上げる`() {
        val first =
            vehicleUseCase.determineTyreDetached(
                state = LmuWindowsNarratorState(),
                tyreDetached = tyreDetached(WheelIndex.FRONT_LEFT),
                settings = settings(),
            )

        val second =
            vehicleUseCase.determineTyreDetached(
                state = first.state,
                tyreDetached = tyreDetached(WheelIndex.FRONT_LEFT, WheelIndex.REAR_RIGHT),
                settings = settings(),
            )

        assertEquals(listOf(LmuWindowsTyreDetached()), second.events)
    }

    @Test
    fun `いずれかのタイヤが閾値以上になると TyreOverheat を返す`() {
        val decision =
            tyreUseCase.determineTyreTemperatureOverheat(
                state = LmuWindowsNarratorState(),
                input = tyreTemperatureInput(fl = 95.0),
                settings = settings(tyreTemperatureHighThresholdCelsius = 90),
            )

        assertEquals(listOf(LmuWindowsTyreOverheat(95)), decision.events)
        assertEquals(true, decision.state.tyreOverheating)
    }

    @Test
    fun `NaNや無限大のタイヤ温度は除外して有限値の最高温度で過熱と低温を読み上げる`() {
        val input =
            tyreTemperatureInput(
                fl = 96.0,
                fr = Double.NaN,
                rl = Double.POSITIVE_INFINITY,
                rr = 20.0,
                raceFlags = clearFlags(gamePhase = SessionPhase.GARAGE),
            )
        val overheat =
            tyreUseCase.determineTyreTemperatureOverheat(
                LmuWindowsNarratorState(),
                input,
                settings(tyreTemperatureHighThresholdCelsius = 90),
            )
        val cold =
            tyreUseCase.determineTyreTemperatureLow(
                LmuWindowsNarratorState(previousGamePhaseForTyreLowWarning = SessionPhase.GREEN_FLAG),
                input,
                settings(),
            )

        assertEquals(listOf(LmuWindowsTyreOverheat(96)), overheat.events)
        assertEquals(listOf(LmuWindowsTyreCold(96)), cold.events)
    }

    @Test
    fun `全輪のタイヤ温度がNaNや無限大なら過熱も低温も読み上げない`() {
        val input =
            tyreTemperatureInput(
                fl = Double.NaN,
                fr = Double.POSITIVE_INFINITY,
                rl = Double.NEGATIVE_INFINITY,
                rr = Double.NaN,
                raceFlags = clearFlags(gamePhase = SessionPhase.GARAGE),
            )
        val overheat =
            tyreUseCase.determineTyreTemperatureOverheat(
                LmuWindowsNarratorState(),
                input,
                settings(tyreTemperatureHighThresholdCelsius = 90),
            )
        val cold =
            tyreUseCase.determineTyreTemperatureLow(
                LmuWindowsNarratorState(previousGamePhaseForTyreLowWarning = SessionPhase.GREEN_FLAG),
                input,
                settings(),
            )

        assertEquals(emptyList(), overheat.events)
        assertEquals(false, overheat.state.tyreOverheating)
        assertEquals(emptyList(), cold.events)
    }

    @Test
    fun `過熱中に全輪のタイヤ温度がNaNや無限大になっても過熱状態を保つ`() {
        val decision =
            tyreUseCase.determineTyreTemperatureOverheat(
                LmuWindowsNarratorState(tyreOverheating = true),
                tyreTemperatureInput(
                    fl = Double.NaN,
                    fr = Double.POSITIVE_INFINITY,
                    rl = Double.NEGATIVE_INFINITY,
                    rr = Double.NaN,
                    raceFlags = clearFlags(gamePhase = SessionPhase.GARAGE),
                ),
                settings(tyreTemperatureHighThresholdCelsius = 90),
            )

        assertEquals(emptyList(), decision.events)
        assertEquals(true, decision.state.tyreOverheating)
    }

    @Test
    fun `過熱と低温の警告は全輪の最高温度を四捨五入する`() {
        listOf(99.5 to 100, 99.4 to 99).forEach { (temperature, expected) ->
            WheelIndex.entries.forEach { hottestWheel ->
                val input =
                    TyreTemperatureReadoutInput(
                        tyreCarcassTemperature =
                            LmuWindowsTyreCarcassTemperatureData(
                                wheels =
                                    WheelIndex.entries.associateWith {
                                        CelsiusReading(if (it == hottestWheel) temperature.toFloat() else 55f)
                                    },
                            ),
                        raceFlags = clearFlags(gamePhase = SessionPhase.GARAGE),
                    )
                val overheat =
                    tyreUseCase.determineTyreTemperatureOverheat(
                        LmuWindowsNarratorState(),
                        input,
                        settings(tyreTemperatureHighThresholdCelsius = 90),
                    )
                val cold =
                    tyreUseCase.determineTyreTemperatureLow(
                        LmuWindowsNarratorState(previousGamePhaseForTyreLowWarning = SessionPhase.GREEN_FLAG),
                        input,
                        settings(),
                    )
                assertEquals(listOf(LmuWindowsTyreOverheat(expected)), overheat.events)
                assertEquals(listOf(LmuWindowsTyreCold(expected)), cold.events)
            }
        }
    }

    @Test
    fun `高温状態が継続しても再度読み上げない`() {
        val state = LmuWindowsNarratorState(tyreOverheating = true)
        val decision =
            tyreUseCase.determineTyreTemperatureOverheat(
                state = state,
                input = tyreTemperatureInput(fl = 95.0),
                settings = settings(tyreTemperatureHighThresholdCelsius = 90),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(true, decision.state.tyreOverheating)
    }

    @Test
    fun `全タイヤが閾値以下に戻ると再度読み上げ可能になる`() {
        val overheatState =
            tyreUseCase
                .determineTyreTemperatureOverheat(
                    state = LmuWindowsNarratorState(),
                    input = tyreTemperatureInput(fl = 95.0),
                    settings = settings(tyreTemperatureHighThresholdCelsius = 90),
                ).state

        val cooledState =
            tyreUseCase
                .determineTyreTemperatureOverheat(
                    state = overheatState,
                    input = tyreTemperatureInput(fl = 85.0),
                    settings = settings(tyreTemperatureHighThresholdCelsius = 90),
                ).state

        val reovertState =
            tyreUseCase.determineTyreTemperatureOverheat(
                state = cooledState,
                input = tyreTemperatureInput(fl = 95.0),
                settings = settings(tyreTemperatureHighThresholdCelsius = 90),
            )

        assertEquals(false, cooledState.tyreOverheating)
        assertEquals(listOf(LmuWindowsTyreOverheat(95)), reovertState.events)
    }

    @Test
    fun `過熱の閾値が未確定なら過熱状態を変えず読み上げない`() {
        val state = LmuWindowsNarratorState()
        val decision =
            tyreUseCase.determineTyreTemperatureOverheat(
                state = state,
                input = tyreTemperatureInput(fl = 150.0),
                settings = settings().copy(tyreTemperatureHighThresholdCelsius = null),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(state, decision.state)
    }

    @Test
    fun `ヒステリシス範囲内の初期温度では過熱状態にならない`() {
        val decision =
            tyreUseCase.determineTyreTemperatureOverheat(
                state = LmuWindowsNarratorState(),
                input = tyreTemperatureInput(fl = 87.0),
                settings = settings(tyreTemperatureHighThresholdCelsius = 90),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(false, decision.state.tyreOverheating)
    }

    @Test
    fun `タイヤ温度項目が無効なら過熱警告スイッチがONでも読み上げない`() {
        val decision =
            tyreUseCase.determineTyreTemperatureOverheat(
                state = LmuWindowsNarratorState(),
                input = tyreTemperatureInput(fl = 95.0),
                settings =
                    settings(
                        tyreTemperatureHighThresholdCelsius = 90,
                        enabledStates =
                            allEnabledStates +
                                mapOf(
                                    LmuWindowsReadoutItemKey.TyreTemperature.Root to false,
                                    LmuWindowsReadoutItemKey.TyreTemperature.OverheatWarning to true,
                                ),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(true, decision.state.tyreOverheating)
    }

    @Test
    fun `無効中に過熱した状態で再有効化しても読み上げない`() {
        val disabledState =
            tyreUseCase
                .determineTyreTemperatureOverheat(
                    state = LmuWindowsNarratorState(),
                    input = tyreTemperatureInput(fl = 95.0),
                    settings =
                        settings(
                            tyreTemperatureHighThresholdCelsius = 90,
                            enabledStates =
                                allEnabledStates + mapOf(LmuWindowsReadoutItemKey.TyreTemperature.Root to false),
                        ),
                ).state

        val reenabledDecision =
            tyreUseCase.determineTyreTemperatureOverheat(
                state = disabledState,
                input = tyreTemperatureInput(fl = 95.0),
                settings = settings(tyreTemperatureHighThresholdCelsius = 90),
            )

        assertEquals(emptyList<SpeechEvent>(), reenabledDecision.events)
    }

    @Test
    fun `過熱警告スイッチがOFFの場合は読み上げられない`() {
        val decision =
            tyreUseCase.determineTyreTemperatureOverheat(
                state = LmuWindowsNarratorState(),
                input = tyreTemperatureInput(fl = 95.0),
                settings =
                    settings(
                        tyreTemperatureHighThresholdCelsius = 90,
                        enabledStates =
                            allEnabledStates +
                                mapOf(
                                    LmuWindowsReadoutItemKey.TyreTemperature.OverheatWarning to false,
                                ),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(true, decision.state.tyreOverheating)
    }

    @Test
    fun `いずれかのタイヤの残存率が閾値以下になると TyreWearWarning を返す`() {
        val decision =
            tyreUseCase.determineTyreWear(
                state = LmuWindowsNarratorState(),
                data = tyreWear(fl = 0.4),
                settings = settings(tyreWearThresholdPercentage = 50),
            )

        assertEquals(listOf(LmuWindowsTyreWearWarning(50)), decision.events)
        assertEquals(true, decision.state.tyreWearWarned)
    }

    @Test
    fun `摩耗警告状態が継続しても再度読み上げない`() {
        val state = LmuWindowsNarratorState(tyreWearWarned = true)
        val decision =
            tyreUseCase.determineTyreWear(
                state = state,
                data = tyreWear(fl = 0.4),
                settings = settings(tyreWearThresholdPercentage = 50),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(true, decision.state.tyreWearWarned)
    }

    @Test
    fun `全タイヤが閾値を上回ると再度読み上げ可能になる`() {
        val warnedState =
            tyreUseCase
                .determineTyreWear(
                    state = LmuWindowsNarratorState(),
                    data = tyreWear(fl = 0.4),
                    settings = settings(tyreWearThresholdPercentage = 50),
                ).state

        val recoveredState =
            tyreUseCase
                .determineTyreWear(
                    state = warnedState,
                    data = tyreWear(fl = 0.6),
                    settings = settings(tyreWearThresholdPercentage = 50),
                ).state

        val rewarnedDecision =
            tyreUseCase.determineTyreWear(
                state = recoveredState,
                data = tyreWear(fl = 0.4),
                settings = settings(tyreWearThresholdPercentage = 50),
            )

        assertEquals(false, recoveredState.tyreWearWarned)
        assertEquals(listOf(LmuWindowsTyreWearWarning(50)), rewarnedDecision.events)
    }

    @Test
    fun `いずれのタイヤも閾値を上回るなら読み上げない`() {
        val decision =
            tyreUseCase.determineTyreWear(
                state = LmuWindowsNarratorState(),
                data = tyreWear(fl = 0.9),
                settings = settings(tyreWearThresholdPercentage = 50),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(false, decision.state.tyreWearWarned)
    }

    @Test
    fun `タイヤ摩耗項目が無効なら読み上げない`() {
        val decision =
            tyreUseCase.determineTyreWear(
                state = LmuWindowsNarratorState(),
                data = tyreWear(fl = 0.4),
                settings =
                    settings(
                        tyreWearThresholdPercentage = 50,
                        enabledStates = allEnabledStates + mapOf(LmuWindowsReadoutItemKey.TyreWear.Root to false),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(true, decision.state.tyreWearWarned)
    }

    @Test
    fun `タイヤ摩耗のdetailPaneスイッチが無効なら読み上げない`() {
        val decision =
            tyreUseCase.determineTyreWear(
                state = LmuWindowsNarratorState(),
                data = tyreWear(fl = 0.4),
                settings =
                    settings(
                        tyreWearThresholdPercentage = 50,
                        enabledStates =
                            allEnabledStates +
                                mapOf(LmuWindowsReadoutItemKey.TyreWear.WarningReadout to false),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(true, decision.state.tyreWearWarned)
    }

    @Test
    fun `いずれかのブレーキが閾値以上になると BrakeOverheat を返す`() {
        val decision =
            brakeUseCase.determineBrakeTemperatureOverheat(
                state = LmuWindowsNarratorState(),
                data = brakeTemperature(fl = 750.0),
                settings = settings(brakeTemperatureHighThresholdCelsius = 650),
            )

        assertEquals(listOf(LmuWindowsBrakeOverheat(650)), decision.events)
        assertEquals(true, decision.state.brakeOverheating)
    }

    @Test
    fun `無限大のブレーキ温度だけでは過熱と判定しない`() {
        val decision =
            brakeUseCase.determineBrakeTemperatureOverheat(
                state = LmuWindowsNarratorState(),
                data = brakeTemperature(fl = Double.POSITIVE_INFINITY),
                settings = settings(brakeTemperatureHighThresholdCelsius = 650),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(false, decision.state.brakeOverheating)
    }

    @Test
    fun `NaNのブレーキ温度があっても残りの車輪が冷えれば過熱状態を解除する`() {
        val decision =
            brakeUseCase.determineBrakeTemperatureOverheat(
                state = LmuWindowsNarratorState(brakeOverheating = true),
                data = brakeTemperature(fl = Double.NaN),
                settings = settings(brakeTemperatureHighThresholdCelsius = 650),
            )

        assertEquals(false, decision.state.brakeOverheating)
    }

    @Test
    fun `全輪のブレーキ温度がNaNや無限大なら過熱状態を保つ`() {
        val decision =
            brakeUseCase.determineBrakeTemperatureOverheat(
                state = LmuWindowsNarratorState(brakeOverheating = true),
                data =
                    brakeTemperature(
                        fl = Double.NaN,
                        fr = Double.POSITIVE_INFINITY,
                        rl = Double.NEGATIVE_INFINITY,
                        rr = Double.NaN,
                    ),
                settings = settings(brakeTemperatureHighThresholdCelsius = 650),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(true, decision.state.brakeOverheating)
    }

    @Test
    fun `ブレーキ高温状態が継続しても再度読み上げない`() {
        val state = LmuWindowsNarratorState(brakeOverheating = true)
        val decision =
            brakeUseCase.determineBrakeTemperatureOverheat(
                state = state,
                data = brakeTemperature(fl = 750.0),
                settings = settings(),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(true, decision.state.brakeOverheating)
    }

    @Test
    fun `いずれかのブレーキ残量が閾値以下になると BrakeWearLow を返す`() {
        val decision =
            brakeUseCase.determineBrakeWearLow(
                state = LmuWindowsNarratorState(),
                data = brakeWear(fl = 18),
                settings = settings(brakeWearLowThresholdPercent = 20),
            )

        assertEquals(listOf(LmuWindowsBrakeWearLow(20)), decision.events)
        assertEquals(true, decision.state.brakeWearWarned)
    }

    @Test
    fun `ブレーキ残量が閾値ちょうどでも BrakeWearLow を返す`() {
        val decision =
            brakeUseCase.determineBrakeWearLow(
                state = LmuWindowsNarratorState(),
                data = brakeWear(rr = 20),
                settings = settings(brakeWearLowThresholdPercent = 20),
            )

        assertEquals(listOf(LmuWindowsBrakeWearLow(20)), decision.events)
    }

    @Test
    fun `全ブレーキの残量が閾値を超えていれば読み上げない`() {
        val decision =
            brakeUseCase.determineBrakeWearLow(
                state = LmuWindowsNarratorState(),
                data = brakeWear(),
                settings = settings(brakeWearLowThresholdPercent = 20),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(false, decision.state.brakeWearWarned)
    }

    @Test
    fun `ブレーキ残量低下が継続しても再度読み上げない`() {
        val decision =
            brakeUseCase.determineBrakeWearLow(
                state = LmuWindowsNarratorState(brakeWearWarned = true),
                data = brakeWear(fl = 10),
                settings = settings(),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(true, decision.state.brakeWearWarned)
    }

    @Test
    fun `ブレーキ交換で残量が閾値を超えると再度読み上げ可能になる`() {
        val warnedState =
            brakeUseCase
                .determineBrakeWearLow(LmuWindowsNarratorState(), brakeWear(fl = 10), settings())
                .state
        val replacedState = brakeUseCase.determineBrakeWearLow(warnedState, brakeWear(), settings()).state
        val decision = brakeUseCase.determineBrakeWearLow(replacedState, brakeWear(fl = 10), settings())

        assertEquals(false, replacedState.brakeWearWarned)
        assertEquals(listOf(LmuWindowsBrakeWearLow(20)), decision.events)
    }

    @Test
    fun `ブレーキ摩耗のルートスイッチが無効だと読み上げない`() {
        val decision =
            brakeUseCase.determineBrakeWearLow(
                state = LmuWindowsNarratorState(),
                data = brakeWear(fl = 10),
                settings =
                    settings(
                        enabledStates =
                            allEnabledStates + mapOf(LmuWindowsReadoutItemKey.BrakeWear.Root to false),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(true, decision.state.brakeWearWarned)
    }

    @Test
    fun `ブレーキ摩耗の警告スイッチが無効だと読み上げない`() {
        val decision =
            brakeUseCase.determineBrakeWearLow(
                state = LmuWindowsNarratorState(),
                data = brakeWear(fl = 10),
                settings =
                    settings(
                        enabledStates =
                            allEnabledStates + mapOf(LmuWindowsReadoutItemKey.BrakeWear.WarningReadout to false),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
    }

    @Test
    fun `全ブレーキがヒステリシス下限以下に冷えると再度読み上げ可能になる`() {
        val overheatState =
            brakeUseCase
                .determineBrakeTemperatureOverheat(
                    state = LmuWindowsNarratorState(),
                    data = brakeTemperature(fl = 750.0),
                    settings = settings(),
                ).state

        val cooledState =
            brakeUseCase
                .determineBrakeTemperatureOverheat(
                    state = overheatState,
                    data = brakeTemperature(fl = 600.0),
                    settings = settings(),
                ).state

        val reovertDecision =
            brakeUseCase.determineBrakeTemperatureOverheat(
                state = cooledState,
                data = brakeTemperature(fl = 750.0),
                settings = settings(),
            )

        assertEquals(false, cooledState.brakeOverheating)
        assertEquals(listOf(LmuWindowsBrakeOverheat(700)), reovertDecision.events)
    }

    @Test
    fun `ヒステリシス下限をわずかに上回る温度では過熱状態を維持し再度読み上げない`() {
        val overheatState =
            brakeUseCase
                .determineBrakeTemperatureOverheat(
                    state = LmuWindowsNarratorState(),
                    data = brakeTemperature(fl = 750.0),
                    settings = settings(),
                ).state

        val cooledDecision =
            brakeUseCase.determineBrakeTemperatureOverheat(
                state = overheatState,
                data = brakeTemperature(fl = 601.0),
                settings = settings(),
            )

        val decision =
            brakeUseCase.determineBrakeTemperatureOverheat(
                state = cooledDecision.state,
                data = brakeTemperature(fl = 750.0),
                settings = settings(),
            )

        assertEquals(true, cooledDecision.state.brakeOverheating)
        assertEquals(emptyList<SpeechEvent>(), cooledDecision.events)
        assertEquals(emptyList<SpeechEvent>(), decision.events)
    }

    @Test
    fun `ブレーキ温度項目が無効なら読み上げない`() {
        val decision =
            brakeUseCase.determineBrakeTemperatureOverheat(
                state = LmuWindowsNarratorState(),
                data = brakeTemperature(fl = 750.0),
                settings =
                    settings(
                        enabledStates =
                            allEnabledStates + mapOf(LmuWindowsReadoutItemKey.BrakeTemperature.Root to false),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(true, decision.state.brakeOverheating)
    }

    @Test
    fun `ブレーキ温度のdetailPaneスイッチが無効なら読み上げない`() {
        val decision =
            brakeUseCase.determineBrakeTemperatureOverheat(
                state = LmuWindowsNarratorState(),
                data = brakeTemperature(fl = 750.0),
                settings =
                    settings(
                        enabledStates =
                            allEnabledStates +
                                mapOf(LmuWindowsReadoutItemKey.BrakeTemperature.WarningReadout to false),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(true, decision.state.brakeOverheating)
    }

    @Test
    fun `残量が閾値以下になると RemainingVirtualEnergyWarning を返す`() {
        val decision =
            virtualEnergyUseCase.determineRemainingVirtualEnergy(
                state = LmuWindowsNarratorState(),
                data = remainingVirtualEnergy(remainingRatio = 0.4),
                settings = settings(remainingVirtualEnergyThresholdPercentage = 50),
            )

        assertEquals(listOf(LmuWindowsRemainingVirtualEnergyWarning(50)), decision.events)
        assertEquals(true, decision.state.remainingVirtualEnergyWarned)
    }

    @Test
    fun `energySourceがFuelならVE警告せず警告済み状態を維持する`() {
        val state = LmuWindowsNarratorState(remainingVirtualEnergyWarned = false)
        val decision =
            virtualEnergyUseCase.determineRemainingVirtualEnergy(
                state = state,
                data = remainingVirtualEnergy(remainingRatio = 0.1),
                settings =
                    settings(
                        remainingVirtualEnergyThresholdPercentage = 50,
                        energySource = LmuWindowsEnergySource.Fuel,
                    ),
            )
        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(false, decision.state.remainingVirtualEnergyWarned)
    }

    @Test
    fun `残量警告状態が継続しても再度読み上げない`() {
        val state = LmuWindowsNarratorState(remainingVirtualEnergyWarned = true)
        val decision =
            virtualEnergyUseCase.determineRemainingVirtualEnergy(
                state = state,
                data = remainingVirtualEnergy(remainingRatio = 0.4),
                settings = settings(remainingVirtualEnergyThresholdPercentage = 50),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(true, decision.state.remainingVirtualEnergyWarned)
    }

    @Test
    fun `残量が閾値より上に戻ると再度読み上げ可能になる`() {
        val warnedState =
            virtualEnergyUseCase
                .determineRemainingVirtualEnergy(
                    state = LmuWindowsNarratorState(),
                    data = remainingVirtualEnergy(remainingRatio = 0.4),
                    settings = settings(remainingVirtualEnergyThresholdPercentage = 50),
                ).state

        val recoveredState =
            virtualEnergyUseCase
                .determineRemainingVirtualEnergy(
                    state = warnedState,
                    data = remainingVirtualEnergy(remainingRatio = 0.6),
                    settings = settings(remainingVirtualEnergyThresholdPercentage = 50),
                ).state

        val rewarnedDecision =
            virtualEnergyUseCase.determineRemainingVirtualEnergy(
                state = recoveredState,
                data = remainingVirtualEnergy(remainingRatio = 0.4),
                settings = settings(remainingVirtualEnergyThresholdPercentage = 50),
            )

        assertEquals(false, recoveredState.remainingVirtualEnergyWarned)
        assertEquals(listOf(LmuWindowsRemainingVirtualEnergyWarning(50)), rewarnedDecision.events)
    }

    @Test
    fun `残量が閾値より上なら読み上げない`() {
        val decision =
            virtualEnergyUseCase.determineRemainingVirtualEnergy(
                state = LmuWindowsNarratorState(),
                data = remainingVirtualEnergy(remainingRatio = 0.6),
                settings = settings(remainingVirtualEnergyThresholdPercentage = 50),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(false, decision.state.remainingVirtualEnergyWarned)
    }

    @Test
    fun `バーチャルエネルギー残量項目が無効なら読み上げない`() {
        val decision =
            virtualEnergyUseCase.determineRemainingVirtualEnergy(
                state = LmuWindowsNarratorState(),
                data = remainingVirtualEnergy(remainingRatio = 0.4),
                settings =
                    settings(
                        remainingVirtualEnergyThresholdPercentage = 50,
                        enabledStates =
                            allEnabledStates +
                                mapOf(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root to false),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(true, decision.state.remainingVirtualEnergyWarned)
    }

    @Test
    fun `バーチャルエネルギー残量のdetailPaneスイッチが無効なら読み上げない`() {
        val decision =
            virtualEnergyUseCase.determineRemainingVirtualEnergy(
                state = LmuWindowsNarratorState(),
                data = remainingVirtualEnergy(remainingRatio = 0.4),
                settings =
                    settings(
                        remainingVirtualEnergyThresholdPercentage = 50,
                        enabledStates =
                            allEnabledStates +
                                mapOf(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.WarningReadout to false),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(true, decision.state.remainingVirtualEnergyWarned)
    }

    @Test
    fun `閾値ちょうどは高温扱い`() {
        val decision =
            tyreUseCase.determineTyreTemperatureOverheat(
                state = LmuWindowsNarratorState(),
                input = tyreTemperatureInput(fl = 90.0),
                settings = settings(tyreTemperatureHighThresholdCelsius = 90),
            )

        assertEquals(listOf(LmuWindowsTyreOverheat(90)), decision.events)
    }

    @Test
    fun `ヒステリシス範囲内に下がっただけでは過熱状態を維持し再度読み上げない`() {
        val overheatState =
            tyreUseCase
                .determineTyreTemperatureOverheat(
                    state = LmuWindowsNarratorState(),
                    input = tyreTemperatureInput(fl = 95.0),
                    settings = settings(tyreTemperatureHighThresholdCelsius = 90),
                ).state

        val bandState =
            tyreUseCase.determineTyreTemperatureOverheat(
                state = overheatState,
                input = tyreTemperatureInput(fl = 87.0),
                settings = settings(tyreTemperatureHighThresholdCelsius = 90),
            )

        val reheatedDecision =
            tyreUseCase.determineTyreTemperatureOverheat(
                state = bandState.state,
                input = tyreTemperatureInput(fl = 91.0),
                settings = settings(tyreTemperatureHighThresholdCelsius = 90),
            )

        assertEquals(true, bandState.state.tyreOverheating)
        assertEquals(emptyList<SpeechEvent>(), bandState.events)
        assertEquals(emptyList<SpeechEvent>(), reheatedDecision.events)
    }

    @Test
    fun `初回のgamePhase観測では低温でも読み上げない`() {
        val decision =
            tyreUseCase.determineTyreTemperatureLow(
                state = LmuWindowsNarratorState(),
                input = tyreTemperatureInput(fl = 55.0, raceFlags = clearFlags(gamePhase = SessionPhase.GARAGE)),
                settings = settings(),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(SessionPhase.GARAGE, decision.state.previousGamePhaseForTyreLowWarning)
    }

    @Test
    fun `ガレージに遷移した瞬間に低温タイヤがあるとTyreColdを返す`() {
        val decision =
            tyreUseCase.determineTyreTemperatureLow(
                state = LmuWindowsNarratorState(previousGamePhaseForTyreLowWarning = SessionPhase.GREEN_FLAG),
                input = tyreTemperatureInput(fl = 55.0, raceFlags = clearFlags(gamePhase = SessionPhase.GARAGE)),
                settings = settings(),
            )

        assertEquals(listOf(LmuWindowsTyreCold(55)), decision.events)
    }

    @Test
    fun `対象外のgamePhaseに遷移しても読み上げない`() {
        val decision =
            tyreUseCase.determineTyreTemperatureLow(
                state = LmuWindowsNarratorState(previousGamePhaseForTyreLowWarning = SessionPhase.GREEN_FLAG),
                input = tyreTemperatureInput(fl = 55.0, raceFlags = clearFlags(gamePhase = SessionPhase.COUNTDOWN)),
                settings = settings(),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
    }

    @Test
    fun `gamePhaseが変化しなければ低温でも読み上げない`() {
        val decision =
            tyreUseCase.determineTyreTemperatureLow(
                state = LmuWindowsNarratorState(previousGamePhaseForTyreLowWarning = SessionPhase.GARAGE),
                input = tyreTemperatureInput(fl = 55.0, raceFlags = clearFlags(gamePhase = SessionPhase.GARAGE)),
                settings = settings(),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
    }

    @Test
    fun `1輪でも60度以下なら読み上げる`() {
        val decision =
            tyreUseCase.determineTyreTemperatureLow(
                state = LmuWindowsNarratorState(previousGamePhaseForTyreLowWarning = SessionPhase.GREEN_FLAG),
                input =
                    tyreTemperatureInput(
                        fl = 60.0,
                        fr = 80.0,
                        rl = 80.0,
                        rr = 80.0,
                        raceFlags = clearFlags(gamePhase = SessionPhase.WARM_UP),
                    ),
                settings = settings(),
            )

        assertEquals(listOf(LmuWindowsTyreCold(80)), decision.events)
    }

    @Test
    fun `全タイヤが60度超なら読み上げない`() {
        val decision =
            tyreUseCase.determineTyreTemperatureLow(
                state = LmuWindowsNarratorState(previousGamePhaseForTyreLowWarning = SessionPhase.GREEN_FLAG),
                input =
                    tyreTemperatureInput(
                        fl = 61.0,
                        fr = 80.0,
                        rl = 80.0,
                        rr = 80.0,
                        raceFlags = clearFlags(gamePhase = SessionPhase.WARM_UP),
                    ),
                settings = settings(),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
    }

    @Test
    fun `選択解除されたgamePhaseに遷移しても読み上げない`() {
        val decision =
            tyreUseCase.determineTyreTemperatureLow(
                state = LmuWindowsNarratorState(previousGamePhaseForTyreLowWarning = SessionPhase.GREEN_FLAG),
                input = tyreTemperatureInput(fl = 55.0, raceFlags = clearFlags(gamePhase = SessionPhase.GARAGE)),
                settings =
                    settings().copy(
                        tyreTemperatureLowWarningPhases =
                            setOf(
                                SessionPhase.WARM_UP,
                                SessionPhase.GRID_WALK,
                                SessionPhase.FORMATION,
                            ),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
    }

    @Test
    fun `低温警告スイッチがOFFの場合は読み上げられない`() {
        val decision =
            tyreUseCase.determineTyreTemperatureLow(
                state = LmuWindowsNarratorState(previousGamePhaseForTyreLowWarning = SessionPhase.GREEN_FLAG),
                input = tyreTemperatureInput(fl = 55.0, raceFlags = clearFlags(gamePhase = SessionPhase.GARAGE)),
                settings =
                    settings(
                        enabledStates =
                            allEnabledStates +
                                mapOf(
                                    LmuWindowsReadoutItemKey.TyreTemperature.LowWarning to false,
                                ),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
    }

    @Test
    fun `タイヤ温度項目が無効なら低温警告スイッチがONでも読み上げない`() {
        val decision =
            tyreUseCase.determineTyreTemperatureLow(
                state = LmuWindowsNarratorState(previousGamePhaseForTyreLowWarning = SessionPhase.GREEN_FLAG),
                input = tyreTemperatureInput(fl = 55.0, raceFlags = clearFlags(gamePhase = SessionPhase.GARAGE)),
                settings =
                    settings(
                        enabledStates =
                            allEnabledStates +
                                mapOf(
                                    LmuWindowsReadoutItemKey.TyreTemperature.Root to false,
                                    LmuWindowsReadoutItemKey.TyreTemperature.LowWarning to true,
                                ),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
    }

    @Test
    fun `バーチャルエネルギーのピットタイミング読み上げ記録は対応する履歴だけを更新する`() {
        val state =
            pitTimingBoundaryState().copy(
                pitTimingVirtualEnergy = LmuWindowsPitTimingItemState(lastAnnouncedLaps = 3, lastEvaluationLap = 5),
                pitTimingTyreWear = LmuWindowsPitTimingItemState(lastAnnouncedLaps = 2, lastEvaluationLap = 5),
            )

        val announcedState =
            pitTimingUseCase.recordPitTimingAnnounced(
                state,
                LmuWindowsPitTimingWarning(0, PitTimingSource.VirtualEnergy),
            )

        assertEquals(
            state.copy(
                pitTimingVirtualEnergy = LmuWindowsPitTimingItemState(lastAnnouncedLaps = 0, lastEvaluationLap = 5),
            ),
            announcedState,
        )
    }

    @Test
    fun `タイヤ摩耗のピットタイミング読み上げ記録は対応する履歴だけを更新する`() {
        val state =
            pitTimingBoundaryState().copy(
                pitTimingVirtualEnergy = LmuWindowsPitTimingItemState(lastAnnouncedLaps = 3, lastEvaluationLap = 5),
                pitTimingTyreWear = LmuWindowsPitTimingItemState(lastAnnouncedLaps = 2, lastEvaluationLap = 5),
            )

        val announcedState =
            pitTimingUseCase.recordPitTimingAnnounced(state, LmuWindowsPitTimingWarning(0, PitTimingSource.TyreWear))

        assertEquals(
            state.copy(pitTimingTyreWear = LmuWindowsPitTimingItemState(lastAnnouncedLaps = 0, lastEvaluationLap = 5)),
            announcedState,
        )
    }

    @Test
    fun `手動セットは非有限の比率をデータ無しとして扱う`() {
        val key = LmuWindowsReadoutItemKey.TyreWear.Root
        val missing =
            manualUseCase.determineManualReadout(
                LmuWindowsNarratorState(),
                listOf(LmuWindowsManualReadoutItem(key.value, "残り{percent}%", null)),
            )
        listOf(Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY).forEach { ratio ->
            val decision =
                manualUseCase.determineManualReadout(
                    LmuWindowsNarratorState(),
                    listOf(LmuWindowsManualReadoutItem(key.value, "残り{percent}%", Ratio(ratio))),
                )
            assertEquals(missing, decision)
        }
    }

    @Test
    fun `バーチャルエネルギーが非有限なら残り0周と誤警告せず状態を変更しない`() {
        val state = pitTimingReadyState()
        listOf(Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY).forEach { ratio ->
            val decision =
                pitTimingUseCase.determinePitTimingVirtualEnergy(
                    state = state,
                    telemetry = lapTelemetry(currentLap = 3, bestLapTimeMs = 90_000L),
                    virtualEnergy = remainingVirtualEnergy(remainingRatio = ratio),
                    settings = settings(),
                    observedAtMs = 70_000L,
                )
            assertEquals(LmuWindowsNarratorReadoutDecision(state, emptyList()), decision)
        }
    }

    @Test
    fun `全輪のタイヤ摩耗が非有限なら残り0周と誤警告せず状態を変更しない`() {
        val state = pitTimingReadyState()
        listOf(Double.NaN, Double.POSITIVE_INFINITY).forEach { ratio ->
            val decision =
                pitTimingUseCase.determinePitTimingTyreWear(
                    state = state,
                    telemetry = lapTelemetry(currentLap = 3, bestLapTimeMs = 90_000L),
                    tyreWear = tyreWear(ratio, ratio, ratio, ratio),
                    settings = settings(),
                    observedAtMs = 70_000L,
                )
            assertEquals(LmuWindowsNarratorReadoutDecision(state, emptyList()), decision)
        }
    }

    @Test
    fun `バーチャルエネルギー予想残り周回数は直近に完走したラップの消費率を使って最速ラップの30秒前を過ぎたら読み上げる`() {
        val firstLapDecision =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                state = pitTimingBoundaryState(),
                telemetry = lapTelemetry(currentLap = 1, bestLapTimeMs = 90_000L),
                virtualEnergy = remainingVirtualEnergy(remainingRatio = 1.0),
                settings = settings(),
                observedAtMs = 0L,
            )
        val midLap1Decision =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                state = firstLapDecision.state.observedJustBefore(45_000L),
                telemetry = lapTelemetry(currentLap = 1, bestLapTimeMs = 90_000L),
                virtualEnergy = remainingVirtualEnergy(remainingRatio = 0.9),
                settings = settings(),
                observedAtMs = 45_000L,
            )
        // ラップ1完走時の消費率(0.1)が、ラップ2開始時に次回以降の推定基準として採用される。
        val lapStartDecision =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                state = midLap1Decision.state.observedJustBefore(90_000L),
                telemetry = lapTelemetry(currentLap = 2, bestLapTimeMs = 90_000L),
                virtualEnergy = remainingVirtualEnergy(remainingRatio = 0.8),
                settings = settings(pitTimingVirtualEnergyLapsThreshold = 3),
                observedAtMs = 90_000L,
            )
        val decision =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                state = lapStartDecision.state.observedJustBefore(150_000L),
                telemetry = lapTelemetry(currentLap = 2, bestLapTimeMs = 90_000L),
                virtualEnergy = remainingVirtualEnergy(remainingRatio = 0.05),
                settings = settings(pitTimingVirtualEnergyLapsThreshold = 3),
                observedAtMs = 150_000L,
            )

        assertEquals(
            0.1,
            lapStartDecision.state.pitTimingVirtualEnergy.trackingState.lastValidLapConsumption ?: 0.0,
            1e-9,
        )
        assertEquals(
            listOf(LmuWindowsPitTimingWarning(0, source = PitTimingSource.VirtualEnergy)),
            decision.events,
        )
        assertEquals(2, decision.state.pitTimingVirtualEnergy.lastEvaluationLap)
        assertEquals(-1, decision.state.pitTimingVirtualEnergy.lastAnnouncedLaps)
        val announcedState =
            pitTimingUseCase.recordPitTimingAnnounced(
                decision.state,
                LmuWindowsPitTimingWarning(0, PitTimingSource.VirtualEnergy),
            )
        assertEquals(0, announcedState.pitTimingVirtualEnergy.lastAnnouncedLaps)
    }

    @Test
    fun `energySourceがFuelならピットタイミングVE警告を出さず消費量の追跡と評価周の更新を続ける`() {
        val firstLapDecision =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                state = pitTimingBoundaryState(),
                telemetry = lapTelemetry(currentLap = 1, bestLapTimeMs = 90_000L),
                virtualEnergy = remainingVirtualEnergy(remainingRatio = 1.0),
                settings = settings(energySource = LmuWindowsEnergySource.Fuel),
                observedAtMs = 0L,
            )
        val midLap1Decision =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                state = firstLapDecision.state.observedJustBefore(45_000L),
                telemetry = lapTelemetry(currentLap = 1, bestLapTimeMs = 90_000L),
                virtualEnergy = remainingVirtualEnergy(remainingRatio = 0.9),
                settings = settings(energySource = LmuWindowsEnergySource.Fuel),
                observedAtMs = 45_000L,
            )
        // ラップ1完走時の消費率(0.1)が、ラップ2開始時に次回以降の推定基準として採用される。
        val lapStartDecision =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                state = midLap1Decision.state.observedJustBefore(90_000L),
                telemetry = lapTelemetry(currentLap = 2, bestLapTimeMs = 90_000L),
                virtualEnergy = remainingVirtualEnergy(remainingRatio = 0.8),
                settings =
                    settings(
                        pitTimingVirtualEnergyLapsThreshold = 3,
                        energySource = LmuWindowsEnergySource.Fuel,
                    ),
                observedAtMs = 90_000L,
            )
        val decision =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                state = lapStartDecision.state.observedJustBefore(150_000L),
                telemetry = lapTelemetry(currentLap = 2, bestLapTimeMs = 90_000L),
                virtualEnergy = remainingVirtualEnergy(remainingRatio = 0.05),
                settings =
                    settings(
                        pitTimingVirtualEnergyLapsThreshold = 3,
                        energySource = LmuWindowsEnergySource.Fuel,
                    ),
                observedAtMs = 150_000L,
            )

        assertEquals(
            0.1,
            lapStartDecision.state.pitTimingVirtualEnergy.trackingState.lastValidLapConsumption ?: 0.0,
            1e-9,
        )
        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(2, decision.state.pitTimingVirtualEnergy.lastEvaluationLap)
        assertEquals(-1, decision.state.pitTimingVirtualEnergy.lastAnnouncedLaps)
        val trackingState = decision.state.pitTimingVirtualEnergy.trackingState
        assertEquals(2, trackingState.currentLap)
        assertEquals(0.05, trackingState.currentValue)
        assertEquals(150_000L, trackingState.observedAtMs)
        assertEquals(0.1, trackingState.lastValidLapConsumption ?: 0.0, 1e-9)
    }

    @Test
    fun `ピットタイミング項目が無効でも平均消費量の計算に成功したラップは評価済みとして記録する`() {
        val firstLapDecision =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                state = pitTimingBoundaryState(),
                telemetry = lapTelemetry(currentLap = 1, bestLapTimeMs = 90_000L),
                virtualEnergy = remainingVirtualEnergy(remainingRatio = 1.0),
                settings = settings(enabledStates = pitTimingDisabledStates),
                observedAtMs = 0L,
            )
        val midLap1Decision =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                state = firstLapDecision.state.observedJustBefore(45_000L),
                telemetry = lapTelemetry(currentLap = 1, bestLapTimeMs = 90_000L),
                virtualEnergy = remainingVirtualEnergy(remainingRatio = 0.9),
                settings = settings(enabledStates = pitTimingDisabledStates),
                observedAtMs = 45_000L,
            )
        val lapStartDecision =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                state = midLap1Decision.state.observedJustBefore(90_000L),
                telemetry = lapTelemetry(currentLap = 2, bestLapTimeMs = 90_000L),
                virtualEnergy = remainingVirtualEnergy(remainingRatio = 0.8),
                settings = settings(enabledStates = pitTimingDisabledStates),
                observedAtMs = 90_000L,
            )
        // 平均消費量(0.1)の計算に成功した後、項目が無効なため読み上げない早期returnに到達する。
        val decision =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                state = lapStartDecision.state.observedJustBefore(150_000L),
                telemetry = lapTelemetry(currentLap = 2, bestLapTimeMs = 90_000L),
                virtualEnergy = remainingVirtualEnergy(remainingRatio = 0.05),
                settings = settings(enabledStates = pitTimingDisabledStates),
                observedAtMs = 150_000L,
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(2, decision.state.pitTimingVirtualEnergy.lastEvaluationLap)
    }

    @Test
    fun `バーチャルエネルギー予想残り周回数は読み上げタイミング前なら読み上げない`() {
        val firstLapDecision =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                state = pitTimingBoundaryState(),
                telemetry = lapTelemetry(currentLap = 1, bestLapTimeMs = 90_000L),
                virtualEnergy = remainingVirtualEnergy(remainingRatio = 1.0),
                settings = settings(),
                observedAtMs = 0L,
            )
        val nextLapDecision =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                state = firstLapDecision.state,
                telemetry = lapTelemetry(currentLap = 2, bestLapTimeMs = 90_000L),
                virtualEnergy = remainingVirtualEnergy(remainingRatio = 0.1),
                settings = settings(),
                observedAtMs = 100_000L,
            )
        val decision =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                state = nextLapDecision.state,
                telemetry = lapTelemetry(currentLap = 2, bestLapTimeMs = 90_000L),
                virtualEnergy = remainingVirtualEnergy(remainingRatio = 0.1),
                settings = settings(),
                observedAtMs = 159_999L,
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(-1, decision.state.pitTimingVirtualEnergy.lastEvaluationLap)
    }

    @Test
    fun `ピットタイミング項目が無効ならバーチャルエネルギー予想残り周回数を読み上げない`() {
        val firstLapDecision =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                state = pitTimingBoundaryState(),
                telemetry = lapTelemetry(currentLap = 1, bestLapTimeMs = 90_000L),
                virtualEnergy = remainingVirtualEnergy(remainingRatio = 1.0),
                settings = settings(enabledStates = pitTimingDisabledStates),
                observedAtMs = 0L,
            )
        val nextLapDecision =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                state = firstLapDecision.state,
                telemetry = lapTelemetry(currentLap = 2, bestLapTimeMs = 90_000L),
                virtualEnergy = remainingVirtualEnergy(remainingRatio = 0.1),
                settings = settings(enabledStates = pitTimingDisabledStates),
                observedAtMs = 100_000L,
            )
        val decision =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                state = nextLapDecision.state,
                telemetry = lapTelemetry(currentLap = 2, bestLapTimeMs = 90_000L),
                virtualEnergy = remainingVirtualEnergy(remainingRatio = 0.1),
                settings = settings(enabledStates = pitTimingDisabledStates),
                observedAtMs = 160_000L,
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(-1, decision.state.pitTimingVirtualEnergy.lastEvaluationLap)
    }

    @Test
    fun `給油した周は推定基準から除外され補充直後は再度読み上げる`() {
        val firstLapDecision =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                state = pitTimingBoundaryState(),
                telemetry = lapTelemetry(currentLap = 1, bestLapTimeMs = 100_000L),
                virtualEnergy = remainingVirtualEnergy(remainingRatio = 1.0),
                settings = settings(),
                observedAtMs = 0L,
            )
        val midLap1Decision =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                state = firstLapDecision.state.observedJustBefore(50_000L),
                telemetry = lapTelemetry(currentLap = 1, bestLapTimeMs = 100_000L),
                virtualEnergy = remainingVirtualEnergy(remainingRatio = 0.9),
                settings = settings(),
                observedAtMs = 50_000L,
            )
        val lap2StartDecision =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                state = midLap1Decision.state.observedJustBefore(100_000L),
                telemetry = lapTelemetry(currentLap = 2, bestLapTimeMs = 100_000L),
                virtualEnergy = remainingVirtualEnergy(remainingRatio = 0.85),
                settings = settings(),
                observedAtMs = 100_000L,
            )
        val firstWarningDecision =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                state = lap2StartDecision.state.observedJustBefore(170_000L),
                telemetry = lapTelemetry(currentLap = 2, bestLapTimeMs = 100_000L),
                virtualEnergy = remainingVirtualEnergy(remainingRatio = 0.05),
                settings = settings(),
                observedAtMs = 170_000L,
            )
        // ラップ2の途中で給油。この周は次回以降の推定基準として採用されなくなる。
        val refilledDecision =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                state =
                    pitTimingUseCase.recordPitTimingAnnounced(
                        firstWarningDecision.state,
                        firstWarningDecision.events.single() as LmuWindowsPitTimingWarning,
                    ),
                telemetry = lapTelemetry(currentLap = 2, bestLapTimeMs = 100_000L),
                virtualEnergy = remainingVirtualEnergy(remainingRatio = 0.9),
                settings = settings(),
                observedAtMs = 175_000L,
            )

        assertEquals(
            0.1,
            lap2StartDecision.state.pitTimingVirtualEnergy.trackingState.lastValidLapConsumption ?: 0.0,
            1e-9,
        )
        assertEquals(
            listOf(LmuWindowsPitTimingWarning(0, source = PitTimingSource.VirtualEnergy)),
            firstWarningDecision.events,
        )
        assertEquals(emptyList<SpeechEvent>(), refilledDecision.events)
        assertEquals(-1, refilledDecision.state.pitTimingVirtualEnergy.lastAnnouncedLaps)
        assertEquals(true, refilledDecision.state.pitTimingVirtualEnergy.trackingState.currentLapHasRefilled)
    }

    @Test
    fun `ラップ数が戻ったらバーチャルエネルギー予想残り周回数の読み上げ履歴をリセットする`() {
        val state =
            LmuWindowsNarratorState(
                pitTimingVirtualEnergy =
                    LmuWindowsPitTimingItemState(
                        lastAnnouncedLaps = 2,
                        lastEvaluationLap = 5,
                        trackingState =
                            LmuWindowsPitTimingTrackingState(
                                session = 0,
                                currentLap = 5,
                                currentLapStartedAtMs = 100_000L,
                                currentLapStartValue = 0.4,
                                currentValue = 0.2,
                                refillBaselineValue = 0.2,
                                bestLapTimeMs = 90_000L,
                                observedAtMs = 150_000L,
                            ),
                    ),
            )

        val decision =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                state = state,
                telemetry = lapTelemetry(currentLap = 1, bestLapTimeMs = 90_000L),
                virtualEnergy = remainingVirtualEnergy(remainingRatio = 1.0, session = 0),
                settings = settings(),
                observedAtMs = 200_000L,
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(-1, decision.state.pitTimingVirtualEnergy.lastAnnouncedLaps)
        assertEquals(-1, decision.state.pitTimingVirtualEnergy.lastEvaluationLap)
        assertEquals(1, decision.state.pitTimingVirtualEnergy.trackingState.currentLap)
    }

    @Test
    fun `セッションが変わったらラップ数が戻らなくてもバーチャルエネルギーの基準値をリセットする`() {
        val qualifyingDecision =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                state = LmuWindowsNarratorState(),
                telemetry = lapTelemetry(currentLap = 0, bestLapTimeMs = 90_000L),
                virtualEnergy = remainingVirtualEnergy(remainingRatio = 0.16, session = 5),
                settings = settings(),
                observedAtMs = 0L,
            )

        val raceDecision =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                state = qualifyingDecision.state,
                telemetry = lapTelemetry(currentLap = 0, bestLapTimeMs = 90_000L),
                virtualEnergy = remainingVirtualEnergy(remainingRatio = 1.0, session = 10),
                settings = settings(),
                observedAtMs = 10_000L,
            )

        assertEquals(0.16, qualifyingDecision.state.pitTimingVirtualEnergy.trackingState.refillBaselineValue)
        val trackingState = raceDecision.state.pitTimingVirtualEnergy.trackingState
        assertEquals(emptyList<SpeechEvent>(), raceDecision.events)
        assertEquals(10, trackingState.session)
        assertEquals(1.0, trackingState.currentLapStartValue)
        assertEquals(1.0, trackingState.refillBaselineValue)
        assertEquals(-1, raceDecision.state.pitTimingVirtualEnergy.lastAnnouncedLaps)
        assertEquals(-1, raceDecision.state.pitTimingVirtualEnergy.lastEvaluationLap)
    }

    @Test
    fun `同じセッションでラップ数が戻ったらバーチャルエネルギーの基準値をリセットする`() {
        val lateDecision =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                state =
                    LmuWindowsNarratorState(
                        pitTimingVirtualEnergy =
                            LmuWindowsPitTimingItemState(lastAnnouncedLaps = 2, lastEvaluationLap = 5),
                    ),
                telemetry = lapTelemetry(currentLap = 5, bestLapTimeMs = 90_000L),
                virtualEnergy = remainingVirtualEnergy(remainingRatio = 0.3, session = 10),
                settings = settings(),
                observedAtMs = 0L,
            )

        val restartDecision =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                state = lateDecision.state,
                telemetry = lapTelemetry(currentLap = 1, bestLapTimeMs = 90_000L),
                virtualEnergy = remainingVirtualEnergy(remainingRatio = 1.0, session = 10),
                settings = settings(),
                observedAtMs = 10_000L,
            )

        val trackingState = restartDecision.state.pitTimingVirtualEnergy.trackingState
        assertEquals(emptyList<SpeechEvent>(), restartDecision.events)
        assertEquals(true, trackingState.isNewSession)
        assertEquals(1, trackingState.currentLap)
        assertEquals(1.0, trackingState.refillBaselineValue)
        assertEquals(-1, restartDecision.state.pitTimingVirtualEnergy.lastAnnouncedLaps)
        assertEquals(-1, restartDecision.state.pitTimingVirtualEnergy.lastEvaluationLap)
    }

    @Test
    fun `周回数が戻ったらタイヤ摩耗の読み上げ済み周回数と評価周をリセットして基準値を取り直す`() {
        val lateRaceDecision =
            pitTimingUseCase.determinePitTimingTyreWear(
                state =
                    LmuWindowsNarratorState(
                        pitTimingTyreWear = LmuWindowsPitTimingItemState(lastAnnouncedLaps = 2, lastEvaluationLap = 5),
                    ),
                telemetry = lapTelemetry(currentLap = 5, bestLapTimeMs = 90_000L),
                tyreWear = tyreWear(fl = 0.3),
                settings = settings(),
                observedAtMs = 0L,
            )

        val newSessionDecision =
            pitTimingUseCase.determinePitTimingTyreWear(
                state = lateRaceDecision.state,
                telemetry = lapTelemetry(currentLap = 1, bestLapTimeMs = 90_000L),
                tyreWear = tyreWear(fl = 1.0),
                settings = settings(),
                observedAtMs = 10_000L,
            )

        assertEquals(2, lateRaceDecision.state.pitTimingTyreWear.lastAnnouncedLaps)
        val trackingState = newSessionDecision.state.pitTimingTyreWear.trackingState
        assertEquals(emptyList<SpeechEvent>(), newSessionDecision.events)
        assertEquals(true, trackingState.isNewSession)
        assertEquals(1, trackingState.currentLap)
        assertEquals(1.0, trackingState.currentLapStartValue)
        assertEquals(1.0, trackingState.refillBaselineValue)
        assertEquals(-1, newSessionDecision.state.pitTimingTyreWear.lastAnnouncedLaps)
        assertEquals(-1, newSessionDecision.state.pitTimingTyreWear.lastEvaluationLap)
    }

    @Test
    fun `閾値未満のバーチャルエネルギー残量増加は補充とみなさず消費量の推定に含めない`() {
        val firstDecision =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                state = LmuWindowsNarratorState(),
                telemetry = lapTelemetry(currentLap = 1, bestLapTimeMs = 90_000L),
                virtualEnergy = remainingVirtualEnergy(remainingRatio = 0.5),
                settings = settings(),
                observedAtMs = 0L,
            )

        // ジッタによる 0.4% の上振れ（閾値 0.5% 未満）
        val jitterDecision =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                state = firstDecision.state,
                telemetry = lapTelemetry(currentLap = 1, bestLapTimeMs = 90_000L),
                virtualEnergy = remainingVirtualEnergy(remainingRatio = 0.504),
                settings = settings(),
                observedAtMs = 1_000L,
            )

        assertEquals(false, jitterDecision.state.pitTimingVirtualEnergy.trackingState.currentLapHasRefilled)
    }

    @Test
    fun `タイヤ摩耗データの車輪が空なら状態を変更せず読み上げない`() {
        val decision =
            pitTimingUseCase.determinePitTimingTyreWear(
                state = LmuWindowsNarratorState(),
                telemetry = lapTelemetry(currentLap = 1, bestLapTimeMs = 90_000L),
                tyreWear = LmuWindowsTyreWearData(wheels = emptyMap()),
                settings = settings(),
                observedAtMs = 0L,
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(LmuWindowsNarratorState(), decision.state)
    }

    @Test
    fun `タイヤ摩耗予想残り周回数は最も摩耗した車輪を基準に最速ラップの30秒前を過ぎたら読み上げる`() {
        val firstLapDecision =
            pitTimingUseCase.determinePitTimingTyreWear(
                state = pitTimingBoundaryState(),
                telemetry = lapTelemetry(currentLap = 1, bestLapTimeMs = 90_000L),
                tyreWear = tyreWear(fl = 1.0, fr = 1.0, rl = 1.0, rr = 1.0),
                settings = settings(),
                observedAtMs = 0L,
            )
        val midLap1Decision =
            pitTimingUseCase.determinePitTimingTyreWear(
                state = firstLapDecision.state.observedJustBefore(45_000L),
                telemetry = lapTelemetry(currentLap = 1, bestLapTimeMs = 90_000L),
                tyreWear = tyreWear(fl = 0.9, fr = 1.0, rl = 1.0, rr = 1.0),
                settings = settings(),
                observedAtMs = 45_000L,
            )
        val lapStartDecision =
            pitTimingUseCase.determinePitTimingTyreWear(
                state = midLap1Decision.state.observedJustBefore(90_000L),
                telemetry = lapTelemetry(currentLap = 2, bestLapTimeMs = 90_000L),
                tyreWear = tyreWear(fl = 0.8, fr = 1.0, rl = 1.0, rr = 1.0),
                settings = settings(pitTimingTyreWearLapsThreshold = 3),
                observedAtMs = 90_000L,
            )
        val decision =
            pitTimingUseCase.determinePitTimingTyreWear(
                state = lapStartDecision.state.observedJustBefore(150_000L),
                telemetry = lapTelemetry(currentLap = 2, bestLapTimeMs = 90_000L),
                tyreWear = tyreWear(fl = 0.05, fr = 1.0, rl = 1.0, rr = 1.0),
                settings = settings(pitTimingTyreWearLapsThreshold = 3),
                observedAtMs = 150_000L,
            )

        assertEquals(
            listOf(LmuWindowsPitTimingWarning(0, source = PitTimingSource.TyreWear)),
            decision.events,
        )
        assertEquals(2, decision.state.pitTimingTyreWear.lastEvaluationLap)
        assertEquals(-1, decision.state.pitTimingTyreWear.lastAnnouncedLaps)
        val announcedState =
            pitTimingUseCase.recordPitTimingAnnounced(
                decision.state,
                LmuWindowsPitTimingWarning(0, PitTimingSource.TyreWear),
            )
        assertEquals(0, announcedState.pitTimingTyreWear.lastAnnouncedLaps)
    }

    @Test
    fun `ピットタイミング項目が無効ならタイヤ摩耗予想残り周回数を読み上げない`() {
        val firstLapDecision =
            pitTimingUseCase.determinePitTimingTyreWear(
                state = pitTimingBoundaryState(),
                telemetry = lapTelemetry(currentLap = 1, bestLapTimeMs = 90_000L),
                tyreWear = tyreWear(fl = 1.0),
                settings = settings(enabledStates = pitTimingDisabledStates),
                observedAtMs = 0L,
            )
        val nextLapDecision =
            pitTimingUseCase.determinePitTimingTyreWear(
                state = firstLapDecision.state,
                telemetry = lapTelemetry(currentLap = 2, bestLapTimeMs = 90_000L),
                tyreWear = tyreWear(fl = 0.1),
                settings = settings(enabledStates = pitTimingDisabledStates),
                observedAtMs = 100_000L,
            )
        val decision =
            pitTimingUseCase.determinePitTimingTyreWear(
                state = nextLapDecision.state,
                telemetry = lapTelemetry(currentLap = 2, bestLapTimeMs = 90_000L),
                tyreWear = tyreWear(fl = 0.1),
                settings = settings(enabledStates = pitTimingDisabledStates),
                observedAtMs = 160_000L,
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(-1, decision.state.pitTimingTyreWear.lastEvaluationLap)
    }

    @Test
    fun `タイヤ交換した周は次回以降の推定基準として採用されずタイヤ摩耗の残り周回数の読み上げ履歴をリセットする`() {
        val firstLapDecision =
            pitTimingUseCase.determinePitTimingTyreWear(
                state = pitTimingBoundaryState(),
                telemetry = lapTelemetry(currentLap = 1, bestLapTimeMs = 100_000L),
                tyreWear = tyreWear(fl = 1.0),
                settings = settings(),
                observedAtMs = 0L,
            )
        val midLap1Decision =
            pitTimingUseCase.determinePitTimingTyreWear(
                state = firstLapDecision.state.observedJustBefore(50_000L),
                telemetry = lapTelemetry(currentLap = 1, bestLapTimeMs = 100_000L),
                tyreWear = tyreWear(fl = 0.9),
                settings = settings(),
                observedAtMs = 50_000L,
            )
        val lap2StartDecision =
            pitTimingUseCase.determinePitTimingTyreWear(
                state = midLap1Decision.state.observedJustBefore(100_000L),
                telemetry = lapTelemetry(currentLap = 2, bestLapTimeMs = 100_000L),
                tyreWear = tyreWear(fl = 0.85),
                settings = settings(),
                observedAtMs = 100_000L,
            )
        val firstWarningDecision =
            pitTimingUseCase.determinePitTimingTyreWear(
                state = lap2StartDecision.state.observedJustBefore(170_000L),
                telemetry = lapTelemetry(currentLap = 2, bestLapTimeMs = 100_000L),
                tyreWear = tyreWear(fl = 0.05),
                settings = settings(),
                observedAtMs = 170_000L,
            )
        // ラップ2の途中でタイヤ交換。この周は次回以降の推定基準として採用されなくなる。
        val tyreChangedDecision =
            pitTimingUseCase.determinePitTimingTyreWear(
                state =
                    pitTimingUseCase.recordPitTimingAnnounced(
                        firstWarningDecision.state,
                        firstWarningDecision.events.single() as LmuWindowsPitTimingWarning,
                    ),
                telemetry = lapTelemetry(currentLap = 2, bestLapTimeMs = 100_000L),
                tyreWear = tyreWear(fl = 1.0),
                settings = settings(),
                observedAtMs = 175_000L,
            )

        assertEquals(
            listOf(LmuWindowsPitTimingWarning(0, source = PitTimingSource.TyreWear)),
            firstWarningDecision.events,
        )
        assertEquals(emptyList<SpeechEvent>(), tyreChangedDecision.events)
        assertEquals(-1, tyreChangedDecision.state.pitTimingTyreWear.lastAnnouncedLaps)
        assertEquals(true, tyreChangedDecision.state.pitTimingTyreWear.trackingState.currentLapHasRefilled)
        assertEquals(true, tyreChangedDecision.state.pitTimingTyreWear.trackingState.hasRefilled)
        assertEquals(1.0, tyreChangedDecision.state.pitTimingTyreWear.trackingState.refillBaselineValue)
    }

    @Test
    fun `開始時の残量変更を消費量に含めず周回境界からの完走後に推定する`() {
        var state = LmuWindowsNarratorState()
        val samples = listOf(0 to 1.0, 0 to 0.6242384314537048, 1 to 0.6242384314537048, 1 to 0.5856766104698181)
        samples.forEachIndexed { index, (lap, value) ->
            val decision =
                pitTimingUseCase.determinePitTimingVirtualEnergy(
                    state = state.observedJustBefore(index * 168_056L),
                    telemetry = lapTelemetry(currentLap = lap, bestLapTimeMs = 168_056L),
                    virtualEnergy = remainingVirtualEnergy(remainingRatio = value),
                    settings = settings(pitTimingVirtualEnergyLapsThreshold = 5),
                    observedAtMs = index * 168_056L,
                )
            state = decision.state
            assertEquals(null, state.pitTimingVirtualEnergy.trackingState.lastValidLapConsumption)
            assertEquals(emptyList<SpeechEvent>(), decision.events)
        }
        val completed =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                state = state.observedJustBefore(672_224L),
                telemetry = lapTelemetry(currentLap = 2, bestLapTimeMs = 168_056L),
                virtualEnergy = remainingVirtualEnergy(remainingRatio = 0.58),
                settings = settings(),
                observedAtMs = 672_224L,
            )
        assertEquals(0.03856182098388672, completed.state.pitTimingVirtualEnergy.trackingState.lastValidLapConsumption)
    }

    @Test
    fun `途中参加時のタイヤ摩耗は最初の部分周回を除外して次の完走周を使う`() {
        var state = LmuWindowsNarratorState()
        listOf(7 to 0.9, 7 to 0.8, 8 to 0.79, 8 to 0.78).forEachIndexed { index, (lap, value) ->
            val decision =
                pitTimingUseCase.determinePitTimingTyreWear(
                    state = state.observedJustBefore(index * 90_000L),
                    telemetry = lapTelemetry(currentLap = lap, bestLapTimeMs = 90_000L),
                    tyreWear = tyreWear(fl = value),
                    settings = settings(),
                    observedAtMs = index * 90_000L,
                )
            state = decision.state
            assertEquals(null, state.pitTimingTyreWear.trackingState.lastValidLapConsumption)
            assertEquals(emptyList<SpeechEvent>(), decision.events)
        }
        val completed =
            pitTimingUseCase.determinePitTimingTyreWear(
                state = state.observedJustBefore(360_000L),
                telemetry = lapTelemetry(currentLap = 9, bestLapTimeMs = 90_000L),
                tyreWear = tyreWear(fl = 0.77),
                settings = settings(),
                observedAtMs = 360_000L,
            )
        assertEquals(0.01, completed.state.pitTimingTyreWear.trackingState.lastValidLapConsumption ?: 0.0, 1e-9)
    }

    @Test
    fun `複数ポーリングの補充を累積検出し補充周を除外して次周に再度読み上げる`() {
        var state = pitTimingBoundaryState()
        // 完走周の消費量0.1を記録し、ラップ2で残り0周を読み上げる。
        listOf(1 to 1.0, 1 to 0.9, 2 to 0.85, 2 to 0.05).forEachIndexed { index, (lap, value) ->
            val decision =
                pitTimingUseCase.determinePitTimingVirtualEnergy(
                    state = state.observedJustBefore(index * 100_000L),
                    telemetry = lapTelemetry(currentLap = lap, bestLapTimeMs = 100_000L),
                    virtualEnergy = remainingVirtualEnergy(remainingRatio = value),
                    settings = settings(),
                    observedAtMs = index * 100_000L,
                )
            state = decision.state
            if (index == 3) {
                val warning = LmuWindowsPitTimingWarning(0, source = PitTimingSource.VirtualEnergy)
                assertEquals(listOf(warning), decision.events)
                state = pitTimingUseCase.recordPitTimingAnnounced(state, warning)
            }
        }
        listOf(0.052, 0.054, 0.056).forEachIndexed { index, value ->
            val decision =
                pitTimingUseCase.determinePitTimingVirtualEnergy(
                    state = state.observedJustBefore(300_016L + index * 16L),
                    telemetry = lapTelemetry(currentLap = 2, bestLapTimeMs = 100_000L),
                    virtualEnergy = remainingVirtualEnergy(remainingRatio = value),
                    settings = settings(),
                    observedAtMs = 300_016L + index * 16L,
                )
            state = decision.state
            val tracking = state.pitTimingVirtualEnergy.trackingState
            assertEquals(index == 2, tracking.hasRefilled)
            assertEquals(index == 2, tracking.currentLapHasRefilled)
            assertEquals(if (index == 2) value else 0.05, tracking.refillBaselineValue, 1e-9)
            assertEquals(if (index == 2) -1 else 0, state.pitTimingVirtualEnergy.lastAnnouncedLaps)
            assertEquals(emptyList<SpeechEvent>(), decision.events)
        }
        val nextLap =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                state = state.observedJustBefore(400_000L),
                telemetry = lapTelemetry(currentLap = 3, bestLapTimeMs = 100_000L),
                virtualEnergy = remainingVirtualEnergy(remainingRatio = 0.05),
                settings = settings(),
                observedAtMs = 400_000L,
            )
        assertEquals(0.1, nextLap.state.pitTimingVirtualEnergy.trackingState.lastValidLapConsumption ?: 0.0, 1e-9)
        assertEquals(0.05, nextLap.state.pitTimingVirtualEnergy.trackingState.refillBaselineValue, 1e-9)
        val warning =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                state = nextLap.state.observedJustBefore(470_000L),
                telemetry = lapTelemetry(currentLap = 3, bestLapTimeMs = 100_000L),
                virtualEnergy = remainingVirtualEnergy(remainingRatio = 0.04),
                settings = settings(),
                observedAtMs = 470_000L,
            )
        assertEquals(
            listOf(LmuWindowsPitTimingWarning(0, source = PitTimingSource.VirtualEnergy)),
            warning.events,
        )
    }

    @Test
    fun `閾値未満の単発ジッタは補充とみなさず消費時に基準値を更新する`() {
        var state = pitTimingBoundaryState()
        listOf(0.8, 0.802, 0.79).forEachIndexed { index, value ->
            val decision =
                pitTimingUseCase.determinePitTimingVirtualEnergy(
                    state = state,
                    telemetry = lapTelemetry(currentLap = 1, bestLapTimeMs = 100_000L),
                    virtualEnergy = remainingVirtualEnergy(remainingRatio = value),
                    settings = settings(),
                    observedAtMs = index * 16L,
                )
            state = decision.state
            val tracking = state.pitTimingVirtualEnergy.trackingState
            assertEquals(false, tracking.hasRefilled)
            assertEquals(false, tracking.currentLapHasRefilled)
            assertEquals(if (index == 2) 0.79 else 0.8, tracking.refillBaselineValue, 1e-9)
        }
    }

    @Test
    fun `周回番号が飛んだ区間とその直後の周は消費量に採用しない`() {
        var state = pitTimingBoundaryState()
        listOf(1 to 0.9, 3 to 0.7, 4 to 0.6).forEachIndexed { index, (lap, value) ->
            val decision =
                pitTimingUseCase.determinePitTimingVirtualEnergy(
                    state = state,
                    telemetry = lapTelemetry(currentLap = lap, bestLapTimeMs = 90_000L),
                    virtualEnergy = remainingVirtualEnergy(remainingRatio = value),
                    settings = settings(),
                    observedAtMs = index * 90_000L,
                )
            state = decision.state
            assertEquals(null, state.pitTimingVirtualEnergy.trackingState.lastValidLapConsumption)
        }
    }

    @Test
    fun `周回境界で給油を検出したら前周と次周を推定から除外する`() {
        var state = pitTimingBoundaryState()
        listOf(1 to 0.8, 1 to 0.7, 2 to 0.95, 2 to 0.9, 3 to 0.85).forEachIndexed { index, (lap, value) ->
            val decision =
                pitTimingUseCase.determinePitTimingVirtualEnergy(
                    state = state,
                    telemetry = lapTelemetry(currentLap = lap, bestLapTimeMs = 90_000L),
                    virtualEnergy = remainingVirtualEnergy(remainingRatio = value),
                    settings = settings(),
                    observedAtMs = index * 45_000L,
                )
            state = decision.state
            assertEquals(null, state.pitTimingVirtualEnergy.trackingState.lastValidLapConsumption)
        }
    }

    @Test
    fun `燃料クラスで閾値以下なら燃料ソースの候補を生成し採用時だけ記録する`() {
        val decision =
            pitTimingUseCase.determinePitTimingFuel(
                fuelReadyState(),
                lapTelemetry(3, 90_000L),
                LmuWindowsRemainingFuelData(25),
                settings(energySource = LmuWindowsEnergySource.Fuel),
                60_000L,
            )
        val event = LmuWindowsPitTimingWarning(2, PitTimingSource.Fuel)
        assertEquals(listOf(event), decision.events)
        assertEquals(3, decision.state.pitTimingFuel.lastEvaluationLap)
        assertEquals(-1, decision.state.pitTimingFuel.lastAnnouncedLaps)
        assertEquals(
            2,
            pitTimingUseCase.recordPitTimingAnnounced(decision.state, event).pitTimingFuel.lastAnnouncedLaps,
        )
    }

    @Test
    fun `VEクラスや無効スイッチでは発火せず燃料の追跡と評価周更新を続ける`() {
        val disabledSettings =
            listOf(
                settings(energySource = LmuWindowsEnergySource.VirtualEnergy),
                settings(energySource = LmuWindowsEnergySource.Fuel, enabledStates = pitTimingDisabledStates),
                settings(
                    energySource = LmuWindowsEnergySource.Fuel,
                    enabledStates = allEnabledStates + (LmuWindowsReadoutItemKey.PitTiming.Fuel to false),
                ),
            )
        disabledSettings.forEach { readoutSettings ->
            val decision =
                pitTimingUseCase.determinePitTimingFuel(
                    fuelReadyState(),
                    lapTelemetry(3, 90_000L),
                    LmuWindowsRemainingFuelData(25),
                    readoutSettings,
                    60_000L,
                )
            assertEquals(emptyList<SpeechEvent>(), decision.events)
            assertEquals(0.25, decision.state.pitTimingFuel.trackingState.currentValue)
            assertEquals(3, decision.state.pitTimingFuel.lastEvaluationLap)
        }
    }

    @Test
    fun `クラス未受信なら燃料の周回を評価済みにせず受信後に同じ周で警告する`() {
        val pending =
            pitTimingUseCase.determinePitTimingFuel(
                fuelReadyState(),
                lapTelemetry(3, 90_000L),
                LmuWindowsRemainingFuelData(25),
                settings().copy(energySource = null),
                60_000L,
            )
        assertEquals(emptyList<SpeechEvent>(), pending.events)
        assertEquals(0.25, pending.state.pitTimingFuel.trackingState.currentValue)
        assertEquals(-1, pending.state.pitTimingFuel.lastEvaluationLap)

        val received =
            pitTimingUseCase.determinePitTimingFuel(
                pending.state,
                lapTelemetry(3, 90_000L),
                LmuWindowsRemainingFuelData(25),
                settings(energySource = LmuWindowsEnergySource.Fuel),
                61_000L,
            )
        assertEquals(listOf(LmuWindowsPitTimingWarning(2, PitTimingSource.Fuel)), received.events)
    }

    @Test
    fun `クラス未受信ならVEの周回を評価済みにせず追跡だけを続ける`() {
        val initial =
            LmuWindowsNarratorState(
                pitTimingVirtualEnergy =
                    LmuWindowsPitTimingItemState(
                        trackingState = fuelReadyState().pitTimingFuel.trackingState.copy(session = 0),
                    ),
            )
        val energy = remainingVirtualEnergy(0.25)
        val pending =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                initial,
                lapTelemetry(3, 90_000L),
                energy,
                settings().copy(energySource = null),
                60_000L,
            )
        assertEquals(emptyList<SpeechEvent>(), pending.events)
        assertEquals(0.25, pending.state.pitTimingVirtualEnergy.trackingState.currentValue)
        assertEquals(-1, pending.state.pitTimingVirtualEnergy.lastEvaluationLap)

        val received =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                pending.state,
                lapTelemetry(3, 90_000L),
                energy,
                settings(),
                61_000L,
            )
        assertEquals(
            listOf(LmuWindowsPitTimingWarning(2, PitTimingSource.VirtualEnergy)),
            received.events,
        )
    }

    @Test
    fun `燃料の同一周評価と同じ周回数の再警告を抑止する`() {
        listOf(
            fuelReadyState(lastEvaluationLap = 3),
            fuelReadyState(lastAnnouncedLaps = 2),
        ).forEach { state ->
            assertEquals(
                emptyList<SpeechEvent>(),
                pitTimingUseCase
                    .determinePitTimingFuel(
                        state,
                        lapTelemetry(3, 90_000L),
                        LmuWindowsRemainingFuelData(25),
                        settings(energySource = LmuWindowsEnergySource.Fuel),
                        60_000L,
                    ).events,
            )
        }
    }

    @Test
    fun `燃料の閾値超過と評価時刻前と消費量蓄積前は警告しない`() {
        val states =
            listOf(
                fuelReadyState().copy(
                    pitTimingFuel =
                        LmuWindowsPitTimingItemState(
                            trackingState =
                                fuelReadyState().pitTimingFuel.trackingState.copy(
                                    currentValue = 0.9,
                                    refillBaselineValue = 0.9,
                                ),
                        ),
                ),
                fuelReadyState().copy(
                    pitTimingFuel =
                        LmuWindowsPitTimingItemState(
                            trackingState =
                                fuelReadyState().pitTimingFuel.trackingState.copy(
                                    currentLapStartedAtMs = 30_000L,
                                ),
                        ),
                ),
                LmuWindowsNarratorState(),
            )
        states.forEachIndexed { index, state ->
            assertEquals(
                emptyList<SpeechEvent>(),
                pitTimingUseCase
                    .determinePitTimingFuel(
                        state,
                        lapTelemetry(3, 90_000L),
                        LmuWindowsRemainingFuelData(if (index == 0) 80 else 25),
                        settings(energySource = LmuWindowsEnergySource.Fuel),
                        60_000L,
                    ).events,
            )
        }
    }

    @Test
    fun `燃料は小数精度を維持し1周未満と空でも切迫候補を生成する`() {
        listOf(0.0, 9.9).forEach { percent ->
            val decision =
                pitTimingUseCase.determinePitTimingFuel(
                    fuelReadyState(),
                    lapTelemetry(3, 90_000L),
                    LmuWindowsRemainingFuelData(percent.toInt(), percent),
                    settings(energySource = LmuWindowsEnergySource.Fuel),
                    60_000L,
                )
            assertEquals(listOf(LmuWindowsPitTimingWarning(0, PitTimingSource.Fuel)), decision.events)
            assertEquals(percent / 100.0, decision.state.pitTimingFuel.trackingState.currentValue)
        }
    }

    @Test
    fun `給油は履歴を再武装し評価周を維持して給油周の消費を推定に採用しない`() {
        val refilled =
            pitTimingUseCase.determinePitTimingFuel(
                fuelReadyState(lastAnnouncedLaps = 2, lastEvaluationLap = 3),
                lapTelemetry(3, 90_000L),
                LmuWindowsRemainingFuelData(90),
                settings(energySource = LmuWindowsEnergySource.Fuel),
                60_000L,
            )
        assertEquals(true, refilled.state.pitTimingFuel.trackingState.hasRefilled)
        assertEquals(true, refilled.state.pitTimingFuel.trackingState.currentLapHasRefilled)
        assertEquals(-1, refilled.state.pitTimingFuel.lastAnnouncedLaps)
        assertEquals(3, refilled.state.pitTimingFuel.lastEvaluationLap)
        val next =
            pitTimingUseCase.trackFuelLaps(
                refilled.state,
                lapTelemetry(4, 90_000L),
                LmuWindowsRemainingFuelData(80),
                90_000L,
            )
        assertEquals(0.1, next.pitTimingFuel.trackingState.lastValidLapConsumption)
    }

    @Test
    fun `周回巻き戻りは燃料の追跡と警告履歴を初期化する`() {
        val decision =
            pitTimingUseCase.determinePitTimingFuel(
                fuelReadyState(lastAnnouncedLaps = 2, lastEvaluationLap = 3),
                lapTelemetry(1, 90_000L),
                LmuWindowsRemainingFuelData(100),
                settings(energySource = LmuWindowsEnergySource.Fuel),
                60_000L,
            )
        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(-1, decision.state.pitTimingFuel.lastAnnouncedLaps)
        assertEquals(-1, decision.state.pitTimingFuel.lastEvaluationLap)
        assertEquals(null, decision.state.pitTimingFuel.trackingState.lastValidLapConsumption)
    }

    @Test
    fun `燃料の無効な実残量は古い追跡値で評価しない`() {
        listOf(Double.NaN, Double.POSITIVE_INFINITY, -0.1, 100.1).forEach { percent ->
            val state = fuelReadyState()
            val decision =
                pitTimingUseCase.determinePitTimingFuel(
                    state,
                    lapTelemetry(3, 90_000L),
                    LmuWindowsRemainingFuelData(0, percent),
                    settings(energySource = LmuWindowsEnergySource.Fuel),
                    60_000L,
                )
            assertEquals(state, decision.state)
            assertEquals(emptyList<SpeechEvent>(), decision.events)
        }
    }
}

/** 周回の境界の直前まで観測が続いていた状態にする。テストでは周内の観測を省略するため。 */
private fun LmuWindowsNarratorState.observedJustBefore(observedAtMs: Long): LmuWindowsNarratorState {
    val previousAtMs = observedAtMs - 16L
    return copy(
        pitTimingVirtualEnergy =
            pitTimingVirtualEnergy.copy(
                trackingState = pitTimingVirtualEnergy.trackingState.copy(observedAtMs = previousAtMs),
            ),
        pitTimingTyreWear =
            pitTimingTyreWear.copy(
                trackingState = pitTimingTyreWear.trackingState.copy(observedAtMs = previousAtMs),
            ),
    )
}

private fun fuelReadyState(
    lastAnnouncedLaps: Int = -1,
    lastEvaluationLap: Int = -1,
) = LmuWindowsNarratorState(
    pitTimingFuel =
        LmuWindowsPitTimingItemState(
            lastAnnouncedLaps = lastAnnouncedLaps,
            lastEvaluationLap = lastEvaluationLap,
            trackingState =
                LmuWindowsPitTimingTrackingState(
                    currentLap = 3,
                    currentLapStartedAtMs = 0L,
                    currentLapStartedAtBoundary = true,
                    currentLapStartValue = 0.5,
                    currentValue = 0.4,
                    refillBaselineValue = 0.4,
                    lastValidLapConsumption = 0.1,
                    bestLapTimeMs = 90_000L,
                ),
        ),
)

/** 次の評価で残り周回数を読み上げられる状態。 */
private fun pitTimingReadyState(): LmuWindowsNarratorState {
    val tracking =
        LmuWindowsPitTimingTrackingState(
            session = 0,
            currentLap = 3,
            currentLapStartedAtMs = 0L,
            currentLapStartedAtBoundary = true,
            currentLapStartValue = 0.5,
            currentValue = 0.4,
            refillBaselineValue = 0.4,
            lastValidLapConsumption = 0.1,
            bestLapTimeMs = 90_000L,
            observedAtMs = 69_984L,
        )
    return LmuWindowsNarratorState(
        pitTimingVirtualEnergy = LmuWindowsPitTimingItemState(trackingState = tracking),
        pitTimingTyreWear = LmuWindowsPitTimingItemState(trackingState = tracking.copy(session = null)),
    )
}

private fun pitTimingBoundaryState(): LmuWindowsNarratorState =
    LmuWindowsNarratorState(
        pitTimingVirtualEnergy =
            LmuWindowsPitTimingItemState(
                trackingState =
                    LmuWindowsPitTimingTrackingState(
                        session = 0,
                        currentLap = 0,
                        currentValue = 1.0,
                        refillBaselineValue = 1.0,
                        currentLapStartValue = 1.0,
                    ),
            ),
        pitTimingTyreWear =
            LmuWindowsPitTimingItemState(
                trackingState =
                    LmuWindowsPitTimingTrackingState(
                        currentLap = 0,
                        currentValue = 1.0,
                        refillBaselineValue = 1.0,
                        currentLapStartValue = 1.0,
                    ),
            ),
    )

private val allEnabledStates: Map<ReadoutItemKey, Boolean> =
    mapOf(
        LmuWindowsReadoutItemKey.MyBestLap.Root to true,
        LmuWindowsReadoutItemKey.MyBestLap.DetailEnabled to true,
        LmuWindowsReadoutItemKey.VehicleApproach.Root to true,
        LmuWindowsReadoutItemKey.VehicleApproach.StartReadout to true,
        LmuWindowsReadoutItemKey.VehicleApproach.Sustained to true,
        LmuWindowsReadoutItemKey.VehicleDamage.Root to true,
        LmuWindowsReadoutItemKey.VehicleDamage.Overheat to true,
        LmuWindowsReadoutItemKey.VehicleDamage.PartDetached to true,
        LmuWindowsReadoutItemKey.VehicleDamage.TyreDetached to true,
        LmuWindowsReadoutItemKey.TyreTemperature.Root to true,
        LmuWindowsReadoutItemKey.TyreTemperature.OverheatWarning to true,
        LmuWindowsReadoutItemKey.TyreTemperature.LowWarning to true,
        LmuWindowsReadoutItemKey.TyreWear.Root to true,
        LmuWindowsReadoutItemKey.TyreWear.WarningReadout to true,
        LmuWindowsReadoutItemKey.BrakeTemperature.Root to true,
        LmuWindowsReadoutItemKey.BrakeTemperature.WarningReadout to true,
        LmuWindowsReadoutItemKey.BrakeWear.Root to true,
        LmuWindowsReadoutItemKey.BrakeWear.WarningReadout to true,
        LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root to true,
        LmuWindowsReadoutItemKey.RemainingVirtualEnergy.WarningReadout to true,
        LmuWindowsReadoutItemKey.RemainingFuel.Root to true,
        LmuWindowsReadoutItemKey.RemainingFuel.WarningReadout to true,
        LmuWindowsReadoutItemKey.PitTiming.Root to true,
        LmuWindowsReadoutItemKey.Flag.Root to true,
        LmuWindowsReadoutItemKey.Flag.BlueFlag to true,
        LmuWindowsReadoutItemKey.Flag.SectorYellowFlag to true,
        LmuWindowsReadoutItemKey.Flag.FullCourseYellow to true,
        LmuWindowsReadoutItemKey.Flag.RedFlag to true,
    )

private val pitTimingDisabledStates: Map<ReadoutItemKey, Boolean> =
    allEnabledStates + mapOf(LmuWindowsReadoutItemKey.PitTiming.Root to false)

@Suppress("LongParameterList")
private fun settings(
    enabledStates: Map<ReadoutItemKey, Boolean> = allEnabledStates,
    currentLap: Int = 1,
    skipFirstLap: Boolean = false,
    sustainedApproachDurationSeconds: Int = 7,
    tyreTemperatureHighThresholdCelsius: Int = 90,
    tyreWearThresholdPercentage: Int = LMU_WINDOWS_TYRE_WEAR_THRESHOLD_PERCENTAGE_DEFAULT,
    brakeTemperatureHighThresholdCelsius: Int = 700,
    brakeWearLowThresholdPercent: Int = 20,
    remainingVirtualEnergyThresholdPercentage: Int = 30,
    pitTimingVirtualEnergyLapsThreshold: Int = 3,
    pitTimingTyreWearLapsThreshold: Int = 3,
    energySource: LmuWindowsEnergySource = LmuWindowsEnergySource.VirtualEnergy,
) = LmuWindowsNarratorReadoutSettings(
    enabledStates = enabledStates,
    currentLap = currentLap,
    skipFirstLap = skipFirstLap,
    vehicleApproachSustainedApproachDurationSeconds = sustainedApproachDurationSeconds,
    tyreTemperatureHighThresholdCelsius = Celsius(tyreTemperatureHighThresholdCelsius),
    tyreTemperatureLowWarningPhases =
        setOf(
            SessionPhase.GARAGE,
            SessionPhase.WARM_UP,
            SessionPhase.GRID_WALK,
            SessionPhase.FORMATION,
        ),
    tyreWearThresholdPercentage = tyreWearThresholdPercentage,
    brakeTemperatureHighThresholdCelsius = Celsius(brakeTemperatureHighThresholdCelsius),
    brakeWearLowThresholdPercent = brakeWearLowThresholdPercent,
    remainingVirtualEnergyThresholdPercentage = remainingVirtualEnergyThresholdPercentage,
    remainingFuelThresholdPercentage = 30,
    pitTimingVirtualEnergyLapsThreshold = pitTimingVirtualEnergyLapsThreshold,
    pitTimingTyreWearLapsThreshold = pitTimingTyreWearLapsThreshold,
    energySource = energySource,
)

private fun telemetry(bestLapTimeMs: Long) =
    LmuWindowsTelemetryData(
        timestampMs = 0L,
        engine = LmuWindowsEngineData(rpm = 0.0, maxRpm = 0.0, gear = 0),
        inputs = LmuWindowsInputsData(throttle = 0.0, brake = 0.0, clutch = 0.0, steering = 0.0),
        tyres = LmuWindowsTyreData(wheels = emptyMap()),
        fuel = LmuWindowsFuelData(currentLiters = LmuWindowsFuelUnit(0.0), capacityLiters = LmuWindowsFuelUnit(0.0)),
        timing =
            LmuWindowsTimingData(
                currentLapTimeMs = 0L,
                lastLapTimeMs = 0L,
                bestLapTimeMs = bestLapTimeMs,
                sector1Ms = 0L,
                sector1And2Ms = 0L,
                currentLap = 0,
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

private fun lapTelemetry(
    currentLap: Int,
    bestLapTimeMs: Long,
) = LmuWindowsTelemetryData(
    timestampMs = 0L,
    engine = LmuWindowsEngineData(rpm = 0.0, maxRpm = 0.0, gear = 0),
    inputs = LmuWindowsInputsData(throttle = 0.0, brake = 0.0, clutch = 0.0, steering = 0.0),
    tyres = LmuWindowsTyreData(wheels = emptyMap()),
    fuel = LmuWindowsFuelData(currentLiters = LmuWindowsFuelUnit(0.0), capacityLiters = LmuWindowsFuelUnit(0.0)),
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

private fun leftVehicleApproach(vehicleId: Int) =
    LmuWindowsVehicleApproachData(
        sideBySideLeftVehicleIds = setOf(vehicleId),
        sideBySideRightVehicleIds = emptySet(),
        lateralDistanceLeftMeters = LateralDistanceMeters(3.0),
        lateralDistanceRightMeters = LateralDistanceMeters(Double.MAX_VALUE),
    )

private fun rightVehicleApproach(vehicleId: Int) =
    LmuWindowsVehicleApproachData(
        sideBySideLeftVehicleIds = emptySet(),
        sideBySideRightVehicleIds = setOf(vehicleId),
        lateralDistanceLeftMeters = LateralDistanceMeters(Double.MAX_VALUE),
        lateralDistanceRightMeters = LateralDistanceMeters(3.0),
    )

private fun leftAndRightVehicleApproach() =
    LmuWindowsVehicleApproachData(
        sideBySideLeftVehicleIds = setOf(1),
        sideBySideRightVehicleIds = setOf(2),
        lateralDistanceLeftMeters = LateralDistanceMeters(3.0),
        lateralDistanceRightMeters = LateralDistanceMeters(3.0),
    )

private fun clearFlags(
    gamePhase: SessionPhase = SessionPhase.GREEN_FLAG,
    playerFlag: PrimaryFlag = PrimaryFlag.GREEN,
    sectorFlags: List<SectorFlagState> = listOf(SectorFlagState.CLEAR, SectorFlagState.CLEAR, SectorFlagState.CLEAR),
) = LmuWindowsRaceFlagsData(
    gamePhase = gamePhase,
    yellowFlagState = SessionYellowFlagState.NONE,
    sectorFlags = sectorFlags,
    playerFlag = playerFlag,
    playerUnderYellow = false,
)

private fun damage(
    overheating: Boolean = false,
    partDetached: Boolean = false,
) = LmuWindowsVehicleDamageData(
    overheating = overheating,
    partDetached = partDetached,
    lastImpactMagnitude = 0.0,
)

private fun tyreDetached(vararg detachedWheels: WheelIndex) =
    LmuWindowsTyreDetachedData(
        wheels = WheelIndex.entries.associateWith { it in detachedWheels },
    )

private fun tyreTemperatureInput(
    fl: Double = 20.0,
    fr: Double = 20.0,
    rl: Double = 20.0,
    rr: Double = 20.0,
    raceFlags: LmuWindowsRaceFlagsData = clearFlags(),
) = TyreTemperatureReadoutInput(
    tyreCarcassTemperature = tyreTemperature(fl, fr, rl, rr),
    raceFlags = raceFlags,
)

private fun tyreTemperature(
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

private fun tyreWear(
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

private fun brakeTemperature(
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

private fun remainingVirtualEnergy(
    remainingRatio: Double = 1.0,
    session: Int = 0,
) = LmuWindowsVirtualEnergyData(
    remainingRatio = LmuWindowsVirtualEnergyRatio(remainingRatio),
    session = session,
)

private fun brakeWear(
    fl: Int = 80,
    fr: Int = 80,
    rl: Int = 80,
    rr: Int = 80,
) = LmuWindowsBrakeWearRemainingData(
    wheels =
        mapOf(
            WheelIndex.FRONT_LEFT to LmuWindowsBrakeWearWheelRemaining(BrakeThicknessMeters(0.03f), fl.toFloat()),
            WheelIndex.FRONT_RIGHT to LmuWindowsBrakeWearWheelRemaining(BrakeThicknessMeters(0.03f), fr.toFloat()),
            WheelIndex.REAR_LEFT to LmuWindowsBrakeWearWheelRemaining(BrakeThicknessMeters(0.03f), rl.toFloat()),
            WheelIndex.REAR_RIGHT to LmuWindowsBrakeWearWheelRemaining(BrakeThicknessMeters(0.03f), rr.toFloat()),
        ),
)
