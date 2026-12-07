package kurou.kodriver.domain.acewindows.usecase

import kurou.kodriver.domain.acewindows.model.AceWindowsFfbClippingData
import kurou.kodriver.domain.engine.AceWindowsFfbClipping
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.registerAceWindowsReadoutItemKeys
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DetermineAceWindowsFfbClippingReadoutUseCaseTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerAceWindowsReadoutItemKeys()
    }

    private val useCase = DetermineAceWindowsFfbClippingReadoutUseCase()

    @Test
    fun `クリッピングが発生した瞬間だけFFBクリッピングを返し継続中は返さない`() {
        val first = determine(AceWindowsNarratorState(), 1.0f)
        val continued = determine(first.state, 1.0f)

        assertEquals(listOf(AceWindowsFfbClipping()), first.events)
        assertEquals(true, first.state.ffbClipping)
        assertEquals(emptyList(), continued.events)
        assertEquals(true, continued.state.ffbClipping)
    }

    @Test
    fun `クリッピングが解消すると状態を戻し再発時にまた返す`() {
        val cleared = determine(AceWindowsNarratorState(ffbClipping = true), 0.99f)
        val again = determine(cleared.state, 1.0f)

        assertEquals(emptyList(), cleared.events)
        assertEquals(false, cleared.state.ffbClipping)
        assertEquals(listOf(AceWindowsFfbClipping()), again.events)
    }

    @Test
    fun `RootまたはDetailEnabledが無効でも状態は更新するが読み上げない`() {
        val rootDisabled = determine(AceWindowsNarratorState(), 1.0f, enabled = false)
        val detailDisabled = determine(AceWindowsNarratorState(), 1.0f, detailEnabled = false)

        assertEquals(emptyList(), rootDisabled.events)
        assertEquals(true, rootDisabled.state.ffbClipping)
        assertEquals(emptyList(), detailDisabled.events)
        assertEquals(true, detailDisabled.state.ffbClipping)
    }

    private fun determine(
        state: AceWindowsNarratorState,
        ffbStrength: Float,
        enabled: Boolean = true,
        detailEnabled: Boolean = true,
    ): AceWindowsNarratorReadoutDecision =
        useCase.determineFfbClipping(
            state = state,
            data = AceWindowsFfbClippingData(ffbStrength),
            settings =
                AceWindowsNarratorReadoutSettings(
                    enabledStates =
                        mapOf<ReadoutItemKey, Boolean>(
                            AceWindowsReadoutItemKey.FfbClipping.Root to enabled,
                            AceWindowsReadoutItemKey.FfbClipping.DetailEnabled to detailEnabled,
                        ),
                    remainingFuelThresholdPercentage = 30,
                ),
        )
}
