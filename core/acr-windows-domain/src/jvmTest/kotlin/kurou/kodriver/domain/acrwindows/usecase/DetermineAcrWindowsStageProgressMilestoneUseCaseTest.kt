package kurou.kodriver.domain.acrwindows.usecase

import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_STAGE_PROGRESS_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStageProgressData
import kurou.kodriver.domain.acrwindows.model.findUnknownAcrWindowsStageProgressReadoutPlaceholders
import kurou.kodriver.domain.acrwindows.model.formatAcrWindowsStageProgressReadoutText
import kurou.kodriver.domain.engine.AcrWindowsStageProgressMilestone
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.Celsius
import kurou.kodriver.domain.model.PressureKpa
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.registerAcrWindowsReadoutItemKeys
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DetermineAcrWindowsStageProgressMilestoneUseCaseTest {
    private val useCase = DetermineAcrWindowsStageProgressMilestoneUseCase()
    private val enabled: Map<ReadoutItemKey, Boolean> = mapOf(AcrWindowsReadoutItemKey.RemainingDistance.Root to true)

    @BeforeTest
    fun setUp() {
        registerAcrWindowsReadoutItemKeys()
    }

    /** 走行距離ごとに前回距離を引き継ぎながら判定し、読み上げたイベントを返す。 */
    private fun run(
        distances: List<Float>,
        divisions: Int,
        length: Float = 6000f,
        enabledStates: Map<ReadoutItemKey, Boolean> = enabled,
        initial: AcrWindowsNarratorState = AcrWindowsNarratorState(),
    ): Pair<AcrWindowsNarratorState, List<Any>> {
        var state = initial
        val events = mutableListOf<Any>()
        distances.forEach { distance ->
            val decision = determine(state, distance, length, divisions, enabledStates)
            events.addAll(decision.events)
            // 前回距離は残り距離の UseCase が更新するので、ここで代わりに進める。
            state = decision.state.copy(previousDistanceTraveledMeters = distance)
        }
        return state to events
    }

    @Test
    fun `2等分は半分を通過した時に1回だけ読み上げる`() {
        val (state, events) = run(listOf(0f, 2000f, 3000f, 4000f, 5900f), divisions = 2)

        assertEquals(listOf<Any>(AcrWindowsStageProgressMilestone(1, 2)), events)
        assertEquals(0.5f, state.announcedStageProgressFraction)
    }

    @Test
    fun `等分数ごとに区切りを1回ずつ読み上げ最後のゴール位置は読み上げない`() {
        listOf(
            3 to listOf(1, 2),
            4 to listOf(1, 2, 3),
            5 to listOf(1, 2, 3, 4),
        ).forEach { (divisions, numerators) ->
            val distances = (0..divisions).map { 6000f * it / divisions }
            val (_, events) = run(distances, divisions)

            assertEquals(numerators.map { AcrWindowsStageProgressMilestone(it, divisions) }, events)
        }
    }

    @Test
    fun `一度に複数の区切りを越えたときは最後の区切りだけ読み上げる`() {
        val (state, events) = run(listOf(100f, 4500f), divisions = 5)

        assertEquals(listOf<Any>(AcrWindowsStageProgressMilestone(3, 5)), events)
        assertEquals(0.6f, state.announcedStageProgressFraction)
    }

    @Test
    fun `最初に受信した時点で通過済みの区間は読み上げ済みとして扱い次の区切りから読み上げる`() {
        val (state, events) = run(listOf(4000f, 4100f, 4500f), divisions = 4)

        assertEquals(listOf<Any>(AcrWindowsStageProgressMilestone(3, 4)), events)
        assertEquals(0.75f, state.announcedStageProgressFraction)
    }

    @Test
    fun `後退や距離の揺らぎでは読み上げ済みを解除せずやり直しでは解除して再び読み上げる`() {
        val jitter = run(listOf(0f, 3100f, 2950f, 3100f), divisions = 2)
        assertEquals(listOf<Any>(AcrWindowsStageProgressMilestone(1, 2)), jitter.second)

        val restart = run(listOf(0f, 3100f, 100f, 3100f), divisions = 2)
        assertEquals(
            listOf<Any>(AcrWindowsStageProgressMilestone(1, 2), AcrWindowsStageProgressMilestone(1, 2)),
            restart.second,
        )
    }

    @Test
    fun `等分数を途中で変えても読み上げ済みの位置より先の区切りだけ読み上げる`() {
        val first = run(listOf(0f, 3100f), divisions = 2)
        val (_, events) = run(listOf(3100f, 3500f, 4100f), divisions = 3, initial = first.first)

        assertEquals(listOf<Any>(AcrWindowsStageProgressMilestone(2, 3)), events)
    }

    @Test
    fun `ステージ長が不明か走行距離が不正なら状態を変えず読み上げない`() {
        val initial = AcrWindowsNarratorState(previousDistanceTraveledMeters = 100f)
        listOf(
            3000f to 0f,
            -1f to 6000f,
            Float.NaN to 6000f,
            7000f to 6000f,
        ).forEach { (distance, length) ->
            val decision = determine(initial, distance, length, 2, enabled)

            assertEquals(initial, decision.state)
            assertEquals(emptyList(), decision.events)
        }
    }

    @Test
    fun `一覧のスイッチか進捗カードのスイッチが無効なら読み上げず位置だけ進める`() {
        listOf<Map<ReadoutItemKey, Boolean>>(
            emptyMap(),
            mapOf(
                AcrWindowsReadoutItemKey.RemainingDistance.Root to true,
                AcrWindowsReadoutItemKey.RemainingDistance.ProgressDetailEnabled to false,
            ),
        ).forEach { disabledStates ->
            val (state, events) = run(listOf(0f, 3100f), divisions = 2, enabledStates = disabledStates)

            assertEquals(emptyList(), events)
            assertEquals(0.5f, state.announcedStageProgressFraction)
        }
    }

    @Test
    fun `読み上げ文言は約分し半分だけ半分と読む`() {
        val default = ACR_WINDOWS_STAGE_PROGRESS_READOUT_TEXT_DEFAULT
        assertEquals("コースの半分です", formatAcrWindowsStageProgressReadoutText(default, 1, 2))
        assertEquals("コースの半分です", formatAcrWindowsStageProgressReadoutText(default, 2, 4))
        assertEquals("コースの3分の1です", formatAcrWindowsStageProgressReadoutText(default, 1, 3))
        assertEquals("コースの5分の4です", formatAcrWindowsStageProgressReadoutText(default, 4, 5))
        assertEquals("3分の2通過", formatAcrWindowsStageProgressReadoutText("{progress}通過", 2, 3))
        assertEquals(listOf("{x}"), findUnknownAcrWindowsStageProgressReadoutPlaceholders("{progress}{x}{x}"))
        assertEquals("コースの半分です", AcrWindowsStageProgressMilestone(1, 2).narratedText)
        assertEquals("x", AcrWindowsStageProgressMilestone(1, 2).withResolvedText("x").resolvedText)
    }

    private fun determine(
        state: AcrWindowsNarratorState,
        distance: Float,
        length: Float,
        divisions: Int,
        enabledStates: Map<ReadoutItemKey, Boolean>,
    ): AcrWindowsNarratorReadoutDecision =
        useCase.determineStageProgress(
            state = state,
            data = AcrWindowsStageProgressData(distanceTraveledMeters = distance, stageLengthMeters = length),
            settings =
                AcrWindowsNarratorReadoutSettings(
                    enabledStates,
                    Celsius(600),
                    PressureKpa(180.0),
                    PressureKpa(240.0),
                    1000,
                    divisions,
                ),
        )
}
