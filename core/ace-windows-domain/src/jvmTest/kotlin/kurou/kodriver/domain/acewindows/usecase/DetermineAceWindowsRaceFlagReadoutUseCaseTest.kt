package kurou.kodriver.domain.acewindows.usecase

import kurou.kodriver.domain.acewindows.model.AceWindowsFlagData
import kurou.kodriver.domain.acewindows.model.AceWindowsFlagType
import kurou.kodriver.domain.engine.AceWindowsBlackFlag
import kurou.kodriver.domain.engine.AceWindowsBlackWhiteFlag
import kurou.kodriver.domain.engine.AceWindowsBlueFlag
import kurou.kodriver.domain.engine.AceWindowsCheckeredFlag
import kurou.kodriver.domain.engine.AceWindowsGreenFlag
import kurou.kodriver.domain.engine.AceWindowsOrangeCircleFlag
import kurou.kodriver.domain.engine.AceWindowsRedFlag
import kurou.kodriver.domain.engine.AceWindowsRedYellowStripesFlag
import kurou.kodriver.domain.engine.AceWindowsWhiteFlag
import kurou.kodriver.domain.engine.AceWindowsYellowFlag
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.registerAceWindowsReadoutItemKeys
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DetermineAceWindowsRaceFlagReadoutUseCaseTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerAceWindowsReadoutItemKeys()
    }

    private val useCase = DetermineAceWindowsRaceFlagReadoutUseCase()

    @Test
    fun `初回観測時は読み上げない`() {
        val decision =
            useCase.determineFlag(
                state = AceWindowsNarratorState(),
                data = flag(AceWindowsFlagType.BLUE_FLAG),
                settings = flagSettings(),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(AceWindowsFlagType.BLUE_FLAG, decision.state.previousFlag)
    }

    @Test
    fun `フラッグが変化しなければ読み上げない`() {
        val state = AceWindowsNarratorState(previousFlag = AceWindowsFlagType.BLUE_FLAG)

        val decision =
            useCase.determineFlag(
                state = state,
                data = flag(AceWindowsFlagType.BLUE_FLAG),
                settings = flagSettings(),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
    }

    @Test
    fun `フラッグ項目全体が無効なら読み上げない`() {
        val state = AceWindowsNarratorState(previousFlag = AceWindowsFlagType.NO_FLAG)

        val decision =
            useCase.determineFlag(
                state = state,
                data = flag(AceWindowsFlagType.BLUE_FLAG),
                settings = flagSettings(enabledOverrides = mapOf(AceWindowsReadoutItemKey.Flag.Root to false)),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(AceWindowsFlagType.BLUE_FLAG, decision.state.previousFlag)
    }

    @Test
    fun `個別のフラッグ項目が無効なら読み上げない`() {
        val state = AceWindowsNarratorState(previousFlag = AceWindowsFlagType.NO_FLAG)

        val decision =
            useCase.determineFlag(
                state = state,
                data = flag(AceWindowsFlagType.BLUE_FLAG),
                settings = flagSettings(enabledOverrides = mapOf(AceWindowsReadoutItemKey.Flag.BlueFlag to false)),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
    }

    @Test
    fun `NO_FLAGへの変化は読み上げない`() {
        val state = AceWindowsNarratorState(previousFlag = AceWindowsFlagType.BLUE_FLAG)

        val decision =
            useCase.determineFlag(
                state = state,
                data = flag(AceWindowsFlagType.NO_FLAG),
                settings = flagSettings(),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(AceWindowsFlagType.NO_FLAG, decision.state.previousFlag)
    }

    @Test
    fun `UNKNOWNへの変化は読み上げない`() {
        val state = AceWindowsNarratorState(previousFlag = AceWindowsFlagType.BLUE_FLAG)

        val decision =
            useCase.determineFlag(
                state = state,
                data = flag(AceWindowsFlagType.UNKNOWN),
                settings = flagSettings(),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(AceWindowsFlagType.UNKNOWN, decision.state.previousFlag)
    }

    @Test
    fun `各フラッグ種別に対応するイベントを読み上げる`() {
        val expected =
            mapOf(
                AceWindowsFlagType.WHITE_FLAG to AceWindowsWhiteFlag(),
                AceWindowsFlagType.GREEN_FLAG to AceWindowsGreenFlag(),
                AceWindowsFlagType.RED_FLAG to AceWindowsRedFlag(),
                AceWindowsFlagType.BLUE_FLAG to AceWindowsBlueFlag(),
                AceWindowsFlagType.YELLOW_FLAG to AceWindowsYellowFlag(),
                AceWindowsFlagType.BLACK_FLAG to AceWindowsBlackFlag(),
                AceWindowsFlagType.BLACK_WHITE_FLAG to AceWindowsBlackWhiteFlag(),
                AceWindowsFlagType.CHECKERED_FLAG to AceWindowsCheckeredFlag(),
                AceWindowsFlagType.ORANGE_CIRCLE_FLAG to AceWindowsOrangeCircleFlag(),
                AceWindowsFlagType.RED_YELLOW_STRIPES_FLAG to AceWindowsRedYellowStripesFlag(),
            )

        expected.forEach { (flagType, event) ->
            val decision =
                useCase.determineFlag(
                    state = AceWindowsNarratorState(previousFlag = AceWindowsFlagType.NO_FLAG),
                    data = flag(flagType),
                    settings = flagSettings(),
                )
            assertEquals(listOf(event), decision.events)
            assertEquals(flagType, decision.state.previousFlag)
        }
    }

    private fun flag(flagType: AceWindowsFlagType) = AceWindowsFlagData(flag = flagType)

    private fun flagSettings(enabledOverrides: Map<ReadoutItemKey, Boolean> = emptyMap()) =
        AceWindowsNarratorReadoutSettings(
            enabledStates =
                mapOf(
                    AceWindowsReadoutItemKey.Flag.Root to true,
                    AceWindowsReadoutItemKey.Flag.WhiteFlag to true,
                    AceWindowsReadoutItemKey.Flag.GreenFlag to true,
                    AceWindowsReadoutItemKey.Flag.RedFlag to true,
                    AceWindowsReadoutItemKey.Flag.BlueFlag to true,
                    AceWindowsReadoutItemKey.Flag.YellowFlag to true,
                    AceWindowsReadoutItemKey.Flag.BlackFlag to true,
                    AceWindowsReadoutItemKey.Flag.BlackWhiteFlag to true,
                    AceWindowsReadoutItemKey.Flag.CheckeredFlag to true,
                    AceWindowsReadoutItemKey.Flag.OrangeCircleFlag to true,
                    AceWindowsReadoutItemKey.Flag.RedYellowStripesFlag to true,
                ) + enabledOverrides,
            remainingFuelThresholdPercentage = 0,
        )
}
