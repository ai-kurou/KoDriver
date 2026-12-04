package kurou.kodriver.feature.lmuwindowsautoreadout.pittimingdetail

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.captureError
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_PIT_TIMING_FUEL_LAPS_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_PIT_TIMING_TYRE_WEAR_LAPS_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_PIT_TIMING_VIRTUAL_ENERGY_LAPS_DEFAULT
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsPitTimingPreferencesRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsPitTimingReadoutTextPreferencesRepository
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsPitTimingEnabledStatesUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsPitTimingFuelImminentReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsPitTimingFuelLapsUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsPitTimingFuelReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsPitTimingTyreWearImminentReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsPitTimingTyreWearLapsUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsPitTimingTyreWearReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsPitTimingVirtualEnergyImminentReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsPitTimingVirtualEnergyLapsUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsPitTimingVirtualEnergyReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.SaveLmuWindowsPitTimingEnabledStateUseCase
import kurou.kodriver.domain.lmuwindows.usecase.SaveLmuWindowsPitTimingFuelImminentReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.SaveLmuWindowsPitTimingFuelLapsUseCase
import kurou.kodriver.domain.lmuwindows.usecase.SaveLmuWindowsPitTimingFuelReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.SaveLmuWindowsPitTimingTyreWearImminentReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.SaveLmuWindowsPitTimingTyreWearLapsUseCase
import kurou.kodriver.domain.lmuwindows.usecase.SaveLmuWindowsPitTimingTyreWearReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.SaveLmuWindowsPitTimingVirtualEnergyImminentReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.SaveLmuWindowsPitTimingVirtualEnergyLapsUseCase
import kurou.kodriver.domain.lmuwindows.usecase.SaveLmuWindowsPitTimingVirtualEnergyReadoutTextUseCase
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import kurou.kodriver.domain.usecase.PlayStartSoundForKeyUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase
import java.io.IOException
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@Suppress("TooManyFunctions")
@OptIn(ExperimentalCoroutinesApi::class)
class LmuWindowsAutoReadoutPitTimingDetailViewModelTest {
    private val testDispatcher = UnconfinedTestDispatcher()

    private val readoutTextRepository: LmuWindowsPitTimingReadoutTextPreferencesRepository = mockk()
    private val repository: LmuWindowsPitTimingPreferencesRepository = mockk()

    private val speakText: SpeakTextUseCase = mockk()
    private val playStartSound: PlayStartSoundForKeyUseCase = mockk()
    private val checkAvailable: CheckTextToSpeechAvailableUseCase = mockk()
    private val observeVolume: ObserveSoundVolumeUseCase = mockk()
    private val fuelTextFlow = MutableStateFlow("燃料残り{laps}周")
    private val fuelImminentTextFlow = MutableStateFlow("給油へ")
    private val tyreTextFlow = MutableStateFlow("タイヤ残り{laps}周")
    private val tyreImminentTextFlow = MutableStateFlow("タイヤ交換へ")
    private val textFlow = MutableStateFlow("残り{laps}周")
    private val imminentTextFlow = MutableStateFlow("必ずピットイン")

    private val virtualEnergyLapsFlow = MutableStateFlow(LMU_WINDOWS_PIT_TIMING_VIRTUAL_ENERGY_LAPS_DEFAULT)
    private val tyreWearLapsFlow = MutableStateFlow(LMU_WINDOWS_PIT_TIMING_TYRE_WEAR_LAPS_DEFAULT)
    private val fuelLapsFlow = MutableStateFlow(LMU_WINDOWS_PIT_TIMING_FUEL_LAPS_DEFAULT)
    private val enabledStatesFlow = MutableStateFlow<Map<ReadoutItemKey, Boolean>>(emptyMap())

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun stubRepository(available: Boolean = true) {
        coEvery { checkAvailable() } returns available
        every { readoutTextRepository.observeTyreWearReadoutText() } returns tyreTextFlow
        every { readoutTextRepository.observeFuelReadoutText() } returns fuelTextFlow
        every { readoutTextRepository.observeTyreWearImminentReadoutText() } returns tyreImminentTextFlow
        every { readoutTextRepository.observeFuelImminentReadoutText() } returns fuelImminentTextFlow
        every { readoutTextRepository.observeVirtualEnergyReadoutText() } returns textFlow
        every { readoutTextRepository.observeVirtualEnergyImminentReadoutText() } returns imminentTextFlow
        every { repository.observeVirtualEnergyLaps() } returns virtualEnergyLapsFlow
        every { repository.observeTyreWearLaps() } returns tyreWearLapsFlow
        every { repository.observeFuelLaps() } returns fuelLapsFlow
        every { repository.observeEnabledStates() } returns enabledStatesFlow
    }

