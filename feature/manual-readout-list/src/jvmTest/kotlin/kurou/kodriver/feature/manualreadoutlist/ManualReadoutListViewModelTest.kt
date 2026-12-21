package kurou.kodriver.feature.manualreadoutlist

import androidx.lifecycle.viewModelScope
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.captureError
import kurou.kodriver.domain.manualreadout.model.ManualReadoutRequest
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutHotkeyRepository
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutPlayButtonLayoutEnabledPreferencesRepository
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutRequestRepository
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutSetPreferencesRepository
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutStartSoundEnabledPreferencesRepository
import kurou.kodriver.domain.manualreadout.usecase.AddManualReadoutSetUseCase
import kurou.kodriver.domain.manualreadout.usecase.DeleteManualReadoutSetUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutHotkeyRegistrationStateUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutPlayButtonLayoutEnabledUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutSetsUseCase
import kurou.kodriver.domain.manualreadout.usecase.ObserveManualReadoutStartSoundEnabledUseCase
import kurou.kodriver.domain.manualreadout.usecase.RequestManualReadoutUseCase
import kurou.kodriver.domain.manualreadout.usecase.SaveManualReadoutPlayButtonLayoutEnabledUseCase
import kurou.kodriver.domain.manualreadout.usecase.SaveManualReadoutStartSoundEnabledUseCase
import kurou.kodriver.domain.model.HotkeyRegistrationState
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.Simulator
import java.io.IOException
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class ManualReadoutListViewModelTest {
    init {
        registerAllManualReadoutSimulators()
    }

    private val requestRepository: ManualReadoutRequestRepository = mockk()
    private val dispatcher = UnconfinedTestDispatcher()
    private val repository: ManualReadoutSetPreferencesRepository = mockk()
    private val layoutRepository: ManualReadoutPlayButtonLayoutEnabledPreferencesRepository = mockk()
    private val startSoundRepository: ManualReadoutStartSoundEnabledPreferencesRepository = mockk()
    private val hotkeyRepository: ManualReadoutHotkeyRepository = mockk()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        every { startSoundRepository.observeManualReadoutStartSoundEnabled() } returns MutableStateFlow(false)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `表示設定の既定値と保存済み値をUiStateに反映して反転値を保存する`() =
        runTest(dispatcher) {
            val enabled = MutableStateFlow(false)
            every { repository.observeSets() } returns MutableStateFlow(emptyList())
            every { layoutRepository.observeManualReadoutPlayButtonLayoutEnabled() } returns enabled
            coEvery { layoutRepository.saveManualReadoutPlayButtonLayoutEnabled(true) } answers { enabled.value = true }
            val viewModel =
                ManualReadoutListViewModel(
                    simulatorId = Simulator.LmuWindows.id,
                    requestManualReadout = RequestManualReadoutUseCase(requestRepository),
                    observeManualReadoutSets = ObserveManualReadoutSetsUseCase(repository),
                    addManualReadoutSet = AddManualReadoutSetUseCase(repository),
                    deleteManualReadoutSet = DeleteManualReadoutSetUseCase(repository),
                    playButtonLayoutUseCases =
                        PlayButtonLayoutUseCases(
                            observe = ObserveManualReadoutPlayButtonLayoutEnabledUseCase(layoutRepository),
                            save = SaveManualReadoutPlayButtonLayoutEnabledUseCase(layoutRepository),
                        ),
                    observeHotkeyRegistrationState =
                        ObserveManualReadoutHotkeyRegistrationStateUseCase(
                            hotkeyRepository,
                        ),
                    startSoundUseCases =
                        StartSoundUseCases(
                            observe = ObserveManualReadoutStartSoundEnabledUseCase(startSoundRepository),
                            save = SaveManualReadoutStartSoundEnabledUseCase(startSoundRepository),
                        ),
                )
            try {
                assertEquals(false, viewModel.uiState.value.playButtonLayoutEnabled)
                assertEquals(false, viewModel.uiState.first().playButtonLayoutEnabled)
                viewModel.onPlayButtonLayoutToggle()
                assertEquals(true, viewModel.uiState.first { it.playButtonLayoutEnabled }.playButtonLayoutEnabled)
                verify(exactly = 1) { repository.observeSets() }
                verify(exactly = 1) { layoutRepository.observeManualReadoutPlayButtonLayoutEnabled() }
                coVerify(exactly = 1) { layoutRepository.saveManualReadoutPlayButtonLayoutEnabled(true) }
                confirmVerified(repository, layoutRepository)
            } finally {
                viewModel.viewModelScope.cancel()
            }
        }

    @Test
    fun `開始音の既定値と保存済み値をUiStateに反映して反転値を保存する`() =
        runTest(dispatcher) {
            val enabled = MutableStateFlow(false)
            every { repository.observeSets() } returns MutableStateFlow(emptyList())
            every { layoutRepository.observeManualReadoutPlayButtonLayoutEnabled() } returns MutableStateFlow(false)
            every { startSoundRepository.observeManualReadoutStartSoundEnabled() } returns enabled
            coEvery { startSoundRepository.saveManualReadoutStartSoundEnabled(true) } answers { enabled.value = true }
            val viewModel =
                ManualReadoutListViewModel(
                    simulatorId = Simulator.LmuWindows.id,
                    requestManualReadout = RequestManualReadoutUseCase(requestRepository),
                    observeManualReadoutSets = ObserveManualReadoutSetsUseCase(repository),
                    addManualReadoutSet = AddManualReadoutSetUseCase(repository),
                    deleteManualReadoutSet = DeleteManualReadoutSetUseCase(repository),
                    playButtonLayoutUseCases =
                        PlayButtonLayoutUseCases(
                            observe = ObserveManualReadoutPlayButtonLayoutEnabledUseCase(layoutRepository),
                            save = SaveManualReadoutPlayButtonLayoutEnabledUseCase(layoutRepository),
                        ),
                    observeHotkeyRegistrationState =
                        ObserveManualReadoutHotkeyRegistrationStateUseCase(
                            hotkeyRepository,
                        ),
                    startSoundUseCases =
                        StartSoundUseCases(
                            observe = ObserveManualReadoutStartSoundEnabledUseCase(startSoundRepository),
                            save = SaveManualReadoutStartSoundEnabledUseCase(startSoundRepository),
                        ),
                )
            try {
                assertEquals(false, viewModel.uiState.value.startSoundEnabled)
                assertEquals(false, viewModel.uiState.first().startSoundEnabled)
                viewModel.onStartSoundToggle()
                assertEquals(true, viewModel.uiState.first { it.startSoundEnabled }.startSoundEnabled)
                verify(exactly = 1) { startSoundRepository.observeManualReadoutStartSoundEnabled() }
                coVerify(exactly = 1) { startSoundRepository.saveManualReadoutStartSoundEnabled(true) }
                confirmVerified(startSoundRepository)
            } finally {
                viewModel.viewModelScope.cancel()
            }
        }

    @Test
    fun `初期状態と保存済みセットが0件の状態は空一覧を返す`() =
        runTest(dispatcher) {
            every { repository.observeSets() } returns MutableStateFlow(emptyList())
            every { layoutRepository.observeManualReadoutPlayButtonLayoutEnabled() } returns MutableStateFlow(false)
            val viewModel =
                ManualReadoutListViewModel(
                    simulatorId = Simulator.LmuWindows.id,
                    requestManualReadout = RequestManualReadoutUseCase(requestRepository),
                    observeManualReadoutSets = ObserveManualReadoutSetsUseCase(repository),
                    addManualReadoutSet = AddManualReadoutSetUseCase(repository),
                    deleteManualReadoutSet = DeleteManualReadoutSetUseCase(repository),
                    playButtonLayoutUseCases =
                        PlayButtonLayoutUseCases(
                            observe = ObserveManualReadoutPlayButtonLayoutEnabledUseCase(layoutRepository),
                            save = SaveManualReadoutPlayButtonLayoutEnabledUseCase(layoutRepository),
                        ),
                    observeHotkeyRegistrationState =
                        ObserveManualReadoutHotkeyRegistrationStateUseCase(
                            hotkeyRepository,
                        ),
                    startSoundUseCases =
                        StartSoundUseCases(
                            observe = ObserveManualReadoutStartSoundEnabledUseCase(startSoundRepository),
                            save = SaveManualReadoutStartSoundEnabledUseCase(startSoundRepository),
                        ),
                )
            try {
                assertEquals(ManualReadoutListUiState(canReadSets = true), viewModel.uiState.value)
                assertEquals(emptyList(), viewModel.uiState.first().sets)
            } finally {
                viewModel.viewModelScope.cancel()
            }
        }

    @Test
    fun `保存済みセットと購読中の変更をUiStateに反映する`() =
        runTest(dispatcher) {
            val sets = listOf(ManualReadoutSet(id = "set-1", itemKeys = listOf("speed")))
            val setsFlow = MutableStateFlow(sets)
            every { repository.observeSets() } returns setsFlow
            every { layoutRepository.observeManualReadoutPlayButtonLayoutEnabled() } returns MutableStateFlow(false)
            val viewModel =
                ManualReadoutListViewModel(
                    simulatorId = Simulator.LmuWindows.id,
                    requestManualReadout = RequestManualReadoutUseCase(requestRepository),
                    observeManualReadoutSets = ObserveManualReadoutSetsUseCase(repository),
                    addManualReadoutSet = AddManualReadoutSetUseCase(repository),
                    deleteManualReadoutSet = DeleteManualReadoutSetUseCase(repository),
                    playButtonLayoutUseCases =
                        PlayButtonLayoutUseCases(
                            observe = ObserveManualReadoutPlayButtonLayoutEnabledUseCase(layoutRepository),
                            save = SaveManualReadoutPlayButtonLayoutEnabledUseCase(layoutRepository),
                        ),
                    observeHotkeyRegistrationState =
                        ObserveManualReadoutHotkeyRegistrationStateUseCase(
                            hotkeyRepository,
                        ),
                    startSoundUseCases =
                        StartSoundUseCases(
                            observe = ObserveManualReadoutStartSoundEnabledUseCase(startSoundRepository),
                            save = SaveManualReadoutStartSoundEnabledUseCase(startSoundRepository),
                        ),
                )
            val collection = backgroundScope.launch(dispatcher) { viewModel.uiState.collect {} }
            try {
                assertEquals(sets, viewModel.uiState.first { it.sets == sets }.sets)
                setsFlow.update { emptyList() }
                assertEquals(emptyList(), viewModel.uiState.first().sets)
            } finally {
                collection.cancel()
                viewModel.viewModelScope.cancel()
            }
        }

    @Test
    fun `初回読み込み前の連続追加は一覧状態を使わず各セットを渡す`() =
        runTest(dispatcher) {
            val sets = listOf(ManualReadoutSet(id = "existing", itemKeys = listOf("SESSION")))
            val first = ManualReadoutSet(id = "first")
            val second = ManualReadoutSet(id = "second")
            val ids = listOf(first.id, second.id).iterator()
            every { repository.observeSets() } returns MutableStateFlow(sets)
            every { layoutRepository.observeManualReadoutPlayButtonLayoutEnabled() } returns MutableStateFlow(false)
            coEvery { repository.addSet(first) } returns Unit
            coEvery { repository.addSet(second) } returns Unit
            val viewModel =
                ManualReadoutListViewModel(
                    simulatorId = Simulator.LmuWindows.id,
                    requestManualReadout = RequestManualReadoutUseCase(requestRepository),
                    observeManualReadoutSets = ObserveManualReadoutSetsUseCase(repository),
                    addManualReadoutSet = AddManualReadoutSetUseCase(repository),
                    deleteManualReadoutSet = DeleteManualReadoutSetUseCase(repository),
                    playButtonLayoutUseCases =
                        PlayButtonLayoutUseCases(
                            observe = ObserveManualReadoutPlayButtonLayoutEnabledUseCase(layoutRepository),
                            save = SaveManualReadoutPlayButtonLayoutEnabledUseCase(layoutRepository),
                        ),
                    observeHotkeyRegistrationState =
                        ObserveManualReadoutHotkeyRegistrationStateUseCase(
                            hotkeyRepository,
                        ),
                    startSoundUseCases =
                        StartSoundUseCases(
                            observe = ObserveManualReadoutStartSoundEnabledUseCase(startSoundRepository),
                            save = SaveManualReadoutStartSoundEnabledUseCase(startSoundRepository),
                        ),
                    generateSetId = { ids.next() },
                )
            try {
                assertEquals(emptyList(), viewModel.uiState.value.sets)
                viewModel.addSet()
                viewModel.addSet()
                assertEquals(emptyList(), viewModel.uiState.value.sets)
                verify(exactly = 1) { repository.observeSets() }
                coVerify(exactly = 1) { repository.addSet(first) }
                coVerify(exactly = 1) { repository.addSet(second) }
                confirmVerified(repository)
            } finally {
                viewModel.viewModelScope.cancel()
            }
        }

    @Test
    fun `一覧への反映前に連続追加しても新IDの空セットだけをRepositoryに渡す`() =
        runTest(dispatcher) {
            val sets = listOf(ManualReadoutSet(id = "set-1", itemKeys = listOf("speed")))
            val expected = ManualReadoutSet(id = "new-set")
            val second = ManualReadoutSet(id = "second-set")
            val ids = listOf(expected.id, second.id).iterator()
            every { repository.observeSets() } returns MutableStateFlow(sets)
            every { layoutRepository.observeManualReadoutPlayButtonLayoutEnabled() } returns MutableStateFlow(false)
            coEvery { repository.addSet(expected) } returns Unit
            coEvery { repository.addSet(second) } returns Unit
            val viewModel =
                ManualReadoutListViewModel(
                    simulatorId = Simulator.LmuWindows.id,
                    requestManualReadout = RequestManualReadoutUseCase(requestRepository),
                    observeManualReadoutSets = ObserveManualReadoutSetsUseCase(repository),
                    addManualReadoutSet = AddManualReadoutSetUseCase(repository),
                    deleteManualReadoutSet = DeleteManualReadoutSetUseCase(repository),
                    playButtonLayoutUseCases =
                        PlayButtonLayoutUseCases(
                            observe = ObserveManualReadoutPlayButtonLayoutEnabledUseCase(layoutRepository),
                            save = SaveManualReadoutPlayButtonLayoutEnabledUseCase(layoutRepository),
                        ),
                    observeHotkeyRegistrationState =
                        ObserveManualReadoutHotkeyRegistrationStateUseCase(
                            hotkeyRepository,
                        ),
                    startSoundUseCases =
                        StartSoundUseCases(
                            observe = ObserveManualReadoutStartSoundEnabledUseCase(startSoundRepository),
                            save = SaveManualReadoutStartSoundEnabledUseCase(startSoundRepository),
                        ),
                    generateSetId = { ids.next() },
                )
            val collection = backgroundScope.launch(dispatcher) { viewModel.uiState.collect {} }
            try {
                assertEquals(sets, viewModel.uiState.first { it.sets == sets }.sets)
                viewModel.addSet()
                verify(exactly = 1) { repository.observeSets() }
                viewModel.addSet()
                assertEquals(sets, viewModel.uiState.value.sets)
                coVerify(exactly = 1) { repository.addSet(expected) }
                coVerify(exactly = 1) { repository.addSet(second) }
                confirmVerified(repository)
            } finally {
                collection.cancel()
                viewModel.viewModelScope.cancel()
            }
        }

    @Test
    fun `全シミュレーターの初期状態と購読状態は読み上げ可能で依頼に各IDを渡す`() =
        runTest(dispatcher) {
            every { repository.observeSets() } returns MutableStateFlow(emptyList())
            every { layoutRepository.observeManualReadoutPlayButtonLayoutEnabled() } returns MutableStateFlow(false)
            Simulator.entries.forEach { simulator ->
                val request = ManualReadoutRequest(simulator, "set-1")
                coEvery { requestRepository.request(request) } returns Unit
                val viewModel =
                    ManualReadoutListViewModel(
                        simulatorId = simulator.id,
                        requestManualReadout = RequestManualReadoutUseCase(requestRepository),
                        observeManualReadoutSets = ObserveManualReadoutSetsUseCase(repository),
                        addManualReadoutSet = AddManualReadoutSetUseCase(repository),
                        deleteManualReadoutSet = DeleteManualReadoutSetUseCase(repository),
                        playButtonLayoutUseCases =
                            PlayButtonLayoutUseCases(
                                observe = ObserveManualReadoutPlayButtonLayoutEnabledUseCase(layoutRepository),
                                save = SaveManualReadoutPlayButtonLayoutEnabledUseCase(layoutRepository),
                            ),
                        observeHotkeyRegistrationState =
                            ObserveManualReadoutHotkeyRegistrationStateUseCase(
                                hotkeyRepository,
                            ),
                        startSoundUseCases =
                            StartSoundUseCases(
                                observe = ObserveManualReadoutStartSoundEnabledUseCase(startSoundRepository),
                                save = SaveManualReadoutStartSoundEnabledUseCase(startSoundRepository),
                            ),
                    )
                val collection = backgroundScope.launch(dispatcher) { viewModel.uiState.collect {} }
                try {
                    val expected = ManualReadoutListUiState(canReadSets = true)
                    assertEquals(expected, viewModel.uiState.value)
                    assertEquals(expected, viewModel.uiState.first())
                    viewModel.readSet("set-1")
                    coVerify(exactly = 1) { requestRepository.request(request) }
                } finally {
                    collection.cancel()
                    viewModel.viewModelScope.cancel()
                }
            }
            confirmVerified(requestRepository)
        }

    @Test
    fun `未知のシミュレーターIDでは読み上げを依頼しない`() =
        runTest(dispatcher) {
            val viewModel = captureErrorViewModel(simulatorId = "unknown")
            try {
                viewModel.readSet("set-1")
                confirmVerified(requestRepository)
            } finally {
                viewModel.viewModelScope.cancel()
            }
        }

    @Test
    fun `選択と解除と対象セットの削除を一覧状態に反映する`() =
        runTest(dispatcher) {
            val sets =
                MutableStateFlow(listOf(ManualReadoutSet("other", number = 1), ManualReadoutSet("target", number = 3)))
            every { repository.observeSets() } returns sets
            every { layoutRepository.observeManualReadoutPlayButtonLayoutEnabled() } returns MutableStateFlow(false)
            coEvery { repository.deleteSet("other") } answers {
                sets.update { current -> current.filter { it.id != "other" } }
            }
            coEvery { repository.deleteSet("target") } answers { sets.update { emptyList() } }
            val viewModel =
                ManualReadoutListViewModel(
                    Simulator.LmuWindows.id,
                    RequestManualReadoutUseCase(requestRepository),
                    ObserveManualReadoutSetsUseCase(repository),
                    AddManualReadoutSetUseCase(repository),
                    DeleteManualReadoutSetUseCase(repository),
                    PlayButtonLayoutUseCases(
                        ObserveManualReadoutPlayButtonLayoutEnabledUseCase(layoutRepository),
                        SaveManualReadoutPlayButtonLayoutEnabledUseCase(layoutRepository),
                    ),
                    StartSoundUseCases(
                        ObserveManualReadoutStartSoundEnabledUseCase(startSoundRepository),
                        SaveManualReadoutStartSoundEnabledUseCase(startSoundRepository),
                    ),
                    ObserveManualReadoutHotkeyRegistrationStateUseCase(hotkeyRepository),
                )
            val collection = backgroundScope.launch(dispatcher) { viewModel.uiState.collect {} }
            try {
                viewModel.selectSet("target")
                assertEquals("target", viewModel.uiState.first().selectedSetId)
                viewModel.deleteSet("other")
                assertEquals("target", viewModel.uiState.first().selectedSetId)
                val remainingSet =
                    viewModel.uiState
                        .first()
                        .sets
                        .single()
                assertEquals(3, remainingSet.number)
                viewModel.clearSelectedSet()
                assertEquals(null, viewModel.uiState.first().selectedSetId)
                viewModel.selectSet("target")
                viewModel.deleteSet("target")
                assertEquals(null, viewModel.uiState.first().selectedSetId)
                viewModel.selectSet("missing")
                assertEquals(null, viewModel.uiState.first().selectedSetId)
                verify(exactly = 1) { repository.observeSets() }
                coVerify(exactly = 1) { repository.deleteSet("other") }
                coVerify(exactly = 1) { repository.deleteSet("target") }
                confirmVerified(repository)
            } finally {
                collection.cancel()
                viewModel.viewModelScope.cancel()
            }
        }

    @Test
    fun `ホットキーを割り当てたセットの登録状態を購読して競合セットをUiStateに反映する`() =
        runTest(dispatcher) {
            every { repository.observeSets() } returns
                MutableStateFlow(listOf(ManualReadoutSet(id = "assigned", hotkeyVirtualKeyCode = 0x41)))
            every { layoutRepository.observeManualReadoutPlayButtonLayoutEnabled() } returns MutableStateFlow(false)
            every { hotkeyRepository.registrationStateStream(Simulator.LmuWindows.id, "assigned") } returns
                MutableStateFlow(HotkeyRegistrationState.Conflict)
            val viewModel =
                ManualReadoutListViewModel(
                    simulatorId = Simulator.LmuWindows.id,
                    requestManualReadout = RequestManualReadoutUseCase(requestRepository),
                    observeManualReadoutSets = ObserveManualReadoutSetsUseCase(repository),
                    addManualReadoutSet = AddManualReadoutSetUseCase(repository),
                    deleteManualReadoutSet = DeleteManualReadoutSetUseCase(repository),
                    playButtonLayoutUseCases =
                        PlayButtonLayoutUseCases(
                            observe = ObserveManualReadoutPlayButtonLayoutEnabledUseCase(layoutRepository),
                            save = SaveManualReadoutPlayButtonLayoutEnabledUseCase(layoutRepository),
                        ),
                    observeHotkeyRegistrationState =
                        ObserveManualReadoutHotkeyRegistrationStateUseCase(
                            hotkeyRepository,
                        ),
                    startSoundUseCases =
                        StartSoundUseCases(
                            observe = ObserveManualReadoutStartSoundEnabledUseCase(startSoundRepository),
                            save = SaveManualReadoutStartSoundEnabledUseCase(startSoundRepository),
                        ),
                )
            val collection = backgroundScope.launch(dispatcher) { viewModel.uiState.collect {} }
            try {
                assertEquals(
                    setOf("assigned"),
                    viewModel.uiState.first { it.hotkeyProblemSetIds.isNotEmpty() }.hotkeyProblemSetIds,
                )
                verify(exactly = 1) { repository.observeSets() }
                verify(exactly = 1) { hotkeyRepository.registrationStateStream(Simulator.LmuWindows.id, "assigned") }
                confirmVerified(repository, hotkeyRepository)
            } finally {
                collection.cancel()
                viewModel.viewModelScope.cancel()
            }
        }

    private fun captureErrorViewModel(
        simulatorId: String = Simulator.LmuWindows.id,
        generateSetId: () -> String = { "generated" },
    ): ManualReadoutListViewModel {
        every { repository.observeSets() } returns MutableStateFlow(emptyList())
        every { layoutRepository.observeManualReadoutPlayButtonLayoutEnabled() } returns MutableStateFlow(false)
        return ManualReadoutListViewModel(
            simulatorId = simulatorId,
            requestManualReadout = RequestManualReadoutUseCase(requestRepository),
            observeManualReadoutSets = ObserveManualReadoutSetsUseCase(repository),
            addManualReadoutSet = AddManualReadoutSetUseCase(repository),
            deleteManualReadoutSet = DeleteManualReadoutSetUseCase(repository),
            playButtonLayoutUseCases =
                PlayButtonLayoutUseCases(
                    observe = ObserveManualReadoutPlayButtonLayoutEnabledUseCase(layoutRepository),
                    save = SaveManualReadoutPlayButtonLayoutEnabledUseCase(layoutRepository),
                ),
            observeHotkeyRegistrationState = ObserveManualReadoutHotkeyRegistrationStateUseCase(hotkeyRepository),
            startSoundUseCases =
                StartSoundUseCases(
                    observe = ObserveManualReadoutStartSoundEnabledUseCase(startSoundRepository),
                    save = SaveManualReadoutStartSoundEnabledUseCase(startSoundRepository),
                ),
            generateSetId = generateSetId,
        )
    }

    @Test
    fun `表示設定の保存失敗はcaptureErrorへ記録し例外を伝播させない`() =
        runTest(dispatcher) {
            val error = IOException("fail")
            val errorCapture = Class.forName("kurou.kodriver.domain.ErrorCaptureKt").kotlin
            mockkStatic(errorCapture)
            every { captureError(error) } returns Unit
            try {
                val viewModel = captureErrorViewModel()
                coEvery { layoutRepository.saveManualReadoutPlayButtonLayoutEnabled(true) } throws error
                try {
                    viewModel.onPlayButtonLayoutToggle()
                    verify(exactly = 1) { captureError(error) }
                    coVerify(exactly = 1) { layoutRepository.saveManualReadoutPlayButtonLayoutEnabled(true) }
                    verify(exactly = 1) { repository.observeSets() }
                    verify(exactly = 1) { layoutRepository.observeManualReadoutPlayButtonLayoutEnabled() }
                    confirmVerified(errorCapture, repository, layoutRepository)
                } finally {
                    viewModel.viewModelScope.cancel()
                }
            } finally {
                unmockkStatic(errorCapture)
            }
        }

    @Test
    fun `読み上げ依頼の失敗はcaptureErrorへ記録し例外を伝播させない`() =
        runTest(dispatcher) {
            val error = IOException("fail")
            val errorCapture = Class.forName("kurou.kodriver.domain.ErrorCaptureKt").kotlin
            mockkStatic(errorCapture)
            every { captureError(error) } returns Unit
            try {
                val viewModel = captureErrorViewModel()
                val request = ManualReadoutRequest(Simulator.LmuWindows, "set-1")
                coEvery { requestRepository.request(request) } throws error
                try {
                    viewModel.readSet("set-1")
                    verify(exactly = 1) { captureError(error) }
                    coVerify(exactly = 1) { requestRepository.request(request) }
                    verify(exactly = 1) { repository.observeSets() }
                    verify(exactly = 1) { layoutRepository.observeManualReadoutPlayButtonLayoutEnabled() }
                    confirmVerified(errorCapture, repository, layoutRepository, requestRepository)
                } finally {
                    viewModel.viewModelScope.cancel()
                }
            } finally {
                unmockkStatic(errorCapture)
            }
        }

    @Test
    fun `セットの削除失敗はcaptureErrorへ記録し例外を伝播させない`() =
        runTest(dispatcher) {
            val error = IOException("fail")
            val errorCapture = Class.forName("kurou.kodriver.domain.ErrorCaptureKt").kotlin
            mockkStatic(errorCapture)
            every { captureError(error) } returns Unit
            try {
                val viewModel = captureErrorViewModel()
                coEvery { repository.deleteSet("set-1") } throws error
                try {
                    viewModel.deleteSet("set-1")
                    verify(exactly = 1) { captureError(error) }
                    coVerify(exactly = 1) { repository.deleteSet("set-1") }
                    verify(exactly = 1) { repository.observeSets() }
                    verify(exactly = 1) { layoutRepository.observeManualReadoutPlayButtonLayoutEnabled() }
                    confirmVerified(errorCapture, repository, layoutRepository)
                } finally {
                    viewModel.viewModelScope.cancel()
                }
            } finally {
                unmockkStatic(errorCapture)
            }
        }

    @Test
    fun `セットの追加失敗はcaptureErrorへ記録し例外を伝播させない`() =
        runTest(dispatcher) {
            val error = IOException("fail")
            val errorCapture = Class.forName("kurou.kodriver.domain.ErrorCaptureKt").kotlin
            mockkStatic(errorCapture)
            every { captureError(error) } returns Unit
            try {
                val viewModel = captureErrorViewModel { "new-id" }
                coEvery { repository.addSet(ManualReadoutSet(id = "new-id")) } throws error
                try {
                    viewModel.addSet()
                    verify(exactly = 1) { captureError(error) }
                    coVerify(exactly = 1) { repository.addSet(ManualReadoutSet(id = "new-id")) }
                    verify(exactly = 1) { repository.observeSets() }
                    verify(exactly = 1) { layoutRepository.observeManualReadoutPlayButtonLayoutEnabled() }
                    confirmVerified(errorCapture, repository, layoutRepository)
                } finally {
                    viewModel.viewModelScope.cancel()
                }
            } finally {
                unmockkStatic(errorCapture)
            }
        }
}
