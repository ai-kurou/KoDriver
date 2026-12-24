package kurou.kodriver.feature.iracingwindowsdebugstatedetail

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kurou.kodriver.domain.debug.repository.DebugStateCardOrderPreferencesRepository
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsCarLeftRight
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsSessionState
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsStatusData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsTelemetryData
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsStatusRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsTelemetryRepository

internal class FakeIracingWindowsStatusRepository : IracingWindowsStatusRepository {
    val status = MutableSharedFlow<IracingWindowsStatusData>(replay = 1)

    override fun statusStream(): Flow<IracingWindowsStatusData> = status

    override suspend fun isConnected(): Boolean = false
}

internal class FakeIracingWindowsTelemetryRepository : IracingWindowsTelemetryRepository {
    val telemetry = MutableSharedFlow<IracingWindowsTelemetryData>(replay = 1)

    override fun telemetryStream(): Flow<IracingWindowsTelemetryData> = telemetry
}

internal class FakeCardOrderRepository : DebugStateCardOrderPreferencesRepository {
    val order = MutableStateFlow<List<String>>(emptyList())

    override fun observeCardOrder(): Flow<List<String>> = order

    override suspend fun saveCardOrder(order: List<String>) {
        this.order.update { order }
    }
}

internal fun status(
    isConnected: Boolean = true,
    sessionState: IracingWindowsSessionState = IracingWindowsSessionState.RACING,
    isOnTrack: Boolean = true,
    isInGarage: Boolean = false,
    onPitRoad: Boolean = false,
    sessionFlags: Int = 0,
    carLeftRight: IracingWindowsCarLeftRight = IracingWindowsCarLeftRight.CLEAR,
) = IracingWindowsStatusData(
    isConnected = isConnected,
    tickCount = 1234,
    sessionState = sessionState,
    isOnTrack = isOnTrack,
    isInGarage = isInGarage,
    onPitRoad = onPitRoad,
    sessionFlags = sessionFlags,
    carLeftRight = carLeftRight,
)

internal fun telemetry(
    gear: Int = 3,
    lastLapTimeSeconds: Float = 92.345f,
    bestLapTimeSeconds: Float = 91.5f,
) = IracingWindowsTelemetryData(
    speedMetersPerSecond = 50f,
    rpm = 6500f,
    gear = gear,
    lap = 4,
    lapCompleted = 3,
    lastLapTimeSeconds = lastLapTimeSeconds,
    bestLapTimeSeconds = bestLapTimeSeconds,
    fuelLevelLiters = 42.5f,
    fuelLevelPercent = 0.425f,
)
