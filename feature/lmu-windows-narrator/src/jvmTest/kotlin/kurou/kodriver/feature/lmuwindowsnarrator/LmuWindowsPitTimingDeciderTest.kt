package kurou.kodriver.feature.lmuwindowsnarrator

import kurou.kodriver.domain.engine.LmuWindowsPitTimingWarning
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsEnergySource
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsEngineData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFuelData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFuelUnit
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsInputsData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsRemainingFuelData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTelemetryData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTimingData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVehicleData
import kurou.kodriver.domain.lmuwindows.usecase.DetermineLmuWindowsPitTimingReadoutUseCase
import kurou.kodriver.domain.lmuwindows.usecase.LmuWindowsNarratorReadoutSettings
import kurou.kodriver.domain.lmuwindows.usecase.LmuWindowsNarratorState
import kurou.kodriver.domain.lmuwindows.usecase.LmuWindowsPitTimingLapGateState
import kurou.kodriver.domain.model.Celsius
import kotlin.test.Test
import kotlin.test.assertEquals

class LmuWindowsPitTimingDeciderTest {
    @Test
    fun `VE・タイヤ摩耗・燃料のいずれも届いていなければ判定せず観測した周回だけを記録して警告も出さない`() {
        val decider = LmuWindowsPitTimingDecider(DetermineLmuWindowsPitTimingReadoutUseCase())
        val state = LmuWindowsNarratorState(remainingFuelWarned = true)

        val decision =
            decider.decide(
                state = state,
                snapshot =
                    LmuWindowsPitTimingSnapshot(
                        telemetry = telemetry(),
                        virtualEnergy = null,
                        tyreWear = null,
                        fuel = null,
                    ),
                settings = settings(),
                observedAtMs = 0L,
            )

        assertEquals(
            state.copy(pitTimingLapGate = LmuWindowsPitTimingLapGateState(lastObservedLap = 0)),
            decision.state,
        )
        assertEquals(emptyList(), decision.events)
    }

    @Test
    fun `新しいセッションでは前のセッションと同じ周回数の警告も読み上げる`() {
        val decider = LmuWindowsPitTimingDecider(DetermineLmuWindowsPitTimingReadoutUseCase())
        var state = LmuWindowsNarratorState()
        var observedAtMs = 0L

        fun runSession(): List<Int> =
            listOf(1 to 100, 2 to 90, 3 to 80, 4 to 70, 4 to 50, 5 to 50).flatMap { (lap, percent) ->
                observedAtMs += 1_000L
                val base = telemetry()
                val decision =
                    decider.decide(
                        state = state,
                        snapshot =
                            LmuWindowsPitTimingSnapshot(
                                telemetry =
                                    base.copy(timing = base.timing.copy(currentLap = lap, bestLapTimeMs = 10_000L)),
                                virtualEnergy = null,
                                tyreWear = null,
                                fuel = LmuWindowsRemainingFuelData(percent),
                            ),
                        settings = settings(),
                        observedAtMs = observedAtMs,
                    )
                state = decision.state
                decision.events.map { (it as LmuWindowsPitTimingWarning).laps }
            }

        assertEquals(listOf(2), runSession())
        assertEquals(listOf(2), runSession())
    }
}

private fun settings() =
    LmuWindowsNarratorReadoutSettings(
        enabledStates = emptyMap(),
        currentLap = 1,
        skipFirstLap = false,
        vehicleApproachSustainedApproachDurationSeconds = 7,
        tyreTemperatureHighThresholdCelsius = Celsius(95),
        tyreTemperatureLowWarningPhases = emptySet(),
        tyreWearThresholdPercentage = 50,
        brakeTemperatureHighThresholdCelsius = Celsius(700),
        brakeWearLowThresholdPercent = 20,
        remainingVirtualEnergyThresholdPercentage = 50,
        remainingFuelThresholdPercentage = 20,
        energySource = LmuWindowsEnergySource.Fuel,
        pitTimingVirtualEnergyLapsThreshold = 3,
        pitTimingTyreWearLapsThreshold = 3,
    )

private fun telemetry() =
    LmuWindowsTelemetryData(
        timestampMs = 0L,
        engine = LmuWindowsEngineData(rpm = 0.0, maxRpm = 0.0, gear = 0),
        inputs = LmuWindowsInputsData(throttle = 0.0, brake = 0.0, clutch = 0.0, steering = 0.0),
        tyres = LmuWindowsTyreData(wheels = emptyMap()),
        fuel = LmuWindowsFuelData(currentLiters = LmuWindowsFuelUnit(0.0), capacityLiters = LmuWindowsFuelUnit(0.0)),
        timing =
            LmuWindowsTimingData(
                currentLapTimeMs = 0L,
                lastLapTimeMs = 0L,
                bestLapTimeMs = 0L,
                sector1Ms = 0L,
                sector1And2Ms = 0L,
                currentLap = 0,
                maxLaps = 0,
            ),
        vehicle =
            LmuWindowsVehicleData(
                localVelocityX = 0.0,
                localVelocityY = 0.0,
                localVelocityZ = 0.0,
                positionX = 0.0,
                positionY = 0.0,
                positionZ = 0.0,
            ),
    )
