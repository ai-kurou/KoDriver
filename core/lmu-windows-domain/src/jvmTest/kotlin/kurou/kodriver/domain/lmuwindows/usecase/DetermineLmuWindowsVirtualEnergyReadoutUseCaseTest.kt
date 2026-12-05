package kurou.kodriver.domain.lmuwindows.usecase

import kurou.kodriver.domain.engine.LmuWindowsRemainingVirtualEnergyWarning
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsEnergySource
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.registerLmuWindowsReadoutItemKeys
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DetermineLmuWindowsVirtualEnergyReadoutUseCaseTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerLmuWindowsReadoutItemKeys()
    }

    private val virtualEnergyUseCase = DetermineLmuWindowsVirtualEnergyReadoutUseCase()

    @Test
    fun `残量が閾値以下になると RemainingVirtualEnergyWarning を返す`() {
        val decision =
            virtualEnergyUseCase.determineRemainingVirtualEnergy(
                state = LmuWindowsNarratorState(),
                data = remainingVirtualEnergy(remainingRatio = 0.4),
                settings = settings(remainingVirtualEnergyThresholdPercentage = 50),
            )

        assertEquals(listOf(LmuWindowsRemainingVirtualEnergyWarning(50)), decision.events)
        assertEquals(true, decision.state.remainingVirtualEnergyWarned)
    }

    @Test
    fun `energySourceがFuelならVE警告せず警告済み状態を維持する`() {
        val state = LmuWindowsNarratorState(remainingVirtualEnergyWarned = false)
        val decision =
            virtualEnergyUseCase.determineRemainingVirtualEnergy(
                state = state,
                data = remainingVirtualEnergy(remainingRatio = 0.1),
                settings =
                    settings(
                        remainingVirtualEnergyThresholdPercentage = 50,
                        energySource = LmuWindowsEnergySource.Fuel,
                    ),
            )
        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(false, decision.state.remainingVirtualEnergyWarned)
    }

    @Test
    fun `残量警告状態が継続しても再度読み上げない`() {
        val state = LmuWindowsNarratorState(remainingVirtualEnergyWarned = true)
        val decision =
            virtualEnergyUseCase.determineRemainingVirtualEnergy(
                state = state,
                data = remainingVirtualEnergy(remainingRatio = 0.4),
                settings = settings(remainingVirtualEnergyThresholdPercentage = 50),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(true, decision.state.remainingVirtualEnergyWarned)
    }

    @Test
    fun `残量が閾値より上に戻ると再度読み上げ可能になる`() {
        val warnedState =
            virtualEnergyUseCase
                .determineRemainingVirtualEnergy(
                    state = LmuWindowsNarratorState(),
                    data = remainingVirtualEnergy(remainingRatio = 0.4),
                    settings = settings(remainingVirtualEnergyThresholdPercentage = 50),
                ).state

        val recoveredState =
            virtualEnergyUseCase
                .determineRemainingVirtualEnergy(
                    state = warnedState,
                    data = remainingVirtualEnergy(remainingRatio = 0.6),
                    settings = settings(remainingVirtualEnergyThresholdPercentage = 50),
                ).state

        val rewarnedDecision =
            virtualEnergyUseCase.determineRemainingVirtualEnergy(
                state = recoveredState,
                data = remainingVirtualEnergy(remainingRatio = 0.4),
                settings = settings(remainingVirtualEnergyThresholdPercentage = 50),
            )

        assertEquals(false, recoveredState.remainingVirtualEnergyWarned)
        assertEquals(listOf(LmuWindowsRemainingVirtualEnergyWarning(50)), rewarnedDecision.events)
    }

    @Test
    fun `残量が閾値より上なら読み上げない`() {
        val decision =
            virtualEnergyUseCase.determineRemainingVirtualEnergy(
                state = LmuWindowsNarratorState(),
                data = remainingVirtualEnergy(remainingRatio = 0.6),
                settings = settings(remainingVirtualEnergyThresholdPercentage = 50),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(false, decision.state.remainingVirtualEnergyWarned)
    }

    @Test
    fun `バーチャルエネルギー残量項目が無効なら読み上げない`() {
        val decision =
            virtualEnergyUseCase.determineRemainingVirtualEnergy(
                state = LmuWindowsNarratorState(),
                data = remainingVirtualEnergy(remainingRatio = 0.4),
                settings =
                    settings(
                        remainingVirtualEnergyThresholdPercentage = 50,
                        enabledStates =
                            allEnabledStates +
                                mapOf(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root to false),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(true, decision.state.remainingVirtualEnergyWarned)
    }

    @Test
    fun `バーチャルエネルギー残量のdetailPaneスイッチが無効なら読み上げない`() {
        val decision =
            virtualEnergyUseCase.determineRemainingVirtualEnergy(
                state = LmuWindowsNarratorState(),
                data = remainingVirtualEnergy(remainingRatio = 0.4),
                settings =
                    settings(
                        remainingVirtualEnergyThresholdPercentage = 50,
                        enabledStates =
                            allEnabledStates +
                                mapOf(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.WarningReadout to false),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(true, decision.state.remainingVirtualEnergyWarned)
    }
}
