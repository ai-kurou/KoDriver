package kurou.kodriver.domain.acewindows.usecase

import kurou.kodriver.domain.acewindows.model.AceWindowsBestLapTimeData
import kurou.kodriver.domain.engine.AceWindowsMyBestLap
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.registerAceWindowsReadoutItemKeys
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@Suppress("TooManyFunctions")
class DetermineAceWindowsMyBestLapReadoutUseCaseTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerAceWindowsReadoutItemKeys()
    }

    private val useCase = DetermineAceWindowsMyBestLapReadoutUseCase()

    @Test
    fun `周回数が減少したら自己ベストをリセットして新セッションの更新を読み上げる`() {
        val first =
            useCase.determineMyBestLap(
                state =
                    AceWindowsNarratorState(
                        personalBestMs = 59_000,
                        previousBestLapTimeMs = 59_000,
                        previousLapCount = 5,
                    ),
                data = bestLapTime(bestLapTimeMs = 69_000, currentLap = 1),
                settings = myBestLapSettings(),
            )

        assertEquals(emptyList<SpeechEvent>(), first.events)
        assertEquals(69_000, first.state.personalBestMs)
        assertEquals(69_000, first.state.previousBestLapTimeMs)
        assertEquals(1, first.state.previousLapCount)

        val second =
            useCase.determineMyBestLap(
                state = first.state,
                data = bestLapTime(bestLapTimeMs = 68_000, currentLap = 2),
                settings = myBestLapSettings(),
            )

        assertEquals(listOf(AceWindowsMyBestLap(lapTimeMs = 68_000)), second.events)
        assertEquals(68_000, second.state.personalBestMs)
        assertEquals(2, second.state.previousLapCount)
    }

    @Test
    fun `周回数が同じか増加した場合は自己ベストをリセットしない`() {
        for (currentLap in listOf(5, 6)) {
            val decision =
                useCase.determineMyBestLap(
                    state =
                        AceWindowsNarratorState(
                            personalBestMs = 59_000,
                            previousBestLapTimeMs = 69_000,
                            previousLapCount = 5,
                        ),
                    data = bestLapTime(bestLapTimeMs = 68_000, currentLap = currentLap),
                    settings = myBestLapSettings(),
                )

            assertEquals(emptyList<SpeechEvent>(), decision.events)
            assertEquals(59_000, decision.state.personalBestMs)
            assertEquals(68_000, decision.state.previousBestLapTimeMs)
            assertEquals(currentLap, decision.state.previousLapCount)
        }
    }

    @Test
    fun `自己ベスト判定の各経路で現在の周回数を記録する`() {
        val initialState = AceWindowsNarratorState(previousBestLapTimeMs = 60_000, previousLapCount = 1)
        val cases =
            listOf<Triple<AceWindowsNarratorState, Int, Map<ReadoutItemKey, Boolean>>>(
                Triple(AceWindowsNarratorState(), 59_000, emptyMap()),
                Triple(initialState, 0, emptyMap()),
                Triple(initialState, 60_000, emptyMap()),
                Triple(initialState.copy(personalBestMs = 58_000), 59_000, emptyMap()),
                Triple(initialState, 59_000, mapOf(AceWindowsReadoutItemKey.MyBestLap.Root to false)),
                Triple(initialState, 59_000, mapOf(AceWindowsReadoutItemKey.MyBestLap.DetailEnabled to false)),
                Triple(initialState, 59_000, emptyMap()),
            )
        for ((state, current, enabledOverrides) in cases) {
            val decision =
                useCase.determineMyBestLap(
                    state = state,
                    data = bestLapTime(bestLapTimeMs = current, currentLap = 2),
                    settings = myBestLapSettings(enabledOverrides = enabledOverrides),
                )

            assertEquals(current, decision.state.previousBestLapTimeMs)
            assertEquals(2, decision.state.previousLapCount)
        }
    }

    @Test
    fun `ベストラップが0から復帰しても既存のベストは読み上げない`() {
        var state = AceWindowsNarratorState()
        val events =
            listOf(90_000, 0, 90_000).flatMap { bestLap ->
                val decision =
                    useCase.determineMyBestLap(
                        state,
                        bestLapTime(bestLapTimeMs = bestLap),
                        myBestLapSettings(),
                    )
                state = decision.state
                decision.events
            }

        assertEquals(emptyList(), events)
    }

    @Test
    fun `初回の自己ベスト値では読み上げない`() {
        val decision =
            useCase.determineMyBestLap(
                state = AceWindowsNarratorState(),
                data = bestLapTime(bestLapTimeMs = 90_000),
                settings = myBestLapSettings(),
            )

        assertTrue(decision.events.isEmpty())
        assertEquals(90_000, decision.state.previousBestLapTimeMs)
    }

    @Test
    fun `自己ベストが更新されたら更新後のラップタイムを持つイベントを読み上げる`() {
        val initialDecision =
            useCase.determineMyBestLap(
                state = AceWindowsNarratorState(),
                data = bestLapTime(bestLapTimeMs = 90_000),
                settings = myBestLapSettings(),
            )
        val decision =
            useCase.determineMyBestLap(
                state = initialDecision.state,
                data = bestLapTime(bestLapTimeMs = 89_000),
                settings = myBestLapSettings(),
            )

        assertEquals(listOf(AceWindowsMyBestLap(lapTimeMs = 89_000)), decision.events)
        assertEquals(89_000, decision.state.personalBestMs)
    }

    @Test
    fun `ベストラップタイムが0以下なら自己ベストラップを読み上げない`() {
        val first =
            useCase.determineMyBestLap(
                state = AceWindowsNarratorState(),
                data = bestLapTime(bestLapTimeMs = 90_000),
                settings = myBestLapSettings(),
            )
        val second =
            useCase.determineMyBestLap(
                state = first.state,
                data = bestLapTime(bestLapTimeMs = 0),
                settings = myBestLapSettings(),
            )

        assertTrue(second.events.isEmpty())
    }

    @Test
    fun `前回のベストラップタイムが0以下でも更新条件を満たせば自己ベストラップを読み上げる`() {
        val first =
            useCase.determineMyBestLap(
                state = AceWindowsNarratorState(),
                data = bestLapTime(bestLapTimeMs = 0),
                settings = myBestLapSettings(),
            )
        val second =
            useCase.determineMyBestLap(
                state = first.state,
                data = bestLapTime(bestLapTimeMs = 89_000),
                settings = myBestLapSettings(),
            )

        assertEquals(listOf(AceWindowsMyBestLap(lapTimeMs = 89_000)), second.events)
    }

    @Test
    fun `前回より遅いラップタイムでは読み上げない`() {
        val first =
            useCase.determineMyBestLap(
                state = AceWindowsNarratorState(),
                data = bestLapTime(bestLapTimeMs = 90_000),
                settings = myBestLapSettings(),
            )
        val second =
            useCase.determineMyBestLap(
                state = first.state,
                data = bestLapTime(bestLapTimeMs = 91_000),
                settings = myBestLapSettings(),
            )

        assertTrue(second.events.isEmpty())
    }

    @Test
    fun `既に記録している自己ベストより遅ければ読み上げない`() {
        val first =
            useCase.determineMyBestLap(
                state = AceWindowsNarratorState(),
                data = bestLapTime(bestLapTimeMs = 90_000),
                settings = myBestLapSettings(),
            )
        val second =
            useCase.determineMyBestLap(
                state = first.state,
                data = bestLapTime(bestLapTimeMs = 89_000),
                settings = myBestLapSettings(),
            )

        val third =
            useCase.determineMyBestLap(
                state = second.state.copy(previousBestLapTimeMs = 95_000),
                data = bestLapTime(bestLapTimeMs = 90_000),
                settings = myBestLapSettings(),
            )

        assertTrue(third.events.isEmpty())
    }

    @Test
    fun `自己ベストの読み上げが無効なら読み上げない`() {
        val initialDecision =
            useCase.determineMyBestLap(
                state = AceWindowsNarratorState(),
                data = bestLapTime(bestLapTimeMs = 90_000),
                settings =
                    myBestLapSettings(
                        enabledOverrides = mapOf(AceWindowsReadoutItemKey.MyBestLap.Root to false),
                    ),
            )
        val decision =
            useCase.determineMyBestLap(
                state = initialDecision.state,
                data = bestLapTime(bestLapTimeMs = 89_000),
                settings =
                    myBestLapSettings(
                        enabledOverrides = mapOf(AceWindowsReadoutItemKey.MyBestLap.Root to false),
                    ),
            )

        assertTrue(decision.events.isEmpty())
        assertEquals(89_000, decision.state.personalBestMs)
    }

    @Test
    fun `自己ベストのdetailPaneスイッチが無効なら読み上げない`() {
        val initialDecision =
            useCase.determineMyBestLap(
                state = AceWindowsNarratorState(),
                data = bestLapTime(bestLapTimeMs = 90_000),
                settings =
                    myBestLapSettings(
                        enabledOverrides = mapOf(AceWindowsReadoutItemKey.MyBestLap.DetailEnabled to false),
                    ),
            )
        val decision =
            useCase.determineMyBestLap(
                state = initialDecision.state,
                data = bestLapTime(bestLapTimeMs = 89_000),
                settings =
                    myBestLapSettings(
                        enabledOverrides = mapOf(AceWindowsReadoutItemKey.MyBestLap.DetailEnabled to false),
                    ),
            )

        assertTrue(decision.events.isEmpty())
        assertEquals(89_000, decision.state.personalBestMs)
    }

    @Test
    fun `手動自己ベストラップの現在値は未受信と未計測をデータなしとして扱う`() {
        assertEquals(null, useCase.currentBestLapTimeMs(null))
        assertEquals(null, useCase.currentBestLapTimeMs(AceWindowsBestLapTimeData(0)))
        assertEquals(83_456, useCase.currentBestLapTimeMs(AceWindowsBestLapTimeData(83_456)))
    }

    private fun bestLapTime(
        bestLapTimeMs: Int,
        currentLap: Int = 0,
    ) = AceWindowsBestLapTimeData(bestLapTimeMs = bestLapTimeMs, currentLap = currentLap)

    private fun myBestLapSettings(enabledOverrides: Map<ReadoutItemKey, Boolean> = emptyMap()) =
        AceWindowsNarratorReadoutSettings(
            enabledStates = mapOf(AceWindowsReadoutItemKey.MyBestLap.Root to true) + enabledOverrides,
            remainingFuelThresholdPercentage = 0,
        )
}
