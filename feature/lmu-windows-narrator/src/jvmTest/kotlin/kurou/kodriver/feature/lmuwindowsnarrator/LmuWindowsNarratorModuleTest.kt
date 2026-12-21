package kurou.kodriver.feature.lmuwindowsnarrator

import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsClassCarGapData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFfbClippingData
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsClassCarGapRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsFfbClippingRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsRepository
import kurou.kodriver.domain.lmuwindows.usecase.DetermineLmuWindowsFuelReadoutUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsRemainingFuelReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsRemainingFuelThresholdPercentageUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsRemainingVirtualEnergyThresholdPercentageUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVirtualEnergyUseCase
import kurou.kodriver.domain.manualreadout.model.ManualReadoutItemRequest
import kurou.kodriver.domain.manualreadout.model.ManualReadoutRequest
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutHotkeyRepository
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutItemRequestRepository
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutItemSpokenRepository
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutRequestRepository
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutSetPreferencesRepository
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.Simulator
import org.koin.core.qualifier.named
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

class LmuWindowsNarratorModuleTest {
    private val setRepository: ManualReadoutSetPreferencesRepository = mockk()
    private val manualHotkeyRepository: ManualReadoutHotkeyRepository = mockk()
    private val requestRepository: ManualReadoutRequestRepository = mockk()
    private val itemRequestRepository: ManualReadoutItemRequestRepository = mockk()
    private val itemSpokenRepository: ManualReadoutItemSpokenRepository = mockk()
    private val lmuWindowsRepository: LmuWindowsRepository = mockk()
    private val observeEnergy: ObserveLmuWindowsVirtualEnergyUseCase = mockk()
    private val observeThreshold: ObserveLmuWindowsRemainingVirtualEnergyThresholdPercentageUseCase = mockk()
    private val observeFuelThreshold: ObserveLmuWindowsRemainingFuelThresholdPercentageUseCase = mockk()
    private val observeFuelText: ObserveLmuWindowsRemainingFuelReadoutTextUseCase = mockk()

    @Test
    fun `仮想エネルギーのUseCase群は手動依頼とLMUのセットRepositoryも解決する`() =
        runTest {
            val request = ManualReadoutRequest(Simulator.LmuWindows.id, "set-1")
            val sets = listOf(ManualReadoutSet("set-1"))
            every { manualHotkeyRepository.pressStream() } returns flowOf(request)
            every { requestRepository.observeRequests() } returns flowOf(request)
            val itemRequest = ManualReadoutItemRequest(Simulator.LmuWindows.id, "item-1")
            every { itemRequestRepository.observeRequests() } returns flowOf(itemRequest)
            coEvery { itemSpokenRepository.notifySpoken(itemRequest) } just Runs
            every { setRepository.observeSets() } returns flowOf(sets)
            val application =
                koinApplication {
                    modules(
                        lmuWindowsNarratorModule,
                        module {
                            single<ManualReadoutHotkeyRepository> { manualHotkeyRepository }
                            single<ManualReadoutRequestRepository> { requestRepository }
                            single<ManualReadoutItemRequestRepository> { itemRequestRepository }
                            single<ManualReadoutItemSpokenRepository> { itemSpokenRepository }
                            single<ManualReadoutSetPreferencesRepository>(named(Simulator.LmuWindows.id)) {
                                setRepository
                            }
                            single<LmuWindowsRepository> { lmuWindowsRepository }
                            factory { observeEnergy }
                            factory { observeThreshold }
                            factory { observeFuelThreshold }
                            factory(named(Simulator.LmuWindows.id)) { observeFuelText }
                        },
                    )
                }
            try {
                val useCases = application.koin.get<RemainingVirtualEnergyUseCases>()
                val fuelUseCases = application.koin.get<RemainingFuelUseCases>()
                assertSame(observeEnergy, useCases.observeRemainingVirtualEnergy)
                assertSame(observeThreshold, useCases.observeThresholdPercentage)
                assertSame(observeFuelThreshold, fuelUseCases.observeThresholdPercentage)
                assertSame(
                    observeFuelText,
                    application.koin.get<ObserveLmuWindowsRemainingFuelReadoutTextUseCase>(
                        named(Simulator.LmuWindows.id),
                    ),
                )
                application.koin.get<DetermineLmuWindowsFuelReadoutUseCase>()
                assertEquals(listOf(request), useCases.observeManualReadoutRequests().toList())
                assertEquals(listOf(itemRequest), useCases.observeManualReadoutItemRequests().toList())
                useCases.notifyManualReadoutItemSpoken(itemRequest)
                assertEquals(listOf(request), useCases.observeManualReadoutHotkeyPresses().toList())
                assertEquals(listOf(sets), useCases.observeManualReadoutSets().toList())
                verify(exactly = 1) { setRepository.observeSets() }
                verify(exactly = 1) { requestRepository.observeRequests() }
                verify(exactly = 1) { itemRequestRepository.observeRequests() }
                coVerify(exactly = 1) { itemSpokenRepository.notifySpoken(itemRequest) }
                verify(exactly = 1) { manualHotkeyRepository.pressStream() }
                confirmVerified(
                    requestRepository,
                    itemRequestRepository,
                    itemSpokenRepository,
                    setRepository,
                    manualHotkeyRepository,
                )
            } finally {
                application.close()
            }
        }

    @Test
    fun `クラス内ギャップのUseCase群はRepositoryのストリームを解決する`() =
        runTest {
            val gap = LmuWindowsClassCarGapData(1.0, 2.0, classPosition = 2, classVehicleCount = 3)
            val classCarGapRepository: LmuWindowsClassCarGapRepository = mockk()
            every { classCarGapRepository.classCarGapStream() } returns flowOf(gap)
            val application =
                koinApplication {
                    modules(
                        lmuWindowsNarratorModule,
                        module { single<LmuWindowsClassCarGapRepository> { classCarGapRepository } },
                    )
                }
            try {
                val useCases = application.koin.get<ClassCarGapUseCases>()
                assertEquals(listOf(gap), useCases.observeClassCarGap().toList())
                verify(exactly = 1) { classCarGapRepository.classCarGapStream() }
                confirmVerified(classCarGapRepository)
            } finally {
                application.close()
            }
        }

    @Test
    fun `FFBクリッピングのUseCase群はRepositoryのストリームを解決する`() =
        runTest {
            val data = LmuWindowsFfbClippingData(1.0f)
            val ffbClippingRepository: LmuWindowsFfbClippingRepository = mockk()
            every { ffbClippingRepository.ffbClippingStream() } returns flowOf(data)
            val application =
                koinApplication {
                    modules(
                        lmuWindowsNarratorModule,
                        module { single<LmuWindowsFfbClippingRepository> { ffbClippingRepository } },
                    )
                }
            try {
                val useCases = application.koin.get<FfbClippingUseCases>()
                assertEquals(listOf(data), useCases.observeFfbClipping().toList())
                verify(exactly = 1) { ffbClippingRepository.ffbClippingStream() }
                confirmVerified(ffbClippingRepository)
            } finally {
                application.close()
            }
        }
}