    private fun createViewModel() =
        LmuWindowsAutoReadoutPitTimingDetailViewModel(
            pitTimingUseCases =
                PitTimingUseCases(
                    observeVirtualEnergyLaps =
                        ObserveLmuWindowsPitTimingVirtualEnergyLapsUseCase(
                            repository,
                        ),
                    observeTyreWearLaps = ObserveLmuWindowsPitTimingTyreWearLapsUseCase(repository),
                    observeFuelLaps = ObserveLmuWindowsPitTimingFuelLapsUseCase(repository),
                    observeEnabledStates = ObserveLmuWindowsPitTimingEnabledStatesUseCase(repository),
                    saveVirtualEnergyLaps = SaveLmuWindowsPitTimingVirtualEnergyLapsUseCase(repository),
                    saveTyreWearLaps = SaveLmuWindowsPitTimingTyreWearLapsUseCase(repository),
                    saveFuelLaps = SaveLmuWindowsPitTimingFuelLapsUseCase(repository),
                    saveEnabledState = SaveLmuWindowsPitTimingEnabledStateUseCase(repository),
                ),
            readout =
                PitTimingReadoutUseCases(
                    ObserveLmuWindowsPitTimingVirtualEnergyReadoutTextUseCase(readoutTextRepository),
                    ObserveLmuWindowsPitTimingVirtualEnergyImminentReadoutTextUseCase(readoutTextRepository),
                    SaveLmuWindowsPitTimingVirtualEnergyReadoutTextUseCase(readoutTextRepository),
                    SaveLmuWindowsPitTimingVirtualEnergyImminentReadoutTextUseCase(readoutTextRepository),
                    ObserveLmuWindowsPitTimingTyreWearReadoutTextUseCase(readoutTextRepository),
                    ObserveLmuWindowsPitTimingFuelReadoutTextUseCase(readoutTextRepository),
                    ObserveLmuWindowsPitTimingTyreWearImminentReadoutTextUseCase(readoutTextRepository),
                    ObserveLmuWindowsPitTimingFuelImminentReadoutTextUseCase(readoutTextRepository),
                    SaveLmuWindowsPitTimingTyreWearReadoutTextUseCase(readoutTextRepository),
                    SaveLmuWindowsPitTimingFuelReadoutTextUseCase(readoutTextRepository),
                    SaveLmuWindowsPitTimingTyreWearImminentReadoutTextUseCase(readoutTextRepository),
                    SaveLmuWindowsPitTimingFuelImminentReadoutTextUseCase(readoutTextRepository),
                    speakText,
                    playStartSound,
                    checkAvailable,
                    observeVolume,
                ),
        )

    @Test
    fun `初期状態は両方とも3周かつ有効のUiStateを返す`() =
        runTest {
            stubRepository()
            val viewModel = createViewModel()

            val uiState = viewModel.uiState.first()

            assertEquals(LMU_WINDOWS_PIT_TIMING_VIRTUAL_ENERGY_LAPS_DEFAULT, uiState.virtualEnergyLaps)
            assertEquals(LMU_WINDOWS_PIT_TIMING_TYRE_WEAR_LAPS_DEFAULT, uiState.tyreWearLaps)
            assertEquals(true, uiState.virtualEnergyEnabled)
            assertEquals(true, uiState.tyreWearEnabled)
            assertEquals(3, uiState.fuelLaps)
            assertEquals(true, uiState.fuelEnabled)
            verify(exactly = 1) { repository.observeVirtualEnergyLaps() }
            verify(exactly = 1) { repository.observeTyreWearLaps() }
            verify(exactly = 1) { repository.observeFuelLaps() }
            verify(exactly = 1) { repository.observeEnabledStates() }
            verify(exactly = 1) { readoutTextRepository.observeTyreWearReadoutText() }
            verify(exactly = 1) { readoutTextRepository.observeFuelReadoutText() }
            verify(exactly = 1) { readoutTextRepository.observeTyreWearImminentReadoutText() }
            verify(exactly = 1) { readoutTextRepository.observeFuelImminentReadoutText() }
            verify(exactly = 1) { readoutTextRepository.observeVirtualEnergyReadoutText() }
            verify(exactly = 1) { readoutTextRepository.observeVirtualEnergyImminentReadoutText() }
            confirmVerified(repository, readoutTextRepository)
        }

