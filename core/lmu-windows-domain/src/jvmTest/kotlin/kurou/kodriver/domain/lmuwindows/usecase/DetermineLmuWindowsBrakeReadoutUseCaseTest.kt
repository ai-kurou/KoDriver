package kurou.kodriver.domain.lmuwindows.usecase

import kurou.kodriver.domain.engine.LmuWindowsBrakeOverheat
import kurou.kodriver.domain.engine.LmuWindowsBrakeWearLow
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsBrakeTemperatureData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsBrakeWearRemainingData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsBrakeWearWheelRemaining
import kurou.kodriver.domain.model.BrakeThicknessMeters
import kurou.kodriver.domain.model.CelsiusReading
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.model.registerLmuWindowsReadoutItemKeys
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@Suppress("TooManyFunctions")
class DetermineLmuWindowsBrakeReadoutUseCaseTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerLmuWindowsReadoutItemKeys()
    }

    private val brakeUseCase = DetermineLmuWindowsBrakeReadoutUseCase()

    @Test
    fun `いずれかのブレーキが閾値以上になると最も高温の輪と温度のBrakeOverheatを返す`() {
        val decision =
            brakeUseCase.determineBrakeTemperatureOverheat(
                state = LmuWindowsNarratorState(),
                data = brakeTemperature(fl = 750.0, rr = 760.4),
                settings = settings(brakeTemperatureHighThresholdCelsius = 650),
            )

        assertEquals(listOf(LmuWindowsBrakeOverheat(760, WheelIndex.REAR_RIGHT)), decision.events)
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
    fun `いずれかのブレーキ残量が閾値以下になると最も摩耗した輪と実測残量の BrakeWearLow を返す`() {
        val decision =
            brakeUseCase.determineBrakeWearLow(
                state = LmuWindowsNarratorState(),
                data = brakeWear(fl = 18, rr = 15),
                settings = settings(brakeWearLowThresholdPercent = 20),
            )

        assertEquals(listOf(LmuWindowsBrakeWearLow(15, WheelIndex.REAR_RIGHT)), decision.events)
        assertEquals(true, decision.state.brakeWearWarned)
    }

    @Test
    fun `ブレーキ残量警告の実測残量は四捨五入する`() {
        val data =
            LmuWindowsBrakeWearRemainingData(
                wheels =
                    mapOf(
                        WheelIndex.REAR_LEFT to LmuWindowsBrakeWearWheelRemaining(BrakeThicknessMeters(0.03f), 14.6f),
                    ),
            )
        val decision =
            brakeUseCase.determineBrakeWearLow(
                state = LmuWindowsNarratorState(),
                data = data,
                settings = settings(brakeWearLowThresholdPercent = 20),
            )

        assertEquals(listOf(LmuWindowsBrakeWearLow(15, WheelIndex.REAR_LEFT)), decision.events)
    }

    @Test
    fun `ブレーキ残量が閾値ちょうどでも BrakeWearLow を返す`() {
        val decision =
            brakeUseCase.determineBrakeWearLow(
                state = LmuWindowsNarratorState(),
                data = brakeWear(rr = 20),
                settings = settings(brakeWearLowThresholdPercent = 20),
            )

        assertEquals(listOf(LmuWindowsBrakeWearLow(20, WheelIndex.REAR_RIGHT)), decision.events)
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
        assertEquals(listOf(LmuWindowsBrakeWearLow(10, WheelIndex.FRONT_LEFT)), decision.events)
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
        assertEquals(listOf(LmuWindowsBrakeOverheat(750, WheelIndex.FRONT_LEFT)), reovertDecision.events)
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
}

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
