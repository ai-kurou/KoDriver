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

class DetermineAceWindowsFlagReadoutUseCaseTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerAceWindowsReadoutItemKeys()
    }

    private val useCase = DetermineAceWindowsFlagReadoutUseCase()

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
    fun `個別のフラッグ項目が無効ならそのフラッグだけを読み上げない`() {
        val cases =
            mapOf(
                AceWindowsFlagType.WHITE_FLAG to AceWindowsReadoutItemKey.Flag.WhiteFlag,
                AceWindowsFlagType.GREEN_FLAG to AceWindowsReadoutItemKey.Flag.GreenFlag,
                AceWindowsFlagType.RED_FLAG to AceWindowsReadoutItemKey.Flag.RedFlag,
                AceWindowsFlagType.BLUE_FLAG to AceWindowsReadoutItemKey.Flag.BlueFlag,
                AceWindowsFlagType.YELLOW_FLAG to AceWindowsReadoutItemKey.Flag.YellowFlag,
                AceWindowsFlagType.BLACK_FLAG to AceWindowsReadoutItemKey.Flag.BlackFlag,
                AceWindowsFlagType.BLACK_WHITE_FLAG to AceWindowsReadoutItemKey.Flag.BlackWhiteFlag,
                AceWindowsFlagType.CHECKERED_FLAG to AceWindowsReadoutItemKey.Flag.CheckeredFlag,
                AceWindowsFlagType.ORANGE_CIRCLE_FLAG to AceWindowsReadoutItemKey.Flag.OrangeCircleFlag,
                AceWindowsFlagType.RED_YELLOW_STRIPES_FLAG to AceWindowsReadoutItemKey.Flag.RedYellowStripesFlag,
            )
        assertEquals(
            AceWindowsFlagType.entries.toSet() - AceWindowsFlagType.NO_FLAG - AceWindowsFlagType.UNKNOWN,
            cases.keys,
        )
        cases.forEach { (disabledFlag, itemKey) ->
            val settings = flagSettings(enabledOverrides = mapOf(itemKey to false))
            cases.keys.forEach { flagType ->
                val decision =
                    useCase.determineFlag(
                        state = AceWindowsNarratorState(previousFlag = AceWindowsFlagType.NO_FLAG),
                        data = flag(flagType),
                        settings = settings,
                    )

                assertEquals(
                    if (flagType == disabledFlag) 0 else 1,
                    decision.events.size,
                    "disabled=${disabledFlag.name} current=${flagType.name}",
                )
            }
        }
    }

    @Test
    fun `NO_FLAGやUNKNOWNへの変化は読み上げない`() {
        listOf(AceWindowsFlagType.NO_FLAG, AceWindowsFlagType.UNKNOWN).forEach { next ->
            val state = AceWindowsNarratorState(previousFlag = AceWindowsFlagType.BLUE_FLAG)

            val decision =
                useCase.determineFlag(
                    state = state,
                    data = flag(next),
                    settings = flagSettings(),
                )

            assertEquals(emptyList<SpeechEvent>(), decision.events, next.name)
            assertEquals(next, decision.state.previousFlag, next.name)
        }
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
            remainingFuelThresholdPercent = 0,
        )
}
