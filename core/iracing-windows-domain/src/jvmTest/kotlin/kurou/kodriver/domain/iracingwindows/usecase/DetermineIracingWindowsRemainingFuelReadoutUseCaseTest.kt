package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.engine.IracingWindowsRemainingFuelSpeechEvent
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsRemainingFuelState
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsTelemetryData
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kotlin.test.Test
import kotlin.test.assertEquals

class DetermineIracingWindowsRemainingFuelReadoutUseCaseTest {
    private val useCase = DetermineIracingWindowsRemainingFuelReadoutUseCase()

    private fun determine(
        ratio: Float,
        warned: Boolean = false,
        enabledStates: Map<ReadoutItemKey, Boolean> = emptyMap(),
    ) = useCase.determineRemainingFuel(
        state = IracingWindowsRemainingFuelState(warned),
        telemetry = IracingWindowsTelemetryData(0f, 0f, 0, 0, 0, 0f, 0f, 0f, ratio),
        thresholdPercentage = 30,
        enabledStates = enabledStates,
    )

    @Test
    fun `閾値以下になった時点で1回だけ四捨五入した残量を読み上げる`() {
        val warning = determine(0.3f)
        assertEquals(listOf(IracingWindowsRemainingFuelSpeechEvent(30)), warning.events)
        assertEquals("燃料は残り30%", warning.events.single().narratedText)
        assertEquals(IracingWindowsRemainingFuelState(true), warning.state)
        assertEquals(listOf(IracingWindowsRemainingFuelSpeechEvent(13)), determine(0.126f).events)
        assertEquals(emptyList(), determine(0.2f, warned = true).events)
    }

    @Test
    fun `閾値を上回ると再び警告できる状態に戻る`() {
        val decision = determine(0.31f, warned = true)

        assertEquals(IracingWindowsRemainingFuelState(false), decision.state)
        assertEquals(emptyList(), decision.events)
    }

    @Test
    fun `範囲外や非有限の残量は状態を変えない`() {
        listOf(0f, -0.1f, 1.1f, Float.NaN).forEach { ratio ->
            val decision = determine(ratio, warned = true)

            assertEquals(IracingWindowsRemainingFuelState(true), decision.state)
            assertEquals(emptyList(), decision.events)
        }
    }

    @Test
    fun `一覧か詳細のスイッチが無効なら読み上げずに状態だけ進める`() {
        listOf(
            IracingWindowsReadoutItemKey.RemainingFuel.Root,
            IracingWindowsReadoutItemKey.RemainingFuel.DetailEnabled,
        ).forEach { key ->
            val decision = determine(0.2f, enabledStates = mapOf(key to false))

            assertEquals(IracingWindowsRemainingFuelState(true), decision.state)
            assertEquals(emptyList(), decision.events)
        }
    }
}