    @Test
    fun `周回数の変更はVE・タイヤ摩耗・燃料ごとに保存されUiStateに反映される`() =
        runTest {
            stubRepository()
            coEvery { repository.saveVirtualEnergyLaps(5) } answers { virtualEnergyLapsFlow.update { 5 } }
            coEvery { repository.saveTyreWearLaps(2) } answers { tyreWearLapsFlow.update { 2 } }
            coEvery { repository.saveFuelLaps(4) } answers { fuelLapsFlow.update { 4 } }
            val viewModel = createViewModel()
            val initial = viewModel.uiState.first()

            // 値を変えて1つずつ呼び、ハンドラーが取り違えられていないことを個別に確認する
            viewModel.onVirtualEnergyLapsChanged(5)
            assertEquals(
                initial.copy(virtualEnergyLaps = 5),
                viewModel.uiState.first(),
            )
            viewModel.onTyreWearLapsChanged(2)
            assertEquals(
                initial.copy(virtualEnergyLaps = 5, tyreWearLaps = 2),
                viewModel.uiState.first(),
            )
            viewModel.onFuelLapsChanged(4)
            assertEquals(
                initial.copy(virtualEnergyLaps = 5, tyreWearLaps = 2, fuelLaps = 4),
                viewModel.uiState.first(),
            )
            verify(exactly = 1) { repository.observeVirtualEnergyLaps() }
            verify(exactly = 1) { repository.observeTyreWearLaps() }
            verify(exactly = 1) { repository.observeFuelLaps() }
            verify(exactly = 1) { repository.observeEnabledStates() }
            coVerify(exactly = 1) { repository.saveVirtualEnergyLaps(5) }
            coVerify(exactly = 1) { repository.saveTyreWearLaps(2) }
            coVerify(exactly = 1) { repository.saveFuelLaps(4) }
            verify(exactly = 1) { readoutTextRepository.observeTyreWearReadoutText() }
            verify(exactly = 1) { readoutTextRepository.observeFuelReadoutText() }
            verify(exactly = 1) { readoutTextRepository.observeTyreWearImminentReadoutText() }
            verify(exactly = 1) { readoutTextRepository.observeFuelImminentReadoutText() }
            verify(exactly = 1) { readoutTextRepository.observeVirtualEnergyReadoutText() }
            verify(exactly = 1) { readoutTextRepository.observeVirtualEnergyImminentReadoutText() }
            confirmVerified(repository, readoutTextRepository)
        }

    @Test
    fun `有効設定の変更はVE・タイヤ摩耗・燃料ごとに保存されUiStateに反映される`() =
        runTest {
            stubRepository()
            val keys =
                listOf(
                    LmuWindowsReadoutItemKey.PitTiming.VirtualEnergy,
                    LmuWindowsReadoutItemKey.PitTiming.TyreWear,
                    LmuWindowsReadoutItemKey.PitTiming.Fuel,
                )
            keys.forEach { key ->
                coEvery { repository.saveEnabledState(key, false) } answers {
                    enabledStatesFlow.update { it + (key to false) }
                }
            }
            val viewModel = createViewModel()

            val initial = viewModel.uiState.first()

            // 1つずつ呼び、他の項目が変わらないことを個別に確認する
            viewModel.onVirtualEnergyEnabledChanged(false)
            assertEquals(initial.copy(virtualEnergyEnabled = false), viewModel.uiState.first())
            viewModel.onTyreWearEnabledChanged(false)
            assertEquals(
                initial.copy(virtualEnergyEnabled = false, tyreWearEnabled = false),
                viewModel.uiState.first(),
            )
            viewModel.onFuelEnabledChanged(false)
            assertEquals(
                initial.copy(virtualEnergyEnabled = false, tyreWearEnabled = false, fuelEnabled = false),
                viewModel.uiState.first(),
            )
            verify(exactly = 1) { repository.observeVirtualEnergyLaps() }
            verify(exactly = 1) { repository.observeTyreWearLaps() }
            verify(exactly = 1) { repository.observeFuelLaps() }
            verify(exactly = 1) { repository.observeEnabledStates() }
            keys.forEach { key ->
                coVerify(exactly = 1) { repository.saveEnabledState(key, false) }
            }
            verify(exactly = 1) { readoutTextRepository.observeTyreWearReadoutText() }
            verify(exactly = 1) { readoutTextRepository.observeFuelReadoutText() }
            verify(exactly = 1) { readoutTextRepository.observeTyreWearImminentReadoutText() }
            verify(exactly = 1) { readoutTextRepository.observeFuelImminentReadoutText() }
            verify(exactly = 1) { readoutTextRepository.observeVirtualEnergyReadoutText() }
            verify(exactly = 1) { readoutTextRepository.observeVirtualEnergyImminentReadoutText() }
            confirmVerified(repository, readoutTextRepository)
        }

