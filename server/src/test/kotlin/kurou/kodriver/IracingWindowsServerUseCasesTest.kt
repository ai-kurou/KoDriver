package kurou.kodriver

import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsStatusData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsTelemetryData
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsStatusRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsTelemetryRepository
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsServerUseCasesTest {
    private val statusRepository: IracingWindowsStatusRepository = mockk()
    private val telemetryRepository: IracingWindowsTelemetryRepository = mockk()

    @Test
    fun `KoinのRepositoryから全UseCaseを組み立てる`() {
        every { statusRepository.statusStream() } returns emptyFlow()
        every { telemetryRepository.telemetryStream() } returns emptyFlow()
        val application =
            koinApplication {
                modules(
                    module {
                        single<IracingWindowsStatusRepository> { statusRepository }
                        single<IracingWindowsTelemetryRepository> { telemetryRepository }
                    },
                )
            }

        val useCases = iracingWindowsServerUseCasesFrom(application.koin)
        useCases.observeIracingWindowsStatus()
        useCases.observeIracingWindowsTelemetry()
        application.close()

        verify(exactly = 1) { statusRepository.statusStream() }
        verify(exactly = 1) { telemetryRepository.telemetryStream() }
        confirmVerified(statusRepository, telemetryRepository)
    }

    @Test
    fun `単体起動用のUseCaseは何も流さない`() =
        runTest {
            val useCases = emptyIracingWindowsServerUseCases()

            assertEquals(emptyList<IracingWindowsStatusData>(), useCases.observeIracingWindowsStatus().toList())
            assertEquals(emptyList<IracingWindowsTelemetryData>(), useCases.observeIracingWindowsTelemetry().toList())
        }
}
