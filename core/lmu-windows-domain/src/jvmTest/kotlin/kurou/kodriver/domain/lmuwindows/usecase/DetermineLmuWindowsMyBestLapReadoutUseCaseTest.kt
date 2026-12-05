package kurou.kodriver.domain.lmuwindows.usecase

import kurou.kodriver.domain.engine.LmuWindowsMyBestLap
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.registerLmuWindowsReadoutItemKeys
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@Suppress("TooManyFunctions")
class DetermineLmuWindowsMyBestLapReadoutUseCaseTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerLmuWindowsReadoutItemKeys()
    }

    private val myBestLapUseCase = DetermineLmuWindowsMyBestLapReadoutUseCase()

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
}
