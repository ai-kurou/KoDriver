package kurou.kodriver.domain.lmuwindows.usecase

import kurou.kodriver.domain.engine.LmuWindowsBlueFlag
import kurou.kodriver.domain.engine.LmuWindowsCheckeredFlag
import kurou.kodriver.domain.engine.LmuWindowsFullCourseYellow
import kurou.kodriver.domain.engine.LmuWindowsRedFlag
import kurou.kodriver.domain.engine.LmuWindowsYellowFlag
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.lmuwindows.model.FinishStatus
import kurou.kodriver.domain.lmuwindows.model.PrimaryFlag
import kurou.kodriver.domain.lmuwindows.model.SectorFlagState
import kurou.kodriver.domain.lmuwindows.model.SessionPhase
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.registerLmuWindowsReadoutItemKeys
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DetermineLmuWindowsFlagReadoutUseCaseTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerLmuWindowsReadoutItemKeys()
    }

    private val raceFlagUseCase = DetermineLmuWindowsFlagReadoutUseCase()

    @Test
    fun `初回のフラッグ情報は状態だけ更新する`() {
        val decision =
            raceFlagUseCase.determineRaceFlags(
                state = LmuWindowsNarratorState(),
                raceFlags = clearFlags(playerFlag = PrimaryFlag.BLUE),
                settings = settings(),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(PrimaryFlag.BLUE, decision.state.previousRaceFlags?.playerFlag)
    }

    @Test
    fun `フラッグの変化を読み上げイベントに変換する`() {
        val first =
            raceFlagUseCase.determineRaceFlags(
                state = LmuWindowsNarratorState(),
                raceFlags = clearFlags(),
                settings = settings(),
            )

        val second =
            raceFlagUseCase.determineRaceFlags(
                state = first.state,
                raceFlags =
                    clearFlags(
                        gamePhase = SessionPhase.FULL_COURSE_YELLOW,
                        playerFlag = PrimaryFlag.BLUE,
                        sectorFlags = listOf(SectorFlagState.CLEAR, SectorFlagState.YELLOW, SectorFlagState.CLEAR),
                    ),
                settings = settings(),
            )

        assertEquals(
            listOf(
                LmuWindowsBlueFlag(),
                LmuWindowsYellowFlag(),
                LmuWindowsFullCourseYellow(),
            ),
            second.events,
        )
    }

    @Test
    fun `レッドフラッグの変化をRedFlagイベントに変換する`() {
        val first =
            raceFlagUseCase.determineRaceFlags(
                state = LmuWindowsNarratorState(),
                raceFlags = clearFlags(),
                settings = settings(),
            )

        val second =
            raceFlagUseCase.determineRaceFlags(
                state = first.state,
                raceFlags = clearFlags(gamePhase = SessionPhase.RED_FLAG),
                settings = settings(),
            )

        assertEquals(listOf(LmuWindowsRedFlag()), second.events)
    }

    @Test
    fun `完走状態への変化をCheckeredFlagイベントに変換し無効なら読み上げない`() {
        val disabled = allEnabledStates + mapOf(LmuWindowsReadoutItemKey.Flag.CheckeredFlag to false)
        listOf(
            allEnabledStates to listOf(LmuWindowsCheckeredFlag()),
            disabled to emptyList(),
        ).forEach { (enabledStates, expected) ->
            val first =
                raceFlagUseCase.determineRaceFlags(
                    state = LmuWindowsNarratorState(),
                    raceFlags = clearFlags(),
                    settings = settings(enabledStates = enabledStates),
                )

            val second =
                raceFlagUseCase.determineRaceFlags(
                    state = first.state,
                    raceFlags = clearFlags(playerFinishStatus = FinishStatus.FINISHED),
                    settings = settings(enabledStates = enabledStates),
                )

            assertEquals(expected, second.events)
        }
    }

    @Test
    fun `フラッグが継続しても再度読み上げない`() {
        listOf(
            "ブルーフラッグ" to { clearFlags(playerFlag = PrimaryFlag.BLUE) },
            "イエローセクター" to {
                clearFlags(sectorFlags = listOf(SectorFlagState.YELLOW, SectorFlagState.CLEAR, SectorFlagState.CLEAR))
            },
            "フルコースイエロー" to { clearFlags(gamePhase = SessionPhase.FULL_COURSE_YELLOW) },
            "レッドフラッグ" to { clearFlags(gamePhase = SessionPhase.RED_FLAG) },
            "チェッカーフラッグ" to { clearFlags(playerFinishStatus = FinishStatus.FINISHED) },
        ).forEach { (name, flags) ->
            val first =
                raceFlagUseCase.determineRaceFlags(
                    state = LmuWindowsNarratorState(),
                    raceFlags = flags(),
                    settings = settings(),
                )

            val second =
                raceFlagUseCase.determineRaceFlags(
                    state = first.state,
                    raceFlags = flags(),
                    settings = settings(),
                )

            assertEquals(emptyList<SpeechEvent>(), second.events, name)
        }
    }

    @Test
    fun `フルコースイエロー項目が無効なら読み上げない`() {
        val first =
            raceFlagUseCase.determineRaceFlags(
                state = LmuWindowsNarratorState(),
                raceFlags = clearFlags(),
                settings =
                    settings(
                        enabledStates =
                            allEnabledStates + mapOf(LmuWindowsReadoutItemKey.Flag.FullCourseYellowFlag to false),
                    ),
            )

        val second =
            raceFlagUseCase.determineRaceFlags(
                state = first.state,
                raceFlags = clearFlags(gamePhase = SessionPhase.FULL_COURSE_YELLOW),
                settings =
                    settings(
                        enabledStates =
                            allEnabledStates + mapOf(LmuWindowsReadoutItemKey.Flag.FullCourseYellowFlag to false),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), second.events)
    }

    @Test
    fun `無効なフラッグ項目は読み上げない`() {
        val first =
            raceFlagUseCase.determineRaceFlags(
                state = LmuWindowsNarratorState(),
                raceFlags = clearFlags(),
                settings = settings(),
            )

        val second =
            raceFlagUseCase.determineRaceFlags(
                state = first.state,
                raceFlags =
                    clearFlags(
                        gamePhase = SessionPhase.RED_FLAG,
                        playerFlag = PrimaryFlag.BLUE,
                        sectorFlags = listOf(SectorFlagState.YELLOW, SectorFlagState.CLEAR, SectorFlagState.CLEAR),
                    ),
                settings =
                    settings(
                        enabledStates =
                            allEnabledStates +
                                mapOf(
                                    LmuWindowsReadoutItemKey.Flag.BlueFlag to false,
                                    LmuWindowsReadoutItemKey.Flag.SectorYellowFlag to false,
                                    LmuWindowsReadoutItemKey.Flag.RedFlag to false,
                                ),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), second.events)
    }

    @Test
    fun `フラッグ項目が無効なら詳細フラッグ項目が有効でも読み上げない`() {
        val first =
            raceFlagUseCase.determineRaceFlags(
                state = LmuWindowsNarratorState(),
                raceFlags = clearFlags(),
                settings = settings(),
            )

        val second =
            raceFlagUseCase.determineRaceFlags(
                state = first.state,
                raceFlags =
                    clearFlags(
                        gamePhase = SessionPhase.FULL_COURSE_YELLOW,
                        playerFlag = PrimaryFlag.BLUE,
                        sectorFlags = listOf(SectorFlagState.YELLOW, SectorFlagState.CLEAR, SectorFlagState.CLEAR),
                    ),
                settings =
                    settings(
                        enabledStates =
                            allEnabledStates +
                                mapOf(
                                    LmuWindowsReadoutItemKey.Flag.Root to false,
                                ),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), second.events)
        assertEquals(SessionPhase.FULL_COURSE_YELLOW, second.state.previousRaceFlags?.gamePhase)
    }
}
