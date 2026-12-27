package kurou.kodriver.domain.usecase

import kurou.kodriver.domain.model.MyBestLapDecision
import kurou.kodriver.domain.model.MyBestLapState
import kotlin.test.Test
import kotlin.test.assertEquals

class DetermineMyBestLapStateTest {
    private val recorded =
        MyBestLapState(previousBestLapTimeMs = 60_000L, personalBestMs = 60_000L, previousLapCount = 5)

    @Test
    fun `初回の観測は更新とみなさず記録する`() {
        for ((current, personalBest) in listOf(60_000L to 60_000L, 0L to null)) {
            assertEquals(
                MyBestLapDecision(MyBestLapState(current, personalBest, 1), improved = false),
                determineMyBestLapState(MyBestLapState(), current, 1),
            )
        }
    }

    @Test
    fun `記録より速い正の値だけを更新とみなす`() {
        val cases =
            listOf(
                Triple(59_999L, 59_999L, true),
                Triple(60_000L, 60_000L, false),
                Triple(60_001L, 60_000L, false),
                Triple(0L, 60_000L, false),
                Triple(-1L, 60_000L, false),
            )
        for ((current, personalBest, improved) in cases) {
            assertEquals(
                MyBestLapDecision(MyBestLapState(current, personalBest, 6), improved),
                determineMyBestLapState(recorded, current, 6),
            )
        }
    }

    @Test
    fun `未計測を受信した後の最初の計測値は更新とみなす`() {
        val state = determineMyBestLapState(MyBestLapState(), 0L, 1).state

        assertEquals(true, determineMyBestLapState(state, 60_000L, 1).improved)
    }

    @Test
    fun `周回数が減ったら記録を作り直して更新とみなさない`() {
        for ((current, lapCount) in listOf(50_000L to 4, 70_000L to 1)) {
            assertEquals(
                MyBestLapDecision(MyBestLapState(current, current, lapCount), improved = false),
                determineMyBestLapState(recorded, current, lapCount),
            )
        }
    }
}
