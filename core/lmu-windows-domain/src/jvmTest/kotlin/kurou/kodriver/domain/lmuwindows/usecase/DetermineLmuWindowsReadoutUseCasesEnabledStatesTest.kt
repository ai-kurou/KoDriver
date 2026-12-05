package kurou.kodriver.domain.lmuwindows.usecase

import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.lmuwindows.model.SessionPhase
import kurou.kodriver.domain.model.Celsius
import kurou.kodriver.domain.model.registerLmuWindowsReadoutItemKeys
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class DetermineLmuWindowsReadoutUseCasesEnabledStatesTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerLmuWindowsReadoutItemKeys()
    }

    private val myBestLapUseCase = DetermineLmuWindowsMyBestLapReadoutUseCase()
    private val vehicleUseCase = DetermineLmuWindowsVehicleReadoutUseCase()
    private val tyreUseCase = DetermineLmuWindowsTyreReadoutUseCase()
    private val virtualEnergyUseCase = DetermineLmuWindowsVirtualEnergyReadoutUseCase()
    private val pitTimingUseCase = DetermineLmuWindowsPitTimingReadoutUseCase()
    private val raceFlagUseCase = DetermineLmuWindowsRaceFlagReadoutUseCase()

    @Test
    fun `enabledStatesが空でも例外にならずデフォルト値で判定する`() {
        val emptySettings = settings(enabledStates = emptyMap())

        val myBestLap =
            myBestLapUseCase.determineMyBestLap(
                state = LmuWindowsNarratorState(previousBestLapTimeMs = 60_000L),
                telemetry = telemetry(bestLapTimeMs = 59_000L),
                settings = emptySettings,
            )
        val vehicleApproach =
            vehicleUseCase.determineVehicleApproach(
                state = LmuWindowsNarratorState(),
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings = emptySettings,
                observedAtMs = 0L,
            )
        val vehicleDamage =
            vehicleUseCase.determineVehicleDamage(
                state = LmuWindowsNarratorState(previousVehicleDamage = damage(overheating = false)),
                vehicleDamage = damage(overheating = true),
                settings = emptySettings,
            )
        val tyreTemperatureOverheat =
            tyreUseCase.determineTyreTemperatureOverheat(
                state = LmuWindowsNarratorState(),
                input = tyreTemperatureInput(fl = 95.0),
                settings = emptySettings.copy(tyreTemperatureHighThresholdCelsius = Celsius(90)),
            )
        val tyreTemperatureLow =
            tyreUseCase.determineTyreTemperatureLow(
                state = LmuWindowsNarratorState(previousGamePhaseForTyreLowWarning = SessionPhase.GREEN_FLAG),
                input = tyreTemperatureInput(fl = 55.0, raceFlags = clearFlags(gamePhase = SessionPhase.GARAGE)),
                settings = emptySettings,
            )
        val tyreWear =
            tyreUseCase.determineTyreWear(
                state = LmuWindowsNarratorState(),
                data = tyreWear(fl = 0.4),
                settings = emptySettings.copy(tyreWearThresholdPercentage = 50),
            )
        val remainingVirtualEnergy =
            virtualEnergyUseCase.determineRemainingVirtualEnergy(
                state = LmuWindowsNarratorState(),
                data = remainingVirtualEnergy(remainingRatio = 0.4),
                settings = emptySettings.copy(remainingVirtualEnergyThresholdPercentage = 50),
            )
        val pitTimingVirtualEnergy =
            pitTimingUseCase.determinePitTimingVirtualEnergy(
                state = LmuWindowsNarratorState(),
                telemetry = lapTelemetry(currentLap = 1, bestLapTimeMs = 90_000L),
                virtualEnergy = remainingVirtualEnergy(remainingRatio = 1.0),
                settings = emptySettings,
                observedAtMs = 0L,
            )
        val pitTimingTyreWear =
            pitTimingUseCase.determinePitTimingTyreWear(
                state = LmuWindowsNarratorState(),
                telemetry = lapTelemetry(currentLap = 1, bestLapTimeMs = 90_000L),
                tyreWear = tyreWear(fl = 1.0),
                settings = emptySettings,
                observedAtMs = 0L,
            )
        val raceFlags =
            raceFlagUseCase.determineRaceFlags(
                state = LmuWindowsNarratorState(previousRaceFlags = clearFlags()),
                raceFlags = clearFlags(gamePhase = SessionPhase.RED_FLAG),
                settings = emptySettings,
            )

        // LmuWindows.VehicleDamage.RootはREADOUT_ENABLED_STATE_DEFAULTでfalseのため読み上げない。
        assertEquals(emptyList<SpeechEvent>(), vehicleDamage.events)
        // それ以外の項目はデフォルトtrue/READOUT_ENABLED_STATE_DEFAULT準拠で判定され、例外は投げない。
        assertNotNull(myBestLap)
        assertNotNull(vehicleApproach)
        assertNotNull(tyreTemperatureOverheat)
        assertNotNull(tyreTemperatureLow)
        assertNotNull(tyreWear)
        assertNotNull(remainingVirtualEnergy)
        assertNotNull(pitTimingVirtualEnergy)
        assertNotNull(pitTimingTyreWear)
        assertNotNull(raceFlags)
    }
}
