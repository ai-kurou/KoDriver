package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.engine.IracingWindowsFlagSpeechEvent
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagReadoutTextKey
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagType
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DetermineIracingWindowsFlagReadoutUseCaseTest {
    private val useCase = DetermineIracingWindowsFlagReadoutUseCase()

    private fun flags(vararg types: IracingWindowsFlagType) = IracingWindowsFlagData(types.toSet())

    private fun determine(
        previous: IracingWindowsFlagData?,
        current: IracingWindowsFlagData,
        enabledStates: Map<ReadoutItemKey, Boolean> = emptyMap(),
    ) = useCase.determineFlag(previous, current, enabledStates).map { it.flag }

    @Test
    fun `新しく立ったフラッグだけを列挙順に読み上げる`() {
        assertEquals(
            listOf(IracingWindowsFlagReadoutTextKey.CHECKERED, IracingWindowsFlagReadoutTextKey.WHITE),
            determine(
                flags(IracingWindowsFlagType.GREEN),
                flags(IracingWindowsFlagType.GREEN, IracingWindowsFlagType.WHITE, IracingWindowsFlagType.CHECKERED),
            ),
        )
        IracingWindowsFlagType.entries.forEach { type ->
            val events = useCase.determineFlag(flags(), flags(type), emptyMap())
            assertEquals(1, events.size, type.name)
        }
    }

    @Test
    fun `初回と変化なしと解除では読み上げない`() {
        val green = flags(IracingWindowsFlagType.GREEN)
        assertTrue(determine(null, green).isEmpty())
        assertTrue(determine(green, green).isEmpty())
        assertTrue(determine(green, flags()).isEmpty())
    }

    @Test
    fun `黄旗とコーションの点灯と振動は同じフラッグとして切り替えでは読み上げない`() {
        assertTrue(
            determine(flags(IracingWindowsFlagType.YELLOW), flags(IracingWindowsFlagType.YELLOW_WAVING)).isEmpty(),
        )
        assertTrue(
            determine(flags(IracingWindowsFlagType.CAUTION), flags(IracingWindowsFlagType.CAUTION_WAVING)).isEmpty(),
        )
        assertEquals(
            listOf(IracingWindowsFlagReadoutTextKey.YELLOW),
            determine(flags(), flags(IracingWindowsFlagType.YELLOW_WAVING)),
        )
        assertEquals(
            listOf(IracingWindowsFlagReadoutTextKey.CAUTION),
            determine(flags(), flags(IracingWindowsFlagType.CAUTION_WAVING)),
        )
    }

    @Test
    fun `フラッグ項目全体を無効にすると読み上げない`() {
        val current = flags(IracingWindowsFlagType.GREEN, IracingWindowsFlagType.BLUE)
        assertTrue(
            determine(flags(), current, mapOf(IracingWindowsReadoutItemKey.Flag.Root to false)).isEmpty(),
        )
    }

    @Test
    fun `個別のスイッチを無効にするとそのフラッグだけを読み上げない`() {
        val current = IracingWindowsFlagData(IracingWindowsFlagType.entries.toSet())
        val cases =
            mapOf(
                IracingWindowsReadoutItemKey.Flag.CheckeredFlag to
                    IracingWindowsFlagReadoutTextKey.CHECKERED,
                IracingWindowsReadoutItemKey.Flag.WhiteFlag to
                    IracingWindowsFlagReadoutTextKey.WHITE,
                IracingWindowsReadoutItemKey.Flag.GreenFlag to
                    IracingWindowsFlagReadoutTextKey.GREEN,
                IracingWindowsReadoutItemKey.Flag.YellowFlag to
                    IracingWindowsFlagReadoutTextKey.YELLOW,
                IracingWindowsReadoutItemKey.Flag.RedFlag to
                    IracingWindowsFlagReadoutTextKey.RED,
                IracingWindowsReadoutItemKey.Flag.BlueFlag to
                    IracingWindowsFlagReadoutTextKey.BLUE,
                IracingWindowsReadoutItemKey.Flag.DebrisFlag to
                    IracingWindowsFlagReadoutTextKey.DEBRIS,
                IracingWindowsReadoutItemKey.Flag.CautionFlag to
                    IracingWindowsFlagReadoutTextKey.CAUTION,
                IracingWindowsReadoutItemKey.Flag.BlackFlag to
                    IracingWindowsFlagReadoutTextKey.BLACK,
                IracingWindowsReadoutItemKey.Flag.DisqualifyFlag to
                    IracingWindowsFlagReadoutTextKey.DISQUALIFY,
                IracingWindowsReadoutItemKey.Flag.RepairFlag to
                    IracingWindowsFlagReadoutTextKey.REPAIR,
            )
        assertEquals(IracingWindowsFlagReadoutTextKey.entries.toSet(), cases.values.toSet())
        cases.forEach { (itemKey, textKey) ->
            assertEquals(
                IracingWindowsFlagReadoutTextKey.entries - textKey,
                determine(flags(), current, mapOf(itemKey to false)),
                textKey.name,
            )
        }
    }

    @Test
    fun `イベントはフラッグ項目のルートで判定し解決済みの文言を保持する`() {
        val event = useCase.determineFlag(flags(), flags(IracingWindowsFlagType.RED), emptyMap()).single()
        assertEquals(IracingWindowsReadoutItemKey.Flag.Root, event.readoutItemKey)
        assertEquals("レッドフラッグ", event.narratedText)
        assertEquals(null, event.resolvedText)
        assertEquals(
            IracingWindowsFlagSpeechEvent(IracingWindowsFlagReadoutTextKey.RED, "停止"),
            event.withResolvedText("停止"),
        )
    }
}
