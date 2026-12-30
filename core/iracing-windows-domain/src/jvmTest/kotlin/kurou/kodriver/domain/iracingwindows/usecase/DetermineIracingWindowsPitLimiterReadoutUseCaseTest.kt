package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.iracingwindows.model.IracingWindowsPitLimiterData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsPitLimiterState
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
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
            val decision = useCase.determinePitLimiter(state, it, emptyMap())
            state = decision.state
            decision.events.isNotEmpty()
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
        assertEquals(listOf(false, true), announcements(data(isLimiterActive = true, speed = 0f), data()))
    }

    @Test
    fun `項目が無効な間も状態を進め再有効化だけでは知らせない`() {
        val disabled =
            useCase.determinePitLimiter(
                IracingWindowsPitLimiterState(),
                data(),
                mapOf(IracingWindowsReadoutItemKey.PitLimiter.Root to false),
            )
        assertEquals(IracingWindowsPitLimiterReadoutDecision(IracingWindowsPitLimiterState(isHandled = true)), disabled)
        assertEquals(
            emptyList(),
            useCase.determinePitLimiter(disabled.state, data(), emptyMap()).events,
        )
        val detailDisabled =
            mapOf<ReadoutItemKey, Boolean>(IracingWindowsReadoutItemKey.PitLimiter.DetailEnabled to false)
        assertEquals(
            emptyList(),
            useCase.determinePitLimiter(IracingWindowsPitLimiterState(), data(), detailDisabled).events,
        )
    }

    @Test
    fun `ピットロード外とコース外と停車で状態を戻す`() {
        val resets = listOf(data(onPitRoad = false), data(isOnTrack = false), data(speed = 0.1f))
        resets.forEach {
            assertEquals(listOf(true, false, true), announcements(data(), it, data()))
        }
    }
}