    @Test
    fun `文言の監視と保存をUiStateに反映する`() =
        runTest {
            stubRepository()
            coEvery { readoutTextRepository.saveVirtualEnergyReadoutText("残り{laps}周です") } answers {
                textFlow.update { "残り{laps}周です" }
            }
            coEvery { readoutTextRepository.saveVirtualEnergyImminentReadoutText("ピットへ") } answers {
                imminentTextFlow.update { "ピットへ" }
            }
            val viewModel = createViewModel()
            assertEquals("残り{laps}周", viewModel.uiState.first().virtualEnergyText)
            assertEquals("必ずピットイン", viewModel.uiState.first().virtualEnergyImminentText)
            assertEquals(true, viewModel.uiState.first().isTextToSpeechAvailable)
            viewModel.onVirtualEnergyTextChanged("残り{laps}周です")
            viewModel.onVirtualEnergyImminentTextChanged("ピットへ")
            assertEquals("残り{laps}周です", viewModel.uiState.first().virtualEnergyText)
            assertEquals("ピットへ", viewModel.uiState.first().virtualEnergyImminentText)
            coVerify(exactly = 1) { readoutTextRepository.saveVirtualEnergyReadoutText("残り{laps}周です") }
            coVerify(exactly = 1) { readoutTextRepository.saveVirtualEnergyImminentReadoutText("ピットへ") }
            verifyRepositoryObservations()
            confirmVerified(repository, readoutTextRepository)
        }

    @Test
    fun `通常は渡した1周に置換し切迫時は入力のまま開始音の後に試聴する`() =
        runTest {
            stubRepository()
            every { observeVolume() } returns MutableStateFlow(60)
            coEvery { playStartSound(LmuWindowsReadoutItemKey.PitTiming.Root) } returns Unit
            coEvery { speakText("残り1周", volume = 60) } returns Unit
            coEvery { speakText("必ず{laps}", volume = 60) } returns Unit
            val viewModel = createViewModel()
            viewModel.onVirtualEnergyTextPreviewClicked("残り{laps}周", laps = 1)
            viewModel.onVirtualEnergyImminentTextPreviewClicked("必ず{laps}")
            coVerify(exactly = 2) { playStartSound(LmuWindowsReadoutItemKey.PitTiming.Root) }
            coVerify(exactly = 1) { speakText("残り1周", volume = 60) }
            coVerify(exactly = 1) { speakText("必ず{laps}", volume = 60) }
            coVerifyOrder {
                playStartSound(LmuWindowsReadoutItemKey.PitTiming.Root)
                speakText("残り1周", volume = 60)
                playStartSound(LmuWindowsReadoutItemKey.PitTiming.Root)
                speakText("必ず{laps}", volume = 60)
            }
            verify(exactly = 2) { observeVolume() }
            confirmVerified(playStartSound, speakText, observeVolume)
        }

    @Test
    fun `TTS利用不可を反映し試聴しない`() =
        runTest {
            stubRepository(available = false)
            val viewModel = createViewModel()
            assertEquals(false, viewModel.uiState.first().isTextToSpeechAvailable)
            viewModel.onVirtualEnergyTextPreviewClicked("注意", laps = 1)
            viewModel.onVirtualEnergyImminentTextPreviewClicked("注意")
            verify(exactly = 0) { observeVolume() }
            coVerify(exactly = 0) { playStartSound(LmuWindowsReadoutItemKey.PitTiming.Root) }
            coVerify(exactly = 0) { speakText("注意", volume = 60) }
            confirmVerified(observeVolume, playStartSound, speakText)
        }

