package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.iracingwindows.model.IracingWindowsCarLeftRight
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsCarLeftRight.CAR_LEFT
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsCarLeftRight.CAR_LEFT_RIGHT
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsCarLeftRight.CAR_RIGHT
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsCarLeftRight.CLEAR
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsCarLeftRight.OFF
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsCarLeftRight.TWO_CARS_LEFT
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsCarLeftRight.TWO_CARS_RIGHT
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsCarLeftRight.UNKNOWN
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsSessionState
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsVehicleApproachData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsVehicleApproachReadoutTextKey
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsVehicleApproachReadoutTextKey.LEFT
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsVehicleApproachReadoutTextKey.LEFT_RIGHT
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsVehicleApproachReadoutTextKey.RIGHT
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsVehicleApproachReadoutTextKey.SUSTAINED_LEFT
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsVehicleApproachReadoutTextKey.SUSTAINED_RIGHT
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsVehicleApproachState
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kotlin.test.Test
import kotlin.test.assertEquals

class DetermineIracingWindowsVehicleApproachReadoutUseCaseTest {
    private val useCase = DetermineIracingWindowsVehicleApproachReadoutUseCase()
    private val allEnabled: Map<ReadoutItemKey, Boolean> =
        mapOf(
            IracingWindowsReadoutItemKey.VehicleApproach.Root to true,
            IracingWindowsReadoutItemKey.VehicleApproach.StartReadout to true,
            IracingWindowsReadoutItemKey.VehicleApproach.Sustained to true,
        )

    /**
     * 時刻と値の組を順に与え、読み上げが起きた時刻と状況を返す。
     * [fill] が true なら、次の入力まで直前の値を500msごとに通知し続ける。
     */
    private fun run(
        vararg inputs: Pair<Long, IracingWindowsCarLeftRight>,
        enabledStates: Map<ReadoutItemKey, Boolean> = allEnabled,
        offTrackAt: Long? = null,
        fill: Boolean = true,
        skipFirstLap: Boolean = false,
        currentLap: Int? = null,
        sessionState: IracingWindowsSessionState = IracingWindowsSessionState.RACING,
    ): List<Pair<Long, IracingWindowsVehicleApproachReadoutTextKey>> {
        var state = IracingWindowsVehicleApproachState()
        val samples =
            inputs.indices.flatMap { index ->
                val (time, value) = inputs[index]
                val next = inputs.getOrNull(index + 1)?.first
                val repeated = if (fill && next != null) (time + 500L until next step 500L).toList() else emptyList()
                (listOf(time) + repeated).map { it to value }
            }
        return samples.flatMap { (time, value) ->
            val decision =
                useCase.determineVehicleApproach(
                    state = state,
                    vehicleApproach = IracingWindowsVehicleApproachData(value, time != offTrackAt, sessionState),
                    enabledStates = enabledStates,
                    sustainedDurationSeconds = 7,
                    observedAtMs = time,
                    skipFirstLap = skipFirstLap,
                    currentLap = currentLap,
                )
            state = decision.state
            decision.events.map { time to it.situation }
        }
    }

    @Test
    fun `1周目スキップが有効ならフォーメーション中と1周目の接近と継続を読まない`() {
        val inputs = arrayOf(0L to CAR_LEFT, 8_000L to CAR_LEFT)
        val read = listOf(500L to LEFT, 7_000L to SUSTAINED_LEFT)
        val none = emptyList<Pair<Long, IracingWindowsVehicleApproachReadoutTextKey>>()
        val parade = IracingWindowsSessionState.PARADE_LAPS

        assertEquals(none, run(*inputs, skipFirstLap = true, currentLap = 1))
        assertEquals(none, run(*inputs, skipFirstLap = true, currentLap = 2, sessionState = parade))
        assertEquals(none, run(*inputs, skipFirstLap = true, sessionState = parade))
        assertEquals(read, run(*inputs, skipFirstLap = true, currentLap = 2))
        assertEquals(read, run(*inputs, skipFirstLap = true))
        assertEquals(read, run(*inputs, currentLap = 1, sessionState = parade))
    }

    @Test
    fun `50ms以上続いた接近を一度だけ読む`() {
        assertEquals(
            listOf(50L to LEFT),
            run(0L to CAR_LEFT, 49L to CAR_LEFT, 50L to CAR_LEFT, 100L to TWO_CARS_LEFT),
        )
        assertEquals(listOf(50L to RIGHT), run(0L to TWO_CARS_RIGHT, 50L to CAR_RIGHT, 100L to CAR_RIGHT))
    }

