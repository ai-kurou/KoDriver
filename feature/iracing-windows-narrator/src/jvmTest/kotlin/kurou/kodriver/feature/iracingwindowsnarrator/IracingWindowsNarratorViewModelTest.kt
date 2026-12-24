package kurou.kodriver.feature.iracingwindowsnarrator

import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.ObserveResolvedAutoReadoutOrderUseCase
import kurou.kodriver.domain.engine.IracingWindowsFlagSpeechEvent
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagReadoutTextKey
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagType
import kurou.kodriver.domain.iracingwindows.usecase.DetermineIracingWindowsFlagReadoutUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsFlagEnabledStatesUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsFlagUseCase
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.model.registerIracingWindowsReadoutItemKeys
import kurou.kodriver.domain.usecase.ObserveQueueEnabledStatesUseCase
import kurou.kodriver.domain.usecase.ObserveSelectedSimulatorUseCase
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

@OptIn(ExperimentalCoroutinesApi::class)
class IracingWindowsNarratorViewModelTest {
    private val selected = MutableStateFlow(Simulator.IracingWindows)
    private val flags = MutableSharedFlow<IracingWindowsFlagData>()
    private val listStates = MutableStateFlow<Map<ReadoutItemKey, Boolean>>(emptyMap())
    private val detailStates = MutableStateFlow<Map<ReadoutItemKey, Boolean>>(emptyMap())
    private val order = listOf<ReadoutItemKey>(IracingWindowsReadoutItemKey.Flag.Root)
    private val queue = mapOf<ReadoutItemKey, Boolean>(IracingWindowsReadoutItemKey.Flag.Root to true)
    private val processor: IracingWindowsNarratorEventProcessor = mockk()

    private val observeSelected: ObserveSelectedSimulatorUseCase = mockk()
    private val observeFlag: ObserveIracingWindowsFlagUseCase = mockk()
    private val observeFlagStates: ObserveIracingWindowsFlagEnabledStatesUseCase = mockk()
    private val observeListStates: ObserveAutoReadoutEnabledStatesUseCase = mockk()
    private val observeOrder: ObserveResolvedAutoReadoutOrderUseCase = mockk()
    private val observeQueue: ObserveQueueEnabledStatesUseCase = mockk()

    private fun flagData(vararg types: IracingWindowsFlagType) = IracingWindowsFlagData(types.toSet())

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        registerIracingWindowsReadoutItemKeys()
        every { observeSelected() } returns selected
        every { observeFlag() } returns flags
        every { observeFlagStates() } returns detailStates
        every { observeListStates(Simulator.IracingWindows.id) } returns listStates
        every { observeListStates(Simulator.LmuWindows.id) } returns listStates
        every { observeOrder(Simulator.IracingWindows) } returns flowOf(order)
        every { observeOrder(Simulator.LmuWindows) } returns flowOf(emptyList())
        every { observeQueue() } returns flowOf(queue)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() =
        IracingWindowsNarratorViewModel(
            flagUseCases =
                IracingWindowsFlagUseCases(
                    observeFlag,
                    observeFlagStates,
                    DetermineIracingWindowsFlagReadoutUseCase(),
                ),
            readoutListUseCases =
                IracingWindowsReadoutListUseCases(
                    observeSelected,
                    observeListStates,
                    observeOrder,
                    observeQueue,
                ),
            eventProcessor = processor,
            currentTimeMs = { 1234L },
        )

    private fun expectProcess(
        previous: IracingWindowsFlagData?,
        current: IracingWindowsFlagData,
        events: List<IracingWindowsFlagSpeechEvent>,
    ) {
        coEvery { processor.processFlag(previous, current, events, order, queue, 1234L) } just Runs
    }

    private fun verifyProcess(
        previous: IracingWindowsFlagData?,
        current: IracingWindowsFlagData,
        events: List<IracingWindowsFlagSpeechEvent>,
    ) = coVerify(exactly = 1) { processor.processFlag(previous, current, events, order, queue, 1234L) }

    @Test
    fun `新しく立ったフラッグを読み上げ項目の設定に従って処理へ渡す`() =
        runTest {
            val none = flagData()
            val green = flagData(IracingWindowsFlagType.GREEN)
            val greenBlue = flagData(IracingWindowsFlagType.GREEN, IracingWindowsFlagType.BLUE)
            val greenEvent = IracingWindowsFlagSpeechEvent(IracingWindowsFlagReadoutTextKey.GREEN)
            val blueEvent = IracingWindowsFlagSpeechEvent(IracingWindowsFlagReadoutTextKey.BLUE)
            expectProcess(null, none, emptyList())
            expectProcess(none, green, listOf(greenEvent))
            expectProcess(green, greenBlue, listOf(blueEvent))
            expectProcess(greenBlue, none, emptyList())
            createViewModel()

            flags.emit(none)
            flags.emit(green)
            // 詳細のスイッチで個別のフラッグを無効にすると、そのフラッグは読み上げない。
            detailStates.value = mapOf(IracingWindowsReadoutItemKey.Flag.GreenFlag to false)
            flags.emit(greenBlue)
            flags.emit(none)

            verifyProcess(null, none, emptyList())
            verifyProcess(none, green, listOf(greenEvent))
            verifyProcess(green, greenBlue, listOf(blueEvent))
            verifyProcess(greenBlue, none, emptyList())
            verify(exactly = 1) { observeSelected() }
            confirmVerified(processor, observeSelected)
        }

    @Test
    fun `フラッグ項目全体を無効にすると読み上げない`() =
        runTest {
            val none = flagData()
            val red = flagData(IracingWindowsFlagType.RED)
            expectProcess(null, none, emptyList())
            expectProcess(none, red, emptyList())
            createViewModel()
            listStates.value = mapOf(IracingWindowsReadoutItemKey.Flag.Root to false)

            flags.emit(none)
            flags.emit(red)

            verifyProcess(null, none, emptyList())
            verifyProcess(none, red, emptyList())
            confirmVerified(processor)
        }

    @Test
    fun `iRacingの選択が外れると前回のフラッグを破棄して再選択後は初回として扱う`() =
        runTest {
            val none = flagData()
            val green = flagData(IracingWindowsFlagType.GREEN)
            expectProcess(null, none, emptyList())
            expectProcess(null, green, emptyList())
            createViewModel()

            flags.emit(none)
            selected.value = Simulator.LmuWindows
            selected.value = Simulator.IracingWindows
            flags.emit(green)

            verifyProcess(null, none, emptyList())
            verifyProcess(null, green, emptyList())
            confirmVerified(processor)
        }
}
