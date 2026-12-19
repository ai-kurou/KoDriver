package kurou.kodriver.domain.lmuwindows.usecase

import kurou.kodriver.domain.engine.LmuWindowsFfbClipping
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFfbClippingData
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.registerLmuWindowsReadoutItemKeys
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DetermineLmuWindowsFfbClippingReadoutUseCaseTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerLmuWindowsReadoutItemKeys()
    }

    private val useCase = DetermineLmuWindowsFfbClippingReadoutUseCase()

    @Test
    fun `クリッピングが発生した瞬間だけFFBクリッピングを返し継続中は返さない`() {
        val first = determine(LmuWindowsNarratorState(), -1.0f)
        val continued = determine(first.state, 1.0f)

        assertEquals(listOf(LmuWindowsFfbClipping()), first.events)
        assertEquals(true, first.state.ffbClipping)
        assertEquals(emptyList(), continued.events)
        assertEquals(true, continued.state.ffbClipping)
    }

    @Test
    fun `クリッピングが解消すると状態を戻し再発時にまた返す`() {
        val cleared = determine(LmuWindowsNarratorState(ffbClipping = true), 0.99f)
        val again = determine(cleared.state, 1.0f)

        assertEquals(emptyList(), cleared.events)
        assertEquals(false, cleared.state.ffbClipping)
        assertEquals(listOf(LmuWindowsFfbClipping()), again.events)
    }

    @Test
    fun `RootまたはDetailEnabledが無効でも状態は更新するが読み上げない`() {
        val rootDisabled = determine(LmuWindowsNarratorState(), 1.0f, enabled = false)
        val detailDisabled = determine(LmuWindowsNarratorState(), 1.0f, detailEnabled = false)

        assertEquals(emptyList(), rootDisabled.events)
        assertEquals(true, rootDisabled.state.ffbClipping)
        assertEquals(emptyList(), detailDisabled.events)
        assertEquals(true, detailDisabled.state.ffbClipping)
    }

    private fun determine(
        state: LmuWindowsNarratorState,
        ffbTorque: Float,
        enabled: Boolean = true,
        detailEnabled: Boolean = true,
    ): LmuWindowsNarratorReadoutDecision =
        useCase.determineFfbClipping(
            state = state,
            data = LmuWindowsFfbClippingData(ffbTorque),
            settings =
                settings(
                    enabledStates =
                        mapOf<ReadoutItemKey, Boolean>(
                            LmuWindowsReadoutItemKey.FfbClipping.Root to enabled,
                            LmuWindowsReadoutItemKey.FfbClipping.DetailEnabled to detailEnabled,
                        ),
                ),
        )
}