    @Test
    fun `反対側への入れ替わりと両側への増加は読み両側から片側への減少は読まない`() {
        assertEquals(
            listOf(50L to LEFT, 150L to RIGHT, 250L to LEFT_RIGHT),
            run(
                0L to CAR_LEFT,
                50L to CAR_LEFT,
                100L to CAR_RIGHT,
                150L to CAR_RIGHT,
                200L to CAR_LEFT_RIGHT,
                250L to CAR_LEFT_RIGHT,
                300L to CAR_LEFT,
                350L to CAR_LEFT,
                // 右が50ms続かずに左へ戻った場合は、どちらも読み直さない。
                400L to CAR_RIGHT,
                420L to CAR_LEFT,
                470L to CAR_LEFT,
            ),
        )
    }

    @Test
    fun `周囲に車がない値とコース外では状態を破棄する`() {
        listOf(OFF, CLEAR, UNKNOWN).forEach { none ->
            assertEquals(
                listOf(50L to LEFT, 200L to LEFT),
                run(0L to CAR_LEFT, 50L to CAR_LEFT, 100L to none, 150L to CAR_LEFT, 200L to CAR_LEFT),
            )
        }
        assertEquals(
            listOf(50L to LEFT, 200L to LEFT),
            run(
                0L to CAR_LEFT,
                50L to CAR_LEFT,
                100L to CAR_LEFT,
                150L to CAR_LEFT,
                200L to CAR_LEFT,
                offTrackAt = 100L,
            ),
        )
    }

    @Test
    fun `継続は設定秒数ちょうどで一度だけ読み同じ側の台数が変わっても数え直さない`() {
        assertEquals(
            listOf(50L to LEFT, 7_000L to SUSTAINED_LEFT),
            run(
                0L to CAR_LEFT,
                50L to CAR_LEFT,
                6_999L to TWO_CARS_LEFT,
                7_000L to CAR_LEFT,
                8_000L to CAR_LEFT,
            ),
        )
        assertEquals(
            listOf(50L to RIGHT, 7_000L to SUSTAINED_RIGHT),
            run(0L to CAR_RIGHT, 50L to CAR_RIGHT, 6_999L to CAR_RIGHT, 7_000L to TWO_CARS_RIGHT),
        )
    }

    @Test
    fun `両側の間は継続を消費せず片側に戻った時点で読む`() {
        assertEquals(
            listOf(50L to LEFT, 150L to LEFT_RIGHT, 7_150L to SUSTAINED_LEFT),
            run(
                0L to CAR_LEFT,
                50L to CAR_LEFT,
                100L to CAR_LEFT_RIGHT,
                150L to CAR_LEFT_RIGHT,
                7_050L to CAR_LEFT_RIGHT,
                // 片側だけになった直後は、50ms続くまで読まない。
                7_100L to CAR_LEFT,
                7_149L to CAR_LEFT,
                7_150L to CAR_LEFT,
            ),
        )
        // 右は両側になった時点から数える。
        assertEquals(
            listOf(50L to LEFT, 1_050L to LEFT_RIGHT, 8_049L to SUSTAINED_RIGHT),
            run(
                0L to CAR_LEFT,
                50L to CAR_LEFT,
                1_000L to CAR_LEFT_RIGHT,
                1_050L to CAR_LEFT_RIGHT,
                7_999L to CAR_RIGHT,
                8_049L to CAR_RIGHT,
            ),
        )
    }

    @Test
    fun `通知の間隔が1秒を超えたら状態を破棄して改めて数える`() {
        // ちょうど1秒の間隔は、並走が続いているとみなす。
        assertEquals(
            listOf(1_000L to LEFT),
            run(0L to CAR_LEFT, 1_000L to CAR_LEFT, fill = false),
        )
        assertEquals(
            listOf(50L to LEFT, 10_050L to LEFT),
            run(0L to CAR_LEFT, 50L to CAR_LEFT, 10_000L to CAR_LEFT, 10_050L to CAR_LEFT, fill = false),
        )
    }

    @Test
    fun `無効な項目は読まない`() {
        val inputs = arrayOf(0L to CAR_LEFT, 50L to CAR_LEFT, 7_000L to CAR_LEFT)

        assertEquals(
            emptyList(),
            run(
                *inputs,
                enabledStates =
                    allEnabled + (IracingWindowsReadoutItemKey.VehicleApproach.Root to false),
            ),
        )
        assertEquals(
            listOf(7_000L to SUSTAINED_LEFT),
            run(
                *inputs,
                enabledStates =
                    allEnabled + (IracingWindowsReadoutItemKey.VehicleApproach.StartReadout to false),
            ),
        )
        assertEquals(
            listOf(50L to LEFT),
            run(
                *inputs,
                enabledStates =
                    allEnabled + (IracingWindowsReadoutItemKey.VehicleApproach.Sustained to false),
            ),
        )
    }
}
