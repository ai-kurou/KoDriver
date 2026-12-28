package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.engine.IracingWindowsRemainingFuelLapsSpeechEvent
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagType
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsRemainingFuelLapsState
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsSessionState
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsStatusData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsTelemetryData
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kotlin.test.Test
import kotlin.test.assertEquals

private const val BEST_LAP_SECONDS = 40f

class DetermineIracingWindowsRemainingFuelLapsReadoutUseCaseTest {
    private val useCase = DetermineIracingWindowsRemainingFuelLapsReadoutUseCase()
    private val racing =
        IracingWindowsStatusData(
            isConnected = true,
            tickCount = 1,
            sessionState = IracingWindowsSessionState.RACING,
            isOnTrack = true,
            isInGarage = false,
            onPitRoad = false,
            sessionFlags = 0,
        )

    /** 周回・残量を順に観測させ、読み上げた周回数を集める。周の判定は開始から10秒（ベスト40秒の30秒前）。 */
    private inner class Drive(
        var threshold: Int = 3,
        var enabledStates: Map<ReadoutItemKey, Boolean> = emptyMap(),
    ) {
        var state = IracingWindowsRemainingFuelLapsState()
        var nowMs = 0L
        val spoken = mutableListOf<IracingWindowsRemainingFuelLapsSpeechEvent>()

        fun observe(
            lap: Int,
            fuel: Float,
            status: IracingWindowsStatusData? = racing,
            elapsedMs: Long = 5_000L,
            bestLap: Float = BEST_LAP_SECONDS,
        ) {
            nowMs += elapsedMs
            val telemetry = IracingWindowsTelemetryData(0f, 0f, 0, lap, 0, 0f, bestLap, fuel, 0f)
            val decision =
                useCase.determineRemainingFuelLaps(state, telemetry, status, threshold, enabledStates, nowMs)
            state = decision.state
            spoken += decision.events
        }

        /** 1周目の途中から観測し、2周目を 2L 消費して走り切り、3周目に入る。 */
        fun completeValidLap(
            status: IracingWindowsStatusData? = racing,
            startFuel: Float = 10f,
        ) {
            observe(1, startFuel + 1f)
            observe(2, startFuel, status)
            observe(2, startFuel - 2f)
            observe(3, startFuel - 2f)
        }

        fun laps() = spoken.map { it.laps }
    }

    @Test
    fun `有効な周の消費量から残り周回数を計算し判定時刻を過ぎた1回だけ読み上げる`() {
        val drive = Drive()
        drive.completeValidLap()
        drive.observe(3, 7.5f, elapsedMs = 4_000L)
        assertEquals(emptyList(), drive.laps())

        drive.observe(3, 7f)
        drive.observe(3, 6.5f)

        assertEquals(listOf(3), drive.laps())
        assertEquals(2f, drive.state.consumptionLiters)
    }

    @Test
    fun `同じ周回数は繰り返さず1周未満は0周として読む`() {
        val drive = Drive()
        drive.completeValidLap()
        // 3周目: 残り7Lで3周。2L消費して4周目へ入り、残り6Lでも3周なので繰り返さない。
        drive.observe(3, 7f)
        drive.observe(3, 7f)
        drive.observe(3, 6f)
        drive.observe(4, 6f)
        drive.observe(4, 6f)
        drive.observe(4, 6f)
        drive.observe(4, 4f)
        // 5周目: 残り1Lは1周未満。
        drive.observe(5, 4f)
        drive.observe(5, 1f)
        drive.observe(5, 1f)

        assertEquals(listOf(3, 0), drive.laps())
    }

