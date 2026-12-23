package kurou.kodriver

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsStatusData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsTelemetryData
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsStatusRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsTelemetryRepository
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsStatusUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsTelemetryUseCase
import org.koin.core.Koin

/** iRacing の WebSocket エンドポイントの購読用 UseCase。 */
internal data class IracingWindowsServerUseCases(
    val observeIracingWindowsStatus: ObserveIracingWindowsStatusUseCase,
    val observeIracingWindowsTelemetry: ObserveIracingWindowsTelemetryUseCase,
)

internal fun iracingWindowsServerUseCasesFrom(koin: Koin): IracingWindowsServerUseCases =
    IracingWindowsServerUseCases(
        observeIracingWindowsStatus = ObserveIracingWindowsStatusUseCase(koin.get<IracingWindowsStatusRepository>()),
        observeIracingWindowsTelemetry =
            ObserveIracingWindowsTelemetryUseCase(koin.get<IracingWindowsTelemetryRepository>()),
    )

internal fun emptyIracingWindowsServerUseCases(): IracingWindowsServerUseCases =
    IracingWindowsServerUseCases(
        observeIracingWindowsStatus = ObserveIracingWindowsStatusUseCase(EmptyIracingWindowsStatusRepository),
        observeIracingWindowsTelemetry =
            ObserveIracingWindowsTelemetryUseCase(EmptyIracingWindowsTelemetryRepository),
    )

private object EmptyIracingWindowsStatusRepository : IracingWindowsStatusRepository {
    override fun statusStream(): Flow<IracingWindowsStatusData> = emptyFlow()

    override suspend fun isConnected(): Boolean = false
}

private object EmptyIracingWindowsTelemetryRepository : IracingWindowsTelemetryRepository {
    override fun telemetryStream(): Flow<IracingWindowsTelemetryData> = emptyFlow()
}
