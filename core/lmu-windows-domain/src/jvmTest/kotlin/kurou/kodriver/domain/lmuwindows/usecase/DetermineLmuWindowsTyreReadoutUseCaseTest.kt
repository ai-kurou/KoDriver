package kurou.kodriver.domain.lmuwindows.usecase

import kurou.kodriver.domain.engine.LmuWindowsTyreCold
import kurou.kodriver.domain.engine.LmuWindowsTyreOverheat
import kurou.kodriver.domain.engine.LmuWindowsTyreWearWarning
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreCarcassTemperatureData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreWearData
import kurou.kodriver.domain.lmuwindows.model.SessionPhase
import kurou.kodriver.domain.model.CelsiusReading
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.model.registerLmuWindowsReadoutItemKeys
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@Suppress("TooManyFunctions")
class DetermineLmuWindowsTyreReadoutUseCaseTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerLmuWindowsReadoutItemKeys()
    }

    private val tyreUseCase = DetermineLmuWindowsTyreReadoutUseCase()

    @Test
    fun `いずれかのタイヤが閾値以上になると TyreOverheat を返す`() {
        val decision =
            tyreUseCase.determineTyreTemperatureOverheat(
                state = LmuWindowsNarratorState(),
                input = tyreTemperatureInput(fl = 95.0),
                settings = settings(tyreTemperatureHighThresholdCelsius = 90),
            )

        assertEquals(listOf(LmuWindowsTyreOverheat(95, WheelIndex.FRONT_LEFT)), decision.events)
        assertEquals(true, decision.state.tyreOverheating)
    }

    @Test
    fun `NaNや無限大のタイヤ温度は除外して有限値の最高温度で過熱を最低温度で低温を読み上げる`() {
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

        assertEquals(listOf(LmuWindowsTyreOverheat(96, WheelIndex.FRONT_LEFT)), overheat.events)
        assertEquals(listOf(LmuWindowsTyreCold(20, WheelIndex.REAR_RIGHT)), cold.events)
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
    fun `過熱は最高温度の輪を低温は最低温度の輪を四捨五入して警告する`() {
        listOf(99.5 to 100, 99.4 to 99).forEach { (temperature, expected) ->
            WheelIndex.entries.forEach { targetWheel ->
                fun input(
                    target: Float,
                    others: Float,
                ) = TyreTemperatureReadoutInput(
                    tyreCarcassTemperature =
                        LmuWindowsTyreCarcassTemperatureData(
                            wheels =
                                WheelIndex.entries.associateWith {
                                    CelsiusReading(
                                        if (it ==
                                            targetWheel
                                        ) {
                                            target
                                        } else {
                                            others
                                        },
                                    )
                                },
                        ),
                    raceFlags = clearFlags(gamePhase = SessionPhase.GARAGE),
                )
                val overheat =
                    tyreUseCase.determineTyreTemperatureOverheat(
                        LmuWindowsNarratorState(),
                        input(target = temperature.toFloat(), others = 55f),
                        settings(tyreTemperatureHighThresholdCelsius = 90),
                    )
                val cold =
                    tyreUseCase.determineTyreTemperatureLow(
                        LmuWindowsNarratorState(previousGamePhaseForTyreLowWarning = SessionPhase.GREEN_FLAG),
                        input(target = (temperature - 40).toFloat(), others = 80f),
                        settings(),
                    )
                assertEquals(listOf(LmuWindowsTyreOverheat(expected, targetWheel)), overheat.events)
                assertEquals(listOf(LmuWindowsTyreCold(expected - 40, targetWheel)), cold.events)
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
        assertEquals(listOf(LmuWindowsTyreOverheat(95, WheelIndex.FRONT_LEFT)), reovertState.events)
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

        assertEquals(listOf(LmuWindowsTyreWearWarning(40, WheelIndex.FRONT_LEFT)), decision.events)
        assertEquals(true, decision.state.tyreWearWarned)
    }

    @Test
    fun `最も摩耗した輪と実測残存率を四捨五入して警告に含める`() {
        val decision =
            tyreUseCase.determineTyreWear(
                state = LmuWindowsNarratorState(),
                data = tyreWear(fl = 0.45, fr = 0.4, rl = 0.3149, rr = 0.9),
                settings = settings(tyreWearThresholdPercentage = 50),
            )

        assertEquals(listOf(LmuWindowsTyreWearWarning(31, WheelIndex.REAR_LEFT)), decision.events)
    }

    @Test
    fun `輪のデータがない場合は警告せず警告済みにもしない`() {
        val decision =
            tyreUseCase.determineTyreWear(
                state = LmuWindowsNarratorState(),
                data = LmuWindowsTyreWearData(wheels = emptyMap()),
                settings = settings(tyreWearThresholdPercentage = 50),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(false, decision.state.tyreWearWarned)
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
        assertEquals(listOf(LmuWindowsTyreWearWarning(40, WheelIndex.FRONT_LEFT)), rewarnedDecision.events)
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
    fun `閾値ちょうどは高温扱い`() {
        val decision =
            tyreUseCase.determineTyreTemperatureOverheat(
                state = LmuWindowsNarratorState(),
                input = tyreTemperatureInput(fl = 90.0),
                settings = settings(tyreTemperatureHighThresholdCelsius = 90),
            )

        assertEquals(listOf(LmuWindowsTyreOverheat(90, WheelIndex.FRONT_LEFT)), decision.events)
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
                input =
                    tyreTemperatureInput(
                        fl = 55.0,
                        fr = 80.0,
                        rl = 80.0,
                        rr = 80.0,
                        raceFlags = clearFlags(gamePhase = SessionPhase.GARAGE),
                    ),
                settings = settings(),
            )

        assertEquals(listOf(LmuWindowsTyreCold(55, WheelIndex.FRONT_LEFT)), decision.events)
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

        assertEquals(listOf(LmuWindowsTyreCold(60, WheelIndex.FRONT_LEFT)), decision.events)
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
}
