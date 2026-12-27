package kurou.kodriver.feature.lmuwindowsnarrator

import kurou.kodriver.domain.engine.LmuWindowsPitTimingWarning
import kurou.kodriver.domain.engine.LmuWindowsRedFlag
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.lmuwindows.model.PitTimingSource
import kurou.kodriver.domain.lmuwindows.usecase.LmuWindowsPitTimingLapGateState
import kotlin.test.Test
import kotlin.test.assertEquals

class PitTimingLapGateTest {
    private val gate = StatefulGate()

    private fun warning(laps: Int) =
        listOf<SpeechEvent>(LmuWindowsPitTimingWarning(laps, source = PitTimingSource.TyreWear))

    @Test
    fun `イベントが無いかPitTimingWarning以外のイベントだけなら空を返す`() {
        assertEquals(emptyList<SpeechEvent>(), gate.filter(currentLap = 1, events = emptyList()))
        assertEquals(
            emptyList<SpeechEvent>(),
            gate.filter(currentLap = 1, events = listOf(LmuWindowsRedFlag())),
        )
    }

    @Test
    fun `後から来た警告は同一ラップでより低い周回数ならラップが変わると高い周回数でも読み上げる`() {
        val cases =
            listOf(
                LapCase("同一ラップでより低い周回数", firstLap = 1, firstLaps = 3, secondLap = 1, secondLaps = 2),
                LapCase("ラップが変わると高い周回数でも", firstLap = 1, firstLaps = 2, secondLap = 2, secondLaps = 3),
            )

        cases.forEach { case ->
            val gate = StatefulGate()

            assertEquals(
                warning(case.firstLaps),
                gate.filter(currentLap = case.firstLap, events = warning(case.firstLaps)),
                case.name,
            )
            assertEquals(
                warning(case.secondLaps),
                gate.filter(currentLap = case.secondLap, events = warning(case.secondLaps)),
                case.name,
            )
        }
    }

    @Test
    fun `同一ラップの別tickで後から来た警告が同じか高い周回数なら読み上げない`() {
        val cases = listOf("より高い周回数" to 3, "同じ周回数" to 2)

        cases.forEach { (name, secondLaps) ->
            val gate = StatefulGate()

            assertEquals(warning(2), gate.filter(currentLap = 1, events = warning(2)), name)
            assertEquals(emptyList<SpeechEvent>(), gate.filter(currentLap = 1, events = warning(secondLaps)), name)
        }
    }

    @Test
    fun `通過したイベントは算出元を維持する`() {
        val virtualEnergy =
            listOf<SpeechEvent>(
                LmuWindowsPitTimingWarning(3, PitTimingSource.VirtualEnergy),
            )
        val tyreWear = warning(2)

        assertEquals(virtualEnergy, gate.filter(currentLap = 1, events = virtualEnergy))
        assertEquals(tyreWear, gate.filter(currentLap = 1, events = tyreWear))
    }

    @Test
    fun `3ソースの候補から最小の周回数を選び同値では既存ソース順を保つ`() {
        val energy = LmuWindowsPitTimingWarning(3, PitTimingSource.VirtualEnergy)
        val tyre = LmuWindowsPitTimingWarning(2, PitTimingSource.TyreWear)
        val fuel = LmuWindowsPitTimingWarning(1, PitTimingSource.Fuel)
        assertEquals(listOf(fuel), selectLowerPitTimingEvent(listOf(energy), listOf(tyre), listOf(fuel)))
        assertEquals(listOf(tyre), selectLowerPitTimingEvent(emptyList(), listOf(tyre), listOf(fuel.copy(laps = 2))))
        assertEquals(listOf(energy), selectLowerPitTimingEvent(listOf(energy), emptyList(), emptyList()))
        assertEquals(emptyList(), selectLowerPitTimingEvent(emptyList(), emptyList(), listOf(LmuWindowsRedFlag())))
    }

    @Test
    fun `燃料候補にもソースをまたぐ周回ゲートを適用する`() {
        val fuel = listOf<SpeechEvent>(LmuWindowsPitTimingWarning(1, PitTimingSource.Fuel))
        assertEquals(warning(2), gate.filter(1, warning(2)))
        assertEquals(fuel, gate.filter(1, fuel))
        assertEquals(emptyList(), gate.filter(1, warning(1)))
        assertEquals(emptyList(), gate.filter(1, fuel))
        assertEquals(fuel, gate.filter(2, fuel))
    }

    @Test
    fun `周回数が減ったら警告がない間の減少でも記録を破棄する`() {
        assertEquals(warning(2), gate.filter(5, warning(2)))
        assertEquals(emptyList(), gate.filter(1, emptyList()))
        assertEquals(warning(2), gate.filter(5, warning(2)))
    }

    private class StatefulGate {
        private var state = LmuWindowsPitTimingLapGateState()

        fun filter(
            currentLap: Int,
            events: List<SpeechEvent>,
        ): List<LmuWindowsPitTimingWarning> {
            val (next, filtered) = PitTimingLapGate.filter(state, currentLap, events)
            state = next
            return filtered
        }
    }

    private data class LapCase(
        val name: String,
        val firstLap: Int,
        val firstLaps: Int,
        val secondLap: Int,
        val secondLaps: Int,
    )
}
