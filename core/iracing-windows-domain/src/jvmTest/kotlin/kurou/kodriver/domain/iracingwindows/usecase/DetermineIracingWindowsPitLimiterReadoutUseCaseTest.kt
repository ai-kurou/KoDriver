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
    fun `リミッターなしで走り出したら1回だけ知らせる`() {
        assertEquals(
            listOf(false, false, true, false, false),
            announcements(data(speed = 0f), data(speed = 0.5f), data(speed = 1f), data(), data(speed = 0.5f)),
        )
    }

    @Test
    fun `走行中にリミッターが入った後は切っても知らせない`() {
        assertEquals(listOf(false, false), announcements(data(isLimiterActive = true), data()))
    }

    @Test
    fun `停車中にリミッターが入っていても切って走り出せば知らせる`() {
        assertEquals(
            listOf(false, true),
            announcements(data(isLimiterActive = true, speed = 0f), data()),
        )
    }

    @Test
    fun `ピットロード外とコース外と停車で状態を戻す`() {
        assertEquals(
            listOf(true, false, true, false, true, false, true),
            announcements(
                data(),
                data(onPitRoad = false),
                data(),
                data(isOnTrack = false),
                data(),
                data(speed = 0.1f),
                data(),
            ),
        )
    }
}