    @Test
    fun `タイヤ摩耗の文言の監視と保存をUiStateに反映する`() =
        runTest {
            stubRepository()
            coEvery { readoutTextRepository.saveTyreWearReadoutText("残り{laps}周です") } answers {
                tyreTextFlow.update { "残り{laps}周です" }
            }
            coEvery { readoutTextRepository.saveTyreWearImminentReadoutText("ピットへ") } answers {
                tyreImminentTextFlow.update { "ピットへ" }
            }
            val viewModel = createViewModel()
            assertEquals("タイヤ残り{laps}周", viewModel.uiState.first().tyreWearText)
            assertEquals("タイヤ交換へ", viewModel.uiState.first().tyreWearImminentText)
            assertEquals(true, viewModel.uiState.first().isTextToSpeechAvailable)
            viewModel.onTyreWearTextChanged("残り{laps}周です")
            viewModel.onTyreWearImminentTextChanged("ピットへ")
            assertEquals("残り{laps}周です", viewModel.uiState.first().tyreWearText)
            assertEquals("ピットへ", viewModel.uiState.first().tyreWearImminentText)
            coVerify(exactly = 1) { readoutTextRepository.saveTyreWearReadoutText("残り{laps}周です") }
            coVerify(exactly = 1) { readoutTextRepository.saveTyreWearImminentReadoutText("ピットへ") }
            verifyRepositoryObservations()
            confirmVerified(repository, readoutTextRepository)
        }

    @Test
    fun `タイヤ摩耗の通常は渡した3周に置換し切迫時は入力のまま開始音の後に試聴する`() =
        runTest {
            stubRepository()
            every { observeVolume() } returns MutableStateFlow(60)
            coEvery { playStartSound(LmuWindowsReadoutItemKey.PitTiming.Root) } returns Unit
            coEvery { speakText("残り3周", volume = 60) } returns Unit
            coEvery { speakText("必ず{laps}", volume = 60) } returns Unit
            val viewModel = createViewModel()
            viewModel.onTyreWearTextPreviewClicked("残り{laps}周", laps = 3)
            viewModel.onTyreWearImminentTextPreviewClicked("必ず{laps}")
            coVerify(exactly = 2) { playStartSound(LmuWindowsReadoutItemKey.PitTiming.Root) }
            coVerify(exactly = 1) { speakText("残り3周", volume = 60) }
            coVerify(exactly = 1) { speakText("必ず{laps}", volume = 60) }
            coVerifyOrder {
                playStartSound(LmuWindowsReadoutItemKey.PitTiming.Root)
                speakText("残り3周", volume = 60)
                playStartSound(LmuWindowsReadoutItemKey.PitTiming.Root)
                speakText("必ず{laps}", volume = 60)
            }
            verify(exactly = 2) { observeVolume() }
            confirmVerified(playStartSound, speakText, observeVolume)
        }

    private fun verifyRepositoryObservations() {
        verify(exactly = 1) { repository.observeVirtualEnergyLaps() }
        verify(exactly = 1) { repository.observeTyreWearLaps() }
        verify(exactly = 1) { repository.observeFuelLaps() }
        verify(exactly = 1) { repository.observeEnabledStates() }
        verify(exactly = 1) { readoutTextRepository.observeTyreWearReadoutText() }
        verify(exactly = 1) { readoutTextRepository.observeFuelReadoutText() }
        verify(exactly = 1) { readoutTextRepository.observeTyreWearImminentReadoutText() }
        verify(exactly = 1) { readoutTextRepository.observeFuelImminentReadoutText() }
        verify(exactly = 1) { readoutTextRepository.observeVirtualEnergyReadoutText() }
        verify(exactly = 1) { readoutTextRepository.observeVirtualEnergyImminentReadoutText() }
    }

    @Test
    fun `ペインを離れると開始音待機中の試聴を停止する`() =
        runTest {
            stubRepository()
            every { observeVolume() } returns MutableStateFlow(60)
            val viewModel = createViewModel()
            val pendingStartSound = CompletableDeferred<Unit>()
            coEvery { playStartSound(LmuWindowsReadoutItemKey.PitTiming.Root) } coAnswers
                { pendingStartSound.await() }
            viewModel.onVirtualEnergyTextPreviewClicked("残り{laps}周", laps = 1)
            viewModel.onPreviewStopped()
            pendingStartSound.complete(Unit)
            coVerify(exactly = 1) { playStartSound(LmuWindowsReadoutItemKey.PitTiming.Root) }
            coVerify(exactly = 0) { speakText("残り1周", volume = 60) }
            verify(exactly = 1) { observeVolume() }
            confirmVerified(playStartSound, speakText, observeVolume)
        }

