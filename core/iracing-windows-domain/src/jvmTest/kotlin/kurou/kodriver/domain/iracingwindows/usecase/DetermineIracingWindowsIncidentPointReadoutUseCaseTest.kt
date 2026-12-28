package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.engine.IracingWindowsIncidentPointSpeechEvent
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsIncidentCountData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsIncidentPointState
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsIncidentPointTarget
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kotlin.test.Test
import kotlin.test.assertEquals

class DetermineIracingWindowsIncidentPointReadoutUseCaseTest {
    private val useCase = DetermineIracingWindowsIncidentPointReadoutUseCase()

    private fun determine(
        previous: Int?,
        team: Int,
        enabledStates: Map<ReadoutItemKey, Boolean> = emptyMap(),
    ) = useCase.determineIncidentPoint(
        IracingWindowsIncidentPointState(previous?.let(::count)),
        count(team),
        enabledStates,
        IracingWindowsIncidentPointTarget.TEAM,
    )

    private fun count(team: Int) =
        IracingWindowsIncidentCountData(myIncidentCount = 90, driverIncidentCount = 91, teamIncidentCount = team)

    @Test
    fun `チームの累計が増えたときだけ読み上げる`() {
        listOf(
            Triple(null, 4, false),
            Triple(4, 4, false),
            Triple(4, 0, false),
            Triple(4, 5, true),
            Triple(0, 4, true),
        ).forEach { (previous, team, speaks) ->
            val decision = determine(previous, team)

            assertEquals(IracingWindowsIncidentPointState(count(team)), decision.state)
            val expected = if (speaks) listOf(IracingWindowsIncidentPointSpeechEvent(team)) else emptyList()
            assertEquals(expected, decision.events, "previous=$previous team=$team")
        }
    }

    @Test
    fun `項目か詳細が無効なら読み上げず状態だけ進める`() {
        listOf(
            IracingWindowsReadoutItemKey.IncidentPoint.Root,
            IracingWindowsReadoutItemKey.IncidentPoint.DetailEnabled,
        ).forEach { key ->
            val decision = determine(0, 2, mapOf(key to false))

            assertEquals(IracingWindowsIncidentPointState(count(2)), decision.state)
            assertEquals(emptyList(), decision.events)
        }
    }

    @Test
    fun `選んだ対象の累計の増加だけを読み上げる`() {
        val previous = IracingWindowsIncidentCountData(1, 10, 20)
        val current = IracingWindowsIncidentCountData(2, 10, 24)
        listOf(
            IracingWindowsIncidentPointTarget.MY to 2,
            IracingWindowsIncidentPointTarget.CURRENT_DRIVER to null,
            IracingWindowsIncidentPointTarget.TEAM to 24,
        ).forEach { (target, points) ->
            val decision =
                useCase.determineIncidentPoint(IracingWindowsIncidentPointState(previous), current, emptyMap(), target)

            val expected = listOfNotNull(points?.let(::IracingWindowsIncidentPointSpeechEvent))
            assertEquals(expected, decision.events, "target=$target")
        }
    }
}
