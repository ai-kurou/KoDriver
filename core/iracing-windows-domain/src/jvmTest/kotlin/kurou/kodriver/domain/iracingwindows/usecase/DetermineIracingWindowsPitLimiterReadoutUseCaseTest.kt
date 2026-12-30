package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.iracingwindows.model.IracingWindowsPitLimiterData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsPitLimiterState
import kotlin.test.Test
import kotlin.test.assertEquals

class DetermineIracingWindowsPitLimiterReadoutUseCaseTest {
    private val useCase = DetermineIracingWindowsPitLimiterReadoutUseCase()

    private fun data(
        isOnTrack: Boolean = true,
        onPitRoad: Boolean = true,
        isLimiterActive: Boolean = false,
        speed: Float = 10f,
    ) = IracingWindowsPitLimiterData(isOnTrack, onPitRoad, isLimiterActive, speed)

    private fun announcements(vararg samples: IracingWindowsPitLimiterData): List<Boolean> {
        var state = IracingWindowsPitLimiterState()
        return samples.map {
            val decision = useCase.determinePitLimiter(state, it)
            state = decision.state
            decision.shouldAnnounce
        }
    }

    @Test
    fun `リミッターなしで走る判定が2回続いたら1回だけ知らせる`() {
        assertEquals(
            listOf(false, false, false, false, true, false),
            announcements(data(speed = 0f), data(speed = 0.5f), data(speed = 1f), data(speed = 0.5f), data(), data()),
        )
    }

    @Test
    fun `走行中にリミッターが入った後は切っても知らせない`() {
        assertEquals(
            listOf(false, false, false, false),
            announcements(data(), data(isLimiterActive = true), data(), data()),
        )
    }

    @Test
    fun `停車中にリミッターが入っていても切って走り出せば知らせる`() {
        assertEquals(
            listOf(false, false, true),
            announcements(data(isLimiterActive = true, speed = 0f), data(), data()),
        )
    }

    @Test
    fun `ピットロード外とコース外と停車で状態を戻す`() {
        val resets = listOf(data(onPitRoad = false), data(isOnTrack = false), data(speed = 0.1f))
        resets.forEach {
            assertEquals(listOf(false, true, false, false, true), announcements(data(), data(), it, data(), data()))
        }
    }
}
