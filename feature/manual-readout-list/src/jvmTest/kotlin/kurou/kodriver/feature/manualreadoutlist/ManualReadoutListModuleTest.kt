package kurou.kodriver.feature.manualreadoutlist

import androidx.lifecycle.viewModelScope
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.manualreadout.model.ManualReadoutRequest
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutHotkeyRepository
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutPlayButtonLayoutEnabledPreferencesRepository
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutRequestRepository
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutSetPreferencesRepository
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutStartSoundEnabledPreferencesRepository
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.Simulator
import org.koin.core.parameter.parametersOf
import org.koin.core.qualifier.named
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

@OptIn(ExperimentalCoroutinesApi::class)
class ManualReadoutListModuleTest {
    init {
        registerAllManualReadoutSimulators()
    }

    private val requestRepository: ManualReadoutRequestRepository = mockk()
    private val layoutRepository: ManualReadoutPlayButtonLayoutEnabledPreferencesRepository = mockk()
    private val startSoundRepository: ManualReadoutStartSoundEnabledPreferencesRepository = mockk()
    private val hotkeyRepository: ManualReadoutHotkeyRepository = mockk()
    private val dispatcher = UnconfinedTestDispatcher()
    private val lmuRepository: ManualReadoutSetPreferencesRepository = mockk()
    private val gt7Repository: ManualReadoutSetPreferencesRepository = mockk()
    private val aceRepository: ManualReadoutSetPreferencesRepository = mockk()
    private val acrRepository: ManualReadoutSetPreferencesRepository = mockk()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `全シミュレーターのパラメータで解決したViewModelは対応するRepositoryのセットを返す`() =
        runTest(dispatcher) {
            val repositories =
                mapOf(
                    Simulator.LmuWindows.id to lmuRepository,
                    Simulator.Gt7Ps5.id to gt7Repository,
                    Simulator.AceWindows.id to aceRepository,
                    Simulator.AcrWindows.id to acrRepository,
                )
            repositories.forEach { (id, repository) ->
                every { repository.observeSets() } returns flowOf(listOf(ManualReadoutSet(id = id)))
                every { layoutRepository.observeManualReadoutPlayButtonLayoutEnabled() } returns flowOf(false)
                every { startSoundRepository.observeManualReadoutStartSoundEnabled() } returns flowOf(false)
            }
            val application =
                koinApplication {
                    modules(
                        manualReadoutListModule,
                        module {
                            single<ManualReadoutRequestRepository> { requestRepository }
                            single<ManualReadoutHotkeyRepository> { hotkeyRepository }
                            single<ManualReadoutPlayButtonLayoutEnabledPreferencesRepository> { layoutRepository }
                            single<ManualReadoutStartSoundEnabledPreferencesRepository> { startSoundRepository }
                            repositories.forEach { (id, repository) ->
                                single<ManualReadoutSetPreferencesRepository>(named(id)) { repository }
                            }
                        },
                    )
                }
            try {
                Simulator.entries.filter { it != Simulator.IracingWindows }.forEach { simulator ->
                    val viewModel = application.koin.get<ManualReadoutListViewModel> { parametersOf(simulator.id) }
                    val addedSet = slot<ManualReadoutSet>()
                    val repository = repositories.getValue(simulator.id)
                    coEvery { repository.addSet(capture(addedSet)) } returns Unit
                    try {
                        val state = viewModel.uiState.first { it.sets.isNotEmpty() }
                        assertEquals(listOf(ManualReadoutSet(id = simulator.id)), state.sets)
                        assertEquals(true, state.canReadSets)
                        val request = ManualReadoutRequest(simulator, simulator.id)
                        coEvery { requestRepository.request(request) } returns Unit
                        viewModel.readSet(simulator.id)
                        coVerify(exactly = 1) { requestRepository.request(request) }
                        coEvery { repository.deleteSet(simulator.id) } returns Unit
                        viewModel.deleteSet(simulator.id)
                        coVerify(exactly = 1) { repository.deleteSet(simulator.id) }
                        viewModel.addSet()
                        val saved = addedSet.captured
                        assertEquals(emptyList(), saved.itemKeys)
                        assertNotEquals(simulator.id, saved.id)
                        assertEquals(
                            saved.id,
                            java.util.UUID
                                .fromString(saved.id)
                                .toString(),
                        )
                        coVerify(exactly = 1) { repository.addSet(saved) }
                    } finally {
                        viewModel.viewModelScope.cancel()
                    }
                }
                repositories.values.forEach { repository ->
                    verify(exactly = 1) { repository.observeSets() }
                }
                confirmVerified(lmuRepository, gt7Repository, aceRepository, acrRepository, requestRepository)
            } finally {
                application.close()
            }
        }
}
