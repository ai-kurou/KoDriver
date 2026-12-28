package kurou.kodriver.domain.acrwindows.usecase

import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
import kurou.kodriver.domain.engine.AcrWindowsBrakeOverheat
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.Celsius
import kurou.kodriver.domain.model.CelsiusReading
import kurou.kodriver.domain.model.PressureKpa
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.model.registerAcrWindowsReadoutItemKeys
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DetermineAcrWindowsBrakeTemperatureReadoutUseCaseTest {
    private val useCase = DetermineAcrWindowsBrakeTemperatureReadoutUseCase()
    private val enabled: Map<ReadoutItemKey, Boolean> =
        mapOf(AcrWindowsReadoutItemKey.BrakeTemperature.Root to true)

    @BeforeTest
    fun setUp() {
        registerAcrWindowsReadoutItemKeys()
    }

    @Test
    fun `閾値以上になった時だけ読み上げ100℃下がるまで過熱状態を維持する`() {
        var state = AcrWindowsNarratorState()
        val inputs =
            listOf(
                listOf(599f),
                listOf(600f),
                listOf(700f),
                emptyList(),
                listOf(501f),
                listOf(500f),
                listOf(100f, 612.6f, 300f),
            )
        val results =
            inputs.map { temperatures ->
                val decision = determine(state, temperatures, enabled)
                state = decision.state
                decision.state.brakeOverheating to decision.events
            }

        val first = listOf(AcrWindowsBrakeOverheat(600, WheelIndex.FRONT_LEFT))
        val second = listOf(AcrWindowsBrakeOverheat(613, WheelIndex.FRONT_RIGHT))
        assertEquals(
            listOf(
                false to emptyList(),
                true to first,
                true to emptyList(),
                true to emptyList(),
                true to emptyList(),
                false to emptyList(),
                true to second,
            ),
            results,
        )
        val event = AcrWindowsBrakeOverheat(600, WheelIndex.REAR_LEFT)
        assertEquals("ブレーキ過熱 リアレフト 600度", event.narratedText)
        assertEquals(AcrWindowsBrakeOverheat(600, WheelIndex.REAR_LEFT, "過熱"), event.withResolvedText("過熱"))
    }

    @Test
    fun `一覧か過熱警告のスイッチが無効なら読み上げない`() {
        listOf(
            emptyMap(),
            enabled + (AcrWindowsReadoutItemKey.BrakeTemperature.OverheatWarning to false),
        ).forEach { enabledStates ->
            val decision = determine(AcrWindowsNarratorState(), listOf(600f), enabledStates)

            assertEquals(AcrWindowsNarratorState(brakeOverheating = true), decision.state)
            assertEquals(emptyList(), decision.events)
        }
    }

    private fun determine(
        state: AcrWindowsNarratorState,
        temperatures: List<Float>,
        enabledStates: Map<ReadoutItemKey, Boolean>,
    ): AcrWindowsNarratorReadoutDecision =
        useCase.determineBrakeTemperatureOverheat(
            state = state,
            data =
                AcrWindowsVehicleData(
                    isActive = temperatures.isNotEmpty(),
                    speedKmh = 0f,
                    engineRpm = 0,
                    gear = 0,
                    brakeTemperatures = WheelIndex.entries.zip(temperatures.map(::CelsiusReading)).toMap(),
                    tyrePressures = emptyMap(),
                ),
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
