package kurou.kodriver.feature.lmuwindowsdebugstatedetail

import kurou.kodriver.domain.lmuwindows.model.LmuWindowsRaceFlagsData
import kurou.kodriver.domain.lmuwindows.model.PrimaryFlag
import kurou.kodriver.domain.lmuwindows.model.SectorFlagState
import kurou.kodriver.domain.lmuwindows.model.SessionPhase
import kurou.kodriver.domain.lmuwindows.model.SessionYellowFlagState
import org.junit.Test
import kotlin.test.assertEquals

class DetermineActiveRaceFlagsTest {
    @Test
    fun `状態に応じたアクティブなフラッグを返す`() {
        assertEquals(emptyList(), determineActiveRaceFlags(sampleRaceFlags()))
        assertEquals(
            listOf(ActiveRaceFlag.BLUE),
            determineActiveRaceFlags(sampleRaceFlags(playerFlag = PrimaryFlag.BLUE)),
        )
        assertEquals(
            listOf(ActiveRaceFlag.YELLOW),
            determineActiveRaceFlags(sampleRaceFlags(playerUnderYellow = true)),
        )
        assertEquals(
            listOf(ActiveRaceFlag.YELLOW),
            determineActiveRaceFlags(
                sampleRaceFlags(
                    sectorFlags = listOf(SectorFlagState.CLEAR, SectorFlagState.YELLOW, SectorFlagState.CLEAR),
                ),
            ),
        )
        assertEquals(
            listOf(ActiveRaceFlag.FULL_COURSE_YELLOW),
            determineActiveRaceFlags(sampleRaceFlags(gamePhase = SessionPhase.FULL_COURSE_YELLOW)),
        )
        assertEquals(
            listOf(ActiveRaceFlag.RED),
            determineActiveRaceFlags(sampleRaceFlags(gamePhase = SessionPhase.RED_FLAG)),
        )
    }

    private fun sampleRaceFlags(
        gamePhase: SessionPhase = SessionPhase.GREEN_FLAG,
        sectorFlags: List<SectorFlagState> =
            listOf(
                SectorFlagState.CLEAR,
                SectorFlagState.CLEAR,
                SectorFlagState.CLEAR,
            ),
        playerFlag: PrimaryFlag = PrimaryFlag.GREEN,
        playerUnderYellow: Boolean = false,
    ) = LmuWindowsRaceFlagsData(
        gamePhase = gamePhase,
        yellowFlagState = SessionYellowFlagState.NONE,
        sectorFlags = sectorFlags,
        playerFlag = playerFlag,
        playerUnderYellow = playerUnderYellow,
    )
}
