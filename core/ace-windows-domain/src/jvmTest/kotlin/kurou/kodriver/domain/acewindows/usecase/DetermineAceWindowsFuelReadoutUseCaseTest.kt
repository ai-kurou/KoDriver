package kurou.kodriver.domain.acewindows.usecase

import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_MANUAL_READOUT_REMAINING_FUEL_LAPS_MAX
import kurou.kodriver.domain.acewindows.model.AceWindowsFlagData
import kurou.kodriver.domain.acewindows.model.AceWindowsFlagType
import kurou.kodriver.domain.acewindows.model.AceWindowsFuelData
import kurou.kodriver.domain.acewindows.model.AceWindowsRemainingFuelLapsData
import kurou.kodriver.domain.engine.AceWindowsBlueFlag
import kurou.kodriver.domain.engine.AceWindowsRemainingFuelLapsWarning
import kurou.kodriver.domain.engine.AceWindowsRemainingFuelWarning
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.FuelPercent
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.registerAceWindowsReadoutItemKeys
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@Suppress("TooManyFunctions")
class DetermineAceWindowsFuelReadoutUseCaseTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerAceWindowsReadoutItemKeys()
    }

    private val useCase = DetermineAceWindowsFuelReadoutUseCase()

    @Test
    fun `手動燃料の現在値は四捨五入し未受信と非有限と範囲外はデータなしになる`() {
        assertEquals(null, useCase.currentRemainingFuelPercent(null))
        val cases =
            listOf(
                0.0 to 0,
                100.0 to 100,
                99.5 to 100,
                42.49 to 42,
                42.5 to 43,
                -0.01 to null,
                100.01 to null,
                Double.NaN to null,
                Double.POSITIVE_INFINITY to null,
                Double.NEGATIVE_INFINITY to null,
            )
        cases.forEach { (percent, expected) ->
            assertEquals(expected, useCase.currentRemainingFuelPercent(AceWindowsFuelData(FuelPercent(percent))))
        }
    }

    @Test
    fun `手動燃料周回数の現在値は切り捨てられ0周は0になり未受信と負値と非有限と上限超過はデータなしになる`() {
        assertEquals(null, useCase.currentRemainingFuelLaps(null))
        val cases =
            listOf(
                0.5f to 0,
                2.9f to 2,
                3f to 3,
                ACE_WINDOWS_MANUAL_READOUT_REMAINING_FUEL_LAPS_MAX.toFloat() to
                    ACE_WINDOWS_MANUAL_READOUT_REMAINING_FUEL_LAPS_MAX,
                (ACE_WINDOWS_MANUAL_READOUT_REMAINING_FUEL_LAPS_MAX + 1).toFloat() to
                    null,
                0f to 0,
                -0.5f to null,
                Float.NaN to null,
                Float.POSITIVE_INFINITY to null,
                Int.MAX_VALUE.toFloat() to null,
            )
        cases.forEach { (laps, expected) ->
            assertEquals(expected, useCase.currentRemainingFuelLaps(AceWindowsRemainingFuelLapsData(laps)))
        }
    }

    @Test
    fun `enabledStatesが空でも例外にならずデフォルトtrueで読み上げる`() {
        val fuelDecision =
            useCase.determineRemainingFuel(
                state = AceWindowsNarratorState(),
                data = fuel(remainingPercent = 20.0),
                settings =
                    AceWindowsNarratorReadoutSettings(
                        enabledStates = emptyMap(),
                        remainingFuelThresholdPercentage = 30,
                    ),
            )
        val flagDecision =
            DetermineAceWindowsRaceFlagReadoutUseCase().determineFlag(
                state = AceWindowsNarratorState(previousFlag = AceWindowsFlagType.NO_FLAG),
                data = flag(AceWindowsFlagType.BLUE_FLAG),
                settings =
                    AceWindowsNarratorReadoutSettings(
                        enabledStates = emptyMap(),
                        remainingFuelThresholdPercentage = 0,
                    ),
            )

        assertEquals(listOf(AceWindowsRemainingFuelWarning(20)), fuelDecision.events)
        assertEquals(listOf(AceWindowsBlueFlag()), flagDecision.events)
    }

    @Test
    fun `残量が閾値以下になると読み上げる`() {
        val decision =
            useCase.determineRemainingFuel(
                state = AceWindowsNarratorState(),
                data = fuel(remainingPercent = 20.0),
                settings = settings(thresholdPercentage = 30),
            )

        assertEquals(listOf(AceWindowsRemainingFuelWarning(20)), decision.events)
        assertEquals(true, decision.state.remainingFuelWarned)
    }

    @Test
    fun `閾値ちょうどは低燃料扱い`() {
        val decision =
            useCase.determineRemainingFuel(
                state = AceWindowsNarratorState(),
                data = fuel(remainingPercent = 30.0),
                settings = settings(thresholdPercentage = 30),
            )

        assertEquals(listOf(AceWindowsRemainingFuelWarning(30)), decision.events)
    }

    @Test
    fun `警告状態が継続しても再度読み上げない`() {
        val state = AceWindowsNarratorState(remainingFuelWarned = true)

        val decision =
            useCase.determineRemainingFuel(
                state = state,
                data = fuel(remainingPercent = 20.0),
                settings = settings(thresholdPercentage = 30),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(true, decision.state.remainingFuelWarned)
    }

    @Test
    fun `残量が閾値より上に戻ると再度読み上げ可能になる`() {
        val warnedState =
            useCase
                .determineRemainingFuel(
                    state = AceWindowsNarratorState(),
                    data = fuel(remainingPercent = 20.0),
                    settings = settings(thresholdPercentage = 30),
                ).state

        val recoveredState =
            useCase
                .determineRemainingFuel(
                    state = warnedState,
                    data = fuel(remainingPercent = 50.0),
                    settings = settings(thresholdPercentage = 30),
                ).state

        val rewarnedDecision =
            useCase.determineRemainingFuel(
                state = recoveredState,
                data = fuel(remainingPercent = 20.0),
                settings = settings(thresholdPercentage = 30),
            )

        assertEquals(false, recoveredState.remainingFuelWarned)
        assertEquals(listOf(AceWindowsRemainingFuelWarning(20)), rewarnedDecision.events)
    }

    @Test
    fun `残量が0パーセントの未初期化値では読み上げない`() {
        val decision =
            useCase.determineRemainingFuel(
                state = AceWindowsNarratorState(),
                data = fuel(remainingPercent = 0.0),
                settings = settings(thresholdPercentage = 30),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(false, decision.state.remainingFuelWarned)
    }

    @Test
    fun `燃料残量項目が無効なら読み上げない`() {
        val decision =
            useCase.determineRemainingFuel(
                state = AceWindowsNarratorState(),
                data = fuel(remainingPercent = 20.0),
                settings =
                    settings(
                        thresholdPercentage = 30,
                        enabledStates = mapOf(AceWindowsReadoutItemKey.RemainingFuel.Root to false),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(true, decision.state.remainingFuelWarned)
    }

    @Test
    fun `燃料残量の読み上げはRootが有効でもdetailPane側のスイッチが無効なら読み上げない`() {
        val decision =
            useCase.determineRemainingFuel(
                state = AceWindowsNarratorState(),
                data = fuel(remainingPercent = 20.0),
                settings =
                    settings(
                        thresholdPercentage = 30,
                        enabledStates =
                            mapOf(
                                AceWindowsReadoutItemKey.RemainingFuel.Root to true,
                                AceWindowsReadoutItemKey.RemainingFuel.DetailEnabled to false,
                            ),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(true, decision.state.remainingFuelWarned)
    }

    @Test
    fun `燃料残り周回数が閾値以下になると整数部の周回数を読み上げる`() {
        val above = remainingFuelLaps(state = AceWindowsNarratorState(), laps = 4.2f)
        val decision = remainingFuelLaps(state = above.state, laps = 2.9f)

        assertTrue(above.events.isEmpty())
        assertEquals(listOf(AceWindowsRemainingFuelLapsWarning(2)), decision.events)
        assertEquals(2, decision.state.lastRemainingFuelLaps)
    }

    @Test
    fun `燃料残り周回数が閾値ちょうどなら読み上げる`() {
        val decision = remainingFuelLaps(state = AceWindowsNarratorState(), laps = 3.0f)

        assertEquals(listOf(AceWindowsRemainingFuelLapsWarning(3)), decision.events)
    }

    @Test
    fun `同じ燃料残り周回数の間は再度読み上げない`() {
        val first = remainingFuelLaps(state = AceWindowsNarratorState(), laps = 2.9f)
        val decision = remainingFuelLaps(state = first.state, laps = 2.1f)

        assertTrue(decision.events.isEmpty())
        assertEquals(2, decision.state.lastRemainingFuelLaps)
    }

    @Test
    fun `燃料残り周回数が1周減るごとに読み上げ1周未満では燃料切れを読み上げる`() {
        val first = remainingFuelLaps(state = AceWindowsNarratorState(), laps = 2.5f)
        val second = remainingFuelLaps(state = first.state, laps = 1.5f)
        val third = remainingFuelLaps(state = second.state, laps = 0.5f)

        assertEquals(listOf(AceWindowsRemainingFuelLapsWarning(2)), first.events)
        assertEquals(listOf(AceWindowsRemainingFuelLapsWarning(1)), second.events)
        assertEquals(listOf(AceWindowsRemainingFuelLapsWarning(0)), third.events)
    }

    @Test
    fun `整数境界付近の揺れでは同じ周回数を再度読み上げない`() {
        val first = remainingFuelLaps(state = AceWindowsNarratorState(), laps = 1.99f)
        val bounced = remainingFuelLaps(state = first.state, laps = 2.01f)
        val decision = remainingFuelLaps(state = bounced.state, laps = 1.98f)

        assertEquals(listOf(AceWindowsRemainingFuelLapsWarning(1)), first.events)
        assertTrue(bounced.events.isEmpty())
        assertEquals(1, bounced.state.lastRemainingFuelLaps)
        assertTrue(decision.events.isEmpty())
    }

    @Test
    fun `閾値をまたぐ揺れでは同じ周回数を再度読み上げない`() {
        var state = AceWindowsNarratorState()

        val events =
            listOf(4.5f, 3.99f, 4.01f, 3.99f, 4.01f, 3.98f).flatMap { laps ->
                val decision = remainingFuelLaps(state = state, laps = laps)
                state = decision.state
                decision.events
            }

        assertEquals(listOf(AceWindowsRemainingFuelLapsWarning(3)), events)
    }

    @Test
    fun `閾値以下での給油後は増えた周回数を基準に再度1周減るごとに読み上げる`() {
        val first = remainingFuelLaps(state = AceWindowsNarratorState(), laps = 1.5f)
        val refueled = remainingFuelLaps(state = first.state, laps = 3.2f)
        val decision = remainingFuelLaps(state = refueled.state, laps = 2.9f)

        assertTrue(refueled.events.isEmpty())
        assertEquals(3, refueled.state.lastRemainingFuelLaps)
        assertEquals(listOf(AceWindowsRemainingFuelLapsWarning(2)), decision.events)
    }

    @Test
    fun `閾値を上回ると基準をリセットし再度閾値以下で読み上げる`() {
        val first = remainingFuelLaps(state = AceWindowsNarratorState(), laps = 2.5f)
        val refueled = remainingFuelLaps(state = first.state, laps = 10.0f)
        val decision = remainingFuelLaps(state = refueled.state, laps = 3.5f)

        assertEquals(null, refueled.state.lastRemainingFuelLaps)
        assertEquals(listOf(AceWindowsRemainingFuelLapsWarning(3)), decision.events)
    }

    @Test
    fun `燃料残り周回数が0以下や非有限値なら判定しない`() {
        val state = AceWindowsNarratorState(lastRemainingFuelLaps = 2)

        listOf(0f, -1f, Float.NaN, Float.POSITIVE_INFINITY).forEach { laps ->
            val decision = remainingFuelLaps(state = state, laps = laps)

            assertTrue(decision.events.isEmpty())
            assertEquals(state, decision.state)
        }
    }

    @Test
    fun `燃料残り周回数項目が無効なら読み上げないが基準は更新する`() {
        val decision =
            remainingFuelLaps(
                state = AceWindowsNarratorState(),
                laps = 2.5f,
                enabledStates = mapOf(AceWindowsReadoutItemKey.RemainingFuelLaps.Root to false),
            )

        assertTrue(decision.events.isEmpty())
        assertEquals(2, decision.state.lastRemainingFuelLaps)
    }

    @Test
    fun `燃料残り周回数の読み上げはRootが有効でもdetailPane側のスイッチが無効なら読み上げない`() {
        val decision =
            remainingFuelLaps(
                state = AceWindowsNarratorState(),
                laps = 2.5f,
                enabledStates =
                    mapOf(
                        AceWindowsReadoutItemKey.RemainingFuelLaps.Root to true,
                        AceWindowsReadoutItemKey.RemainingFuelLaps.DetailEnabled to false,
                    ),
            )

        assertTrue(decision.events.isEmpty())
        assertEquals(2, decision.state.lastRemainingFuelLaps)
    }

    @Test
    fun `燃料残量は判定時の実残量を四捨五入してイベントに保持する`() {
        listOf(29.6 to 30, 0.4 to 0, 30.0 to 30, 29.5 to 30, 29.4 to 29).forEach { (remaining, percent) ->
            val decision =
                useCase.determineRemainingFuel(
                    state = AceWindowsNarratorState(),
                    data = fuel(remainingPercent = remaining),
                    settings = settings(thresholdPercentage = 30),
                )
            assertEquals(listOf(AceWindowsRemainingFuelWarning(percent)), decision.events)
            assertEquals(true, decision.state.remainingFuelWarned)
        }
    }

    @Test
    fun `燃料残量イベントのパーセントは100を上限にする`() {
        listOf(99.6, 100.0, 100.6).forEach { remaining ->
            val decision =
                useCase.determineRemainingFuel(
                    state = AceWindowsNarratorState(),
                    data = fuel(remainingPercent = remaining),
                    settings = settings(thresholdPercentage = 101),
                )
            assertEquals(listOf(AceWindowsRemainingFuelWarning(100)), decision.events)
        }
    }

    private fun fuel(remainingPercent: Double) = AceWindowsFuelData(remainingPercent = FuelPercent(remainingPercent))

    private fun settings(
        thresholdPercentage: Int,
        enabledStates: Map<ReadoutItemKey, Boolean> = mapOf(AceWindowsReadoutItemKey.RemainingFuel.Root to true),
    ) = AceWindowsNarratorReadoutSettings(
        enabledStates = enabledStates,
        remainingFuelThresholdPercentage = thresholdPercentage,
    )

    private fun remainingFuelLaps(
        state: AceWindowsNarratorState,
        laps: Float,
        enabledStates: Map<ReadoutItemKey, Boolean> =
            mapOf(AceWindowsReadoutItemKey.RemainingFuelLaps.Root to true),
    ) = useCase.determineRemainingFuelLaps(
        state = state,
        data = AceWindowsRemainingFuelLapsData(remainingLaps = laps),
        settings =
            AceWindowsNarratorReadoutSettings(
                enabledStates = enabledStates,
                remainingFuelThresholdPercentage = 0,
                remainingFuelLapsThreshold = 3,
            ),
    )

    private fun flag(flagType: AceWindowsFlagType) = AceWindowsFlagData(flag = flagType)
}
