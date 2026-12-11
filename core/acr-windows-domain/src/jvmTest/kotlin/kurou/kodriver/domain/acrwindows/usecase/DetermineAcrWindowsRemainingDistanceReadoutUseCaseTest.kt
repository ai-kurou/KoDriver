package kurou.kodriver.domain.acrwindows.usecase

import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_REMAINING_DISTANCE_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStageProgressData
import kurou.kodriver.domain.acrwindows.model.findUnknownAcrWindowsRemainingDistanceReadoutPlaceholders
import kurou.kodriver.domain.acrwindows.model.formatAcrWindowsManualRemainingDistanceText
import kurou.kodriver.domain.acrwindows.model.formatAcrWindowsRemainingDistanceReadoutText
import kurou.kodriver.domain.acrwindows.model.spokenAcrWindowsRemainingDistance
import kurou.kodriver.domain.engine.AcrWindowsRemainingDistance
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.Celsius
import kurou.kodriver.domain.model.PressureKpa
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.registerAcrWindowsReadoutItemKeys
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DetermineAcrWindowsRemainingDistanceReadoutUseCaseTest {
    private val useCase = DetermineAcrWindowsRemainingDistanceReadoutUseCase()
    private val enabled: Map<ReadoutItemKey, Boolean> = mapOf(AcrWindowsReadoutItemKey.RemainingDistance.Root to true)

    @BeforeTest
    fun setUp() {
        registerAcrWindowsReadoutItemKeys()
    }

    @Test
    fun `残り距離が設定値以下に入った時だけ1回読み上げステージのやり直しで解除する`() {
        var state = AcrWindowsNarratorState()
        val results =
            listOf(
                0f,
                4000f,
                4001f,
                4500f,
                4600f,
                // やり直し: 前回より距離が減ったら読み上げ済みを解除する。
                100f,
                4000f,
            ).map { distance ->
                val decision = determine(state, distance, 5000f, enabled)
                state = decision.state
                Triple(
                    decision.state.remainingDistanceAnnounced,
                    decision.state.previousDistanceTraveledMeters,
                    decision.events,
                )
            }

        val event = AcrWindowsRemainingDistance(1000)
        assertEquals(
            listOf(
                Triple(false, 0f, emptyList()),
                Triple(true, 4000f, listOf(event)),
                Triple(true, 4001f, emptyList()),
                Triple(true, 4500f, emptyList()),
                Triple(true, 4600f, emptyList()),
                Triple(false, 100f, emptyList()),
                Triple(true, 4000f, listOf(event)),
            ),
            results,
        )
        assertEquals("残り1キロです", event.narratedText)
        assertEquals(AcrWindowsRemainingDistance(1000, "残りわずか"), event.withResolvedText("残りわずか"))
    }

    @Test
    fun `後退や距離の揺らぎ、ステージ長だけの更新では読み上げ済みを解除しない`() {
        var state = AcrWindowsNarratorState()
        val events =
            listOf(
                // 範囲外から範囲内へ入って1回読み上げる。
                0f to 5000f,
                4000f to 5000f,
                // 範囲内での後退と、境界付近の揺らぎ（設定距離 + 100m 以内）。
                3950f to 5000f,
                4000f to 5000f,
                // ステージ長だけが更新されて残り距離が範囲外になっても、距離が減っていなければ解除しない。
                4100f to 5500f,
                4500f to 5500f,
            ).flatMap { (distance, length) ->
                val decision = determine(state, distance, length, enabled)
                state = decision.state
                decision.events
            }

        assertEquals(listOf(AcrWindowsRemainingDistance(1000)), events)
    }

    @Test
    fun `最初に受信した時点で既に設定値以下なら読み上げ済みとして扱い読み上げない`() {
        val decision = determine(AcrWindowsNarratorState(), 4500f, 5000f, enabled)

        assertEquals(
            AcrWindowsNarratorState(remainingDistanceAnnounced = true, previousDistanceTraveledMeters = 4500f),
            decision.state,
        )
        assertEquals(emptyList(), decision.events)
    }

    @Test
    fun `ステージ長が不明か走行距離が不正なら状態を変えず読み上げない`() {
        val initial = AcrWindowsNarratorState(previousDistanceTraveledMeters = 100f)
        listOf(
            // ステージ長が取得できない
            100f to 0f,
            // 走行距離がステージ長を超えている（ステージ長の誤り）
            6000f to 5000f,
            // 走行距離が負
            -1f to 5000f,
            Float.NaN to 5000f,
        ).forEach { (distance, length) ->
            val decision = determine(initial, distance, length, enabled)

            assertEquals(initial, decision.state)
            assertEquals(emptyList(), decision.events)
        }
    }

    @Test
    fun `一覧のスイッチか詳細ペインのスイッチが無効なら読み上げない`() {
        listOf<Map<ReadoutItemKey, Boolean>>(
            emptyMap(),
            mapOf(
                AcrWindowsReadoutItemKey.RemainingDistance.Root to true,
                AcrWindowsReadoutItemKey.RemainingDistance.DetailEnabled to false,
            ),
        ).forEach { disabledStates ->
            var state = AcrWindowsNarratorState()
            val events =
                listOf(0f, 4000f).flatMap { distance ->
                    val decision = determine(state, distance, 5000f, disabledStates)
                    state = decision.state
                    decision.events
                }

            assertEquals(
                AcrWindowsNarratorState(remainingDistanceAnnounced = true, previousDistanceTraveledMeters = 4000f),
                state,
            )
            assertEquals(emptyList(), events)
        }
    }

    @Test
    fun `読み上げ文言の距離プレースホルダーは読み上げ用の距離表現に置換される`() {
        val default = ACR_WINDOWS_REMAINING_DISTANCE_READOUT_TEXT_DEFAULT
        assertEquals("残り2キロです", formatAcrWindowsRemainingDistanceReadoutText(default, 2000))
        assertEquals("残り500メートルです", formatAcrWindowsRemainingDistanceReadoutText(default, 500))
        assertEquals("残り1.5キロです", formatAcrWindowsRemainingDistanceReadoutText(default, 1500))
        assertEquals("あと2キロ", formatAcrWindowsRemainingDistanceReadoutText("あと{distance}", 2000))
    }

    @Test
    fun `手動読み上げの残り距離は1キロ未満は10メートル単位、1キロ以上は0点1キロ単位に丸めて読む`() {
        listOf(
            0f to "0メートル",
            854f to "850メートル",
            994f to "990メートル",
            995f to "1キロ",
            1049f to "1キロ",
            2000f to "2キロ",
            2349f to "2.3キロ",
            2350f to "2.4キロ",
            12345f to "12.3キロ",
            // 整数メートルに丸めてから再度丸めない。
            994.6f to "990メートル",
            1049.6f to "1キロ",
        ).forEach { (meters, expected) -> assertEquals(expected, spokenAcrWindowsRemainingDistance(meters)) }
        assertEquals("残りは2.3キロ", formatAcrWindowsManualRemainingDistanceText("残りは{distance}", 2300f))
        assertEquals(listOf("{x}"), findUnknownAcrWindowsRemainingDistanceReadoutPlaceholders("{distance}{x}"))
    }

    private fun determine(
        state: AcrWindowsNarratorState,
        distance: Float,
        length: Float,
        enabledStates: Map<ReadoutItemKey, Boolean>,
    ): AcrWindowsNarratorReadoutDecision =
        useCase.determineRemainingDistance(
            state = state,
            data = AcrWindowsStageProgressData(distanceTraveledMeters = distance, stageLengthMeters = length),
            settings =
                AcrWindowsNarratorReadoutSettings(
                    enabledStates,
                    Celsius(600),
                    PressureKpa(180.0),
                    PressureKpa(240.0),
                    1000,
                ),
        )
}
