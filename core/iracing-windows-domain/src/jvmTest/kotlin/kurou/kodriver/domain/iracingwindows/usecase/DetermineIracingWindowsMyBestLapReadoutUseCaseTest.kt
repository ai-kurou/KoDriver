package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.engine.IracingWindowsMyBestLapSpeechEvent
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsMyBestLapState
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsTelemetryData
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.registerIracingWindowsReadoutItemKeys
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DetermineIracingWindowsMyBestLapReadoutUseCaseTest {
    private val useCase = DetermineIracingWindowsMyBestLapReadoutUseCase()
    private val enabled =
        mapOf<ReadoutItemKey, Boolean>(IracingWindowsReadoutItemKey.MyBestLap.Root to true)

    @BeforeTest
    fun setUp() {
        registerIracingWindowsReadoutItemKeys()
    }

    private fun telemetry(
        best: Float,
        lap: Int,
    ) = IracingWindowsTelemetryData(0f, 0f, 0, lap, 0, 0f, best, 0f, 0f)

    private fun run(
        steps: List<Pair<Float, Int>>,
        states: Map<ReadoutItemKey, Boolean> = enabled,
    ): List<List<Int>> {
        var state = IracingWindowsMyBestLapState()
        return steps.map { (best, lap) ->
            val decision = useCase.determineMyBestLap(state, telemetry(best, lap), states)
            state = decision.state
            decision.events.map { it.lapTimeMs }
        }
    }

    @Test
    fun `初回計測と短縮だけを読み上げる`() {
        val result = run(listOf(-1f to 0, 83.456f to 2, 83.456f to 2, 84f to 3, 82f to 4, 0f to 4, 82f to 4))

        assertEquals(
            listOf(emptyList(), listOf(83_456), emptyList(), emptyList(), listOf(82_000), emptyList(), emptyList()),
            result,
        )
    }

    @Test
    fun `初回受信の計測済みベストは読み上げない`() {
        assertEquals(listOf(emptyList<Int>()), run(listOf(83f to 5)))
    }

    @Test
    fun `読み上げていないベストも記録し0からの復帰を更新とみなさない`() {
        assertEquals(listOf(emptyList<Int>(), emptyList(), emptyList()), run(listOf(83f to 5, 0f to 5, 83f to 5)))

        var state = IracingWindowsMyBestLapState()
        val disabled = emptyMap<ReadoutItemKey, Boolean>()
        listOf(-1f to disabled, 83f to disabled, 0f to enabled).forEach { (best, states) ->
            state = useCase.determineMyBestLap(state, telemetry(best, 2), states).state
        }
        assertEquals(emptyList(), useCase.determineMyBestLap(state, telemetry(83f, 2), enabled).events)
    }

    @Test
    fun `ミリ秒換算がIntの上限になる値は更新とみなさない`() {
        val result = run(listOf(-1f to 1, Float.MAX_VALUE to 2))

        assertEquals(listOf(emptyList<Int>(), emptyList()), result)
    }

    @Test
    fun `周回番号が戻ると前のセッションのベストを破棄する`() {
        val result = run(listOf(-1f to 1, 80f to 2, -1f to 0, 90f to 2))

        assertEquals(listOf(emptyList(), listOf(80_000), emptyList(), listOf(90_000)), result)
    }

    @Test
    fun `項目または詳細が無効なら読み上げない`() {
        listOf(
            emptyMap<ReadoutItemKey, Boolean>(),
            enabled + (IracingWindowsReadoutItemKey.MyBestLap.DetailEnabled to false),
        ).forEach { states ->
            assertEquals(listOf(emptyList<Int>(), emptyList()), run(listOf(-1f to 1, 80f to 2), states))
        }
    }

    @Test
    fun `イベントは既定文言にタイムを展開し解決済み文言を保持する`() {
        val event = IracingWindowsMyBestLapSpeechEvent(83_456)

        assertEquals("自己ベストラップ更新 1分23秒456", event.narratedText)
        assertEquals("更新", event.withResolvedText("更新").resolvedText)
        assertEquals(IracingWindowsReadoutItemKey.MyBestLap.Root, event.readoutItemKey)
    }
}
