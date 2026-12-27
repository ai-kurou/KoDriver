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

    @Test
    fun `Intの上限値は更新とみなさない`() {
        val decision =
            useCase.determineMyBestLap(
                state = AceWindowsNarratorState(previousBestLapTimeMs = 0),
                data = bestLapTime(Int.MAX_VALUE),
                settings = myBestLapSettings(),
            )

        assertTrue(decision.events.isEmpty())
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
