package kurou.kodriver

import io.ktor.server.routing.Route
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.builtins.serializer
import kurou.kodriver.domain.model.KODRIVER_SERVER_LAUNCHED_SIMULATOR_PATH
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.repository.SimulatorProcessRepository
import kurou.kodriver.domain.usecase.ObserveLaunchedSimulatorUseCase
import kotlin.time.Duration

/**
 * 接続後にプロセスが起動したシミュレーターの [Simulator.id] を、JSON の文字列として送る。
 * 同じシミュレーターが続けて起動した場合も、起動のたびに送る。
 */
internal fun Route.launchedSimulatorRoute(useCases: KoDriverServerUseCases) {
    telemetryWebSocketRoute(
        path = KODRIVER_SERVER_LAUNCHED_SIMULATOR_PATH,
        distinct = false,
        minSendInterval = Duration.ZERO,
        serializer = String.serializer(),
    ) {
        useCases.observeLaunchedSimulator().map { it.id }
    }
}

internal fun emptyObserveLaunchedSimulatorUseCase(): ObserveLaunchedSimulatorUseCase =
    ObserveLaunchedSimulatorUseCase(EmptySimulatorProcessRepository)

private object EmptySimulatorProcessRepository : SimulatorProcessRepository {
    override fun observeLaunchedSimulators(): Flow<Simulator> = emptyFlow()
}