    @Test
    fun `閾値を超える場合と項目が無効な場合とベストラップがない場合は読み上げない`() {
        listOf(
            Drive(threshold = 2),
            Drive(enabledStates = mapOf(IracingWindowsReadoutItemKey.RemainingFuelLaps.Root to false)),
            Drive(enabledStates = mapOf(IracingWindowsReadoutItemKey.RemainingFuelLaps.DetailEnabled to false)),
        ).forEach { drive ->
            drive.completeValidLap()
            drive.observe(3, 7f)
            drive.observe(3, 7f)
            assertEquals(emptyList(), drive.laps())
        }
        listOf(-1f, Float.NaN).forEach { bestLap ->
            val drive = Drive()
            drive.completeValidLap()
            drive.observe(3, 7f, bestLap = bestLap)
            drive.observe(3, 7f, bestLap = bestLap)
            assertEquals(emptyList(), drive.laps())
        }
    }

    @Test
    fun `状態がない周とピットロードとコース外とコーションの周は消費量にしない`() {
        listOf(
            null,
            racing.copy(onPitRoad = true),
            racing.copy(isOnTrack = false),
            racing.copy(sessionFlags = IracingWindowsFlagType.CAUTION.bit),
            racing.copy(sessionFlags = IracingWindowsFlagType.CAUTION_WAVING.bit),
        ).forEach { status ->
            val drive = Drive()
            drive.completeValidLap(status)
            assertEquals(null, drive.state.consumptionLiters, "$status")
        }
    }

    @Test
    fun `周の途中の給油とコーションと観測の途切れと周回の飛びは消費量にしない`() {
        val refuel = Drive()
        val caution = Drive()
        val gap = Drive()
        val boundaryGap = Drive()
        val skippedLap = Drive()
        val noConsumption = Drive()
        listOf(refuel, caution, gap, boundaryGap, skippedLap, noConsumption).forEach {
            it.observe(1, 20f)
            it.observe(2, 19f)
        }
        refuel.observe(2, 25f)
        refuel.observe(2, 17f)
        refuel.observe(3, 17f)
        // 0.1L未満の増加も、累積で給油とみなす。
        val slowRefuel = Drive()
        slowRefuel.observe(1, 20f)
        slowRefuel.observe(2, 19f)
        slowRefuel.observe(2, 19.0625f)
        slowRefuel.observe(2, 19.125f)
        slowRefuel.observe(2, 17f)
        slowRefuel.observe(3, 17f)
        assertEquals(null, slowRefuel.state.consumptionLiters)
        caution.observe(2, 18f, racing.copy(sessionFlags = IracingWindowsFlagType.CAUTION.bit))
        caution.observe(2, 17f)
        caution.observe(3, 17f)
        gap.observe(2, 17f, elapsedMs = 6_000L)
        gap.observe(3, 17f)
        boundaryGap.observe(2, 17f)
        boundaryGap.observe(3, 17f, elapsedMs = 6_000L)
        skippedLap.observe(2, 17f)
        skippedLap.observe(4, 17f)
        noConsumption.observe(3, 19f)

        listOf(refuel, caution, gap, boundaryGap, skippedLap, noConsumption).forEach {
            assertEquals(null, it.state.consumptionLiters)
        }
    }

    @Test
    fun `周の境界をまたぐ給油は基準にせず読み上げ済みの周回数を忘れる`() {
        val drive = Drive()
        drive.completeValidLap()
        drive.observe(3, 7f)
        drive.observe(3, 7f)
        assertEquals(3, drive.state.announcedLaps)

        drive.observe(4, 20f)

        assertEquals(null, drive.state.announcedLaps)
        assertEquals(2f, drive.state.consumptionLiters)
    }

    @Test
    fun `残量のデータがない場合は状態を変えず周回番号が戻ると計測をやり直す`() {
        val drive = Drive()
        drive.completeValidLap()
        val before = drive.state
        drive.observe(3, 0f)
        drive.observe(3, Float.NaN)
        assertEquals(before, drive.state)

        drive.observe(1, 30f)

        assertEquals(null, drive.state.consumptionLiters)
        assertEquals(1, drive.state.lap?.number)
    }
}
