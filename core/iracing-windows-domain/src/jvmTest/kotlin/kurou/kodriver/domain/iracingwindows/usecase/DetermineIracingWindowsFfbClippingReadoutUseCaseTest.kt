package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.engine.IracingWindowsFfbClippingSpeechEvent
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsTelemetryData
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.registerIracingWindowsReadoutItemKeys
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DetermineIracingWindowsFfbClippingReadoutUseCaseTest {
    private val useCase = DetermineIracingWindowsFfbClippingReadoutUseCase()
    private val enabled = mapOf<ReadoutItemKey, Boolean>(IracingWindowsReadoutItemKey.FfbClipping.Root to true)

    @BeforeTest
    fun setUp() {
        registerIracingWindowsReadoutItemKeys()
    }

    private fun telemetry(torque: Float) = IracingWindowsTelemetryData(0f, 0f, 0, 0, 0, 0f, 0f, 0f, 0f, torque)

    @Test
    fun `非クリッピングから1以上になった瞬間だけ読み上げる`() {
        val event = listOf(IracingWindowsFfbClippingSpeechEvent())

        assertEquals(
            IracingWindowsFfbClippingReadoutDecision(false, emptyList()),
            useCase.determineFfbClipping(false, telemetry(0.99f), enabled),
        )
        assertEquals(
            IracingWindowsFfbClippingReadoutDecision(true, event),
            useCase.determineFfbClipping(false, telemetry(1f), enabled),
        )
        assertEquals(
            IracingWindowsFfbClippingReadoutDecision(true, emptyList()),
            useCase.determineFfbClipping(true, telemetry(1f), enabled),
        )
    }

    @Test
    fun `一覧か詳細のスイッチが無効なら状態だけ進める`() {
        listOf(
            emptyMap(),
            enabled + (IracingWindowsReadoutItemKey.FfbClipping.DetailEnabled to false),
        ).forEach { enabledStates ->
            assertEquals(
                IracingWindowsFfbClippingReadoutDecision(true, emptyList()),
                useCase.determineFfbClipping(false, telemetry(1f), enabledStates),
            )
        }
    }
}
