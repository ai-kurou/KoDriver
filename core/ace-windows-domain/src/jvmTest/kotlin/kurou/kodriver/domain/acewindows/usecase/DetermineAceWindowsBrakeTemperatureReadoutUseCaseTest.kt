package kurou.kodriver.domain.acewindows.usecase

import kurou.kodriver.domain.acewindows.model.AceWindowsBrakeTemperatureData
import kurou.kodriver.domain.acewindows.model.AceWindowsWheelTemperature
import kurou.kodriver.domain.engine.AceWindowsBrakeOverheat
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.Celsius
import kurou.kodriver.domain.model.CelsiusReading
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.model.registerAceWindowsReadoutItemKeys
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DetermineAceWindowsBrakeTemperatureReadoutUseCaseTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerAceWindowsReadoutItemKeys()
    }

    private val useCase = DetermineAceWindowsBrakeTemperatureReadoutUseCase()

    @Test
    fun `手動ブレーキ温度は有限かつ正の最高温度を四捨五入する`() {
        assertEquals(null, useCase.currentMaxBrakeTemperature(null))
        assertEquals(null, useCase.currentMaxBrakeTemperature(AceWindowsBrakeTemperatureData(emptyMap())))
        listOf(Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY, 0f, -1f).forEach { value ->
            val invalid = AceWindowsBrakeTemperatureData(mapOf(WheelIndex.FRONT_LEFT to CelsiusReading(value)))
            assertEquals(null, useCase.currentMaxBrakeTemperature(invalid))
        }
        val data =
            AceWindowsBrakeTemperatureData(
                mapOf(
                    WheelIndex.FRONT_LEFT to CelsiusReading(Float.NaN),
                    WheelIndex.FRONT_RIGHT to CelsiusReading(400f),
                    WheelIndex.REAR_LEFT to CelsiusReading(449.5f),
                    WheelIndex.REAR_RIGHT to CelsiusReading(0f),
                ),
            )
        assertEquals(AceWindowsWheelTemperature(WheelIndex.REAR_LEFT, 450), useCase.currentMaxBrakeTemperature(data))
    }

    @Test
    fun `いずれかのブレーキが閾値以上になると最高温の輪と実測温度を持つAceWindowsBrakeOverheatを返す`() {
        val decision = determineBrake(AceWindowsNarratorState(), 800.4f)

        assertEquals(listOf(AceWindowsBrakeOverheat(800, WheelIndex.FRONT_LEFT)), decision.events)
        assertEquals(true, decision.state.brakeOverheating)
    }

    @Test
    fun `ブレーキが閾値未満なら返さない`() {
        val decision = determineBrake(AceWindowsNarratorState(), 799.9f)

        assertEquals(emptyList(), decision.events)
        assertEquals(false, decision.state.brakeOverheating)
    }

    @Test
    fun `ブレーキは全輪が閾値より100度以上下がるまで再び返さない`() {
        val hot = determineBrake(AceWindowsNarratorState(), 850f)
        val slightlyCooled = determineBrake(hot.state, 700.1f)
        val hotAgain = determineBrake(slightlyCooled.state, 850f)
        val cooled = determineBrake(hotAgain.state, 700f)
        val overheatedAgain = determineBrake(cooled.state, 850f)

        assertEquals(true, slightlyCooled.state.brakeOverheating)
        assertEquals(emptyList(), hotAgain.events)
        assertEquals(false, cooled.state.brakeOverheating)
        assertEquals(listOf(AceWindowsBrakeOverheat(850, WheelIndex.FRONT_LEFT)), overheatedAgain.events)
    }

    @Test
    fun `ブレーキ温度の項目か過熱警告が無効なら状態だけ更新して返さない`() {
        listOf(
            AceWindowsReadoutItemKey.BrakeTemperature.Root,
            AceWindowsReadoutItemKey.BrakeTemperature.OverheatWarning,
        ).forEach { disabledKey ->
            val decision = determineBrake(AceWindowsNarratorState(), 850f, disabledKey)

            assertEquals(emptyList(), decision.events)
            assertEquals(true, decision.state.brakeOverheating)
        }
    }

    @Test
    fun `無限大のブレーキ温度だけでは過熱と判定しない`() {
        val decision = determineBrake(AceWindowsNarratorState(), Float.POSITIVE_INFINITY)

        assertEquals(emptyList(), decision.events)
        assertEquals(false, decision.state.brakeOverheating)
    }

    @Test
    fun `NaNのブレーキ温度があっても残りの車輪が冷えれば過熱状態を解除する`() {
        val decision =
            DetermineAceWindowsBrakeTemperatureReadoutUseCase().determineBrakeTemperatureOverheat(
                state = AceWindowsNarratorState(brakeOverheating = true),
                data =
                    AceWindowsBrakeTemperatureData(
                        mapOf(
                            WheelIndex.FRONT_LEFT to CelsiusReading(Float.NaN),
                            WheelIndex.FRONT_RIGHT to CelsiusReading(20f),
                        ),
                    ),
                settings =
                    AceWindowsNarratorReadoutSettings(
                        enabledStates = emptyMap(),
                        remainingFuelThresholdPercent = 30,
                        brakeTemperatureHighThresholdCelsius = Celsius(800),
                    ),
            )

        assertEquals(false, decision.state.brakeOverheating)
    }

    @Test
    fun `ブレーキ温度が非有限値だけなら過熱状態を保つ`() {
        listOf(Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY).forEach { value ->
            val decision = determineBrake(AceWindowsNarratorState(brakeOverheating = true), value)

            assertEquals(emptyList(), decision.events)
            assertEquals(true, decision.state.brakeOverheating)
        }
    }

    private fun determineBrake(
        state: AceWindowsNarratorState,
        celsius: Float,
        disabledKey: ReadoutItemKey? = null,
    ): AceWindowsNarratorReadoutDecision {
        val enabledStates =
            mapOf<ReadoutItemKey, Boolean>(
                AceWindowsReadoutItemKey.BrakeTemperature.Root to true,
                AceWindowsReadoutItemKey.BrakeTemperature.OverheatWarning to true,
            )
        return DetermineAceWindowsBrakeTemperatureReadoutUseCase().determineBrakeTemperatureOverheat(
            state = state,
            data = AceWindowsBrakeTemperatureData(mapOf(WheelIndex.FRONT_LEFT to CelsiusReading(celsius))),
            settings =
                AceWindowsNarratorReadoutSettings(
                    enabledStates = if (disabledKey == null) enabledStates else enabledStates + (disabledKey to false),
                    remainingFuelThresholdPercent = 30,
                    brakeTemperatureHighThresholdCelsius = Celsius(800),
                ),
        )
    }
}