    @Test
    fun `燃料の文言の監視と保存をUiStateに反映する`() =
        runTest {
            stubRepository()
            coEvery { readoutTextRepository.saveFuelReadoutText("残り{laps}周です") } answers {
                fuelTextFlow.update { "残り{laps}周です" }
            }
            coEvery { readoutTextRepository.saveFuelImminentReadoutText("ピットへ") } answers {
                fuelImminentTextFlow.update { "ピットへ" }
            }
            val viewModel = createViewModel()
            assertEquals("燃料残り{laps}周", viewModel.uiState.first().fuelText)
            assertEquals("給油へ", viewModel.uiState.first().fuelImminentText)
            assertEquals(true, viewModel.uiState.first().isTextToSpeechAvailable)
            viewModel.onFuelTextChanged("残り{laps}周です")
            viewModel.onFuelImminentTextChanged("ピットへ")
            assertEquals("残り{laps}周です", viewModel.uiState.first().fuelText)
            assertEquals("ピットへ", viewModel.uiState.first().fuelImminentText)
            coVerify(exactly = 1) { readoutTextRepository.saveFuelReadoutText("残り{laps}周です") }
            coVerify(exactly = 1) { readoutTextRepository.saveFuelImminentReadoutText("ピットへ") }
            verifyRepositoryObservations()
            confirmVerified(repository, readoutTextRepository)
        }

    @Test
    fun `燃料の通常は渡した3周に置換し切迫時は入力のまま開始音の後に試聴する`() =
        runTest {
            stubRepository()
            every { observeVolume() } returns MutableStateFlow(60)
            coEvery { playStartSound(LmuWindowsReadoutItemKey.PitTiming.Root) } returns Unit
            coEvery { speakText("残り3周", volume = 60) } returns Unit
            coEvery { speakText("必ず{laps}", volume = 60) } returns Unit
            val viewModel = createViewModel()
            viewModel.onFuelTextPreviewClicked("残り{laps}周", laps = 3)
            viewModel.onFuelImminentTextPreviewClicked("必ず{laps}")
            coVerify(exactly = 2) { playStartSound(LmuWindowsReadoutItemKey.PitTiming.Root) }
            coVerify(exactly = 1) { speakText("残り3周", volume = 60) }
            coVerify(exactly = 1) { speakText("必ず{laps}", volume = 60) }
            coVerifyOrder {
                playStartSound(LmuWindowsReadoutItemKey.PitTiming.Root)
                speakText("残り3周", volume = 60)
                playStartSound(LmuWindowsReadoutItemKey.PitTiming.Root)
                speakText("必ず{laps}", volume = 60)
            }
            verify(exactly = 2) { observeVolume() }
            confirmVerified(playStartSound, speakText, observeVolume)
        }

    @Test
    fun `onFuelLapsChangedで保存が失敗しても記録して例外を伝播させない`() =
        runTest {
            val error = IOException("fail")
            val errorCapture = Class.forName("kurou.kodriver.domain.ErrorCaptureKt").kotlin
            mockkStatic(errorCapture)
            every { captureError(error) } returns Unit
            try {
                stubRepository()
                coEvery { repository.saveFuelLaps(1) } throws error
                val viewModel = createViewModel()

                viewModel.onFuelLapsChanged(1)

                verify(exactly = 1) { repository.observeVirtualEnergyLaps() }
                verify(exactly = 1) { repository.observeTyreWearLaps() }
                verify(exactly = 1) { repository.observeFuelLaps() }
                verify(exactly = 1) { repository.observeEnabledStates() }
                coVerify(exactly = 1) { repository.saveFuelLaps(1) }
                verify(exactly = 1) { readoutTextRepository.observeTyreWearReadoutText() }
                verify(exactly = 1) { readoutTextRepository.observeFuelReadoutText() }
                verify(exactly = 1) { readoutTextRepository.observeTyreWearImminentReadoutText() }
                verify(exactly = 1) { readoutTextRepository.observeFuelImminentReadoutText() }
                verify(exactly = 1) { readoutTextRepository.observeVirtualEnergyReadoutText() }
                verify(exactly = 1) { readoutTextRepository.observeVirtualEnergyImminentReadoutText() }
                verify(exactly = 1) { captureError(error) }
                confirmVerified(errorCapture, repository, readoutTextRepository)
            } finally {
                unmockkStatic(errorCapture)
            }
        }
}
