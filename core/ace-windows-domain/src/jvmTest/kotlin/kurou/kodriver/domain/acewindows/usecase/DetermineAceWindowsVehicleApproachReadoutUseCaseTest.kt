package kurou.kodriver.domain.acewindows.usecase

import kurou.kodriver.domain.acewindows.model.AceWindowsNearbyVehicleData
import kurou.kodriver.domain.acewindows.model.AceWindowsVehicleApproachData
import kurou.kodriver.domain.engine.AceWindowsVehicleApproach
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.registerAceWindowsReadoutItemKeys
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DetermineAceWindowsVehicleApproachReadoutUseCaseTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerAceWindowsReadoutItemKeys()
    }

    private val useCase = DetermineAceWindowsVehicleApproachReadoutUseCase()

    @Test
    fun `閾値内に車両が入ると読み上げる`() {
        val decision =
            useCase.determineVehicleApproach(
                state = AceWindowsNarratorState(),
                data = vehicleApproach(distanceMeters = 5.0),
                settings = vehicleApproachSettings(thresholdMeters = 10.0),
            )

        assertEquals(listOf(AceWindowsVehicleApproach()), decision.events)
        assertEquals(true, decision.state.vehicleApproaching)
    }

    @Test
    fun `閾値より遠い場合は読み上げない`() {
        val decision =
            useCase.determineVehicleApproach(
                state = AceWindowsNarratorState(),
                data = vehicleApproach(distanceMeters = 20.0),
                settings = vehicleApproachSettings(thresholdMeters = 10.0),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(false, decision.state.vehicleApproaching)
    }

    @Test
    fun `接近状態が継続しても再度読み上げない`() {
        val decision =
            useCase.determineVehicleApproach(
                state = AceWindowsNarratorState(vehicleApproaching = true),
                data = vehicleApproach(distanceMeters = 5.0),
                settings = vehicleApproachSettings(thresholdMeters = 10.0),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(true, decision.state.vehicleApproaching)
    }

    @Test
    fun `車両が閾値外に離れると再度読み上げ可能になる`() {
        val approachingState =
            useCase
                .determineVehicleApproach(
                    state = AceWindowsNarratorState(),
                    data = vehicleApproach(distanceMeters = 5.0),
                    settings = vehicleApproachSettings(thresholdMeters = 10.0),
                ).state

        val departedState =
            useCase
                .determineVehicleApproach(
                    state = approachingState,
                    data = vehicleApproach(distanceMeters = 20.0),
                    settings = vehicleApproachSettings(thresholdMeters = 10.0),
                ).state

        val reapproachDecision =
            useCase.determineVehicleApproach(
                state = departedState,
                data = vehicleApproach(distanceMeters = 5.0),
                settings = vehicleApproachSettings(thresholdMeters = 10.0),
            )

        assertEquals(false, departedState.vehicleApproaching)
        assertEquals(listOf(AceWindowsVehicleApproach()), reapproachDecision.events)
    }

    @Test
    fun `VEHICLE_APPROACHが無効なら読み上げない`() {
        val decision =
            useCase.determineVehicleApproach(
                state = AceWindowsNarratorState(),
                data = vehicleApproach(distanceMeters = 5.0),
                settings =
                    vehicleApproachSettings(
                        thresholdMeters = 10.0,
                        enabledOverrides = mapOf(AceWindowsReadoutItemKey.VehicleApproach.Root to false),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(true, decision.state.vehicleApproaching)
    }

    @Test
    fun `接近開始時の読み上げが無効なら読み上げない`() {
        val decision =
            useCase.determineVehicleApproach(
                state = AceWindowsNarratorState(),
                data = vehicleApproach(distanceMeters = 5.0),
                settings =
                    vehicleApproachSettings(
                        thresholdMeters = 10.0,
                        enabledOverrides = mapOf(AceWindowsReadoutItemKey.VehicleApproach.StartReadout to false),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(true, decision.state.vehicleApproaching)
    }

    private fun vehicleApproach(distanceMeters: Double) =
        AceWindowsVehicleApproachData(nearbyVehicles = listOf(AceWindowsNearbyVehicleData(distanceMeters)))

    private fun vehicleApproachSettings(
        thresholdMeters: Double,
        enabledOverrides: Map<ReadoutItemKey, Boolean> = emptyMap(),
    ) = AceWindowsNarratorReadoutSettings(
        enabledStates =
            mapOf(
                AceWindowsReadoutItemKey.VehicleApproach.Root to true,
                AceWindowsReadoutItemKey.VehicleApproach.StartReadout to true,
            ) + enabledOverrides,
        remainingFuelThresholdPercent = 0,
        vehicleApproachThresholdMeters = thresholdMeters,
    )
}
