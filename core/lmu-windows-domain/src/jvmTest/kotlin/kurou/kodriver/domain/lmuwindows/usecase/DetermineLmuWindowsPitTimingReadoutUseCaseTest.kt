package kurou.kodriver.domain.lmuwindows.usecase

import kurou.kodriver.domain.engine.LmuWindowsPitTimingWarning
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsEnergySource
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsRemainingFuelData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreWearData
import kurou.kodriver.domain.lmuwindows.model.PitTimingSource
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.registerLmuWindowsReadoutItemKeys
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@Suppress("TooManyFunctions")
class DetermineLmuWindowsPitTimingReadoutUseCaseTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerLmuWindowsReadoutItemKeys()
    }

    private val pitTimingUseCase = DetermineLmuWindowsPitTimingReadoutUseCase()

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
        listOf(1 to 0.9, 1 to 0.8, 3 to 0.7, 3 to 0.65, 4 to 0.6).forEachIndexed { index, (lap, value) ->
            val decision =
                pitTimingUseCase.determinePitTimingVirtualEnergy(
                    state = state,
                    telemetry = lapTelemetry(currentLap = lap, bestLapTimeMs = 90_000L),
                    virtualEnergy = remainingVirtualEnergy(remainingRatio = value),
                    settings = settings(),
                    observedAtMs = index * 1_000L,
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
                    observedAtMs = index * 1_000L,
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

private val pitTimingDisabledStates: Map<ReadoutItemKey, Boolean> =
    allEnabledStates + mapOf(LmuWindowsReadoutItemKey.PitTiming.Root to false)
