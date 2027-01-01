package kurou.kodriver.domain.acrwindows.usecase

import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
import kurou.kodriver.domain.engine.AcrWindowsTyrePressureHigh
import kurou.kodriver.domain.engine.AcrWindowsTyrePressureLow
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.Celsius
import kurou.kodriver.domain.model.PressureKpa
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.model.registerAcrWindowsReadoutItemKeys
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DetermineAcrWindowsTyrePressureReadoutUseCaseTest {
    private val useCase = DetermineAcrWindowsTyrePressureReadoutUseCase()
    private val enabled: Map<ReadoutItemKey, Boolean> = mapOf(AcrWindowsReadoutItemKey.TyrePressure.Root to true)

    @BeforeTest
    fun setUp() {
        registerAcrWindowsReadoutItemKeys()
    }

    @Test
    fun `低下と上昇は閾値に達した時だけ読み上げ5kPa戻るまで状態を維持する`() {
        var state = AcrWindowsNarratorState()
        val results =
            listOf(
                listOf(181.0, 239.0),
                listOf(180.0, 220.0),
                emptyList(),
                listOf(Double.NaN),
                listOf(184.0, 220.0),
                listOf(185.0, 240.0),
                listOf(170.4, 236.0),
                listOf(200.0, 235.0),
            ).map { pressures ->
                val decision = determine(state, pressures, enabled)
                state = decision.state
                Triple(decision.state.tyrePressureLow, decision.state.tyrePressureHigh, decision.events)
            }

        val low = AcrWindowsTyrePressureLow(PressureKpa(180.0), WheelIndex.FRONT_LEFT)
        val lower = AcrWindowsTyrePressureLow(PressureKpa(170.4), WheelIndex.FRONT_LEFT)
        val high = AcrWindowsTyrePressureHigh(PressureKpa(240.0), WheelIndex.FRONT_RIGHT)
        assertEquals(
            listOf(
                Triple(false, false, emptyList()),
                Triple(true, false, listOf(low)),
                Triple(true, false, emptyList()),
                Triple(true, false, emptyList()),
                Triple(true, false, emptyList()),
                Triple(false, true, listOf(high)),
                Triple(true, true, listOf(lower)),
                Triple(false, false, emptyList()),
            ),
            results,
        )
        assertEquals("タイヤ空気圧低下 フロントレフト 26.1PSI", low.narratedText)
        assertEquals("タイヤ空気圧上昇 フロントライト 34.8PSI", high.narratedText)
        assertEquals(
            AcrWindowsTyrePressureLow(PressureKpa(180.0), WheelIndex.FRONT_LEFT, "低い"),
            low.withResolvedText("低い"),
        )
        assertEquals(
            AcrWindowsTyrePressureHigh(PressureKpa(240.0), WheelIndex.FRONT_RIGHT, "高い"),
            high.withResolvedText("高い"),
        )
    }

    @Test
    fun `一覧か各警告のスイッチが無効なら読み上げない`() {
        listOf(
            emptyMap(),
            enabled +
                mapOf(
                    AcrWindowsReadoutItemKey.TyrePressure.LowWarning to false,
                    AcrWindowsReadoutItemKey.TyrePressure.HighWarning to false,
                ),
        ).forEach { enabledStates ->
            val decision = determine(AcrWindowsNarratorState(), listOf(180.0, 240.0), enabledStates)

            assertEquals(AcrWindowsNarratorState(tyrePressureLow = true, tyrePressureHigh = true), decision.state)
            assertEquals(emptyList(), decision.events)
        }
    }

    private fun determine(
        state: AcrWindowsNarratorState,
        pressures: List<Double>,
        enabledStates: Map<ReadoutItemKey, Boolean>,
    ): AcrWindowsNarratorReadoutDecision =
        useCase.determineTyrePressure(
            state = state,
            data =
                AcrWindowsVehicleData(
                    isActive = pressures.isNotEmpty(),
                    speedKmh = 0f,
                    engineRpm = 0,
                    gear = 0,
                    brakeTemperatures = emptyMap(),
                    tyrePressures = WheelIndex.entries.zip(pressures.map(::PressureKpa)).toMap(),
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
